<template>
	<view class="coupon-page">
		<!-- 标签页 -->
		<view class="tabs">
			<view
				class="tab-item"
				v-for="(tab, index) in tabs"
				:key="index"
				:class="{active: currentTab === index}"
				@click="switchTab(index)"
			>
				<text>{{ tab }}</text>
			</view>
		</view>

		<!-- 我的优惠券列表 -->
		<view v-if="currentTab < 3">
			<view class="coupon-list" v-if="currentCoupons.length > 0">
				<view class="coupon-item" v-for="(uc, index) in currentCoupons" :key="uc.userCouponId">
					<view class="coupon-left" :class="{expired: uc.status === 2, used: uc.status === 1}">
						<view v-if="uc.coupon && uc.coupon.type === 1">
							<text class="amount-symbol">¥</text>
							<text class="amount-num">{{ uc.coupon.amount }}</text>
						</view>
						<view v-else-if="uc.coupon && uc.coupon.type === 2">
							<text class="amount-num">{{ uc.coupon.discount }}</text>
							<text class="amount-symbol">折</text>
						</view>
						<text class="coupon-condition">满{{ uc.coupon && uc.coupon.minAmount }}元可用</text>
					</view>
					<view class="coupon-right">
						<text class="coupon-name">{{ uc.coupon && uc.coupon.name }}</text>
						<text class="coupon-time">有效期至 {{ formatDate(uc.coupon && uc.coupon.endTime) }}</text>
						<view class="coupon-actions">
							<view class="use-btn" v-if="uc.status === 0" @click="useCoupon(uc)">
								<text>立即使用</text>
							</view>
							<view class="status-tag" v-else>
								<text v-if="uc.status === 1">已使用</text>
								<text v-if="uc.status === 2">已过期</text>
							</view>
						</view>
					</view>
				</view>
			</view>
			<view class="empty-coupon" v-else>
				<text class="empty-icon">🎫</text>
				<text class="empty-text">暂无优惠券</text>
				<text class="empty-tip" v-if="currentTab === 0">快去领券中心领取吧</text>
				<view class="go-get-btn" v-if="currentTab === 0" @click="switchTab(3)">
					<text>去领券</text>
				</view>
			</view>
		</view>

		<!-- 领券中心 -->
		<view v-if="currentTab === 3">
			<view class="section-tip">以下优惠券可免费领取，下单时自动抵扣</view>
			<view class="coupon-list" v-if="availableCoupons.length > 0">
				<view class="coupon-item" v-for="(c, i) in availableCoupons" :key="c.id">
					<view class="coupon-left">
						<view v-if="c.type === 1">
							<text class="amount-symbol">¥</text>
							<text class="amount-num">{{ c.amount }}</text>
						</view>
						<view v-else>
							<text class="amount-num">{{ c.discount }}</text>
							<text class="amount-symbol">折</text>
						</view>
						<text class="coupon-condition">满{{ c.minAmount }}元可用</text>
					</view>
					<view class="coupon-right">
						<text class="coupon-name">{{ c.name }}</text>
						<text class="coupon-time">{{ formatDate(c.endTime) }} 到期</text>
						<text class="coupon-remain">剩余 {{ c.remain }} 张</text>
						<view class="coupon-actions">
							<view
								class="claim-btn"
								:class="{ claimed: claimedIds.includes(c.id) }"
								@click="claimCoupon(c)"
							>
								<text>{{ claimedIds.includes(c.id) ? '已领取' : '立即领取' }}</text>
							</view>
						</view>
					</view>
				</view>
			</view>
			<view class="empty-coupon" v-else>
				<text class="empty-icon">🎁</text>
				<text class="empty-text">暂无可领取的优惠券</text>
			</view>
		</view>

	</view>
</template>

<script>
	import { couponAPI } from '@/utils/api.js'
	export default {
		data() {
			return {
				currentTab: 0,
				tabs: ['未使用', '已使用', '已过期', '领券中心'],
				couponList: [],
				availableCoupons: [],
				claimedIds: []
			}
		},
		computed: {
			currentCoupons() {
				// 后端返回 {userCouponId, coupon, status}，status: 0未使用 1已使用 2已过期
				return this.couponList.filter(item => item.status === this.currentTab)
			}
		},
		onShow() {
			this.loadMyCoupons()
		},
		methods: {
			async loadMyCoupons() {
				try {
					const list = await couponAPI.myCoupons()
					this.couponList = list || []
				} catch (e) {
					console.error('加载我的优惠券失败', e)
				}
			},
			async loadAvailableCoupons() {
				try {
					const list = await couponAPI.available()
					this.availableCoupons = list || []
					if (this.availableCoupons.length === 0) {
						console.log('[优惠券] 接口返回空列表')
					}
				} catch (e) {
					console.error('加载可领优惠券失败', e)
					uni.showToast({ title: '加载失败：' + ((e && e.message) || '网络错误'), icon: 'none' })
				}
			},
			switchTab(index) {
				this.currentTab = index
				if (index === 3 && this.availableCoupons.length === 0) {
					this.loadAvailableCoupons()
				}
			},
			async claimCoupon(c) {
				if (this.claimedIds.includes(c.id)) return
				if (c.remain <= 0) {
					return uni.showToast({ title: '券已领完', icon: 'none' })
				}
				try {
					await couponAPI.claim(c.id)
					this.claimedIds.push(c.id)
					c.remain = Math.max(0, c.remain - 1)
					uni.showToast({ title: '领取成功！', icon: 'success' })
					this.loadMyCoupons()
				} catch (e) {
					uni.showToast({ title: e?.message || '领取失败', icon: 'none' })
				}
			},
			useCoupon(uc) {
				uni.showModal({
					title: '使用优惠券',
					content: '跳转到首页下单时可自动选用此券',
					success: (res) => {
						if (res.confirm) {
							uni.switchTab({ url: '/pages/index/index' })
						}
					}
				})
			},
			formatDate(str) {
				if (!str) return ''
				return String(str).substring(0, 10)
			}
		}
	}
</script>

<style lang="scss" scoped>
.coupon-page {
	min-height: 100vh;
	background: #F5F5F5;
	padding-bottom: 40rpx;
}

.tabs {
	background: #fff;
	display: flex;
	padding: 0 10rpx;
	position: sticky;
	top: 0;
	z-index: 10;
}

.tab-item {
	flex: 1;
	text-align: center;
	padding: 30rpx 0;
	font-size: 26rpx;
	color: #666;
	position: relative;

	&.active {
		color: #4CAF50;
		font-weight: 600;

		&::after {
			content: '';
			position: absolute;
			bottom: 0;
			left: 50%;
			transform: translateX(-50%);
			width: 60rpx;
			height: 6rpx;
			background: #4CAF50;
			border-radius: 3rpx;
		}
	}
}

.section-tip {
	font-size: 24rpx;
	color: #999;
	padding: 20rpx 30rpx 0;
}

.coupon-list {
	padding: 20rpx;
}

.coupon-item {
	background: #fff;
	border-radius: 16rpx;
	margin-bottom: 20rpx;
	display: flex;
	overflow: hidden;
}

.coupon-left {
	width: 220rpx;
	background: linear-gradient(135deg, #FF6B6B, #FF8E8E);
	padding: 30rpx 20rpx;
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	position: relative;

	&::after {
		content: '';
		position: absolute;
		right: -10rpx;
		top: 50%;
		transform: translateY(-50%);
		width: 20rpx;
		height: 20rpx;
		background: #F5F5F5;
		border-radius: 50%;
	}

	&.used { background: linear-gradient(135deg, #BDBDBD, #9E9E9E); }
	&.expired { background: linear-gradient(135deg, #757575, #616161); }
}

.amount-symbol { font-size: 28rpx; font-weight: 600; color: #fff; }
.amount-num { font-size: 56rpx; font-weight: 600; color: #fff; }
.coupon-condition { font-size: 22rpx; color: #fff; opacity: 0.9; margin-top: 8rpx; }

.coupon-right {
	flex: 1;
	padding: 30rpx;
	display: flex;
	flex-direction: column;
}

.coupon-name { font-size: 30rpx; font-weight: 600; color: #333; margin-bottom: 10rpx; }
.coupon-time { font-size: 22rpx; color: #999; margin-bottom: 6rpx; }
.coupon-remain { font-size: 22rpx; color: #FF6B35; margin-bottom: 10rpx; }
.coupon-actions { margin-top: auto; }

.use-btn {
	background: linear-gradient(135deg, #4CAF50, #66BB6A);
	color: #fff;
	padding: 12rpx 40rpx;
	border-radius: 30rpx;
	font-size: 24rpx;
	display: inline-block;
}

.claim-btn {
	background: linear-gradient(135deg, #FF6B35, #FF8C5A);
	color: #fff;
	padding: 12rpx 40rpx;
	border-radius: 30rpx;
	font-size: 24rpx;
	display: inline-block;

	&.claimed {
		background: #ccc;
	}
}

.status-tag { color: #999; font-size: 24rpx; }

.empty-coupon {
	padding: 200rpx 0;
	display: flex;
	flex-direction: column;
	align-items: center;
}

.empty-icon { font-size: 120rpx; margin-bottom: 30rpx; opacity: 0.5; }
.empty-text { font-size: 28rpx; color: #999; margin-bottom: 10rpx; }
.empty-tip { font-size: 24rpx; color: #ccc; margin-bottom: 50rpx; }

.go-get-btn {
	background: #4CAF50;
	color: #fff;
	padding: 20rpx 60rpx;
	border-radius: 50rpx;
	font-size: 28rpx;
}
</style>

<template>
	<view class="coupon-manage">
		<view class="top-bar">
			<view class="add-btn" @click="showForm = true">+ 创建优惠券</view>
		</view>

		<scroll-view scroll-y :style="'height:' + listHeight + 'px'">
			<view class="coupon-card" v-for="(item, i) in coupons" :key="i">
				<view class="coupon-left" :style="'background:' + (item.type === 1 ? '#FF6B35' : '#9C27B0')">
					<view v-if="item.type === 1">
						<text class="coupon-amount">¥{{ item.amount }}</text>
						<text class="coupon-min">满{{ item.minAmount }}可用</text>
					</view>
					<view v-else>
						<text class="coupon-amount">{{ item.discount }}折</text>
						<text class="coupon-min">满{{ item.minAmount }}可用</text>
					</view>
				</view>
				<view class="coupon-right">
					<text class="coupon-name">{{ item.name }}</text>
					<text class="coupon-time">{{ item.endTime }} 到期</text>
					<view class="coupon-stats">
					<text class="stats-text">已领取: {{ item.total - item.remain }}/{{ item.total }}</text>
						<view :class="['coupon-status', item.status === 1 ? 'active' : 'inactive']">
							<text>{{ item.status === 1 ? '进行中' : '已停用' }}</text>
						</view>
					</view>
				</view>
				<view class="coupon-actions">
					<view class="action-btn" @click="toggleCoupon(item)">
						<text>{{ item.status === 1 ? '停用' : '启用' }}</text>
					</view>
				</view>
			</view>
		</scroll-view>

	<!-- 创建优惠券弹窗 -->
		<view class="dialog-mask" v-if="showForm" @click="showForm = false">
			<view class="dialog" @click.stop>
				<text class="dialog-title">创建优惠券</text>
				<view class="type-tabs">
					<view :class="['type-tab', form.type === 1 ? 'active' : '']" @click="form.type = 1">满减券</view>
					<view :class="['type-tab', form.type === 2 ? 'active' : '']" @click="form.type = 2">折扣券</view>
				</view>
			<view class="form-item">
				<view class="ai-label-row">
					<text class="ai-label-text">优惠券名称</text>
					<view :class="['ai-gen-btn', aiNameLoading ? 'ai-loading' : '']" @click="aiGenName">
						<text>{{ aiNameLoading ? '生成中...' : '✨ AI生成' }}</text>
					</view>
				</view>
				<input class="form-input" v-model="form.name" placeholder="如：新人专享满50减" />
			</view>
				<view class="form-row">
					<view class="form-item half">
						<text class="form-label">{{ form.type === 1 ? '减免金额(元' : '折扣(如0.5折' }}</text>
						<input class="form-input" type="digit" v-model="form.value" :placeholder="form.type === 1 ? '0.00' : '9.5'" />
					</view>
					<view class="form-item half">
						<text class="form-label">最低消费(元</text>
						<input class="form-input" type="digit" v-model="form.minAmount" placeholder="0" />
					</view>
				</view>
			<view class="form-row">
				<view class="form-item half">
					<text class="form-label">发放数量</text>
					<input class="form-input" type="number" v-model="form.total" placeholder="100" />
				</view>
				<view class="form-item half">
					<text class="form-label">到期日期</text>
					<picker mode="date" :value="form.endDate" :start="minDate" @change="onEndDateChange">
						<view class="form-input date-picker-view">
							<text :style="form.endDate ? 'color:#333' : 'color:#bbb'">{{ form.endDate || '请选择到期日期' }}</text>
						</view>
					</picker>
				</view>
			</view>
				<view class="dialog-btns">
					<view class="dialog-btn cancel" @click="showForm = false">取消</view>
					<view class="dialog-btn confirm" @click="createCoupon">创建</view>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	import { post as apiPost } from '@/utils/api.js'
	export default {
		data() {
			return {
				listHeight: 0,
				showForm: false,
				form: { type: 1, name: '', value: '', minAmount: '', total: 100, endDate: '' },
			minDate: new Date().toISOString().slice(0, 10),
				coupons: [],
				aiNameLoading: false
			}
		},
		onLoad() {
			const info = uni.getSystemInfoSync()
			this.listHeight = info.windowHeight - info.statusBarHeight - 44 - 88
		},
		onShow() {
			this.loadCoupons()
		},
		methods: {
			async loadCoupons() {
				try {
					const list = await this.$api.merchantAPI.couponList()
					this.coupons = (list || []).map(c => ({
						...c,
						endTime: (c.endTime || c.end_time || '').toString().substring(0, 10)
					}))
				} catch (e) { console.error('加载优惠券失败', e) }
			},
			async toggleCoupon(item) {
				const newStatus = item.status === 1 ? 0 : 1
				try {
					await this.$api.merchantAPI.toggleCoupon(item.id, { status: newStatus })
					item.status = newStatus
			uni.showToast({ title: newStatus === 1 ? '已启用' : '已停用', icon: 'none' })
				} catch (e) {}
			},
		onEndDateChange(e) {
			this.form.endDate = e.detail.value
		},
		async aiGenName() {
			if (this.aiNameLoading) return
			this.aiNameLoading = true
			try {
				const typeLabel = this.form.type === 1 ? '满减券' : '折扣券'
				const name = await apiPost('/api/ai/generate-promotion', {
					type: typeLabel,
					value: this.form.value || '',
					minAmount: this.form.minAmount || ''
				})
				this.form.name = name.trim().replace(/^["「『]|["」』]$/g, '')
				uni.showToast({ title: '生成成功', icon: 'success' })
			} catch (e) {
				uni.showToast({ title: 'AI生成失败，请稍后重试', icon: 'none' })
			} finally {
				this.aiNameLoading = false
			}
		},
		async createCoupon() {
			if (!this.form.name) return uni.showToast({ title: '请输入名称', icon: 'none' })
			if (!this.form.value) return uni.showToast({ title: '请输入优惠值', icon: 'none' })
			if (!this.form.endDate) return uni.showToast({ title: '请选择到期日期', icon: 'none' })
			const startTime = new Date().toISOString().slice(0, 19)
			const endTime = this.form.endDate + 'T23:59:59'
				try {
					await this.$api.merchantAPI.addCoupon({
						name: this.form.name,
						type: this.form.type,
						amount: this.form.type === 1 ? parseFloat(this.form.value) : null,
						discount: this.form.type === 2 ? parseFloat(this.form.value) : null,
						minAmount: parseFloat(this.form.minAmount || 0),
						total: parseInt(this.form.total || 100),
						startTime, endTime, status: 1
					})
				this.showForm = false
				this.form = { type: 1, name: '', value: '', minAmount: '', total: 100, endDate: '' }
				uni.showToast({ title: '创建成功', icon: 'success' })
				this.loadCoupons()
			} catch (e) {
					uni.showToast({ title: (e && e.message) || '创建失败，请重试', icon: 'none' })
				}
			}
		}
	}
</script>

<style scoped>
.coupon-manage { background: #F5F5F5; min-height: 100vh; }

.top-bar { padding: 20rpx 24rpx; background: #fff; display: flex; justify-content: flex-end; }

.add-btn { background: #9C27B0; color: #fff; padding: 16rpx 30rpx; border-radius: 40rpx; font-size: 26rpx; font-weight: bold; }

.coupon-card {
	background: #fff;
	margin: 20rpx 20rpx 0;
	border-radius: 16rpx;
	display: flex;
	overflow: hidden;
}

.coupon-left {
	width: 180rpx;
	padding: 30rpx 20rpx;
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
}

.coupon-amount { font-size: 42rpx; font-weight: bold; color: #fff; display: block; }
.coupon-min { font-size: 20rpx; color: rgba(255,255,255,0.85); margin-top: 6rpx; display: block; }

.coupon-right { flex: 1; padding: 20rpx 24rpx; }
.coupon-name { font-size: 28rpx; font-weight: bold; color: #333; display: block; }
.coupon-time { font-size: 22rpx; color: #999; margin-top: 8rpx; display: block; }

.coupon-stats { display: flex; justify-content: space-between; align-items: center; margin-top: 12rpx; }
.stats-text { font-size: 22rpx; color: #999; }

.coupon-status { font-size: 22rpx; padding: 4rpx 14rpx; border-radius: 20rpx; }
.active { color: #4CAF50; background: #F0FFF4; }
.inactive { color: #999; background: #F5F5F5; }

.coupon-actions { display: flex; align-items: center; padding: 0 24rpx; }
.action-btn { font-size: 24rpx; color: #9C27B0; padding: 8rpx 20rpx; border: 2rpx solid #9C27B0; border-radius: 20rpx; }

.dialog-mask { position: fixed; top: 0; left: 0; right: 0; bottom: 0; background: rgba(0,0,0,0.5); z-index: 100; display: flex; align-items: flex-end; }
.dialog { background: #fff; border-radius: 32rpx 32rpx 0 0; padding: 40rpx 40rpx 60rpx; width: 100%; box-sizing: border-box; overflow: hidden; }
.ai-label-row { display: flex; align-items: center; margin-bottom: 8rpx; overflow: hidden; }
.ai-label-text { flex: 1; min-width: 0; font-size: 24rpx; color: #666; }
.ai-gen-btn { flex-shrink: 0; background: linear-gradient(135deg, #667eea, #764ba2); color: #fff; font-size: 20rpx; padding: 5rpx 18rpx; border-radius: 20rpx; font-weight: 600; margin-left: 16rpx; }
.ai-loading { background: #b0a8e0; }
.dialog-title { font-size: 34rpx; font-weight: bold; color: #333; display: block; margin-bottom: 24rpx; }

.type-tabs { display: flex; gap: 16rpx; margin-bottom: 24rpx; }
.type-tab { flex: 1; height: 72rpx; border-radius: 12rpx; border: 2rpx solid #ddd; display: flex; align-items: center; justify-content: center; font-size: 28rpx; color: #666; }
.type-tab.active { border-color: #9C27B0; color: #9C27B0; background: #F3E5F5; }

.form-item { margin-bottom: 20rpx; }
.form-item.half { flex: 1; }
.form-label { font-size: 24rpx; color: #666; display: block; margin-bottom: 8rpx; }
.form-input { width: 100%; height: 80rpx; background: #f8f8f8; border-radius: 12rpx; padding: 0 24rpx; font-size: 28rpx; color: #333; box-sizing: border-box; }
.form-row { display: flex; gap: 20rpx; }
.date-picker-view { display: flex; align-items: center; }

.dialog-btns { display: flex; gap: 20rpx; margin-top: 30rpx; }
.dialog-btn { flex: 1; height: 88rpx; border-radius: 44rpx; display: flex; align-items: center; justify-content: center; font-size: 30rpx; }
.cancel { background: #F5F5F5; color: #666; }
.confirm { background: #9C27B0; color: #fff; }
</style>

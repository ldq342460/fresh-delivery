<template>
	<view class="detail-page">
		<!-- 加载-->
		<view v-if="loading" class="loading-box">
			<text>加载中..</text>
		</view>

		<view v-else-if="order">
			<!-- 顶部状态栏-->
			<view class="status-banner" :style="'background:' + statusGradient">
				<view class="banner-left">
					<text class="status-icon-big">{{ statusIcon }}</text>
					<view class="banner-text">
						<text class="status-title">{{ statusText }}</text>
						<text class="status-desc">{{ statusDesc }}</text>
					</view>
				</view>
			</view>

			<!-- 骑手信息卡（配送中/已完成且有骑手时显示-->
			<view class="rider-card" v-if="rider && (order.status === 3 || order.status === 4 || order.status === 5)">
				<view class="rider-avatar-wrap">
					<image v-if="rider.localAvatar" :src="rider.localAvatar" class="rider-avatar" mode="aspectFill" />
					<view v-else class="rider-avatar-placeholder">
						<text>{{ riderInitial }}</text>
					</view>
					<view class="rider-online-dot" v-if="order.status === 3"></view>
				</view>
				<view class="rider-info">
					<view class="rider-name-row">
						<text class="rider-name">{{ rider.name }}</text>
						<text class="rider-badge">骑手</text>
					</view>
					<text class="rider-stats">累计配送 {{ rider.totalDelivery || 0 }} 单</text>
				</view>
				<view class="rider-actions">
					<view class="rider-btn phone-btn" @click="callRider">
						<text class="rider-btn-icon">📞</text>
						<text class="rider-btn-text">电话</text>
					</view>
				<view class="rider-btn chat-btn" @click="chatRider">
					<text class="rider-btn-icon">💬</text>
					<text class="rider-btn-text">聊天</text>
				</view>
				</view>
			</view>

		<!-- 配送即时性 ETA 卡（仅配送中时显示）-->
		<view class="eta-card" v-if="order.status === 3">
			<view class="eta-row">
				<view class="eta-item">
					<text class="eta-label">骑手距您</text>
					<text class="eta-val">{{ etaDistance }}</text>
				</view>
				<view class="eta-divider"></view>
				<view class="eta-item">
					<text class="eta-label">预计送达</text>
					<text class="eta-val eta-time">{{ etaArrival }}</text>
				</view>
				<view class="eta-divider"></view>
				<view class="eta-item">
					<text class="eta-label">剩余时间</text>
					<text class="eta-val">{{ etaDuration }}</text>
				</view>
			</view>
			<text class="eta-hint" v-if="etaUpdatedAgo">{{ etaUpdatedAgo }} 更新</text>
			<text class="eta-hint" v-else>等待骑手上报位置...</text>
		</view>

		<!-- 配送进度时间轴 -->
		<view class="section-card">
				<view class="section-title">配送进度</view>
				<view class="timeline">
					<view
						v-for="(step, i) in progressSteps"
						:key="i"
						class="timeline-item"
						:class="{ done: step.done, active: step.active, future: !step.done && !step.active }"
					>
						<!-- 左侧轴线 -->
						<view class="tl-left">
							<view class="tl-dot" :class="{ pulse: step.active }"></view>
							<view class="tl-line" v-if="i < progressSteps.length - 1"></view>
						</view>
						<!-- 内容 -->
						<view class="tl-content">
							<text class="tl-title">{{ step.title }}</text>
							<text class="tl-time" v-if="step.time">{{ step.time }}</text>
							<text class="tl-sub" v-if="step.sub">{{ step.sub }}</text>
						</view>
					</view>
				</view>
			</view>

			<!-- 收货地址 -->
			<view class="section-card">
				<view class="addr-row">
					<text class="addr-icon">📍</text>
					<view class="addr-body">
						<view class="addr-top">
							<text class="addr-name">{{ addrName }}</text>
							<text class="addr-phone">{{ addrPhone }}</text>
						</view>
						<text class="addr-detail">{{ addrDetail }}</text>
					</view>
				</view>
			</view>

			<!-- 商品列表 -->
			<view class="section-card">
				<view class="section-title">商品清单</view>
				<view class="product-item" v-for="(item, i) in items" :key="i">
					<view class="prod-img-wrap">
						<image v-if="item.localImg" :src="item.localImg" class="prod-img" mode="aspectFill" />
						<view v-else class="prod-img-placeholder">
							<text>{{ item.productName ? item.productName.slice(0,1) : '' }}</text>
						</view>
					</view>
					<view class="prod-info">
						<text class="prod-name">{{ item.productName }}</text>
						<text class="prod-spec" v-if="item.spec">{{ item.spec }}</text>
					</view>
					<view class="prod-right">
						<text class="prod-price">¥{{ item.price }}</text>
						<text class="prod-qty">x{{ item.quantity }}</text>
					</view>
				</view>
			</view>

			<!-- 订单金额 -->
			<view class="section-card">
				<view class="money-row">
					<text class="money-label">商品合计</text>
					<text class="money-value">¥{{ order.totalAmount }}</text>
				</view>
				<view class="money-row">
					<text class="money-label">配送费</text>
					<text class="money-value">{{ order.deliveryFee == 0 ? '免费' : '¥' + order.deliveryFee }}</text>
				</view>
				<view class="money-row" v-if="order.discountAmount > 0">
					<text class="money-label">优惠减免</text>
					<text class="money-value discount">-¥{{ order.discountAmount }}</text>
				</view>
				<view class="money-divider"></view>
				<view class="money-row">
					<text class="money-label total">实付金额</text>
					<text class="money-value total-price">¥{{ order.payAmount }}</text>
				</view>
			</view>

			<!-- 订单信息 -->
			<view class="section-card">
				<view class="info-row">
					<text class="info-label">订单编号</text>
					<text class="info-value" @click="copyOrderNo">{{ order.orderNo }} 📋</text>
				</view>
				<view class="info-row">
					<text class="info-label">下单时间</text>
					<text class="info-value">{{ formatTime(order.createdAt) }}</text>
				</view>
				<view class="info-row" v-if="order.payTime">
					<text class="info-label">支付时间</text>
					<text class="info-value">{{ formatTime(order.payTime) }}</text>
				</view>
				<view class="info-row" v-if="order.deliveryTime">
					<text class="info-label">配送时间</text>
					<text class="info-value">{{ order.deliveryTime }}</text>
				</view>
				<view class="info-row" v-if="order.remark">
					<text class="info-label">订单备注</text>
					<text class="info-value">{{ order.remark }}</text>
				</view>
				<view class="info-row">
					<text class="info-label">支付方式</text>
					<text class="info-value">{{ payTypeText }}</text>
				</view>
			</view>

			<!-- 配送凭证（取货送达照） -->
			<view class="section-card" v-if="delivery && (delivery.pickupPhoto || delivery.deliverPhoto)">
				<view class="section-title">📦 配送凭证</view>
				<view class="photo-grid">
					<view class="photo-item" v-if="delivery.pickupPhoto">
						<text class="photo-label">取货照片</text>
						<image v-if="delivery.localPickupPhoto" :src="delivery.localPickupPhoto" mode="aspectFill" class="proof-photo" @click="previewPhoto(delivery.localPickupPhoto)" />
						<view v-else class="photo-loading"><text>加载中..</text></view>
					</view>
					<view class="photo-item" v-if="delivery.deliverPhoto">
						<text class="photo-label">送达照片</text>
						<image v-if="delivery.localDeliverPhoto" :src="delivery.localDeliverPhoto" mode="aspectFill" class="proof-photo" @click="previewPhoto(delivery.localDeliverPhoto)" />
						<view v-else class="photo-loading"><text>加载中..</text></view>
					</view>
				</view>
			</view>

			<!-- 操作-->
			<view class="action-bar">
				<block v-if="order.status === 0">
					<view class="btn-cancel" @click="cancelOrder">取消订单</view>
					<view class="btn-pay" @click="goPay">去支付</view>
				</block>
				<block v-else-if="order.status === 4">
					<view class="btn-outline" @click="goReview">评价订单</view>
					<view class="btn-pay" @click="reorder">再来一单</view>
				</block>
				<block v-else-if="order.status === 3">
					<view class="btn-outline full" @click="contactService">联系客服</view>
				</block>
				<block v-else>
					<view class="btn-outline full" @click="contactService">联系客服</view>
				</block>
			</view>

			<!-- 退款剧浉-->
			<view class="refund-bar" v-if="order.status === 4 && !order.refundStatus">
				<view class="btn-refund" @click="applyRefund">申请退款/售后</view>
			</view>
			<view class="refund-status-bar" v-if="order.refundStatus">
				<text class="refund-tag" :class="'refund-' + order.refundStatus">
					{{ refundStatusText }}
				</text>
			</view>

		<!-- 聊天弹窗 -->
	</view>

		<!-- 加载失败 -->
		<view v-else class="empty-box">
			<text class="empty-icon">😕</text>
			<text class="empty-text">订单不存在</text>
		</view>
	</view>
</template>

<script>
import { orderAPI } from '@/utils/api.js'
import { loadImage } from '@/utils/imageLoader.js'

const STATUS_MAP = {
	0: { text: '待付款',   desc: '请尽快完成支付，超时将自动取消',   icon: '💳', grad: 'linear-gradient(135deg,#FF7043,#FF4444)' },
	1: { text: '待接单',   desc: '商家正在处理您的订单',              icon: '📋', grad: 'linear-gradient(135deg,#42A5F5,#1E88E5)' },
	2: { text: '备货中',   desc: '商家正在为您备货，请耐心等待',      icon: '🧺', grad: 'linear-gradient(135deg,#FFA726,#FB8C00)' },
	3: { text: '配送中',   desc: '骑手正在赶往您的位置',              icon: '🛵', grad: 'linear-gradient(135deg,#26C6DA,#00ACC1)' },
	4: { text: '已完成',   desc: '订单已送达，感谢您的购买',          icon: '', grad: 'linear-gradient(135deg,#66BB6A,#43A047)' },
	5: { text: '已取消',   desc: '订单已取消',                        icon: '', grad: 'linear-gradient(135deg,#BDBDBD,#9E9E9E)' },
}

export default {
	data() {
		return {
		orderId: null,
		loading: true,
		order: null,
		items: [],
		delivery: null,
		rider: null,
		chatVisible: false,
		etaInfo: null,
		etaTimer: null
	}
	},
	computed: {
		statusText()     { return STATUS_MAP[this.order?.status]?.text || '未知' },
		statusDesc()     { return STATUS_MAP[this.order?.status]?.desc || '' },
		statusIcon()     { return STATUS_MAP[this.order?.status]?.icon || '📦' },
		statusGradient() { return STATUS_MAP[this.order?.status]?.grad || '#4CAF50' },
		etaDistance() {
			if (!this.etaInfo || this.etaInfo.riderEtaMinutes == null) return '--'
			var mins = this.etaInfo.riderEtaMinutes
			var km = (mins / 60 * 25).toFixed(1)
			return km + ' 公里'
		},
		etaDuration() {
			if (!this.etaInfo || this.etaInfo.riderEtaMinutes == null) return '--'
			return this.etaInfo.riderEtaMinutes + ' 分钟'
		},
		etaArrival() {
			if (!this.etaInfo || this.etaInfo.riderEtaMinutes == null) return '--'
			var d = new Date()
			d.setMinutes(d.getMinutes() + this.etaInfo.riderEtaMinutes)
			var h = d.getHours().toString().padStart(2, '0')
			var m = d.getMinutes().toString().padStart(2, '0')
			return h + ':' + m
		},
		etaUpdatedAgo() {
			if (!this.etaInfo || !this.etaInfo.riderEtaUpdated) return null
			var updated = new Date(this.etaInfo.riderEtaUpdated.replace('T', ' '))
			var diffSec = Math.floor((Date.now() - updated.getTime()) / 1000)
			if (diffSec < 60) return diffSec + '秒前'
			return Math.floor(diffSec / 60) + '分钟前'
		},
		payTypeText() {
			const t = this.order?.payType
			return t === 1 ? '微信支付' : t === 2 ? '支付' : '未支付'
		},
		refundStatusText() {
			const s = this.order?.refundStatus
			if (s === 1) return '退款申请中'
			if (s === 2) return '退款已通过'
			if (s === 3) return '退款已拒绝'
			return ''
		},
		riderInitial() {
			if (!this.rider) return '骑'
			const name = this.rider.name || ''
			return name.charAt(0) || '骑'
		},
		addrPhone()  { return this.parseAddr('phone') },
		addrDetail() {
			const a = this.getAddr()
			if (!a) return ''
			return [a.province, a.city, a.district, a.detail].filter(Boolean).join(' ')
		},

		// 配送进度步骤（美团风格时间轴）
		progressSteps() {
			const s = this.order?.status ?? -1
			const d = this.delivery
			const steps = []

			// step 1 下单成功 always
			steps.push({
				title: '提交订单',
				time:  this.formatTime(this.order?.createdAt),
				sub:   null,
				done:  true,
				active: false
			})

			// step 2 完成支付
			if (s === 0) {
				steps.push({ title: '待完成支付', time: null, sub: null, done: false, active: true })
			} else if (s >= 1) {
				steps.push({ title: '完成支付', time: this.formatTime(this.order?.payTime), sub: null, done: true, active: false })
			}

			if (s === 5) {
				steps.push({ title: '订单已取消', time: null, sub: null, done: true, active: false })
				return steps
			}

			// step 3 商家接单
			if (s === 1) {
				steps.push({ title: '等待商家接单', time: null, sub: null, done: false, active: true })
			} else if (s >= 2) {
				steps.push({ title: '商家已接单', time: null, sub: '商家正在备货', done: true, active: false })
			}

			// step 4 骑手接单
			if (s === 2) {
				steps.push({ title: '等待骑手接单', time: null, sub: null, done: false, active: true })
			} else if (s >= 3) {
				const pickupT = d?.pickupTime ? this.formatTime(d.pickupTime) : null
				if (s === 3 && !pickupT) {
					// 骑手已接单但还未取货
					steps.push({ title: '骑手已接单', time: null, sub: this.rider ? `${this.rider.name} 正赶往商家` : '骑手正赶往商家', done: true, active: false })
					steps.push({ title: '骑手正在取货', time: null, sub: null, done: false, active: true })
				} else {
					steps.push({ title: '骑手已取货', time: pickupT, sub: this.rider ? `${this.rider.name} 配送中` : null, done: true, active: false })
				}
			}

			// step 5 配送中 / 已送达
			if (s === 3) {
				const pickupT = d?.pickupTime
				if (pickupT) {
					steps.push({ title: '配送中', time: null, sub: '骑手正在前往您的位置', done: false, active: true })
				}
			} else if (s === 4) {
				steps.push({
					title: '已送达',
					time:  d?.deliverTime ? this.formatTime(d.deliverTime) : this.formatTime(this.order?.updatedAt),
					sub:   '订单完成，感谢您的购买',
					done:  true,
					active: false
				})
			}

			return steps
		}
	},
	onLoad(options) {
		this.orderId = options.id
		this.loadDetail()
	},
	onUnload() {
		if (this.etaTimer) clearInterval(this.etaTimer)
	},
	onHide() {
		if (this.etaTimer) clearInterval(this.etaTimer)
	},
	methods: {
		async loadDetail() {
			this.loading = true
			try {
				const res = await orderAPI.detail(this.orderId)
				this.order    = res.order || res
				this.items    = (res.items || []).map(p => ({ ...p, localImg: '' }))
				this.delivery = res.delivery || null
				this.rider    = res.rider || null
				this._preloadImages()
				if (this.delivery) {
					if (this.delivery.pickupPhoto) {
						loadImage(this.$api.getImageUrl(this.delivery.pickupPhoto)).then(p => {
							if (p) this.$set(this.delivery, 'localPickupPhoto', p)
						}).catch(() => {})
					}
					if (this.delivery.deliverPhoto) {
						loadImage(this.$api.getImageUrl(this.delivery.deliverPhoto)).then(p => {
							if (p) this.$set(this.delivery, 'localDeliverPhoto', p)
						}).catch(() => {})
					}
				}
			if (this.rider?.avatar) {
				loadImage(this.$api.getImageUrl(this.rider.avatar)).then(p => {
					if (p) this.$set(this.rider, 'localAvatar', p)
				}).catch(() => {})
			}
			// 配送中时启动 ETA 轮询
			if ((res.order || res).status === 3) {
				this.fetchEta()
				if (!this.etaTimer) {
					this.etaTimer = setInterval(() => this.fetchEta(), 30000)
				}
			}
		} catch (e) {
			this.order = null
		} finally {
			this.loading = false
		}
	},
	fetchEta() {
		const token = uni.getStorageSync('token') || ''
		uni.request({
			url: this.$api.BASE_URL + '/api/orders/' + this.orderId + '/eta',
			method: 'GET',
			header: { 'Authorization': token ? 'Bearer ' + token : '' },
			success: (res) => {
				if (res.statusCode === 200 && res.data && res.data.code === 200) {
					this.etaInfo = res.data.data
					// 如果订单已完成，停止轮询
					if (res.data.data.status !== 3) {
						clearInterval(this.etaTimer)
						this.etaTimer = null
					}
				}
			},
			fail: () => {}
		})
	},
		_preloadImages() {
			for (const item of this.items) {
				const url = this.$api.getImageUrl(item.productImage || item.product_image)
				if (!url) continue
				loadImage(url).then(localPath => {
					if (localPath) this.$set(item, 'localImg', localPath)
				}).catch(() => {})
			}
		},
		getAddr() {
			if (!this.order?.addressInfo) return null
			try {
				return typeof this.order.addressInfo === 'string'
					? JSON.parse(this.order.addressInfo)
					: this.order.addressInfo
			} catch { return null }
		},
		parseAddr(field) {
			const a = this.getAddr()
			return a ? (a[field] || '') : ''
		},
		formatTime(t) {
			if (!t) return ''
			return String(t).replace('T', ' ').slice(0, 16)
		},
		copyOrderNo() {
			uni.setClipboardData({
				data: this.order.orderNo,
				success: () => uni.showToast({ title: '已复制', icon: 'success' })
			})
		},
		callRider() {
			if (!this.rider?.phone) return
			uni.makePhoneCall({ phoneNumber: this.rider.phone })
		},
		chatRider() {
			const riderId = this.order?.riderId || this.rider?.id
			if (!riderId) {
				return uni.showToast({ title: '暂无骑手，请等待接单后再联系', icon: 'none' })
			}
			const riderName = this.rider?.name || '骑手'
			uni.navigateTo({
				url: `/pages/chat/room?toId=${riderId}&toRole=3&toName=${encodeURIComponent(riderName)}&orderId=${this.orderId}`
			})
		},
		cancelOrder() {
			uni.showModal({
				title: '取消订单', content: '确定要取消这笔订单吗',
				success: async (res) => {
					if (res.confirm) {
						try {
							await orderAPI.cancel(this.orderId, { reason: '用户取消' })
							uni.showToast({ title: '订单已取消', icon: 'success' })
							setTimeout(() => { uni.navigateBack() }, 800)
						} catch (e) {}
					}
				}
			})
		},
		applyRefund() {
			uni.showModal({
				title: '申请退款',
				editable: true,
				placeholderText: '请描述退款原因（如：商品损坏、缺货等',
				success: async (res) => {
					if (res.confirm) {
						if (!res.content || !res.content.trim()) {
							uni.showToast({ title: '请填写退款原因', icon: 'none' })
							return
						}
						try {
							await orderAPI.applyRefund(this.orderId, { reason: res.content.trim() })
							uni.showToast({ title: '退款申请已提交', icon: 'success' })
							this.loadDetail()
						} catch (e) {}
					}
				}
			})
		},
		goPay() {
			uni.navigateTo({
				url: `/pages/order/pay?orderId=${this.orderId}&amount=${this.order.payAmount}&goodsDesc=${encodeURIComponent('閲嶆柊支付')}`
			})
		},
		goReview() {
			uni.navigateTo({ url: '/pages/order/review?orderId=' + this.orderId })
		},
		reorder() {
			uni.showToast({ title: '商品已加入购物车', icon: 'success' })
			setTimeout(() => uni.switchTab({ url: '/pages/cart/cart' }), 800)
		},
		contactService() {
			uni.navigateTo({ url: '/pages/service/chat' })
		},
		previewPhoto(url) {
			uni.previewImage({ urls: [url], current: url })
		}
	}
}
</script>

<style lang="scss" scoped>
.detail-page {
	min-height: 100vh;
	background: #F5F5F5;
	padding-bottom: 160rpx;
}

.loading-box, .empty-box {
	display: flex;
	flex-direction: column;
	align-items: center;
	padding: 200rpx 0;
	color: #999;
	font-size: 28rpx;
}
.empty-icon { font-size: 80rpx; margin-bottom: 20rpx; }

/* ══ 顶部状态栏══ */
.status-banner {
	padding: 40rpx 30rpx 36rpx;
	display: flex;
	align-items: center;
}
.banner-left {
	display: flex;
	align-items: center;
	gap: 24rpx;
}
.status-icon-big { font-size: 72rpx; }
.banner-text {
	display: flex;
	flex-direction: column;
	gap: 8rpx;
}
.status-title {
	font-size: 36rpx;
	font-weight: 700;
	color: #fff;
}
.status-desc {
	font-size: 24rpx;
	color: rgba(255,255,255,0.85);
}

/* ══ 骑手卡片 ══ */
.eta-card {
	margin: 16rpx 20rpx 0;
	background: linear-gradient(135deg, #e3f2fd, #bbdefb);
	border-radius: 16rpx;
	padding: 24rpx 30rpx 16rpx;
}
.eta-row {
	display: flex;
	align-items: center;
	justify-content: space-around;
}
.eta-item {
	display: flex;
	flex-direction: column;
	align-items: center;
	flex: 1;
}
.eta-label {
	font-size: 22rpx;
	color: #1565c0;
	margin-bottom: 6rpx;
}
.eta-val {
	font-size: 36rpx;
	font-weight: 700;
	color: #0d47a1;
}
.eta-time {
	font-size: 40rpx;
	color: #e53935;
}
.eta-divider {
	width: 2rpx;
	height: 60rpx;
	background: rgba(21,101,192,0.2);
}
.eta-hint {
	display: block;
	text-align: center;
	font-size: 20rpx;
	color: #5c8ab5;
	margin-top: 12rpx;
}
.rider-card {
	background: #fff;
	margin: 20rpx 20rpx 0;
	border-radius: 16rpx;
	padding: 28rpx 30rpx;
	display: flex;
	align-items: center;
	gap: 20rpx;
}
.rider-avatar-wrap {
	position: relative;
	flex-shrink: 0;
}
.rider-avatar, .rider-avatar-placeholder {
	width: 88rpx;
	height: 88rpx;
	border-radius: 50%;
}
.rider-avatar-placeholder {
	background: linear-gradient(135deg, #26C6DA, #00ACC1);
	display: flex;
	align-items: center;
	justify-content: center;
	font-size: 36rpx;
	color: #fff;
	font-weight: 700;
}
.rider-online-dot {
	position: absolute;
	bottom: 2rpx;
	right: 2rpx;
	width: 18rpx;
	height: 18rpx;
	border-radius: 50%;
	background: #4CAF50;
	border: 3rpx solid #fff;
}
.rider-info {
	flex: 1;
}
.rider-name-row {
	display: flex;
	align-items: center;
	gap: 12rpx;
	margin-bottom: 8rpx;
}
.rider-name {
	font-size: 30rpx;
	font-weight: 600;
	color: #333;
}
.rider-badge {
	background: #E3F2FD;
	color: #1E88E5;
	font-size: 20rpx;
	padding: 4rpx 12rpx;
	border-radius: 20rpx;
}
.rider-stats {
	font-size: 24rpx;
	color: #999;
}
.rider-actions {
	display: flex;
	gap: 16rpx;
}
.rider-btn {
	display: flex;
	flex-direction: column;
	align-items: center;
	gap: 6rpx;
	padding: 16rpx 20rpx;
	border-radius: 16rpx;
	min-width: 80rpx;
}
.phone-btn { background: #E8F5E9; }
.chat-btn  { background: #E3F2FD; }
.rider-btn-icon { font-size: 36rpx; }
.rider-btn-text { font-size: 20rpx; color: #555; }

/* ══ 卡片通用 ══ */
.section-card {
	background: #fff;
	margin: 20rpx;
	border-radius: 16rpx;
	padding: 30rpx;
}
.section-title {
	font-size: 30rpx;
	font-weight: 600;
	color: #333;
	margin-bottom: 24rpx;
}

/* ══ 时间══ */
.timeline { padding: 0 4rpx; }
.timeline-item {
	display: flex;
	gap: 20rpx;
	min-height: 72rpx;
}
.tl-left {
	display: flex;
	flex-direction: column;
	align-items: center;
	flex-shrink: 0;
	width: 28rpx;
}
.tl-dot {
	width: 28rpx;
	height: 28rpx;
	border-radius: 50%;
	border: 4rpx solid #ddd;
	background: #fff;
	flex-shrink: 0;
	transition: all 0.3s;
}
.timeline-item.done .tl-dot {
	background: #4CAF50;
	border-color: #4CAF50;
}
.timeline-item.active .tl-dot {
	background: #fff;
	border-color: #00ACC1;
	box-shadow: 0 0 0 6rpx rgba(0,172,193,0.2);
}
.tl-dot.pulse {
	animation: tl-pulse 1.5s ease-in-out infinite;
}
@keyframes tl-pulse {
	0%, 100% { box-shadow: 0 0 0 4rpx rgba(0,172,193,0.15); }
	50%       { box-shadow: 0 0 0 10rpx rgba(0,172,193,0.05); }
}
.tl-line {
	flex: 1;
	width: 4rpx;
	background: #eee;
	margin: 6rpx 0;
	min-height: 30rpx;
}
.timeline-item.done .tl-line { background: #A5D6A7; }
.tl-content {
	padding-bottom: 24rpx;
	flex: 1;
}
.tl-title {
	display: block;
	font-size: 28rpx;
	font-weight: 600;
	color: #333;
	line-height: 28rpx;
}
.timeline-item.future .tl-title { color: #bbb; font-weight: 400; }
.tl-time {
	display: block;
	font-size: 22rpx;
	color: #999;
	margin-top: 6rpx;
}
.tl-sub {
	display: block;
	font-size: 22rpx;
	color: #00ACC1;
	margin-top: 6rpx;
}

/* ══ 地址 ══ */
.addr-row { display: flex; align-items: flex-start; }
.addr-icon { font-size: 36rpx; margin-right: 16rpx; flex-shrink: 0; margin-top: 4rpx; }
.addr-body { flex: 1; }
.addr-top { display: flex; align-items: center; gap: 16rpx; margin-bottom: 8rpx; }
.addr-name { font-size: 30rpx; font-weight: 600; color: #333; }
.addr-phone { font-size: 26rpx; color: #666; }
.addr-detail { font-size: 26rpx; color: #666; line-height: 1.6; }

/* ══ 商品 ══ */
.product-item {
	display: flex;
	align-items: center;
	padding: 16rpx 0;
	border-bottom: 1rpx solid #f5f5f5;
	&:last-child { border-bottom: none; }
}
.prod-img-wrap { flex-shrink: 0; margin-right: 20rpx; }
.prod-img { width: 110rpx; height: 110rpx; border-radius: 12rpx; object-fit: cover; }
.prod-img-placeholder {
	width: 110rpx; height: 110rpx; border-radius: 12rpx;
	background: #e8f5e9;
	display: flex; align-items: center; justify-content: center;
	font-size: 40rpx; color: #4CAF50; font-weight: bold;
}
.prod-info { flex: 1; }
.prod-name { font-size: 28rpx; color: #333; display: block; margin-bottom: 6rpx; }
.prod-spec { font-size: 24rpx; color: #999; }
.prod-right { display: flex; flex-direction: column; align-items: flex-end; }
.prod-price { font-size: 28rpx; color: #FF4444; margin-bottom: 6rpx; }
.prod-qty { font-size: 24rpx; color: #999; }

/* ══ 金额 ══ */
.money-row {
	display: flex; justify-content: space-between; margin-bottom: 18rpx;
	&:last-child { margin-bottom: 0; }
}
.money-label { font-size: 26rpx; color: #666; &.total { font-size: 28rpx; font-weight: 600; color: #333; } }
.money-value { font-size: 26rpx; color: #333; &.discount { color: #FF4444; } &.total-price { font-size: 34rpx; font-weight: 700; color: #FF4444; } }
.money-divider { height: 1rpx; background: #f0f0f0; margin: 16rpx 0; }

/* ══ 订单信息 ══ */
.info-row {
	display: flex; justify-content: space-between; align-items: center;
	padding: 16rpx 0; border-bottom: 1rpx solid #f9f9f9;
	&:last-child { border-bottom: none; }
}
.info-label { font-size: 26rpx; color: #999; flex-shrink: 0; margin-right: 20rpx; }
.info-value  { font-size: 26rpx; color: #333; flex: 1; text-align: right; }

/* ══ 配送凭证══ */
.photo-grid { display: flex; gap: 20rpx; flex-wrap: wrap; }
.photo-item { display: flex; flex-direction: column; gap: 10rpx; flex: 1; min-width: 240rpx; }
.photo-label { font-size: 22rpx; color: #999; text-align: center; }
.proof-photo { width: 100%; height: 220rpx; border-radius: 12rpx; background: #f5f5f5; }
.photo-loading { width: 100%; height: 220rpx; border-radius: 12rpx; background: #f5f5f5; display: flex; align-items: center; justify-content: center; font-size: 24rpx; color: #ccc; }

/* ══ 操作══ */
.action-bar {
	position: fixed; bottom: 0; left: 0; right: 0;
	background: #fff; padding: 20rpx 30rpx;
	padding-bottom: calc(20rpx + env(safe-area-inset-bottom));
	box-shadow: 0 -4rpx 20rpx rgba(0,0,0,0.08);
	display: flex; gap: 20rpx; z-index: 100;
}
.btn-cancel, .btn-outline {
	flex: 1; border: 2rpx solid #ddd; border-radius: 50rpx;
	padding: 20rpx; text-align: center; font-size: 28rpx; color: #666;
	&.full { flex: 1; }
}
.btn-pay {
	flex: 1; background: #4CAF50; border-radius: 50rpx;
	padding: 20rpx; text-align: center; font-size: 28rpx; color: #fff; font-weight: 600;
}

/* ══ 退══ */
.refund-bar { padding: 20rpx 30rpx; padding-bottom: calc(20rpx + env(safe-area-inset-bottom)); }
.btn-refund { border: 2rpx solid #FF9800; color: #FF9800; border-radius: 50rpx; padding: 18rpx; text-align: center; font-size: 28rpx; }
.refund-status-bar { padding: 20rpx 30rpx; display: flex; justify-content: center; }
.refund-tag { padding: 8rpx 30rpx; border-radius: 30rpx; font-size: 26rpx; }
.refund-1 { background: #FFF3E0; color: #FF9800; }
.refund-2 { background: #E8F5E9; color: #4CAF50; }
.refund-3 { background: #FFEBEE; color: #F44336; }

</style>

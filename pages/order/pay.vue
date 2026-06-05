<template>
	<view class="pay-page">
		<!-- 支付加载中 -->
		<view class="paying-mask" v-if="paying">
			<view class="paying-box">
				<view class="paying-spinner">
					<view class="spinner-ring"></view>
				</view>
				<text class="paying-text">{{ payingText }}</text>
			</view>
		</view>

		<!-- 支付成功页 -->
		<view class="success-page" v-else-if="paid">
			<view class="success-icon-wrap">
				<view class="success-circle">
					<text class="success-check">✓</text>
				</view>
			</view>
			<text class="success-title">支付成功</text>
			<text class="success-amount">¥{{ amount }}</text>
			<text class="success-hint">感谢您的购买，商家正在准备您的商品</text>
			<view class="success-btns">
				<view class="btn-detail" @click="goDetail">查看订单</view>
				<view class="btn-home" @click="goHome">返回首页</view>
			</view>
		</view>

		<!-- 支付选择页 -->
		<view class="pay-content" v-else>
			<!-- 金额区域 -->
			<view class="amount-section">
				<text class="amount-label">支付金额</text>
				<view class="amount-row">
					<text class="amount-symbol">¥</text>
					<text class="amount-value">{{ amount }}</text>
				</view>
				<view class="countdown-row" v-if="!expired">
					<text class="countdown-label">请在</text>
					<text class="countdown-time">{{ countdownStr }}</text>
					<text class="countdown-label">内完成支付</text>
				</view>
				<view class="expired-tip" v-else>
					<text>订单已超时，请重新下单</text>
				</view>
			</view>

			<!-- 订单信息 -->
			<view class="order-info">
				<view class="info-row">
					<text class="info-label">订单编号</text>
					<text class="info-value">{{ orderNo }}</text>
				</view>
				<view class="info-row">
					<text class="info-label">商品信息</text>
					<text class="info-value single-line">{{ goodsDesc }}</text>
				</view>
			</view>

			<!-- 支付方式 -->
			<view class="method-section" v-if="!expired">
				<text class="method-title">选择支付方式</text>
				<view
					class="method-item"
					:class="{ selected: selectedMethod === 1 }"
					@click="selectedMethod = 1"
				>
					<view class="method-left">
						<view class="method-icon wechat-icon">
							<text class="icon-text">W</text>
						</view>
						<view class="method-info">
							<text class="method-name">微信支付</text>
							<text class="method-desc">推荐使用微信支付</text>
						</view>
					</view>
					<view class="method-radio" :class="{ checked: selectedMethod === 1 }">
						<view class="radio-dot" v-if="selectedMethod === 1"></view>
					</view>
				</view>

				<view
					class="method-item"
					:class="{ selected: selectedMethod === 2 }"
					@click="selectedMethod = 2"
				>
					<view class="method-left">
						<view class="method-icon alipay-icon">
							<text class="icon-text">Z</text>
						</view>
						<view class="method-info">
							<text class="method-name">支付宝支付</text>
							<text class="method-desc">安全稳定 · 支持花呗</text>
						</view>
					</view>
					<view class="method-radio" :class="{ checked: selectedMethod === 2 }">
						<view class="radio-dot" v-if="selectedMethod === 2"></view>
					</view>
				</view>
			</view>

			<!-- 底部按钮 -->
			<view class="footer-btns" v-if="!expired">
				<view class="btn-pay" @click="doPay">
					<text>立即支付 ¥{{ amount }}</text>
				</view>
				<view class="btn-later" @click="gotoOrders">稍后再付</view>
			</view>
			<view class="footer-btns" v-else>
				<view class="btn-pay btn-expired" @click="gotoOrders">返回订单列表</view>
			</view>
		</view>
	</view>
</template>

<script>
import { orderAPI } from '@/utils/api.js'

export default {
	data() {
		return {
			orderId: null,
			orderNo: '',
			amount: '0.00',
			goodsDesc: '',

			selectedMethod: 1,    // 1=微信 2=支付宝

			paying: false,
			payingText: '连接支付服务...',
			paid: false,

			countdownSec: 900,    // 15 分钟
			_timer: null,
			expired: false
		}
	},
	computed: {
		countdownStr() {
			const m = Math.floor(this.countdownSec / 60)
			const s = this.countdownSec % 60
			return `${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`
		}
	},
	onLoad(options) {
		this.orderId  = options.orderId  || null
		this.orderNo  = options.orderNo  || ('FD' + Date.now())
		this.amount   = options.amount   || '0.00'
		this.goodsDesc = decodeURIComponent(options.goodsDesc || '生鲜商品')
		this._startCountdown()
	},
	onUnload() {
		this._clearTimer()
	},
	methods: {
		_startCountdown() {
			this._clearTimer()
			this._timer = setInterval(() => {
				if (this.countdownSec <= 0) {
					this._clearTimer()
					this.expired = true
					return
				}
				this.countdownSec--
			}, 1000)
		},
		_clearTimer() {
			if (this._timer) {
				clearInterval(this._timer)
				this._timer = null
			}
		},

		async doPay() {
			if (!this.orderId) {
				uni.showToast({ title: '订单信息异常', icon: 'none' })
				return
			}
			this._clearTimer()
			this.paying = true

			// 第一阶段：连接支付服务
			await this._sleep(800)
			this.payingText = this.selectedMethod === 1 ? '正在拉起微信支付...' : '正在拉起支付宝..'
			await this._sleep(1000)
			this.payingText = '支付确认中..'
			await this._sleep(800)

			try {
				await orderAPI.pay(this.orderId, { payType: this.selectedMethod })
				this.paying = false
				this.paid = true
			} catch (e) {
				this.paying = false
				uni.showToast({ title: '支付失败，请重试', icon: 'none' })
				this._startCountdown()
			}
		},

		_sleep(ms) {
			return new Promise(resolve => setTimeout(resolve, ms))
		},

		goDetail() {
			uni.redirectTo({ url: `/pages/order/detail?id=${this.orderId}` })
		},
		goHome() {
			uni.switchTab({ url: '/pages/index/index' })
		},
		gotoOrders() {
			uni.redirectTo({ url: '/pages/order/order' })
		}
	}
}
</script>

<style lang="scss" scoped>
.pay-page {
	min-height: 100vh;
	background: #F5F5F5;
}

/* ══ 支付加载中 ══ */
.paying-mask {
	position: fixed;
	inset: 0;
	background: rgba(0,0,0,0.5);
	display: flex;
	align-items: center;
	justify-content: center;
	z-index: 999;
}
.paying-box {
	background: #fff;
	border-radius: 24rpx;
	padding: 60rpx 80rpx;
	display: flex;
	flex-direction: column;
	align-items: center;
	gap: 28rpx;
}
.paying-spinner {
	width: 80rpx;
	height: 80rpx;
	position: relative;
}
.spinner-ring {
	width: 80rpx;
	height: 80rpx;
	border: 6rpx solid #eee;
	border-top-color: #4CAF50;
	border-radius: 50%;
	animation: spin 0.8s linear infinite;
}
@keyframes spin {
	to { transform: rotate(360deg); }
}
.paying-text {
	font-size: 28rpx;
	color: #555;
}

/* ══ 支付成功 ══ */
.success-page {
	display: flex;
	flex-direction: column;
	align-items: center;
	padding: 100rpx 48rpx 48rpx;
}
.success-icon-wrap {
	margin-bottom: 40rpx;
}
.success-circle {
	width: 140rpx;
	height: 140rpx;
	border-radius: 50%;
	background: linear-gradient(135deg, #4CAF50, #81C784);
	display: flex;
	align-items: center;
	justify-content: center;
	box-shadow: 0 8rpx 24rpx rgba(76,175,80,0.4);
}
.success-check {
	font-size: 72rpx;
	color: #fff;
	font-weight: bold;
	line-height: 1;
}
.success-title {
	font-size: 44rpx;
	font-weight: 700;
	color: #333;
	margin-bottom: 12rpx;
}
.success-amount {
	font-size: 56rpx;
	font-weight: 800;
	color: #4CAF50;
	margin-bottom: 20rpx;
}
.success-hint {
	font-size: 26rpx;
	color: #999;
	margin-bottom: 60rpx;
	text-align: center;
}
.success-btns {
	width: 100%;
	display: flex;
	flex-direction: column;
	gap: 24rpx;
}
.btn-detail {
	background: #4CAF50;
	color: #fff;
	text-align: center;
	padding: 28rpx;
	border-radius: 60rpx;
	font-size: 32rpx;
	font-weight: 600;
}
.btn-home {
	background: #fff;
	color: #4CAF50;
	text-align: center;
	padding: 28rpx;
	border-radius: 60rpx;
	font-size: 32rpx;
	border: 2rpx solid #4CAF50;
}

/* ══ 支付内容页 ══ */
.pay-content {
	padding: 24rpx;
	display: flex;
	flex-direction: column;
	gap: 20rpx;
}

/* 金额区*/
.amount-section {
	background: linear-gradient(135deg, #4CAF50, #2E7D32);
	border-radius: 24rpx;
	padding: 48rpx 40rpx 40rpx;
	display: flex;
	flex-direction: column;
	align-items: center;
	color: #fff;
}
.amount-label {
	font-size: 26rpx;
	opacity: 0.85;
	margin-bottom: 12rpx;
}
.amount-row {
	display: flex;
	align-items: baseline;
	margin-bottom: 20rpx;
}
.amount-symbol {
	font-size: 36rpx;
	font-weight: 600;
	margin-right: 4rpx;
}
.amount-value {
	font-size: 80rpx;
	font-weight: 800;
	line-height: 1;
}
.countdown-row {
	display: flex;
	align-items: center;
	gap: 8rpx;
	background: rgba(255,255,255,0.15);
	padding: 10rpx 28rpx;
	border-radius: 40rpx;
}
.countdown-label {
	font-size: 24rpx;
	opacity: 0.9;
}
.countdown-time {
	font-size: 30rpx;
	font-weight: 700;
	font-family: monospace;
	color: #FFE082;
}
.expired-tip {
	background: rgba(255,255,255,0.15);
	padding: 12rpx 28rpx;
	border-radius: 40rpx;
	font-size: 26rpx;
	opacity: 0.9;
}

/* 订单信息 */
.order-info {
	background: #fff;
	border-radius: 20rpx;
	padding: 28rpx 32rpx;
}
.info-row {
	display: flex;
	justify-content: space-between;
	align-items: center;
	padding: 14rpx 0;
	border-bottom: 1rpx solid #F5F5F5;
	&:last-child { border-bottom: none; }
}
.info-label {
	font-size: 26rpx;
	color: #999;
	flex-shrink: 0;
	margin-right: 20rpx;
}
.info-value {
	font-size: 26rpx;
	color: #333;
	text-align: right;
}
.single-line {
	overflow: hidden;
	white-space: nowrap;
	text-overflow: ellipsis;
	max-width: 380rpx;
}

/* 支付方式 */
.method-section {
	background: #fff;
	border-radius: 20rpx;
	padding: 28rpx 32rpx;
}
.method-title {
	font-size: 28rpx;
	color: #999;
	display: block;
	margin-bottom: 20rpx;
}
.method-item {
	display: flex;
	align-items: center;
	justify-content: space-between;
	padding: 24rpx 0;
	border-bottom: 1rpx solid #F5F5F5;
	&:last-child { border-bottom: none; }
}
.method-left {
	display: flex;
	align-items: center;
	gap: 24rpx;
}
.method-icon {
	width: 72rpx;
	height: 72rpx;
	border-radius: 16rpx;
	display: flex;
	align-items: center;
	justify-content: center;
}
.wechat-icon { background: #07C160; }
.alipay-icon { background: #1677FF; }
.icon-text {
	font-size: 32rpx;
	color: #fff;
	font-weight: 700;
}
.method-info {
	display: flex;
	flex-direction: column;
	gap: 6rpx;
}
.method-name {
	font-size: 30rpx;
	color: #333;
	font-weight: 600;
}
.method-desc {
	font-size: 24rpx;
	color: #999;
}
.method-radio {
	width: 44rpx;
	height: 44rpx;
	border-radius: 50%;
	border: 3rpx solid #ddd;
	display: flex;
	align-items: center;
	justify-content: center;
	transition: border-color 0.2s;
	&.checked { border-color: #4CAF50; }
}
.radio-dot {
	width: 24rpx;
	height: 24rpx;
	border-radius: 50%;
	background: #4CAF50;
}

/* 底部按钮 */
.footer-btns {
	display: flex;
	flex-direction: column;
	gap: 20rpx;
	padding-bottom: 40rpx;
}
.btn-pay {
	background: linear-gradient(135deg, #4CAF50, #2E7D32);
	color: #fff;
	text-align: center;
	padding: 32rpx;
	border-radius: 60rpx;
	font-size: 34rpx;
	font-weight: 700;
	box-shadow: 0 8rpx 20rpx rgba(76,175,80,0.35);
}
.btn-expired {
	background: linear-gradient(135deg, #999, #666);
	box-shadow: none;
}
.btn-later {
	text-align: center;
	font-size: 28rpx;
	color: #999;
	padding: 16rpx;
}
</style>

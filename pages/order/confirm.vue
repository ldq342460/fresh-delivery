<template>
	<view class="confirm-page">
		<!-- 收货地址 -->
		<view class="address-section card" @click="selectAddress">
			<view class="address-icon">📍</view>
			<view class="address-content" v-if="currentAddress">
				<view class="address-top">
					<text class="address-name">{{ currentAddress.name }}</text>
					<text class="address-phone">{{ currentAddress.phone }}</text>
					<view class="default-tag" v-if="currentAddress.isDefault">默认</view>
				</view>
				<text class="address-detail">{{ fullAddress(currentAddress) }}</text>
			</view>
			<view class="address-empty" v-else>
				<text class="empty-tip">请选择收货地址</text>
			</view>
			<text class="address-arrow">›</text>
		</view>

		<!-- 配送时间 -->
		<view class="delivery-section card">
			<view class="section-row" @click="selectDeliveryTime">
				<text class="row-label">配送时间</text>
				<view class="row-value">
					<text class="value-text">{{ deliveryTime }}</text>
					<text class="row-arrow">›</text>
				</view>
			</view>
		</view>

		<!-- 商品清单 -->
		<view class="products-section card">
			<text class="section-title">商品清单</text>
			<view class="product-item" v-for="(item, index) in products" :key="index">
			<image v-if="item.localImg" :src="item.localImg" class="product-img" mode="aspectFill" />
			<view v-else class="product-img product-img-placeholder">
					<text>{{ item.productName ? item.productName.slice(0,1) : '品' }}</text>
				</view>
				<view class="product-info">
					<text class="product-name">{{ item.productName }}</text>
					<text class="product-spec" v-if="item.spec">{{ item.spec }}</text>
				</view>
				<view class="product-right">
					<text class="product-price">¥{{ item.price }}</text>
					<text class="product-qty">x{{ item.quantity }}</text>
				</view>
			</view>
		</view>

		<!-- 优惠券-->
		<view class="coupon-section card" @click="showCouponPicker">
			<view class="section-row">
				<text class="row-label">优惠券</text>
				<view class="row-value">
					<text v-if="selectedCoupon" class="coupon-selected">
						{{ selectedCoupon.coupon.type === 1 ? '-¥' + selectedCoupon.coupon.amount : selectedCoupon.coupon.discount + '折' }}
					</text>
					<text v-else-if="availableCoupons.length > 0" class="coupon-hint">
						{{ availableCoupons.length }} 张可用
					</text>
					<text v-else class="coupon-none">暂无可用</text>
					<text class="row-arrow">›</text>
				</view>
			</view>
		</view>

	<!-- 促销活动 -->
	<view class="coupon-section card" v-if="activePromotions.length > 0" @click="promotionModalVisible = true">
		<view class="section-row">
			<text class="row-label">促销活动</text>
			<view class="row-value">
				<text v-if="selectedPromotion" class="coupon-selected">
					{{ selectedPromotion.type === 1 ? selectedPromotion.discount * 10 + '折' : (selectedPromotion.type === 2 ? '-¥' + selectedPromotion.reduceAmount : '满赠') }}
				</text>
				<text v-else class="coupon-hint">{{ activePromotions.length }} 个活动</text>
				<text class="row-arrow">›</text>
			</view>
		</view>
	</view>

	<!-- 订单备注 -->
	<view class="remark-section card">
			<textarea
				class="remark-input"
				placeholder="订单备注：（选填）"
				v-model="remark"
				maxlength="100"
			></textarea>
		</view>

		<!-- 价格明细 -->
		<view class="price-section card">
			<view class="price-row">
				<text class="price-label">商品金额</text>
				<text class="price-value">¥{{ productTotal }}</text>
			</view>
			<view class="price-row">
				<text class="price-label">配送费</text>
				<text class="price-value">{{ deliveryFee === 0 ? '免费' : '¥' + deliveryFee }}</text>
			</view>
		<view class="price-row" v-if="discountAmount > 0">
			<text class="price-label">{{ activeDiscountSource === 'promotion' ? '促销优惠' : '优惠券' }}</text>
			<text class="price-value discount">-¥{{ discountAmount.toFixed(2) }}</text>
		</view>
			<view class="price-divider"></view>
			<view class="price-row total-row">
				<text class="price-label">实付金额</text>
				<text class="final-price">¥{{ finalTotal }}</text>
			</view>
		</view>

		<!-- 底部提交栏 -->
		<view class="submit-bar">
			<view class="total-info">
				<text class="total-label">合计：</text>
				<text class="total-price">¥{{ finalTotal }}</text>
			</view>
			<view class="submit-btn" :class="{ disabled: submitting }" @click="submitOrder">
				<text>{{ submitting ? '提交中..' : '提交订单' }}</text>
			</view>
		</view>

		<!-- 优惠券选择弹窗 -->
		<view class="coupon-modal" v-if="couponModalVisible" @click="couponModalVisible = false">
			<view class="coupon-panel" @click.stop>
				<view class="panel-header">
					<text class="panel-title">閫夋嫨优惠券</text>
					<text class="panel-close" @click="couponModalVisible = false">×</text>
				</view>
				<!-- 不使用优惠券 -->
				<view class="coupon-item no-coupon" @click="selectCoupon(null)">
					<text class="no-coupon-text">不使用优惠券</text>
					<text class="coupon-check" v-if="!selectedCoupon">✓</text>
				</view>
				<!-- 可用优惠券-->
				<view
					class="coupon-item"
					v-for="uc in availableCoupons"
					:key="uc.userCouponId"
					@click="selectCoupon(uc)"
				>
					<view class="coupon-left">
						<view v-if="uc.coupon.type === 1">
							<text class="coupon-amount">¥{{ uc.coupon.amount }}</text>
							<text class="coupon-min">满{{ uc.coupon.minAmount }}元可用</text>
						</view>
						<view v-else>
							<text class="coupon-amount">{{ uc.coupon.discount }}折</text>
							<text class="coupon-min">满{{ uc.coupon.minAmount }}元可用</text>
						</view>
					</view>
					<view class="coupon-right">
						<text class="coupon-name">{{ uc.coupon.name }}</text>
						<text class="coupon-expire">{{ formatDate(uc.coupon.endTime) }} 到期</text>
					</view>
					<text class="coupon-check" v-if="selectedCoupon && selectedCoupon.userCouponId === uc.userCouponId">✓</text>
				</view>
				<view class="coupon-empty" v-if="availableCoupons.length === 0">
					<text>暂无可用优惠券</text>
				</view>
			</view>
		</view>

	<!-- 促销活动选择弹窗 -->
	<view class="coupon-modal" v-if="promotionModalVisible" @click="promotionModalVisible = false">
		<view class="coupon-panel" @click.stop>
			<view class="panel-header">
				<text class="panel-title">促销活动</text>
				<text class="panel-close" @click="promotionModalVisible = false">×</text>
			</view>
			<view class="coupon-item no-coupon" @click="selectedPromotion = null; promotionModalVisible = false">
				<text class="no-coupon-text">不参与活动</text>
				<text class="coupon-check" v-if="!selectedPromotion">✓</text>
			</view>
			<view
				class="coupon-item"
				v-for="p in activePromotions"
				:key="p.id"
				@click="selectedPromotion = p; promotionModalVisible = false"
			>
				<view class="coupon-left">
					<text v-if="p.type === 1" class="coupon-amount">{{ p.discount * 10 }}折</text>
					<text v-else-if="p.type === 2" class="coupon-amount">-¥{{ p.reduceAmount }}</text>
					<text v-else class="coupon-amount">满赠</text>
					<text class="coupon-min" v-if="p.type !== 1">满{{ p.minAmount }}元</text>
					<text class="coupon-min" v-else>全场</text>
				</view>
				<view class="coupon-right">
					<text class="coupon-name">{{ p.name }}</text>
					<text class="coupon-expire" v-if="p.type === 3">赠品：{{ p.giftName }}</text>
					<text class="coupon-expire" v-else>{{ p.endTime ? p.endTime.slice(0, 10) : '' }} 截止</text>
				</view>
				<text class="coupon-check" v-if="selectedPromotion && selectedPromotion.id === p.id">✓</text>
			</view>
		</view>
	</view>

</view>
</template>

<script>
	import { addressAPI, orderAPI, couponAPI, promotionPublicAPI } from '@/utils/api.js'
	import { loadImage } from '@/utils/imageLoader.js'

	export default {
		data() {
			return {
			from: 'cart',             // buyNow | cart
			products: [],             // 商品列表
			checkoutCartIds: [],      // 购物车结算时的cartId数组

			currentAddress: null,     // 当前选中地址
			addressList: [],

			deliveryTime: '立即配送',
			remark: '',

			availableCoupons: [],     // 可用优惠券列表
			selectedCoupon: null,     // 选中的优惠券 userCoupon 对象
			couponModalVisible: false,

			activePromotions: [],     // 当前商户有效的促销活动
			selectedPromotion: null,  // 自动选中的最优促销
			promotionModalVisible: false,

			deliveryFeeBase: 3,       // 默认配送费，满30免费
			submitting: false
		}
		},
		computed: {
			productTotal() {
				return this.products.reduce((sum, item) => sum + parseFloat(item.price) * item.quantity, 0).toFixed(2)
			},
			deliveryFee() {
				return parseFloat(this.productTotal) >= 30 ? 0 : this.deliveryFeeBase
			},
		discountAmount() {
			const total = parseFloat(this.productTotal)
			let couponDiscount = 0
			let promoDiscount = 0

			if (this.selectedCoupon) {
				const c = this.selectedCoupon.coupon
				if (total >= parseFloat(c.minAmount)) {
					couponDiscount = c.type === 1
						? parseFloat(c.amount)
						: total - total * (parseFloat(c.discount) / 10)
				}
			}

			if (this.selectedPromotion) {
				const p = this.selectedPromotion
				if (p.type === 1) {
					promoDiscount = total - total * parseFloat(p.discount)
				} else if (p.type === 2 && parseFloat(p.minAmount) <= total) {
					promoDiscount = parseFloat(p.reduceAmount || 0)
				}
			}

			// 取优惠更大的那个
			return Math.max(couponDiscount, promoDiscount)
		},
		activeDiscountSource() {
			const total = parseFloat(this.productTotal)
			let couponDiscount = 0
			let promoDiscount = 0
			if (this.selectedCoupon) {
				const c = this.selectedCoupon.coupon
				if (total >= parseFloat(c.minAmount)) {
					couponDiscount = c.type === 1
						? parseFloat(c.amount)
						: total - total * (parseFloat(c.discount) / 10)
				}
			}
			if (this.selectedPromotion) {
				const p = this.selectedPromotion
				if (p.type === 1) promoDiscount = total - total * parseFloat(p.discount)
				else if (p.type === 2 && parseFloat(p.minAmount) <= total) promoDiscount = parseFloat(p.reduceAmount || 0)
			}
			if (promoDiscount > 0 && promoDiscount >= couponDiscount) return 'promotion'
			if (couponDiscount > 0) return 'coupon'
			return 'none'
		},
			finalTotal() {
				const val = parseFloat(this.productTotal) + this.deliveryFee - this.discountAmount
				return Math.max(0, val).toFixed(2)
			}
		},
		onLoad(options) {
			// 未登录直接跳回登录页
			const token = uni.getStorageSync('token')
			if (!token) {
				uni.reLaunch({ url: '/pages/login/login' })
				return
			}
			this.from = options.from || 'cart'
			this.loadProducts()
			this.loadAddresses()
		},
		onShow() {
			// currentAddress 由address/list.vue的selectAddress直接赋值
		},
		methods: {
			// 读取商品（购物车 or 立即购买）
			loadProducts() {
				if (this.from === 'buyNow') {
					const item = uni.getStorageSync('buyNowItem')
					if (item) this.products = [{ ...item, localImg: '' }]
				} else {
					const items = uni.getStorageSync('checkoutItems') || []
					this.checkoutCartIds = uni.getStorageSync('checkoutCartIds') || []
					this.products = items.map(p => ({ ...p, localImg: '' }))
				}
			this._preloadImages()
			this.loadCoupons()
			this.loadPromotions()
		},
			_preloadImages() {
				for (const item of this.products) {
					const url = this.$api.getImageUrl(item.productImage || item.image)
					if (!url) continue
					loadImage(url).then(localPath => {
						if (localPath) this.$set(item, 'localImg', localPath)
					}).catch(() => {})
				}
			},

			// 加载地址列表，自动选默认
			async loadAddresses() {
				const token = uni.getStorageSync('token')
				if (!token) return
				try {
					const list = await addressAPI.list()
					this.addressList = list || []
					const def = this.addressList.find(a => a.isDefault === 1 || a.isDefault === true)
					this.currentAddress = def || (this.addressList.length > 0 ? this.addressList[0] : null)
				} catch (e) {
					// 401 已由 api.js 统一处理并跳转，此处不再重复提示
				}
			},

		// 加载可用优惠券（未使用且满足最低金额）
		// 注意：此处 catch 不触发全局 401 弹窗，避免干扰主流程
		async loadCoupons() {
			const token = uni.getStorageSync('token')
			if (!token) return
			try {
				const list = await couponAPI.myCoupons({ status: 0 })
				const total = parseFloat(this.productTotal)
				// 取当前商品的 merchantId（取第一个商品，同一订单通常同一商户）
				const merchantId = this.products.length > 0 ? (this.products[0].merchantId || 0) : 0
				this.availableCoupons = (list || []).filter(uc => {
					if (!uc.coupon) return false
					// 金额门槛
					if (parseFloat(uc.coupon.minAmount) > total) return false
					// 商户匹配：merchantId=0 表示未知，宽松处理；否则必须匹配
					if (merchantId && uc.coupon.merchantId && uc.coupon.merchantId !== merchantId) return false
					return true
				})
			} catch (e) {
				console.log('[优惠券] 加载失败，忽略：', e.message)
			}
		},

		// 加载当前商户的有效促销活动，自动选折扣最大的
		async loadPromotions() {
			const merchantId = this.products.length > 0 ? (this.products[0].merchantId || 0) : 0
			if (!merchantId) return
			try {
				const total = parseFloat(this.productTotal)
				const list = await promotionPublicAPI.active(merchantId)
				this.activePromotions = (list || []).filter(p => {
					if (p.type === 2 && parseFloat(p.minAmount || 0) > total) return false
					return true
				})
				// 自动选折扣最大的促销
				let best = null, bestDiscount = 0
				for (const p of this.activePromotions) {
					let d = 0
					if (p.type === 1) d = total - total * parseFloat(p.discount)
					else if (p.type === 2) d = parseFloat(p.reduceAmount || 0)
					if (d > bestDiscount) { bestDiscount = d; best = p }
				}
				this.selectedPromotion = best
			} catch (e) {
				console.log('[促销] 加载失败：', e)
			}
		},

		// 去地址列表选择
		selectAddress() {
				uni.navigateTo({
					url: '/pages/address/list?select=1&current=' + (this.currentAddress ? this.currentAddress.id : 0)
				})
			},

			// 配送时间选择
			selectDeliveryTime() {
				const options = ['立即配送', '今天 15:00-17:00', '今天 18:00-20:00', '明天 09:00-11:00', '明天 14:00-16:00']
				uni.showActionSheet({
					itemList: options,
					success: (res) => {
						this.deliveryTime = options[res.tapIndex]
					}
				})
			},

			// 打开优惠券弹窗
			showCouponPicker() {
				this.couponModalVisible = true
			},
			selectCoupon(uc) {
				this.selectedCoupon = uc
				this.couponModalVisible = false
			},

			// 拼接完整地址
			fullAddress(addr) {
				if (!addr) return ''
				return [addr.province, addr.city, addr.district, addr.detail].filter(Boolean).join(' ')
			},

			// 格式化日期
			formatDate(dateStr) {
				if (!dateStr) return ''
				return dateStr.slice(0, 10)
			},

		// 提交订单
		async submitOrder() {
			// 提交前再次验证 token
			const token = uni.getStorageSync('token')
			console.log('[提交订单] token =', token ? token.substring(0, 20) + '...' : '【空】')
			if (!token) {
				uni.showToast({ title: '登录已过期，请重新登录', icon: 'none', duration: 1500 })
				setTimeout(() => uni.reLaunch({ url: '/pages/login/login' }), 1500)
				return
			}
			if (!this.currentAddress) {
				uni.showToast({ title: '请先选择收货地址', icon: 'none' })
				return
			}
			if (this.products.length === 0) {
				uni.showToast({ title: '订单商品不能为空', icon: 'none' })
				return
			}
			if (this.submitting) return
			this.submitting = true
			uni.showLoading({ title: '提交中..', mask: true })

				try {
					// 构建请求体
				const usePromo = this.activeDiscountSource === 'promotion'
				const dto = {
					addressId: this.currentAddress.id,
					deliveryTime: this.deliveryTime,
					remark: this.remark,
					couponId: usePromo ? null : (this.selectedCoupon ? this.selectedCoupon.userCouponId : null),
					promotionId: usePromo && this.selectedPromotion ? this.selectedPromotion.id : null
				}

					if (this.from === 'buyNow') {
						// 立即购买：传 items
						dto.items = this.products.map(p => ({
							productId: p.productId,
							quantity: p.quantity
						}))
					} else {
						// 购物车结算：传 cartIds
						dto.cartIds = this.checkoutCartIds
					}

				const result = await orderAPI.create(dto)
				const orderId = result.orderId || result.id

				// 清除 storage
				uni.removeStorageSync('buyNowItem')
				uni.removeStorageSync('checkoutItems')
				uni.removeStorageSync('checkoutCartIds')

				uni.hideLoading()

				// 构建商品摘要（最多展示两件）
				const desc = this.products.slice(0, 2).map(p => p.productName || p.name || '商品').join('】')
				const goodsDesc = this.products.length > 2 ? desc + `${products.length}件` : desc

				// 跳转到独立支付页
				uni.redirectTo({
					url: `/pages/order/pay?orderId=${orderId}&amount=${this.finalTotal}&goodsDesc=${encodeURIComponent(goodsDesc)}`
				})

			} catch (e) {
				uni.hideLoading()
			} finally {
				this.submitting = false
			}
		}
		}
	}
</script>

<style lang="scss" scoped>
.confirm-page {
	min-height: 100vh;
	background: #F5F5F5;
	padding-bottom: 130rpx;
}

.card {
	background: #fff;
	margin: 20rpx;
	border-radius: 16rpx;
	padding: 30rpx;
}

/* 地址 */
.address-section {
	display: flex;
	align-items: center;
}
.address-icon { font-size: 40rpx; margin-right: 20rpx; flex-shrink: 0; }
.address-content { flex: 1; }
.address-top {
	display: flex;
	align-items: center;
	gap: 16rpx;
	margin-bottom: 12rpx;
}
.address-name { font-size: 30rpx; font-weight: 600; color: #333; }
.address-phone { font-size: 26rpx; color: #666; }
.default-tag {
	background: #4CAF50;
	color: #fff;
	font-size: 20rpx;
	padding: 3rpx 10rpx;
	border-radius: 6rpx;
}
.address-detail { font-size: 26rpx; color: #666; line-height: 1.6; }
.address-empty { flex: 1; }
.empty-tip { font-size: 28rpx; color: #999; }
.address-arrow { font-size: 36rpx; color: #ccc; margin-left: 20rpx; }

/* 配送时间 & 优惠券 */
.delivery-section, .coupon-section { }
.section-row {
	display: flex;
	justify-content: space-between;
	align-items: center;
}
.row-label { font-size: 28rpx; color: #333; }
.row-value { display: flex; align-items: center; gap: 10rpx; }
.value-text, .coupon-none { font-size: 26rpx; color: #999; }
.coupon-selected { font-size: 26rpx; color: #FF4444; font-weight: 600; }
.coupon-hint { font-size: 26rpx; color: #4CAF50; }
.row-arrow { font-size: 36rpx; color: #ccc; }

/* 商品列表 */
.section-title {
	font-size: 30rpx;
	font-weight: 600;
	color: #333;
	margin-bottom: 20rpx;
	display: block;
}
.product-item {
	display: flex;
	align-items: center;
	padding: 16rpx 0;
	border-top: 1rpx solid #f5f5f5;
	&:first-of-type { border-top: none; }
}
.product-img {
	width: 110rpx;
	height: 110rpx;
	border-radius: 12rpx;
	flex-shrink: 0;
	margin-right: 20rpx;
	object-fit: cover;
}
.product-img-placeholder {
	background: #e8f5e9;
	display: flex;
	align-items: center;
	justify-content: center;
	font-size: 40rpx;
	color: #4CAF50;
	font-weight: bold;
}
.product-info { flex: 1; }
.product-name { font-size: 28rpx; color: #333; margin-bottom: 8rpx; display: block; }
.product-spec { font-size: 24rpx; color: #999; }
.product-right { display: flex; flex-direction: column; align-items: flex-end; }
.product-price { font-size: 28rpx; color: #FF4444; margin-bottom: 8rpx; }
.product-qty { font-size: 24rpx; color: #999; }

/* 备注 */
.remark-input {
	width: 100%;
	min-height: 100rpx;
	font-size: 26rpx;
	color: #333;
}

/* 价格 */
.price-row {
	display: flex;
	justify-content: space-between;
	margin-bottom: 18rpx;
	&:last-child { margin-bottom: 0; }
}
.price-label { font-size: 26rpx; color: #666; }
.price-value { font-size: 26rpx; color: #333; &.discount { color: #FF4444; } }
.price-divider { height: 1rpx; background: #f0f0f0; margin: 16rpx 0; }
.total-row .price-label { font-size: 28rpx; font-weight: 600; color: #333; }
.final-price { font-size: 34rpx; font-weight: 700; color: #FF4444; }

/* 底部提交栏 */
.submit-bar {
	position: fixed;
	bottom: 0; left: 0; right: 0;
	background: #fff;
	padding: 20rpx 30rpx;
	padding-bottom: calc(20rpx + env(safe-area-inset-bottom));
	box-shadow: 0 -4rpx 20rpx rgba(0,0,0,0.08);
	display: flex;
	justify-content: space-between;
	align-items: center;
	z-index: 100;
}
.total-info { display: flex; align-items: baseline; gap: 4rpx; }
.total-label { font-size: 26rpx; color: #666; }
.total-price { color: #FF4444; font-size: 44rpx; font-weight: 700; }
.submit-btn {
	background: #4CAF50;
	color: #fff;
	padding: 20rpx 60rpx;
	border-radius: 50rpx;
	font-size: 28rpx;
	font-weight: 600;
	&.disabled { background: #aaa; }
}

/* 优惠券选择弹窗 */
.coupon-modal {
	position: fixed;
	inset: 0;
	background: rgba(0,0,0,0.5);
	z-index: 200;
	display: flex;
	align-items: flex-end;
}
.coupon-panel {
	width: 100%;
	background: #fff;
	border-radius: 24rpx 24rpx 0 0;
	max-height: 70vh;
	overflow-y: auto;
}
.panel-header {
	display: flex;
	justify-content: space-between;
	align-items: center;
	padding: 30rpx 30rpx 20rpx;
	border-bottom: 1rpx solid #f0f0f0;
}
.panel-title { font-size: 32rpx; font-weight: 600; color: #333; }
.panel-close { font-size: 44rpx; color: #999; line-height: 1; }
.coupon-item {
	display: flex;
	align-items: center;
	padding: 24rpx 30rpx;
	border-bottom: 1rpx solid #f5f5f5;
	position: relative;
}
.no-coupon { }
.no-coupon-text { flex: 1; font-size: 28rpx; color: #333; }
.coupon-left {
	width: 180rpx;
	border-right: 2rpx dashed #f0f0f0;
	padding-right: 24rpx;
	margin-right: 24rpx;
}
.coupon-amount { font-size: 44rpx; font-weight: 700; color: #FF4444; display: block; }
.coupon-min { font-size: 22rpx; color: #999; display: block; margin-top: 4rpx; }
.coupon-right { flex: 1; }
.coupon-name { font-size: 28rpx; color: #333; display: block; margin-bottom: 8rpx; }
.coupon-expire { font-size: 22rpx; color: #999; }
.coupon-check {
	font-size: 32rpx;
	color: #4CAF50;
	font-weight: bold;
	margin-left: 20rpx;
}
.coupon-empty { padding: 40rpx; text-align: center; color: #999; font-size: 28rpx; }

</style>

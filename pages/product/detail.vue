<template>
	<view class="detail-page">
		<!-- 骨架屏加载 -->
		<view class="skeleton" v-if="loading">
			<view class="skeleton-swiper"></view>
			<view class="skeleton-card">
				<view class="skeleton-line w60"></view>
				<view class="skeleton-line w80"></view>
				<view class="skeleton-line w40"></view>
			</view>
		</view>

		<!-- 商品不存在-->
		<view class="empty-page" v-else-if="!product.id">
			<text class="empty-icon">😕</text>
			<text class="empty-text">商品不存在或已下架</text>
			<view class="back-btn" @click="goHome">返回首页</view>
		</view>

		<!-- 商品内容 -->
		<view v-else>
			<!-- 商品图片轮播 -->
			<swiper class="product-swiper" indicator-dots circular autoplay interval="3000">
				<swiper-item v-for="(img, index) in imageList" :key="index">
					<image
						v-if="img"
						:src="img"
						class="product-image"
						mode="aspectFill"
					/>
					<view v-else class="product-image-placeholder" :style="'background:' + placeholderColor">
						<text class="placeholder-text">{{ product.name ? product.name.slice(0,2) : '' }}</text>
					</view>
				</swiper-item>
			</swiper>

			<!-- 价格与基本信息-->
			<view class="product-basic card">
				<view class="product-price-row">
					<view class="price-box">
						<text class="price-symbol">¥</text>
						<text class="price-num">{{ currentPrice }}</text>
						<text class="price-unit">/{{ product.unit }}</text>
					</view>
					<text class="original-price" v-if="product.originalPrice">¥{{ product.originalPrice }}</text>
					<view class="stock-badge" :class="product.stock <= product.lowStock ? 'low' : ''">
						<text>库存: {{ product.stock }} {{ product.unit }}</text>
					</view>
				</view>
			<text class="product-name">{{ product.name }}</text>
			<!-- 所属商家-->
			<view class="detail-merchant-row" v-if="product.merchantName" @click="goMerchantShop">
				<view class="detail-merchant-tag">
					<text class="dmt-icon">🏪</text>
					<text class="dmt-name">{{ product.merchantName }}</text>
					<text class="dmt-arrow">进店 ›</text>
				</view>
			</view>
			<view class="product-tags">
				<text class="tag tag-hot" v-if="product.isHot">热销</text>
				<text class="tag tag-new" v-if="product.isNew">新品</text>
				<text class="tag tag-expire" v-if="remainDays !== null && remainDays <= 3 && remainDays >= 0">即将到期</text>
				<text class="tag">新鲜直达</text>
				<text class="tag">品质保证</text>
			</view>

		<!-- 新鲜度信息 -->
		<view class="freshness-bar" v-if="product.shelfLife && product.stockDate">
			<text class="freshness-icon">🗓</text>
			<text class="freshness-label">新鲜度：</text>
			<view :class="['freshness-badge', freshnessClass]">
				<text v-if="remainDays > 0">距到期还有 {{ remainDays }} 天</text>
				<text v-else-if="remainDays === 0">今日到期</text>
				<text v-else>已超过保质期</text>
			</view>
			<text class="freshness-stock-date">入库：{{ product.stockDate }}</text>
		</view>

		<!-- 上架时段信息 -->
		<view class="sale-time-bar" v-if="product.saleStartTime && product.saleEndTime">
			<text class="sale-time-icon">🕐</text>
			<text class="sale-time-label">上架时段：</text>
			<text class="sale-time-range">{{ product.saleStartTime.slice(0,5) }} - {{ product.saleEndTime.slice(0,5) }}</text>
			<view v-if="!productAvail.available" class="sale-time-tip unavail-tip">
				<text>{{ productAvail.reason }}</text>
				<text v-if="productAvail.nextTime">· {{ productAvail.nextTime }}</text>
			</view>
			<view v-else class="sale-time-tip avail-tip"><text>当前在售中</text></view>
		</view>

		<!-- 销量-->
			<text class="sales-info">已售 {{ product.sales || 0 }} {{ product.unit }}</text>
			</view>

			<!-- 商品规格 -->
			<view class="product-spec card" v-if="specList.length > 0">
				<text class="section-title">商品规格</text>
				<view class="spec-list">
					<view
						class="spec-item"
						v-for="(spec, index) in specList"
						:key="index"
						:class="{ active: currentSpec === index }"
						@click="selectSpec(index)"
					>
						<text>{{ spec }}</text>
					</view>
				</view>
			</view>

			<!-- 购买数量 -->
			<view class="quantity-card card">
				<text class="section-title">购买数量</text>
				<view class="quantity-control">
				<view class="qty-btn" @click="decreaseQty">-</view>
				<text class="qty-num">{{ quantity }}</text>
				<view class="qty-btn qty-btn-add" @click="increaseQty">+</view>
				</view>
			</view>

			<!-- 商品详情 -->
			<view class="product-detail-section card" v-if="product.detail">
				<text class="section-title">商品详情</text>
				<view class="detail-content">
					<text class="detail-text">{{ product.detail }}</text>
				</view>
			</view>

		<!-- 默认说明（无详情时展示） -->
		<view class="product-detail-section card" v-else>
			<text class="section-title">商品说明</text>
			<view class="detail-content">
				<text class="detail-item">✔新鲜采摘，当日配送</text>
				<text class="detail-item">✔冷链运输，保证品质</text>
				<text class="detail-item">✔不满意包退换</text>
			</view>
		</view>

		<!-- 货比三家 -->
		<view class="compare-section card" v-if="compareList.length > 0">
			<view class="compare-hd">
				<text class="section-title">🔍 货比三家</text>
				<text class="compare-sub">同类商品 · 价格对比</text>
			</view>
			<view class="compare-list">
				<view class="compare-item" v-for="(item, i) in compareList" :key="i" @click="goCompare(item)">
				<view class="cmp-img-wrap">
					<image v-if="item.localImg" :src="item.localImg" class="cmp-img" mode="aspectFill" />
					<view v-else class="cmp-img-placeholder"><text>{{ item.name ? item.name.charAt(0) : '🛒' }}</text></view>
				</view>
					<view class="cmp-info">
						<text class="cmp-name">{{ item.name }}</text>
						<view class="cmp-merchant-tag">
							<text class="cmp-merchant-icon">🏪</text>
							<text class="cmp-merchant-name">{{ item.merchantName }}</text>
						</view>
						<text class="cmp-spec" v-if="item.spec">{{ item.spec }}</text>
					</view>
					<view class="cmp-price-col">
						<text class="cmp-price">¥{{ item.price }}</text>
						<view :class="['cmp-badge', parseFloat(item.price) < parseFloat(product.price) ? 'cheaper' : 'expensive']">
							<text>{{ parseFloat(item.price) < parseFloat(product.price) ? '更低价' : '同价位' }}</text>
						</view>
					</view>
				</view>
			</view>
		</view>

		<!-- 商品评价 -->
		<view class="review-section card">
			<view class="review-hd">
				<view class="review-hd-left">
					<text class="section-title">💬 商品评价</text>
					<text class="review-count" v-if="reviews.length > 0">（{{ totalReviews }}条）</text>
				</view>
				<view class="review-more" v-if="totalReviews > 3" @click="goAllReviews">
					<text>全部</text><text class="arrow">›</text>
				</view>
			</view>

			<!-- 评分概览 -->
			<view class="rating-overview" v-if="reviews.length > 0">
				<text class="avg-score">{{ avgRating }}</text>
				<view class="avg-stars">
					<text v-for="i in 5" :key="i" :class="['star', i <= Math.round(avgRating) ? 'filled' : '']">★</text>
				</view>
				<text class="rating-label">综合评分</text>
			</view>

			<!-- 评价列表 -->
			<view class="review-list" v-if="reviews.length > 0">
				<view class="review-item" v-for="(r, i) in reviews.slice(0, 3)" :key="i">
					<view class="review-user-row">
						<view class="user-avatar">
							<image v-if="r.avatar" :src="getImgUrl(r.avatar)" class="avatar-img" mode="aspectFill" />
							<text v-else>{{ r.nickname ? r.nickname.slice(0,1) : '用' }}</text>
						</view>
						<view class="user-meta">
							<text class="user-name">{{ r.nickname || '匿名用户' }}</text>
							<view class="star-row">
								<text v-for="s in 5" :key="s" :class="['mini-star', s <= r.rating ? 'filled' : '']">★</text>
							</view>
						</view>
						<text class="review-date">{{ formatDate(r.createdAt) }}</text>
					</view>
					<text class="review-content">{{ r.content }}</text>
					<view class="review-tag-row" v-if="r.tags">
						<text class="review-tag" v-for="(tag, ti) in r.tags.split(',')" :key="ti">{{ tag }}</text>
					</view>
				</view>
			</view>

			<!-- 空状态 -->
			<view class="review-empty" v-else>
				<text class="empty-icon">📝</text>
				<text class="empty-text">暂无评价，快来第一个评价吧～</text>
			</view>
		</view>

		<!-- 底部操作栏 -->
			<view class="bottom-bar">
				<view class="bar-left">
					<view class="bar-btn" @click="goHome">
						<text class="btn-icon">🏠</text>
						<text class="btn-text">首页</text>
					</view>
					<view class="bar-btn" @click="toggleFavorite">
						<text class="btn-icon">{{ isFavorite ? '❤️' : '🤍' }}</text>
						<text class="btn-text">{{ isFavorite ? '已收藏' : '收藏' }}</text>
					</view>
					<view class="bar-btn" @click="goCart">
						<text class="btn-icon">🛒</text>
						<text class="btn-text">购物车</text>
						<view class="cart-badge" v-if="cartCount > 0">
							<text>{{ cartCount > 99 ? '99+' : cartCount }}</text>
						</view>
					</view>
				</view>
		<view class="bar-right">
			<view class="add-cart-btn" :class="{ disabled: !productAvail.available }" @click="addToCart">
				<text>加入购物车</text>
			</view>
			<view class="buy-now-btn" :class="{ disabled: !productAvail.available }" @click="!productAvail.available ? showUnavailTip() : (showBuyPanel = true)">
				<text>{{ productAvail.available ? '立即购买' : productAvail.reason }}</text>
			</view>
		</view>
		</view>
	</view>

	<!-- 立即购买：数量选择面板 -->
	<view class="buy-panel-mask" v-if="showBuyPanel" @click.self="showBuyPanel = false">
		<view class="buy-panel">
			<view class="buy-panel-hd">
			<image v-if="getImgUrl(product.image)" class="bp-img" :src="getImgUrl(product.image)" mode="aspectFill" />
			<view v-else class="bp-img-ph"></view>
				<view class="bp-info">
					<text class="bp-price">¥{{ product.price }}</text>
					<text class="bp-name">{{ product.name }}</text>
					<text class="bp-stock">库存 {{ product.stock }} 件</text>
				</view>
				<view class="bp-close" @click="showBuyPanel = false">✕</view>
			</view>
			<view class="buy-panel-body">
				<text class="bp-label">购买数量</text>
				<view class="quantity-control">
				<view class="qty-btn" @click="decreaseQty">-</view>
				<text class="qty-num">{{ quantity }}</text>
				<view class="qty-btn qty-btn-add" @click="increaseQty">+</view>
				</view>
			</view>
			<view class="bp-footer">
				<view class="bp-confirm-btn" @click="confirmBuyNow">
					<text>确认购买（¥{{ (product.price * quantity).toFixed(2) }}）</text>
				</view>
			</view>
		</view>
	</view>
</view>
</template>

<script>
	import { productAPI, cartAPI, favoriteAPI, reviewAPI } from '@/utils/api.js'
var _detailLoader = null
try { _detailLoader = require('@/utils/imageLoader.js') } catch(e) {}
function loadImage(url) {
	if (!url) return Promise.resolve('')
	var fn = _detailLoader && (_detailLoader.loadImage || (_detailLoader.default && _detailLoader.default.loadImage))
	if (typeof fn === 'function') return fn(url).catch(function() { return '' })
	return Promise.resolve(url)
}

	const PLACEHOLDER_COLORS = ['#C8E6C9', '#FFCDD2', '#FFE0B2', '#B3E5FC', '#FFF9C4', '#F8BBD9', '#D1C4E9']

	export default {
		data() {
			return {
				productId: 0,
				product: {},
				loading: true,
				currentSpec: 0,
			quantity: 1,
			showBuyPanel: false,
			isFavorite: false,
				cartCount: 0,
				compareList: [],
				reviews: [],
				totalReviews: 0,
				avgRating: '5.0'
			}
		},
		computed: {
			// 图片列表：逗号分隔字符串转数组，无图片时给空数组（展示占位图）
			imageList() {
				if (this.product.images) {
					return this.product.images.split(',').filter(Boolean)
				}
				if (this.product.image) {
					return [this.$api.getImageUrl(this.product.image)].filter(Boolean)
				}
				return [null]
			},
			// 占位背景色
			placeholderColor() {
				return PLACEHOLDER_COLORS[this.productId % PLACEHOLDER_COLORS.length]
			},
			// 规格列表：逗号分隔
			specList() {
				if (!this.product.spec) return []
				return this.product.spec.split(',').filter(Boolean)
			},
			// 当前价格
			currentPrice() {
				return this.product.price || '0.00'
			},
		// 剩余新鲜天数
		remainDays() {
			if (!this.product.shelfLife || !this.product.stockDate) return null
			const d = this.product.stockDate.replace(/-/g, '/')
			const stock = new Date(d)
			const expire = new Date(stock.getTime() + this.product.shelfLife * 24 * 60 * 60 * 1000)
			const now = new Date()
			const diff = Math.ceil((expire - now) / (24 * 60 * 60 * 1000))
			return diff
		},
		// 商品当前可购状态
		productAvail() {
			const p = this.product
			if (!p || !p.id) return { available: true }
			if (p.status === 0) return { available: false, reason: '暂时下架' }
			if (p.stock <= 0) return { available: false, reason: '已售罄' }
			if (p.saleStartTime && p.saleEndTime) {
				const now = new Date()
				const hm = now.getHours() * 60 + now.getMinutes()
				const toMin = t => { const parts = t.split(':'); return parseInt(parts[0]) * 60 + parseInt(parts[1]) }
				const start = toMin(p.saleStartTime), end = toMin(p.saleEndTime)
				if (hm < start || hm >= end) {
					const sh = p.saleStartTime.slice(0, 5)
					const hint = hm < start ? sh + ' 开售' : '明日 ' + sh + ' 开售'
					return { available: false, reason: '不在时段', nextTime: hint }
				}
			}
			return { available: true }
		},
			// 新鲜度样式
			freshnessClass() {
				if (this.remainDays === null) return ''
				if (this.remainDays <= 0) return 'freshness-expired'
				if (this.remainDays <= 3) return 'freshness-warn'
				if (this.remainDays <= 7) return 'freshness-ok'
				return 'freshness-good'
			}
		},
		onLoad(options) {
			if (options.id) {
				this.productId = parseInt(options.id)
				this.loadProductDetail()
				this.loadCartCount()
				this.checkFavorite()
				this.loadReviews()
			}
		},
		methods: {
			getImgUrl(path) { return this.$api.getImageUrl(path) },
		async loadReviews() {
				try {
					const res = await reviewAPI.product(this.productId)
					const list = Array.isArray(res) ? res : (res.records || [])
					this.reviews = list
					this.totalReviews = res.total != null ? res.total : list.length
					if (list.length > 0) {
						const sum = list.reduce((a, r) => a + (r.rating || 5), 0)
						this.avgRating = (sum / list.length).toFixed(1)
					}
				} catch (e) {
					// 静默失败，不影响主流程
				}
			},
			formatDate(dateStr) {
				if (!dateStr) return ''
				const d = new Date(dateStr)
				return `${d.getMonth() + 1}月${d.getDate()}日`
			},
			goAllReviews() {
				uni.navigateTo({
					url: '/pages/product/reviews?id=' + this.productId + '&name=' + encodeURIComponent(this.product.name || '')
				})
			},
		// 从后端加载商品详情
		async loadProductDetail() {
			this.loading = true
			try {
				const data = await productAPI.detail(this.productId)
				this.product = data
				// 加载完成后，静默加载货比三家
				this.loadCompare(data)
			} catch (e) {
				uni.showToast({ title: '商品加载失败', icon: 'none' })
			} finally {
				this.loading = false
			}
		},

	// 货比三家：查询同类/同名其他商家商品
	async loadCompare(p) {
		try {
			const list = await productAPI.compare({
				keyword: p.name,
				excludeMerchantId: p.merchantId,
				categoryId: p.categoryId || null
			})
			// 过滤掉当前商品自身，避免自己和自己比
			const filtered = (list || []).filter(item => item.id !== p.id)
			this.compareList = filtered.map(item => ({
				id: item.id,
				name: item.name,
				spec: item.spec || '',
				price: item.price,
				image: item.image || '',
				localImg: '',
				merchantName: item.merchantName || '商家',
				merchantId: item.merchantId
			}))
			// 用 imageLoader 预加载图片绕过 HTTP 限制
			var self = this
			self.compareList.forEach(function(item, idx) {
				var url = self.$api.getImageUrl(item.image)
				if (!url) return
				loadImage(url).then(function(localPath) {
					if (localPath) self.$set(self.compareList[idx], 'localImg', localPath)
				})
			})
		} catch (e) {
			this.compareList = []
		}
	},

		goCompare(item) {
			uni.navigateTo({ url: '/pages/product/detail?id=' + item.id })
		},

			// 加载购物车数量
			async loadCartCount() {
				const token = uni.getStorageSync('token')
				if (!token) return
				try {
					const data = await cartAPI.count()
					this.cartCount = data || 0
				} catch (e) {}
			},

			// 检查收藏状态
			async checkFavorite() {
				const token = uni.getStorageSync('token')
				if (!token || !this.productId) return
				try {
					const data = await favoriteAPI.check(this.productId)
					// 后端返回 { favorited: true/false }
					this.isFavorite = data?.favorited === true
				} catch (e) {}
			},

			// 选择规格
			selectSpec(index) {
				this.currentSpec = index
			},

			// 增减数量
			increaseQty() {
				if (this.quantity >= this.product.stock) {
					uni.showToast({ title: '已达最大库存', icon: 'none' })
					return
				}
				this.quantity++
			},
			decreaseQty() {
				if (this.quantity <= 1) return
				this.quantity--
			},

		showUnavailTip() {
			const r = this.productAvail.reason || '商品暂不可购买'
			const next = this.productAvail.nextTime ? '，' + this.productAvail.nextTime : ''
			uni.showToast({ title: r + next, icon: 'none' })
		},
		// 加入购物车
		async addToCart() {
			if (!this.productAvail.available) {
				this.showUnavailTip()
				return
			}
			if (this.product.stock <= 0) {
				uni.showToast({ title: '商品已售罄', icon: 'none' })
					return
				}
				const token = uni.getStorageSync('token')
				if (!token) {
					uni.navigateTo({ url: '/pages/login/login' })
					return
				}
				try {
					await cartAPI.add({
						productId: this.product.id,
						quantity: this.quantity,
						spec: this.specList[this.currentSpec] || this.product.spec || ''
					})
					this.cartCount++
					uni.showToast({ title: '已加入购物车', icon: 'success' })
				} catch (e) {}
			},

	// 立即购买：跳转确认页并传递商品信息
	confirmBuyNow() {
		if (!this.productAvail.available) {
			this.showUnavailTip()
			return
		}
		if (this.product.stock <= 0) {
			uni.showToast({ title: '商品已售罄', icon: 'none' })
				return
			}
			const token = uni.getStorageSync('token')
			if (!token) {
				this.showBuyPanel = false
				uni.navigateTo({ url: '/pages/login/login' })
				return
			}
			const item = {
				productId: this.product.id,
				merchantId: this.product.merchantId || 0,
				productName: this.product.name,
				productImage: this.product.image || '',
				spec: this.specList[this.currentSpec] || this.product.spec || '',
				price: this.product.price,
				quantity: this.quantity,
				subtotal: (parseFloat(this.product.price) * this.quantity).toFixed(2)
			}
			uni.setStorageSync('buyNowItem', item)
			this.showBuyPanel = false
			uni.navigateTo({ url: '/pages/order/confirm?from=buyNow' })
		},

			// 切换收藏
			async toggleFavorite() {
				const token = uni.getStorageSync('token')
				if (!token) {
					uni.navigateTo({ url: '/pages/login/login' })
					return
				}
				try {
					// 后端返回 { favorited: true/false }，以服务端状态为准
					const data = await favoriteAPI.toggle(this.productId)
					this.isFavorite = data?.favorited === true
					uni.showToast({
						title: this.isFavorite ? '已收藏' : '已取消收藏',
						icon: 'success'
					})
				} catch (e) {}
			},

		goMerchantShop() {
			if (!this.product.merchantId) return
			uni.navigateTo({
				url: '/pages/shop/index?id=' + this.product.merchantId + '&name=' + encodeURIComponent(this.product.merchantName || '商家')
			})
		},
		goHome() {
			uni.switchTab({ url: '/pages/index/index' })
		},
		goCart() {
			uni.switchTab({ url: '/pages/cart/cart' })
		}
		}
	}
</script>

<style lang="scss" scoped>
.detail-page {
	min-height: 100vh;
	background: #f4f6f9;
	padding-bottom: 140rpx;
}

/* 骨架屏 */
.skeleton {
	.skeleton-swiper {
		width: 100%;
		height: 600rpx;
		background: #e8e8e8;
	}
	.skeleton-card {
		margin: 20rpx;
		padding: 30rpx;
		background: #fff;
		border-radius: 20rpx;
	}
	.skeleton-line {
		height: 28rpx;
		background: #ececec;
		border-radius: 6rpx;
		margin-bottom: 20rpx;
		&.w40 { width: 40%; }
		&.w60 { width: 60%; }
		&.w80 { width: 80%; }
	}
}

/* 空状态*/
.empty-page {
	display: flex;
	flex-direction: column;
	align-items: center;
	padding-top: 200rpx;
	.empty-icon { font-size: 120rpx; opacity: 0.35; }
	.empty-text { font-size: 30rpx; color: #bbb; margin-top: 30rpx; }
	.back-btn {
		margin-top: 40rpx;
		padding: 22rpx 64rpx;
		background: linear-gradient(135deg, #4CAF50, #43A047);
		color: #fff;
		border-radius: 50rpx;
		font-size: 28rpx;
		font-weight: 600;
		box-shadow: 0 6rpx 20rpx rgba(76,175,80,0.3);
	}
}

/* 商品图片 */
.product-swiper {
	width: 100%;
	height: 600rpx;
	background: #f0f0f0;
}
.product-image {
	width: 100%;
	height: 100%;
}
.product-image-placeholder {
	width: 100%;
	height: 100%;
	display: flex;
	align-items: center;
	justify-content: center;
	.placeholder-text {
		font-size: 120rpx;
		color: rgba(0,0,0,0.18);
		font-weight: bold;
	}
}

/* 通用卡片 */
.card {
	background: #fff;
	margin: 20rpx;
	border-radius: 20rpx;
	padding: 30rpx;
	box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.04);
}

.section-title {
	font-size: 30rpx;
	font-weight: 700;
	color: #1a1a1a;
	margin-bottom: 20rpx;
	display: block;
}

/* 价格区*/
.product-basic {}
.product-price-row {
	display: flex;
	align-items: center;
	gap: 20rpx;
	margin-bottom: 16rpx;
	flex-wrap: wrap;
	background: linear-gradient(135deg, #fff9f8, #fff);
	margin: 0 -30rpx 16rpx;
	padding: 20rpx 30rpx;
	border-radius: 0;
}
.price-box {
	display: flex;
	align-items: baseline;
	color: #f5433d;
}
.price-symbol { font-size: 28rpx; font-weight: 700; }
.price-num { font-size: 56rpx; font-weight: 900; line-height: 1; }
.price-unit { font-size: 24rpx; margin-left: 6rpx; opacity: 0.8; }
.original-price {
	font-size: 24rpx;
	color: #ccc;
	text-decoration: line-through;
}
.stock-badge {
	margin-left: auto;
	font-size: 22rpx;
	color: #4CAF50;
	background: #edfaf0;
	padding: 7rpx 18rpx;
	border-radius: 20rpx;
	font-weight: 600;
	&.low {
		color: #FF5722;
		background: #fff0ec;
	}
}
.product-name {
	font-size: 36rpx;
	font-weight: 700;
	color: #1a1a1a;
	margin-bottom: 16rpx;
	display: block;
	line-height: 1.4;
}
.detail-merchant-row {
	margin-bottom: 16rpx;
}
.detail-merchant-tag {
	display: inline-flex;
	align-items: center;
	gap: 10rpx;
	background: linear-gradient(135deg, #f0f9ff, #e8f4fc);
	border: 1rpx solid #c8e4f8;
	border-radius: 10rpx;
	padding: 10rpx 20rpx;
}
.dmt-icon { font-size: 26rpx; }
.dmt-name { font-size: 26rpx; color: #1976D2; font-weight: 700; }
.dmt-arrow { font-size: 22rpx; color: #1976D2; margin-left: 8rpx; opacity: 0.7; }

.product-tags {
	display: flex;
	gap: 12rpx;
	flex-wrap: wrap;
	margin-bottom: 12rpx;
}
.tag {
	background: #fff3e0;
	color: #FF9800;
	font-size: 22rpx;
	padding: 6rpx 18rpx;
	border-radius: 30rpx;
	font-weight: 600;
	&.tag-hot { background: #ffebee; color: #f44336; }
	&.tag-new { background: #edfaf0; color: #4CAF50; }
}
.sales-info {
	font-size: 24rpx;
	color: #bbb;
}

/* 新鲜度 */
.freshness-bar {
	display: flex;
	align-items: center;
	gap: 10rpx;
	margin: 12rpx 0;
	flex-wrap: wrap;
}
.freshness-icon { font-size: 26rpx; }
.freshness-label { font-size: 24rpx; color: #888; }
.freshness-badge {
	font-size: 22rpx;
	font-weight: 600;
	padding: 6rpx 18rpx;
	border-radius: 20rpx;
}
.freshness-good  { background: #edfaf0; color: #4CAF50; }
.freshness-ok    { background: #fff8e1; color: #FF9800; }
.freshness-warn  { background: #fff0ee; color: #f44336; }
.freshness-expired { background: #f5f5f5; color: #bbb; }
.freshness-stock-date { font-size: 20rpx; color: #ccc; }
.tag-expire { background: #ffebee; color: #f44336; }

/* 上架时段 */
.sale-time-bar {
	display: flex; align-items: center; flex-wrap: wrap;
	gap: 8rpx; margin: 12rpx 0 0;
	background: #f7f9fc; border-radius: 12rpx;
	padding: 12rpx 18rpx; font-size: 24rpx;
}
.sale-time-icon { font-size: 26rpx; }
.sale-time-label { color: #888; }
.sale-time-range { color: #333; font-weight: 500; }
.sale-time-tip { padding: 2rpx 12rpx; border-radius: 8rpx; font-size: 20rpx; margin-left: 4rpx; }
.unavail-tip { background: #fff0ee; color: #f44336; }
.avail-tip { background: #e8f5e9; color: #4caf50; }

/* 规格 */
.spec-list {
	display: flex;
	gap: 16rpx;
	flex-wrap: wrap;
}
.spec-item {
	padding: 14rpx 36rpx;
	border: 1rpx solid #e0e0e0;
	border-radius: 40rpx;
	font-size: 26rpx;
	color: #888;
	&.active {
		border-color: #4CAF50;
		color: #4CAF50;
		background: #edfaf0;
		font-weight: 600;
	}
}

/* 数量 */
.quantity-card {
	display: flex;
	align-items: center;
	justify-content: space-between;
}
.quantity-control {
	display: flex;
	align-items: center;
	gap: 0;
	background: #f7f8fa;
	border-radius: 36rpx;
	overflow: hidden;
}
.qty-btn {
	width: 64rpx;
	height: 64rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	font-size: 36rpx;
	color: #aaa;
	&.qty-btn-add {
		color: #4CAF50;
	}
}
.qty-num {
	font-size: 34rpx;
	font-weight: 700;
	color: #1a1a1a;
	min-width: 56rpx;
	text-align: center;
}

/* 详情文字 */
.detail-content {
	display: flex;
	flex-direction: column;
	gap: 16rpx;
}
.detail-text {
	font-size: 26rpx;
	color: #555;
	line-height: 1.9;
	white-space: pre-wrap;
}
.detail-item {
	font-size: 26rpx;
	color: #666;
	line-height: 1.8;
}

/* 货比三家 */
.compare-section {}
.compare-hd {
	display: flex;
	align-items: center;
	justify-content: space-between;
	margin-bottom: 20rpx;
}
.compare-sub {
	font-size: 22rpx;
	color: #bbb;
}
.compare-list {
	display: flex;
	flex-direction: column;
	gap: 0;
}
.compare-item {
	display: flex;
	align-items: center;
	gap: 20rpx;
	padding: 20rpx 0;
	border-bottom: 1rpx solid #f5f5f5;
}
.compare-item:last-child { border-bottom: none; }
.cmp-img-wrap {
	width: 96rpx;
	height: 96rpx;
	border-radius: 14rpx;
	overflow: hidden;
	flex-shrink: 0;
	background: #f5f7fa;
}
.cmp-img { width: 100%; height: 100%; }
.cmp-img-placeholder {
	width: 100%; height: 100%;
	display: flex; align-items: center; justify-content: center;
	font-size: 40rpx;
}
.cmp-info { flex: 1; overflow: hidden; }
.cmp-name {
	font-size: 28rpx;
	font-weight: 600;
	color: #1a1a1a;
	display: block;
	margin-bottom: 6rpx;
	overflow: hidden;
	text-overflow: ellipsis;
	white-space: nowrap;
}
.cmp-merchant-tag {
	display: inline-flex;
	align-items: center;
	gap: 4rpx;
	background: #f0f9ff;
	border-radius: 6rpx;
	padding: 3rpx 10rpx;
	margin-bottom: 4rpx;
}
.cmp-merchant-icon { font-size: 18rpx; }
.cmp-merchant-name { font-size: 18rpx; color: #1976D2; font-weight: 600; }
.cmp-spec { font-size: 22rpx; color: #bbb; display: block; }
.cmp-price-col {
	display: flex;
	flex-direction: column;
	align-items: flex-end;
	flex-shrink: 0;
}
.cmp-price {
	font-size: 34rpx;
	font-weight: 800;
	color: #f5433d;
	margin-bottom: 8rpx;
}
.cmp-badge {
	font-size: 20rpx;
	padding: 4rpx 14rpx;
	border-radius: 20rpx;
	font-weight: 600;
}
.cheaper { background: #fff0ee; color: #f5433d; }
.expensive { background: #f5f5f5; color: #aaa; }

/* 底部操作栏 */
.bottom-bar {
	position: fixed;
	bottom: 0;
	left: 0;
	right: 0;
	background: #fff;
	padding: 16rpx 24rpx;
	padding-bottom: calc(16rpx + env(safe-area-inset-bottom));
	box-shadow: 0 -2rpx 20rpx rgba(0,0,0,0.08);
	display: flex;
	justify-content: space-between;
	align-items: center;
	z-index: 100;
}
.bar-left {
	display: flex;
	gap: 36rpx;
}
.bar-btn {
	display: flex;
	flex-direction: column;
	align-items: center;
	position: relative;
}
.btn-icon { font-size: 40rpx; margin-bottom: 4rpx; }
.btn-text { font-size: 20rpx; color: #888; }
.cart-badge {
	position: absolute;
	top: -8rpx;
	right: -8rpx;
	background: #f5433d;
	color: #fff;
	min-width: 32rpx;
	height: 32rpx;
	border-radius: 16rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	font-size: 20rpx;
	padding: 0 6rpx;
}
.bar-right {
	display: flex;
	gap: 16rpx;
}
.add-cart-btn {
	background: linear-gradient(135deg, #FF9800, #F57C00);
	color: #fff;
	padding: 22rpx 40rpx;
	border-radius: 50rpx;
	font-size: 28rpx;
	font-weight: 700;
	box-shadow: 0 6rpx 16rpx rgba(255,152,0,0.35);
	&.disabled { background: #e0e0e0; box-shadow: none; }
}
.buy-now-btn {
	background: linear-gradient(135deg, #4CAF50, #43A047);
	color: #fff;
	padding: 22rpx 40rpx;
	border-radius: 50rpx;
	font-size: 28rpx;
	font-weight: 700;
	box-shadow: 0 6rpx 16rpx rgba(76,175,80,0.35);
	&.disabled { background: #e0e0e0; box-shadow: none; }
}

/* ── 评价区 ───────────────────────────────────────── */
.review-section { padding: 32rpx; }

.review-hd {
	display: flex; justify-content: space-between; align-items: center; margin-bottom: 24rpx;
}
.review-hd-left { display: flex; align-items: baseline; gap: 8rpx; }
.review-count { font-size: 24rpx; color: #aaa; }
.review-more { display: flex; align-items: center; gap: 4rpx; font-size: 26rpx; color: #888; }
.arrow { font-size: 32rpx; color: #ccc; }

.rating-overview {
	display: flex; align-items: center; gap: 16rpx;
	background: #fffaf0; border-radius: 16rpx;
	padding: 20rpx 28rpx; margin-bottom: 28rpx;
}
.avg-score { font-size: 52rpx; font-weight: 900; color: #FF9800; }
.avg-stars { display: flex; gap: 4rpx; }
.star { font-size: 28rpx; color: #ddd; }
.star.filled { color: #FF9800; }
.rating-label { font-size: 22rpx; color: #aaa; }

.review-list { display: flex; flex-direction: column; gap: 28rpx; }

.review-item {
	padding-bottom: 28rpx;
	border-bottom: 1rpx solid #f5f5f5;
	&:last-child { border-bottom: none; padding-bottom: 0; }
}

.review-user-row { display: flex; align-items: center; gap: 16rpx; margin-bottom: 14rpx; }

.user-avatar {
	width: 64rpx; height: 64rpx; border-radius: 32rpx;
	background: linear-gradient(135deg, #4CAF50, #FF9800);
	display: flex; align-items: center; justify-content: center;
	font-size: 28rpx; color: #fff; font-weight: 700; flex-shrink: 0;
	overflow: hidden;
}
.avatar-img { width: 64rpx; height: 64rpx; border-radius: 32rpx; display: block; }

.user-meta { flex: 1; display: flex; flex-direction: column; gap: 4rpx; }
.user-name { font-size: 26rpx; font-weight: 600; color: #333; }
.star-row { display: flex; gap: 2rpx; }
.mini-star { font-size: 22rpx; color: #ddd; }
.mini-star.filled { color: #FF9800; }

.review-date { font-size: 22rpx; color: #bbb; flex-shrink: 0; }

.review-content { font-size: 28rpx; color: #444; line-height: 1.7; margin-bottom: 10rpx; }

.review-tag-row { display: flex; flex-wrap: wrap; gap: 10rpx; margin-top: 8rpx; }
.review-tag {
	font-size: 20rpx; color: #4CAF50; background: #edfaf0;
	padding: 4rpx 16rpx; border-radius: 20rpx;
}

.review-empty {
	display: flex; flex-direction: column; align-items: center;
	padding: 40rpx 0; gap: 12rpx;
}
.empty-icon { font-size: 60rpx; }
.empty-text { font-size: 26rpx; color: #bbb; }

/* 立即购买面板 */
.buy-panel-mask {
	position: fixed; inset: 0; background: rgba(0,0,0,0.45); z-index: 999;
	display: flex; flex-direction: column; justify-content: flex-end;
}
.buy-panel {
	background: #fff; border-radius: 32rpx 32rpx 0 0;
	padding-bottom: env(safe-area-inset-bottom);
}
.buy-panel-hd {
	display: flex; align-items: flex-start; gap: 20rpx;
	padding: 32rpx 28rpx 20rpx; position: relative;
	border-bottom: 1rpx solid #f5f5f5;
}
.bp-img { width: 120rpx; height: 120rpx; border-radius: 16rpx; flex-shrink: 0; }
.bp-img-ph { width: 120rpx; height: 120rpx; border-radius: 16rpx; background: #f0f0f0; flex-shrink: 0; }
.bp-info { flex: 1; }
.bp-price { font-size: 40rpx; font-weight: 700; color: #f44336; display: block; margin-bottom: 8rpx; }
.bp-name  { font-size: 28rpx; color: #333; display: block; margin-bottom: 6rpx; }
.bp-stock { font-size: 22rpx; color: #aaa; }
.bp-close { font-size: 40rpx; color: #ccc; padding: 0 8rpx; }
.buy-panel-body {
	display: flex; align-items: center; justify-content: space-between;
	padding: 28rpx 28rpx;
}
.bp-label { font-size: 28rpx; color: #333; font-weight: 500; }
.bp-footer { padding: 16rpx 28rpx 32rpx; }
.bp-confirm-btn {
	background: linear-gradient(90deg, #FF6B35, #FF4444);
	color: #fff; font-size: 30rpx; font-weight: 700;
	height: 96rpx; border-radius: 48rpx;
	display: flex; align-items: center; justify-content: center;
}
</style>

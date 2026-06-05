<template>
	<view class="shop-page">
		<!-- 店铺头部 -->
		<view class="shop-header">
			<view class="shop-logo-wrap">
				<image v-if="shop.localLogo" :src="shop.localLogo" class="shop-logo" mode="aspectFill" />
				<view v-else class="msg-logo-placeholder">
					<text class="logo-text">{{ shop.name ? shop.name.charAt(0) : '🏪' }}</text>
				</view>
			</view>
			<view class="shop-info">
				<text class="shop-name">{{ shop.name || '加载中.....' }}</text>
				<view class="shop-meta">
					<view :class="['open-tag', shop.isOpen ? 'open' : 'closed']">
						<text>{{ shop.isOpen ? '营业中' : '休息中' }}</text>
					</view>
					<text class="shop-orders" v-if="shop.totalOrders">{{ shop.totalOrders }}单</text>
				</view>
				<text class="shop-desc" v-if="shop.description">{{ shop.description }}</text>
			</view>
		</view>

		<!-- 店铺公告 -->
		<view class="notice-bar" v-if="shop.notice">
			<text class="notice-icon">📢</text>
			<text class="notice-text">{{ shop.notice }}</text>
		</view>

		<!-- 分类筛选-->
		<scroll-view class="cat-scroll" scroll-x>
			<view class="cat-bar">
				<view
					v-for="(c, i) in cats" :key="i"
					:class="['cat-item', currentCat === c.id ? 'active' : '']"
					@click="selectCat(c.id)"
				>
					<text>{{ c.name }}</text>
				</view>
			</view>
		</scroll-view>

		<!-- 商品列表 -->
		<view class="product-list" v-if="!loading && products.length > 0">
		<view class="product-card" v-for="(p, i) in products" :key="i"
			:class="{ 'product-unavail': !getProductAvail(p).available }"
			@click="goDetail(p)">
			<!-- 不可用蒙层 -->
			<view class="unavail-mask" v-if="!getProductAvail(p).available">
				<text class="unavail-reason">{{ getProductAvail(p).reason }}</text>
				<text v-if="getProductAvail(p).nextTime" class="unavail-next">{{ getProductAvail(p).nextTime }}</text>
			</view>
			<view class="prod-img-wrap">
				<image v-if="p.localImg" :src="p.localImg" mode="aspectFit" style="width:100%;height:100%;display:block;" />
				<view v-else class="prod-img-placeholder">
					<text>{{ p.name ? p.name.slice(0,1) : '品' }}</text>
				</view>
			</view>
			<view class="prod-info">
				<text class="prod-name">{{ p.name }}</text>
				<text class="prod-spec" v-if="p.spec">{{ p.spec }}</text>
				<view class="prod-footer">
					<view class="prod-price">
						<text class="price-sym">¥</text>
						<text class="price-num">{{ p.price }}</text>
						<text class="price-unit">/{{ p.unit || '份' }}</text>
					</view>
					<view v-if="getProductAvail(p).available" class="add-btn" @click.stop="addToCart(p)">
						<text>+</text>
					</view>
				</view>
			</view>
		</view>
		</view>

		<!-- 加载中...-->
		<view class="empty-box" v-else-if="loading">
			<text>加载中.....</text>
		</view>

		<!-- 空状态-->
		<view class="empty-box" v-else>
			<text class="empty-icon">🛒</text>
			<text class="empty-text">该商家暂无商品</text>
		</view>
	</view>
</template>

<script>
	import { loadImage } from '@/utils/imageLoader.js'
	export default {
		data() {
			return {
				merchantId: null,
				shop: {},
				cats: [{ id: null, name: '全部' }],
				currentCat: null,
				products: [],
				loading: true
			}
		},
	onLoad(options) {
		this.merchantId = options.id
		if (options.name) {
			uni.setNavigationBarTitle({ title: decodeURIComponent(options.name) })
		}
		if (options.shopInfo) {
			try {
				this.shop = JSON.parse(decodeURIComponent(options.shopInfo))
				this._loadLogo(this.shop.logo)
			} catch(e) {}
		}
		// 始终拉取最新完整商户详情（包含 logo 最新路径）
		this.loadShopInfo()
		this.loadCats()
		this.loadProducts()
	},
	methods: {
		_loadLogo(logoPath) {
			const url = this.getImgUrl(logoPath)
			if (!url) return
			loadImage(url).then(localPath => {
				if (localPath) this.$set(this.shop, 'localLogo', localPath)
			}).catch(() => {})
		},
		async loadShopInfo() {
			try {
				const m = await this.$api.shopAPI.info(this.merchantId)
				if (m) {
					const prev = this.shop
					this.shop = { ...prev, ...m }
					this._loadLogo(m.logo)
					if (m.name) uni.setNavigationBarTitle({ title: m.name })
				}
			} catch(e) {}
		},
		getImgUrl(path) { return this.$api.getImageUrl(path) },
		_preloadImages(list) {
			;(list || []).forEach(p => {
				const url = this.$api.getImageUrl(p.image)
				if (!url) return
				loadImage(url).then(localPath => {
					if (localPath) this.$set(p, 'localImg', localPath)
				}).catch(() => {})
			})
		},
			async loadCats() {
				try {
					const list = await this.$api.categoryAPI.list()
					this.cats = [{ id: null, name: '全部' }, ...(list || []).map(c => ({ id: c.id, name: c.name }))]
				} catch (e) {}
			},
			async loadProducts() {
				this.loading = true
				try {
					const params = { page: 1, size: 50 }
					if (this.currentCat != null) params.categoryId = this.currentCat
					const res = await this.$api.shopAPI.products(this.merchantId, params)
				const records = res.records || res.list || res || []
				this.products = (records || []).map(p => ({ ...p, localImg: '' }))
				this._preloadImages(this.products)
				} catch (e) {
					this.products = []
				} finally {
					this.loading = false
				}
			},
		getProductAvail(p) {
			if (!p) return { available: true }
			if (p.status === 0) return { available: false, reason: '暂时下架' }
			if ((p.stock || 0) <= 0) return { available: false, reason: '已售罄' }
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
		selectCat(id) {
			this.currentCat = id
			this.loadProducts()
		},
			goDetail(p) {
				uni.navigateTo({ url: '/pages/product/detail?id=' + p.id })
			},
			async addToCart(p) {
				const token = uni.getStorageSync('token')
				if (!token) {
					uni.showModal({
						title: '提示', content: '请先登录',
						success: (res) => { if (res.confirm) uni.navigateTo({ url: '/pages/login/login' }) }
					})
					return
				}
				try {
					await this.$api.cartAPI.add({ productId: p.id, quantity: 1 })
					uni.showToast({ title: '已加入购物车', icon: 'success' })
				} catch (e) {}
			}
		}
	}
</script>

<style lang="scss" scoped>
.shop-page {
	min-height: 100vh;
	background: #F5F5F5;
	padding-bottom: 40rpx;
}

/* 店铺公告 */
.notice-bar {
	display: flex;
	align-items: flex-start;
	gap: 12rpx;
	background: #FFFBE6;
	border-left: 6rpx solid #FFD600;
	padding: 18rpx 24rpx;
	margin: 0;
}
.notice-icon { font-size: 28rpx; flex-shrink: 0; }
.notice-text { font-size: 24rpx; color: #856404; line-height: 1.6; flex: 1; }

/* 店铺头部 */
.shop-header {
	background: linear-gradient(135deg, #4CAF50, #81C784);
	padding: 30rpx;
	display: flex;
	align-items: center;
	gap: 24rpx;
}
.shop-logo-wrap { flex-shrink: 0; }
.shop-logo {
	width: 120rpx; height: 120rpx;
	border-radius: 16rpx; object-fit: cover;
	border: 4rpx solid rgba(255,255,255,0.8);
}
.shop-logo-placeholder, .msg-logo-placeholder {
	width: 120rpx; height: 120rpx;
	border-radius: 16rpx;
	background: rgba(255,255,255,0.3);
	display: flex; align-items: center; justify-content: center;
	font-size: 60rpx;
}
.logo-text { font-size: 48rpx; font-weight: 700; color: #fff; }
.shop-info { flex: 1; }
.shop-name { font-size: 36rpx; font-weight: 700; color: #fff; display: block; margin-bottom: 8rpx; }
.shop-meta { display: flex; align-items: center; gap: 16rpx; margin-bottom: 8rpx; }
.open-tag {
	font-size: 22rpx; padding: 3rpx 14rpx; border-radius: 20rpx;
	&.open { background: rgba(255,255,255,0.2); color: #fff; }
	&.closed { background: rgba(0,0,0,0.2); color: rgba(255,255,255,0.7); }
}
.shop-orders { font-size: 22rpx; color: rgba(255,255,255,0.8); }
.shop-desc { font-size: 24rpx; color: rgba(255,255,255,0.8); }

/* 分类栏*/
.cat-scroll { background: #fff; border-bottom: 1rpx solid #f0f0f0; }
.cat-bar { display: flex; padding: 0 10rpx; white-space: nowrap; }
.cat-item {
	display: inline-block;
	padding: 20rpx 24rpx;
	font-size: 26rpx;
	color: #666;
	flex-shrink: 0;
	&.active { color: #4CAF50; font-weight: 600; border-bottom: 4rpx solid #4CAF50; }
}

/* 商品列表 */
.product-list { padding: 20rpx; display: grid; grid-template-columns: 1fr 1fr; gap: 16rpx; }
.product-unavail { position: relative; overflow: hidden; opacity: 0.75; }
.unavail-mask {
	position: absolute; z-index: 10; inset: 0;
	background: rgba(0,0,0,0.35);
	border-radius: 16rpx;
	display: flex; flex-direction: column;
	align-items: center; justify-content: center;
}
.unavail-reason { font-size: 26rpx; font-weight: bold; color: #fff; background: rgba(0,0,0,0.5); border-radius: 8rpx; padding: 4rpx 16rpx; }
.unavail-next { font-size: 20rpx; color: #ffe082; margin-top: 6rpx; }
.product-card {
	background: #fff; border-radius: 16rpx; overflow: hidden;
	box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06);
}
.prod-img-wrap { width: 100%; aspect-ratio: 1; overflow: hidden; }
.prod-img { width: 100%; height: 100%; object-fit: cover; }
.prod-img-placeholder {
	width: 100%; height: 100%;
	background: #e8f5e9;
	display: flex; align-items: center; justify-content: center;
	font-size: 60rpx; color: #4CAF50;
	aspect-ratio: 1;
}
.prod-info { padding: 16rpx; }
.prod-name { font-size: 26rpx; color: #333; font-weight: 600; display: block; margin-bottom: 6rpx; }
.prod-spec { font-size: 22rpx; color: #999; display: block; margin-bottom: 10rpx; }
.prod-footer { display: flex; justify-content: space-between; align-items: center; }
.prod-price { display: flex; align-items: baseline; }
.price-sym { font-size: 22rpx; color: #FF4444; }
.price-num { font-size: 32rpx; color: #FF4444; font-weight: 700; }
.price-unit { font-size: 20rpx; color: #999; margin-left: 2rpx; }
.add-btn {
	width: 52rpx; height: 52rpx; border-radius: 50%;
	background: #4CAF50; color: #fff;
	display: flex; align-items: center; justify-content: center;
	font-size: 36rpx; font-weight: 300;
}

.empty-box {
	display: flex; flex-direction: column; align-items: center;
	padding: 160rpx 0; color: #999; font-size: 28rpx; gap: 16rpx;
}
.empty-icon { font-size: 80rpx; }
</style>

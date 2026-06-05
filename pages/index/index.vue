<template>
	<view class="home-page">
		<!-- 加载骨架屏 -->
		<skeleton v-if="loading" type="product" :count="3"></skeleton>

		<!-- 页面内容 -->
		<view v-else>
		<!-- 搜索栏 -->
		<view class="search-bar">
			<view class="search-input" @click="goSearch">
				<text class="search-icon">🔍</text>
				<text class="search-placeholder">搜索商品名称</text>
			</view>
		</view>

		<!-- 轮播图-->
		<view class="banner-section">
			<swiper class="banner-swiper" indicator-dots circular autoplay interval="3000">
			<swiper-item v-for="(banner, index) in banners" :key="index" @click="onBannerClick(banner)">
				<view class="banner-item" :style="'background:' + (banner.color || '#4CAF50')">
					<image v-if="banner.localImg" :src="banner.localImg" mode="aspectFill" style="width:100%;height:300rpx;display:block;" />
					<view v-else class="banner-placeholder">
						<text class="banner-placeholder-text">{{ banner.title }}</text>
					</view>
					<!-- 标题始终叠加在图片底部 -->
					<view v-if="banner.localImg && banner.title" class="banner-caption">
						<text class="banner-caption-text">{{ banner.title }}</text>
					</view>
				</view>
			</swiper-item>
			</swiper>
		</view>

		<!-- 分类导航 -->
		<view class="category-section card">
			<view class="category-grid">
				<view class="category-item" v-for="(item, index) in categories" :key="index" @click="goCategory(item)">
					<view class="category-icon" :style="'background:' + item.color">
						<text class="icon-emoji">{{ item.icon }}</text>
					</view>
					<text class="category-name">{{ item.name }}</text>
				</view>
			</view>
		</view>

		<!-- AI 功能入口 -->
		<view class="ai-entry-row">
			<view class="ai-entry-card ai-menu-card" @click="goAiMenu">
				<view class="ai-entry-left">
					<text class="ai-entry-icon">🤖</text>
					<view class="ai-entry-text">
						<text class="ai-entry-title">AI 食材推荐</text>
						<text class="ai-entry-sub">告诉我想做什么菜</text>
					</view>
				</view>
				<text class="ai-entry-arrow">›</text>
			</view>
			<view class="ai-entry-card ai-chat-card" @click="goAiChat">
				<view class="ai-entry-left">
					<text class="ai-entry-icon">💬</text>
					<view class="ai-entry-text">
						<text class="ai-entry-title">AI 智能客服</text>
						<text class="ai-entry-sub">随时解答您的疑问</text>
					</view>
				</view>
				<text class="ai-entry-arrow">›</text>
			</view>
		</view>

		<!-- 商家列表 -->
		<view class="section-title">
			<text class="title-text">🏪 附近商家</text>
		</view>
		<scroll-view class="shop-scroll" scroll-x v-if="shops.length > 0">
			<view class="shop-list">
				<view class="shop-card" v-for="(s, i) in shops" :key="i" @click="goShop(s)">
					<view class="shop-logo-wrap">
						<image v-if="s.logo" :src="getImgUrl(s.logo)" class="shop-logo" mode="aspectFill" />
						<view v-else class="shop-logo-placeholder">
							<text>🏪</text>
						</view>
					</view>
					<text class="shop-name">{{ s.name }}</text>
					<view :class="['shop-status', s.isOpen ? 'open' : 'closed']">
						<text>{{ s.isOpen ? '营业中' : '休息中' }}</text>
					</view>
				</view>
			</view>
		</scroll-view>

		<!-- 精选推荐 -->
		<view v-if="recommendList.length > 0" class="recommend-section">
			<view class="section-header-row">
				<text class="title-text">⭐ 精选推荐</text>
				<text class="see-more" @click="goMore">更多 ›</text>
			</view>
			<scroll-view class="recommend-scroll" scroll-x>
				<view class="recommend-list">
					<view class="recommend-card" v-for="(p, i) in recommendList" :key="i" @click="goDetail(p)">
						<view class="rec-img-wrap" :style="'background:' + p.bgColor">
							<image v-if="p.localImg" :src="p.localImg" class="rec-img" mode="aspectFill" />
							<text v-else class="rec-emoji">{{ p.emoji }}</text>
						</view>
						<text class="rec-name">{{ p.name }}</text>
						<text class="rec-price">¥{{ p.price }}</text>
					</view>
				</view>
			</scroll-view>
		</view>

		<!-- 排序栏 + 标题 -->
		<view class="sort-bar" style="margin-top: 16rpx;">
			<text class="title-text">🛒 全部商品</text>
			<view class="sort-tabs">
				<view :class="['sort-tab', sortBy === 'hot' ? 'active' : '']" @click="changeSort('hot')">热销</view>
				<view :class="['sort-tab', sortBy === 'price' ? 'active' : '']" @click="changeSort('price')">
					价格<text class="sort-arrow">{{ sortBy === 'price' ? (sortOrder === 'asc' ? '↑' : '↓') : '' }}</text>
				</view>
				<view :class="['sort-tab', sortBy === 'sales' ? 'active' : '']" @click="changeSort('sales')">销量</view>
				<view :class="['sort-tab', sortBy === 'new' ? 'active' : '']" @click="changeSort('new')">上新</view>
			</view>
		</view>

		<!-- 商品列表 -->
		<view class="product-list">
		<view class="product-item card" v-for="(product, index) in products" :key="index"
			:class="{ 'product-unavail': !getProductAvail(product).available }"
			@click="goDetail(product)">
			<!-- 不可用蒙层 -->
			<view class="unavail-mask" v-if="!getProductAvail(product).available">
				<view class="unavail-inner">
					<text class="unavail-reason">{{ getProductAvail(product).reason }}</text>
					<text v-if="getProductAvail(product).nextTime" class="unavail-next">{{ getProductAvail(product).nextTime }}</text>
				</view>
			</view>
			<view class="product-img" :style="'background:' + product.bgColor">
				<image v-if="product.localImg" :src="product.localImg" mode="aspectFill" style="width:180rpx;height:180rpx;display:block;" />
				<text v-else class="product-emoji">{{ product.emoji }}</text>
			</view>
			<view class="product-info">
				<view class="product-name-row">
					<text class="product-name">{{ product.name }}</text>
					<text v-if="getListRemainDays(product) !== null && getListRemainDays(product) <= 0" class="list-expire-tag expired-tag">已过期</text>
					<text v-else-if="getListRemainDays(product) !== null && getListRemainDays(product) <= 3" class="list-expire-tag warn-tag">临期</text>
				</view>
				<view class="merchant-tag" v-if="product.merchantName" @click.stop="goShopById(product)">
					<text class="merchant-tag-icon">🏪</text>
					<text class="merchant-tag-name">{{ product.merchantName }}</text>
				</view>
				<text class="product-desc" v-if="product.desc">{{ product.desc }}</text>
				<view class="product-footer">
					<view class="product-price">
						<text class="price-symbol">¥</text>
						<text class="price-num">{{ product.price }}</text>
						<text class="price-unit">/{{ product.unit }}</text>
					</view>
					<!-- 不可用时隐藏加购按钮，显示时段信息 -->
					<view v-if="getProductAvail(product).available" class="add-cart-btn" @click.stop="addToCart(product)">
						<text>+</text>
					</view>
					<text v-else-if="getProductAvail(product).timeRange" class="unavail-time-tip">{{ getProductAvail(product).timeRange }}</text>
				</view>
			</view>
		</view>
	</view>

		<!-- 底部占位 -->
		<view class="bottom-placeholder"></view>
		</view>
	</view>
</template>

<script>
	import Skeleton from '@/components/skeleton/skeleton.vue'
	import { loadImage } from '@/utils/imageLoader.js'
	
	export default {
		components: {
			Skeleton
		},
		data() {
			return {
				loading: true,
				banners: [],
				categories: [],
				shops: [],
				products: [],
				recommendList: [],
				allProducts: [],
				sortBy: 'hot',
				sortOrder: 'desc',
				// 分类颜色映射（与数据库中name对应）
				categoryColors: {
					'蔬菜': '#4CAF50', '水果': '#FF6B6B', '肉禽蛋': '#FF9800',
					'水产': '#2196F3', '粮油': '#FFC107', '乳品': '#9C27B0',
					'零食': '#795548', '饮料': '#00BCD4'
				},
				defaultBgColors: ['#C8E6C9','#FFCDD2','#FFE0B2','#B3E5FC','#FFF9C4','#E1BEE7','#F0F4C3','#B2EBF2']
			}
		},
		onShow() {
			this.loadData()
			this.checkUnread()
		},
		methods: {
			getImgUrl(path) { return this.$api.getImageUrl(path) },
		getListRemainDays(p) {
			if (!p.shelfLife || !p.stockDate) return null
			const expire = new Date(new Date(p.stockDate.replace(/-/g,'/')).getTime() + p.shelfLife * 86400000)
			return Math.ceil((expire - Date.now()) / 86400000)
		},
		// 商品可用性：返回 { available, reason, nextTime }
		getProductAvail(p) {
			if (p.status === 0) return { available: false, reason: '暂时下架' }
			if (p.stock <= 0) return { available: false, reason: '已售罄' }
			if (p.saleStartTime && p.saleEndTime) {
				const now = new Date()
				const hm = now.getHours() * 60 + now.getMinutes()
				const toMin = t => { const parts = t.split(':'); return parseInt(parts[0]) * 60 + parseInt(parts[1]) }
				const start = toMin(p.saleStartTime), end = toMin(p.saleEndTime)
				if (hm < start || hm >= end) {
					const sh = String(Math.floor(start/60)).padStart(2,'0') + ':' + String(start%60).padStart(2,'0')
					const eh = String(Math.floor(end/60)).padStart(2,'0') + ':' + String(end%60).padStart(2,'0')
					const hint = hm < start ? sh + ' 开售' : '明日 ' + sh + ' 开售'
					return { available: false, reason: '不在时段', nextTime: hint, timeRange: sh + '-' + eh }
				}
			}
			return { available: true }
		},
			async checkUnread() {
				const token = uni.getStorageSync('token')
				if (!token) return
				try {
					const res = await this.$api.messageAPI.unread(1)
					const count = res && res.count ? res.count : 0
					const noop = () => {}
					if (count > 0) uni.setTabBarBadge({ index: 3, text: count > 99 ? '99+' : String(count), fail: noop })
					else uni.removeTabBarBadge({ index: 3, fail: noop })
				} catch (e) {}
			},
		_preloadImages() {
			const allItems = [
				...this.products.map(p => ({ obj: p, key: 'image' })),
				...this.banners.map(b => ({ obj: b, key: 'image' })),
				...this.recommendList.map(p => ({ obj: p, key: 'image' }))
			]
			allItems.forEach(({ obj, key }) => {
				const url = this.$api.getImageUrl(obj[key])
				if (!url) return
				loadImage(url).then(localPath => {
					if (localPath) this.$set(obj, 'localImg', localPath)
				}).catch(() => {})
			})
		},
			async loadData() {
				this.loading = true
				try {
				// 并发加载轮播图、分类、商家、热销商品、推荐商品
				const [bannersRes, categoriesRes, shopsRes, productsRes, newRes] = await Promise.all([
				this.$api.bannerAPI.list(),
				this.$api.categoryAPI.list(),
				this.$api.shopAPI.list().catch(() => []),
				this.$api.productAPI.list({ page: 1, size: 200, sortBy: 'sales', sortOrder: 'desc' }),
				this.$api.productAPI.list({ sortBy: 'new', sortOrder: 'desc', page: 1, size: 8 }).catch(() => ({ records: [] }))
			])

					// 轮播图
					this.banners = (bannersRes || []).map(b => ({
						id: b.id,
						title: b.title,
						image: b.image,
						color: b.bgColor || '#4CAF50'
					}))
					if (this.banners.length === 0) {
						this.banners = [
							{ title: '🎉 新鲜直达 优惠多多', color: '#7C4DFF' },
							{ title: '🥬 今日特价 生鲜5折起', color: '#E91E63' },
							{ title: '🚚 30分钟送达 新用户立减', color: '#0288D1' }
						]
					}

					// 分类
					this.categories = (categoriesRes || []).map(c => ({
						id: c.id, name: c.name, icon: c.icon || '🛒',
						color: this.categoryColors[c.name] || '#4CAF50'
					}))

					// 商家列表
					this.shops = (shopsRes || [])

		// 精选推荐（最新上架）
		const newList = (newRes && newRes.records) || newRes || []
		this.recommendList = newList.slice(0, 8).map((p, i) => ({
			id: p.id, name: p.name,
			price: parseFloat(p.price) || 0,
			image: p.image, localImg: '',
			emoji: p.emoji || '🛒',
			bgColor: p.bgColor || this.defaultBgColors[i % 8],
			merchantId: p.merchantId, spec: p.spec || ''
		}))

		// 全部商品（初始按销量排序）
	const allRaw = (productsRes && productsRes.records) ? productsRes.records : (productsRes || [])
	this.allProducts = allRaw.map((p, i) => ({
			id: p.id, name: p.name,
			desc: p.spec || p.description || p.desc || '',
			price: parseFloat(p.price) || 0,
			unit: p.unit || '份',
			image: p.image,
			localImg: '',
			emoji: p.emoji || '🛒',
			bgColor: p.bgColor || this.defaultBgColors[i % 8],
			merchantName: p.merchantName || '',
			merchantId: p.merchantId,
			sales: p.sales || 0,
			createdAt: p.createdAt || '',
			shelfLife: p.shelfLife || null,
			stockDate: p.stockDate || null,
			saleStartTime: p.saleStartTime || null,
			saleEndTime: p.saleEndTime || null,
			status: p.status
		}))
			this.products = [...this.allProducts]
			// 轮播图加 localImg 字段
			this.banners = this.banners.map(b => ({ ...b, localImg: '' }))
			// 预加载图片
			this._preloadImages()
				} catch (e) {
					// 后端未启动时显示空状态
					this.banners = [
						{ title: '🎉 新鲜直达 优惠多多', color: '#7C4DFF' },
						{ title: '🥬 今日特价 生鲜5折起', color: '#E91E63' }
					]
				} finally {
					this.loading = false
				}
			},
	async changeSort(type) {
		if (type === 'price' && this.sortBy === 'price') {
			// 再次点价格：切换升/降序
			this.sortOrder = this.sortOrder === 'asc' ? 'desc' : 'asc'
		} else {
			this.sortBy = type
			this.sortOrder = type === 'price' ? 'asc' : 'desc'
		}
			// 上新：从接口重新拉取所有商品按创建时间排序
			if (type === 'new') {
				try {
					const res = await this.$api.productAPI.list({ sortBy: 'new', sortOrder: 'desc', page: 1, size: 50 })
					const records = res.records || res || []
					this.products = records.map((p, i) => ({
						id: p.id, name: p.name,
						desc: p.spec || p.description || p.desc || '',
						price: parseFloat(p.price) || 0,
						unit: p.unit || '份',
						image: p.image,
						localImg: '',
						emoji: p.emoji || '🛒',
						bgColor: p.bgColor || this.defaultBgColors[i % 8],
						originalPrice: p.originalPrice ? parseFloat(p.originalPrice) : null,
						isHot: p.isHot, isNew: p.isNew,
						merchantName: p.merchantName || '',
						merchantId: p.merchantId,
						sales: p.sales || 0,
						createdAt: p.createdAt || '',
					shelfLife: p.shelfLife || null,
					stockDate: p.stockDate || null,
					saleStartTime: p.saleStartTime || null,
					saleEndTime: p.saleEndTime || null,
					status: p.status
				}))
					this._preloadImages()
				} catch(e) {}
				return
			}
		let list = [...this.allProducts]
		if (type === 'hot') {
			// 热销标记的排前面，再按销量降序
			list.sort((a, b) => {
				if ((b.isHot || 0) !== (a.isHot || 0)) return (b.isHot || 0) - (a.isHot || 0)
				return b.sales - a.sales
			})
		} else if (type === 'price') {
			list.sort((a, b) => this.sortOrder === 'asc' ? a.price - b.price : b.price - a.price)
		} else if (type === 'sales') {
			list.sort((a, b) => b.sales - a.sales)
		}
		this.products = list
		},
	onBannerClick(banner) {
			if (banner.linkUrl && banner.linkUrl.startsWith('/')) {
				uni.navigateTo({ url: banner.linkUrl })
			}
		},
		goAiMenu() {
			uni.navigateTo({ url: '/pages/ai-menu/index' })
		},
		goAiChat() {
			uni.navigateTo({ url: '/pages/service/chat' })
		},
		goSearch() {
			uni.navigateTo({ url: '/pages/search/search' })
		},
			goCategory(item) {
				// tabBar 页面只能用 switchTab，不支持传参，用本地存储传递选中分类
				uni.setStorageSync('_jumpCategoryName', item.name)
				uni.switchTab({ url: '/pages/category/category' })
			},
			goMore() {
				uni.switchTab({ url: '/pages/category/category' })
			},
			goShop(shop) {
				uni.navigateTo({
					url: '/pages/shop/index?id=' + shop.id + '&name=' + encodeURIComponent(shop.name) +
						'&shopInfo=' + encodeURIComponent(JSON.stringify({ name: shop.name, logo: shop.logo, description: shop.description, isOpen: shop.isOpen, totalOrders: shop.totalOrders }))
				})
			},
			goShopById(product) {
				if (!product.merchantId) return
				uni.navigateTo({
					url: '/pages/shop/index?id=' + product.merchantId + '&name=' + encodeURIComponent(product.merchantName || '商家')
				})
			},
			goDetail(product) {
				uni.navigateTo({ url: '/pages/product/detail?id=' + product.id })
			},
			async addToCart(product) {
				const token = uni.getStorageSync('token')
				if (!token) {
					uni.showModal({
						title: '提示', content: '请先登录',
						success: (res) => {
							if (res.confirm) uni.navigateTo({ url: '/pages/login/login' })
						}
					})
					return
				}
				try {
					await this.$api.cartAPI.add({ productId: product.id, quantity: 1 })
					uni.showToast({ title: '已加入购物车', icon: 'success' })
				} catch (e) {}
			}
		}
	}
</script>

<style lang="scss" scoped>
	.home-page {
		min-height: 100vh;
		background: #f4f6f9;
	}

/* 搜索栏 */
	.search-bar {
		background: linear-gradient(to bottom, #4CAF50, #2e7d32);
		padding: 20rpx 28rpx 24rpx;
		position: sticky;
		top: 0;
		z-index: 10;
	}

	.search-input {
		background: rgba(255,255,255,0.92);
		height: 72rpx;
		border-radius: 36rpx;
		display: flex;
		align-items: center;
		padding: 0 30rpx;
	}

	.search-icon {
		margin-right: 12rpx;
		font-size: 30rpx;
	}

	.search-placeholder {
		color: #aaa;
		font-size: 28rpx;
	}

	/* 轮播图*/
	.banner-section {
		margin: 20rpx 20rpx 0;
	}

	.banner-swiper {
		height: 300rpx;
		border-radius: 20rpx;
		overflow: hidden;
	}

	.banner-item {
		width: 100%;
		height: 100%;
		display: flex;
		align-items: center;
		justify-content: center;
		position: relative;
	}

	.banner-text {
		color: #fff;
		font-size: 36rpx;
		font-weight: 700;
		text-shadow: 0 2rpx 8rpx rgba(0,0,0,0.2);
	}

	.banner-placeholder {
		width: 100%; height: 300rpx;
		display: flex; align-items: center; justify-content: center;
	}
	.banner-placeholder-text {
		color: #fff; font-size: 36rpx; font-weight: 700;
		text-shadow: 0 2rpx 8rpx rgba(0,0,0,0.2);
	}

	/* 标题叠加层 */
	.banner-caption {
		position: absolute; bottom: 0; left: 0; right: 0;
		padding: 16rpx 24rpx;
		background: linear-gradient(to top, rgba(0,0,0,0.5) 0%, transparent 100%);
	}
	.banner-caption-text {
		color: #fff; font-size: 28rpx; font-weight: 600;
		text-shadow: 0 1rpx 4rpx rgba(0,0,0,0.4);
	}

	/* 分类导航 */
	/* AI 功能入口 */
	.ai-entry-row {
		display: flex;
		gap: 16rpx;
		margin: 20rpx 20rpx 0;
	}
	.ai-entry-card {
		flex: 1;
		border-radius: 20rpx;
		padding: 22rpx 20rpx;
		display: flex;
		align-items: center;
		justify-content: space-between;
		box-shadow: 0 4rpx 14rpx rgba(0,0,0,0.08);
	}
	.ai-menu-card { background: linear-gradient(135deg, #667eea, #764ba2); }
	.ai-chat-card { background: linear-gradient(135deg, #43A047, #66BB6A); }
	.ai-entry-left { display: flex; align-items: center; gap: 12rpx; }
	.ai-entry-icon { font-size: 40rpx; }
	.ai-entry-text { display: flex; flex-direction: column; gap: 4rpx; }
	.ai-entry-title { font-size: 26rpx; font-weight: 700; color: #fff; }
	.ai-entry-sub { font-size: 20rpx; color: rgba(255,255,255,0.85); }
	.ai-entry-arrow { font-size: 36rpx; color: rgba(255,255,255,0.7); font-weight: 300; }

	.category-section {
		margin: 20rpx 20rpx 0;
		padding: 24rpx 16rpx;
		border-radius: 20rpx;
		box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.05);
	}

	.category-grid {
		display: grid;
		grid-template-columns: repeat(4, 1fr);
		gap: 24rpx;
	}

	.category-item {
		display: flex;
		flex-direction: column;
		align-items: center;
	}

	.category-icon {
		width: 96rpx;
		height: 96rpx;
		border-radius: 24rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		margin-bottom: 12rpx;
		box-shadow: 0 4rpx 12rpx rgba(0,0,0,0.08);
	}

	.icon-emoji {
		font-size: 46rpx;
	}

	.category-name {
		font-size: 24rpx;
		color: #555;
		font-weight: 500;
	}

	/* 区块标题 */
	.section-title {
		padding: 28rpx 28rpx 16rpx;
		display: flex;
		justify-content: space-between;
		align-items: center;
	}

	.title-text {
		font-size: 32rpx;
		font-weight: 700;
		color: #1a1a1a;
	}

	.more-text {
		font-size: 24rpx;
		color: #4CAF50;
		font-weight: 500;
	}

	/* 精选推荐 */
	.recommend-section { margin-top: 20rpx; }
	.section-header-row {
		display: flex; justify-content: space-between; align-items: center;
		padding: 0 24rpx 12rpx;
	}
	.see-more { font-size: 24rpx; color: #4CAF50; }
	.recommend-scroll { white-space: nowrap; }
	.recommend-list { display: inline-flex; gap: 16rpx; padding: 0 24rpx 16rpx; }
	.recommend-card {
		display: inline-flex; flex-direction: column; align-items: center;
		background: #fff; border-radius: 16rpx; padding: 16rpx 16rpx 12rpx;
		width: 180rpx; flex-shrink: 0;
		box-shadow: 0 2rpx 10rpx rgba(0,0,0,0.06);
	}
	.rec-img-wrap {
		width: 140rpx; height: 140rpx; border-radius: 12rpx;
		display: flex; align-items: center; justify-content: center;
		overflow: hidden; margin-bottom: 10rpx;
	}
	.rec-img  { width: 100%; height: 100%; }
	.rec-emoji { font-size: 56rpx; }
	.rec-name { font-size: 22rpx; color: #333; text-align: center; width: 100%; overflow: hidden; white-space: nowrap; text-overflow: ellipsis; }
	.rec-price { font-size: 26rpx; color: #E53935; font-weight: 600; margin-top: 6rpx; }

	/* 排序栏 */
	.sort-bar {
		padding: 20rpx 24rpx 12rpx;
		display: flex;
		justify-content: space-between;
		align-items: center;
		background: #fff;
		margin-bottom: 2rpx;
	}
	.sort-tabs { display: flex; gap: 0; background: #f5f7fa; border-radius: 30rpx; padding: 4rpx; }
	.sort-tab {
		padding: 10rpx 22rpx; border-radius: 26rpx;
		font-size: 24rpx; color: #888;
	}
	.sort-tab.active { background: #4CAF50; color: #fff; font-weight: 700; }
	.sort-arrow { font-size: 20rpx; margin-left: 2rpx; }

	/* 商品列表 */
	.product-list {
		padding: 0 20rpx 20rpx;
	}

	.product-item {
		display: flex;
		padding: 24rpx;
		margin-bottom: 16rpx;
		border-radius: 20rpx;
		box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.05);
	}

	.product-img {
		width: 180rpx;
		height: 180rpx;
		border-radius: 16rpx;
		flex-shrink: 0;
		display: flex;
		align-items: center;
		justify-content: center;
		margin-right: 24rpx;
		overflow: hidden;
	}

	.product-emoji {
		font-size: 80rpx;
	}

	.product-info {
		flex: 1;
		display: flex;
		flex-direction: column;
		justify-content: space-between;
	}

	.product-name-row {
		display: flex;
		align-items: flex-start;
		margin-bottom: 6rpx;
		gap: 8rpx;
	}
/* 商品不可用蒙层 */
.product-unavail { opacity: 0.78; position: relative; overflow: hidden; }
.unavail-mask {
	position: absolute; z-index: 10; inset: 0;
	background: rgba(0,0,0,0.38);
	display: flex; align-items: center; justify-content: flex-start;
	padding-left: 28rpx;
	border-radius: 18rpx;
}
.unavail-inner { display: flex; flex-direction: column; }
.unavail-reason {
	font-size: 26rpx; font-weight: bold; color: #fff;
	background: rgba(0,0,0,0.55); border-radius: 8rpx;
	padding: 4rpx 16rpx;
}
.unavail-next {
	font-size: 20rpx; color: #ffe082;
	margin-top: 6rpx;
	background: rgba(0,0,0,0.40); border-radius: 6rpx;
	padding: 2rpx 10rpx;
}
.unavail-time-tip {
	font-size: 20rpx; color: #999;
}
.list-expire-tag {
	flex-shrink: 0;
	font-size: 18rpx;
		font-weight: 700;
		padding: 2rpx 10rpx;
		border-radius: 16rpx;
		margin-top: 4rpx;
	}
	.warn-tag { background: #fff0ee; color: #f44336; }
	.expired-tag { background: #f5f5f5; color: #bbb; }

	.product-name {
		font-size: 30rpx;
		font-weight: 700;
		color: #1a1a1a;
		line-height: 1.3;
		flex: 1;
	}

	.merchant-tag {
		display: inline-flex;
		align-items: center;
		gap: 6rpx;
		background: #f0f9ff;
		border: 1rpx solid #d0eaff;
		border-radius: 8rpx;
		padding: 4rpx 12rpx;
		margin-bottom: 8rpx;
	}
	.merchant-tag-icon { font-size: 20rpx; }
	.merchant-tag-name { font-size: 20rpx; color: #1976D2; font-weight: 600; }

	.product-desc {
		font-size: 22rpx;
		color: #bbb;
		margin-bottom: 10rpx;
		background: #f7f8fa;
		padding: 4rpx 12rpx;
		border-radius: 6rpx;
		display: inline-block;
	}

	.product-footer {
		display: flex;
		justify-content: space-between;
		align-items: center;
	}

	.product-price {
		color: #f5433d;
		display: flex;
		align-items: baseline;
	}

	.price-symbol {
		font-size: 24rpx;
		font-weight: 700;
	}

	.price-num {
		font-size: 38rpx;
		font-weight: 800;
	}

	.price-unit {
		font-size: 22rpx;
		margin-left: 4rpx;
		color: #f5433d;
		opacity: 0.7;
	}

	.banner-image {
		width: 100%;
		height: 100%;
	}

	.product-real-img {
		width: 100%;
		height: 100%;
		border-radius: 16rpx;
	}

	.add-cart-btn {
		width: 64rpx;
		height: 64rpx;
		background: linear-gradient(135deg, #4CAF50, #43A047);
		border-radius: 50%;
		display: flex;
		align-items: center;
		justify-content: center;
		color: #fff;
		font-size: 38rpx;
		box-shadow: 0 4rpx 12rpx rgba(76,175,80,0.35);
	}

	/* 商家列表 */
	.shop-scroll {
		margin: 0 20rpx 4rpx;
	}
	.shop-list {
		display: flex;
		flex-direction: row;
		padding: 4rpx 0 16rpx;
		gap: 20rpx;
		white-space: nowrap;
	}
	.shop-card {
		display: inline-flex;
		flex-direction: column;
		align-items: center;
		background: #fff;
		border-radius: 20rpx;
		padding: 24rpx 24rpx 20rpx;
		gap: 10rpx;
		box-shadow: 0 4rpx 16rpx rgba(0,0,0,0.07);
		min-width: 170rpx;
		flex-shrink: 0;
	}
	.shop-logo-wrap {
		width: 104rpx;
		height: 104rpx;
		border-radius: 16rpx;
		overflow: hidden;
	}
	.shop-logo {
		width: 100%;
		height: 100%;
	}
	.shop-logo-placeholder {
		width: 100%;
		height: 100%;
		background: linear-gradient(135deg, #e8f5e9, #f1f8e9);
		display: flex;
		align-items: center;
		justify-content: center;
		font-size: 52rpx;
	}
	.shop-name {
		font-size: 24rpx;
		color: #1a1a1a;
		font-weight: 700;
		text-align: center;
		max-width: 144rpx;
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
	}
	.shop-status {
		font-size: 20rpx;
		padding: 4rpx 14rpx;
		border-radius: 20rpx;
		font-weight: 600;
	}
	.shop-status.open {
		background: #edfaf0;
		color: #4CAF50;
	}
	.shop-status.closed {
		background: #f5f5f5;
		color: #bbb;
	}

	/* 底部占位 */
	.bottom-placeholder {
		height: 20rpx;
	}
</style>

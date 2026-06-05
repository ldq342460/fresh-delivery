<template>
	<view class="category-page">
	<!-- 排序栏 -->
		<view class="sort-bar">
			<view
				v-for="(s, i) in sortOptions" :key="i"
				:class="['sort-item', sortBy === s.value ? 'active' : '']"
				@click="changeSort(s.value)"
			>
				<text>{{ s.label }}</text>
				<text class="sort-arrow" v-if="sortBy === s.value">{{ sortOrder === 'asc' ? '↑' : '↓' }}</text>
			</view>
		</view>

		<view class="page-container">
			<!-- 左侧分类 -->
			<view class="left-nav">
				<view 
					class="nav-item" 
					v-for="(item, index) in categories" 
					:key="index"
					:class="{active: currentIndex === index}"
					@click="switchCategory(index)"
				>
					<text class="nav-emoji">{{ item.icon }}</text>
					<text class="nav-name">{{ item.name }}</text>
				</view>
			</view>

			<!-- 右侧商品列表 -->
			<scroll-view class="right-content" scroll-y>
				<!-- 空状态-->
				<view class="empty-state" v-if="currentProducts.length === 0">
					<text class="empty-icon">📦</text>
					<text class="empty-text">该分类暂无商品</text>
				</view>

		<view class="product-grid" v-else>
			<view class="product-item" v-for="(product, index) in currentProducts" :key="index"
				:class="{ 'product-unavail': !getProductAvail(product).available }"
				@click="goDetail(product)">
				<!-- 不可用蒙层 -->
				<view class="unavail-mask" v-if="!getProductAvail(product).available">
					<text class="unavail-reason">{{ getProductAvail(product).reason }}</text>
					<text v-if="getProductAvail(product).nextTime" class="unavail-next">{{ getProductAvail(product).nextTime }}</text>
				</view>
				<view class="product-img" :style="'background:' + product.bgColor">
					<image v-if="product.localImg" :src="product.localImg" mode="aspectFill" style="width:100%;height:240rpx;display:block;" />
					<text v-else class="product-emoji">{{ product.emoji }}</text>
				</view>
				<text class="product-name">{{ product.name }}</text>
				<view class="product-bottom">
					<text class="product-price">¥{{ product.price }}</text>
					<view v-if="getProductAvail(product).available" class="add-btn" @click.stop="addToCart(product)">
						<text>+</text>
					</view>
				</view>
			</view>
		</view>
			</scroll-view>
		</view>
	</view>
</template>

<script>
	import { loadImage } from '@/utils/imageLoader.js'
	export default {
		data() {
			return {
			currentIndex: 0,
			categories: [],
				sortBy: 'sales',
				sortOrder: 'desc',
				sortOptions: [
					{ label: '综合', value: 'sales' },
					{ label: '价格', value: 'price' },
					{ label: '上新', value: 'new' }
				]
			}
		},
		computed: {
			currentProducts() {
				if (!this.categories.length) return []
				const list = [...(this.categories[this.currentIndex].products || [])]
				if (this.sortBy === 'price') {
					list.sort((a, b) => this.sortOrder === 'asc' ? a.price - b.price : b.price - a.price)
				} else if (this.sortBy === 'new') {
					list.sort((a, b) => this.sortOrder === 'asc' ? a.id - b.id : b.id - a.id)
				} else {
					list.sort((a, b) => this.sortOrder === 'asc' ? a.sales - b.sales : b.sales - a.sales)
				}
				return list
			}
		},
		onLoad(options) {},
		onShow() {
			// 读取首页传来的目标分类（switchTab 无法传参，用本地存储）
			const jumpName = uni.getStorageSync('_jumpCategoryName')
			if (jumpName) {
				uni.removeStorageSync('_jumpCategoryName')
				this._initName = jumpName
			}
			this.loadData()
		},
		methods: {
		getImgUrl(path) { return this.$api.getImageUrl(path) },
		async loadData() {
			try {
				const [cats, products] = await Promise.all([
					this.$api.categoryAPI.list(),
					this.$api.productAPI.list({ page: 1, size: 200 })
				])
				const productList = (products.records || products || [])
				this.categories = (cats || []).map(cat => ({
					...cat,
					products: productList
					.filter(p => p.categoryId === cat.id || p.category_id === cat.id)
					.map(p => ({
						id: p.id,
						name: p.name,
						price: parseFloat(p.price) || 0,
						originalPrice: p.originalPrice,
						sales: p.sales || 0,
						stock: p.stock || 0,
						spec: p.spec,
						image: p.image || '',
						localImg: '',
						emoji: cat.icon || '🛒',
						bgColor: cat.color ? (cat.color + '33') : '#F5F5F5',
						status: p.status,
						saleStartTime: p.saleStartTime || null,
						saleEndTime: p.saleEndTime || null,
						merchantId: p.merchantId,
						merchantName: p.merchantName || ''
					}))
				}))
				if (this._initName) {
					const idx = this.categories.findIndex(c => c.name === this._initName)
					if (idx !== -1) this.currentIndex = idx
					this._initName = null
				}
				// 预加载图片：下载到本地临时路径后写回，避开 HTTP 限制
				this._preloadImages()
			} catch (e) { console.error('加载分类失败', e) }
		},
	_preloadImages() {
		for (const cat of this.categories) {
			for (const product of cat.products) {
				const url = this.$api.getImageUrl(product.image)
				if (!url) continue
				loadImage(url).then(localPath => {
					if (localPath) this.$set(product, 'localImg', localPath)
				}).catch(() => {})
			}
		}
	},
	getProductAvail(p) {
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
		changeSort(value) {
				if (this.sortBy === value) {
					this.sortOrder = this.sortOrder === 'desc' ? 'asc' : 'desc'
				} else {
					this.sortBy = value
					this.sortOrder = value === 'price' ? 'asc' : 'desc'
				}
			},
			switchCategory(index) {
				this.currentIndex = index
			},
		goDetail(product) {
			uni.navigateTo({ url: '/pages/product/detail?id=' + product.id })
		},
		async addToCart(product) {
				const token = uni.getStorageSync('token')
				if (!token) return uni.navigateTo({ url: '/pages/login/login' })
				try {
					await this.$api.cartAPI.add({ productId: product.id, quantity: 1 })
					uni.showToast({ title: '已加入购物车', icon: 'success' })
				} catch(e) {}
			}
		}
	}
</script>

<style lang="scss" scoped>
	.category-page {
		height: 100vh;
		background: #F5F5F5;
		display: flex;
		flex-direction: column;
	}

/* 排序栏 */
	.sort-bar {
		display: flex;
		background: #fff;
		border-bottom: 1rpx solid #f0f0f0;
		height: 80rpx;
	}
	.sort-item {
		flex: 1;
		display: flex;
		align-items: center;
		justify-content: center;
		gap: 4rpx;
		font-size: 26rpx;
		color: #666;
		&.active { color: #4CAF50; font-weight: 600; }
	}
	.sort-arrow { font-size: 22rpx; }

	.page-container {
		display: flex;
		flex: 1;
		min-height: 0;
		overflow: hidden;
	}

	/* 左侧导航 */
	.left-nav {
		width: 180rpx;
		height: 100%;
		background: #fff;
		overflow-y: auto;
		flex-shrink: 0;
	}

	.nav-item {
		padding: 30rpx 0;
		display: flex;
		flex-direction: column;
		align-items: center;
		background: #fff;
		border-left: 6rpx solid transparent;
		
		&.active {
			background: #F5F5F5;
			border-left-color: #4CAF50;
			
			.nav-name {
				color: #4CAF50;
				font-weight: 600;
			}
		}
	}

	.nav-emoji {
		font-size: 40rpx;
		margin-bottom: 10rpx;
	}

	.nav-name {
		font-size: 24rpx;
		color: #333;
	}

	/* 右侧内容：flex:1 撑满剩余宽度，height:100% 让 scroll-view 可滚动 */
	.right-content {
		flex: 1;
		height: 100%;
	}

	.product-grid {
		display: grid;
		grid-template-columns: repeat(2, 1fr);
		gap: 20rpx;
		padding: 20rpx;
	}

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
	.product-item {
		background: #fff;
		border-radius: 16rpx;
		padding: 20rpx;
		display: flex;
		flex-direction: column;
	}

	.product-img {
		width: 100%;
		height: 240rpx;
		border-radius: 12rpx;
		overflow: hidden;
		display: flex;
		align-items: center;
		justify-content: center;
		margin-bottom: 15rpx;
	}

	.product-emoji {
		font-size: 80rpx;
	}

	.product-name {
		font-size: 28rpx;
		color: #333;
		margin-bottom: 15rpx;
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
	}

	.product-bottom {
		display: flex;
		justify-content: space-between;
		align-items: center;
	}

	.product-price {
		color: #FF4444;
		font-size: 32rpx;
		font-weight: 600;
	}

	.add-btn {
		width: 50rpx;
		height: 50rpx;
		background: #4CAF50;
		border-radius: 50%;
		display: flex;
		align-items: center;
		justify-content: center;
		color: #fff;
		font-size: 32rpx;
	}

	/* 空状态*/
	.empty-state {
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		padding-top: 200rpx;
	}

	.empty-icon {
		font-size: 120rpx;
		margin-bottom: 30rpx;
	}

	.empty-text {
		font-size: 28rpx;
		color: #999;
	}
</style>


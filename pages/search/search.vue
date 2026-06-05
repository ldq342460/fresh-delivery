<template>
	<view class="search-page">
	<!-- 搜索栏 -->
		<view class="search-header" :style="'padding-top: ' + (statusBarHeight + 10) + 'px'">
			<view class="search-box">
				<text class="search-icon">🔍</text>
				<input 
					class="search-input" 
					v-model="keyword" 
					placeholder="搜索商品名称"
					confirm-type="search"
					@confirm="onSearch"
					@input="onInput"
					focus
				/>
				<text class="clear-btn" v-if="keyword" @click="clearKeyword">✓</text>
			</view>
			<text class="cancel-btn" @click="goBack">取消</text>
		</view>

		<!-- 搜索历史 -->
		<view class="search-history" v-if="!keyword && historyList.length > 0">
			<view class="history-header">
				<text class="history-title">搜索历史</text>
				<text class="clear-history" @click="clearHistory">🗑️ 清空</text>
			</view>
			<view class="history-tags">
				<view 
					class="history-tag" 
					v-for="(item, index) in historyList" 
					:key="index"
					@click="searchHistory(item)"
				>
					<text>{{ item }}</text>
				</view>
			</view>
		</view>

		<!-- 热门搜索 -->
		<view class="hot-search" v-if="!keyword">
			<view class="hot-header">
				<text class="hot-title">🔥 热门搜索</text>
			</view>
			<view class="hot-tags">
				<view 
					class="hot-tag" 
					v-for="(item, index) in hotList" 
					:key="index"
					@click="searchHot(item)"
				>
					<text>{{ item }}</text>
				</view>
			</view>
		</view>

	<!-- 分类筛选条（有搜索词时显示） -->
	<scroll-view v-if="keyword" class="cat-filter-bar" scroll-x>
		<view class="cat-filter-list">
			<view
				:class="['cat-filter-item', selectedCatId === null ? 'active' : '']"
				@click="selectCat(null)"
			>全部</view>
			<view
				v-for="(c, i) in categories" :key="i"
				:class="['cat-filter-item', selectedCatId === c.id ? 'active' : '']"
				@click="selectCat(c.id)"
			>{{ c.icon || '' }}{{ c.name }}</view>
		</view>
	</scroll-view>

	<!-- 搜索结果 -->
	<view class="search-result" v-if="keyword && searched">
		<!-- 排序栏 -->
			<view class="sort-bar">
				<view v-for="(s, i) in sortOptions" :key="i"
					:class="['sort-item', sortBy === s.value ? 'active' : '']"
					@click="changeSort(s.value)">
					<text>{{ s.label }}</text>
				<text class="sort-arrow" v-if="sortBy === s.value">{{ sortOrder === 'asc' ? '↑' : '↓' }}</text>
				</view>
			</view>
			<view class="result-header">
				<text class="result-count">找到 {{ resultList.length }} 个商品</text>
			</view>

			<!-- 商品列表 -->
			<view class="product-list" v-if="resultList.length > 0">
				<view 
					class="product-item" 
					v-for="(product, index) in sortedResults" 
					:key="index"
					@click="goDetail(product)"
				>
				<view class="product-img" :style="'background:' + product.bgColor">
					<image v-if="product.localImg" :src="product.localImg" mode="aspectFit" style="width:160rpx;height:160rpx;border-radius:12rpx;display:block;" />
					<text v-else class="product-emoji">{{ product.emoji }}</text>
				</view>
				<view class="product-info">
					<text class="product-name">{{ product.name }}</text>
					<view class="merchant-tag" v-if="product.merchantName" @click.stop="goShopById(product)">
						<text class="merchant-tag-icon">🏪</text>
						<text class="merchant-tag-name">{{ product.merchantName }}</text>
					</view>
					<text class="product-desc" v-if="product.desc">{{ product.desc }}</text>
					<view class="product-footer">
						<text class="product-price">¥{{ product.price }}</text>
						<view class="add-btn" @click.stop="addToCart(product)">+</view>
					</view>
				</view>
				</view>
			</view>

			<!-- 空状态-->
			<view class="empty-result" v-else>
				<text class="empty-icon">🔍</text>
				<text class="empty-text">没有找到相关商品</text>
				<text class="empty-tip">换个关键词试试吧</text>
			</view>
		</view>

		<!-- 搜索建议 -->
		<view class="search-suggest" v-if="keyword && !searched && suggestList.length > 0">
			<view 
				class="suggest-item" 
				v-for="(item, index) in suggestList" 
				:key="index"
				@click="searchSuggest(item)"
			>
				<text class="suggest-icon">🔍</text>
				<text class="suggest-text">{{ item }}</text>
			</view>
		</view>
	</view>
</template>

<script>
	import { loadImage } from '@/utils/imageLoader.js'
	export default {
		data() {
		return {
			keyword: '',
			searched: false,
			historyList: [],
			statusBarHeight: 0,
			hotList: ['蔬菜', '水果', '肉', '海鲜', '有机', '特价', '鱼', '蛋'],
			resultList: [],
			suggestList: [],
			categories: [],
			selectedCatId: null,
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
			sortedResults() {
				const list = [...this.resultList]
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
	onLoad() {
		this.statusBarHeight = uni.getSystemInfoSync().statusBarHeight || 0
		this.loadHistory()
		this.loadCategories()
	},
		methods: {
			getImgUrl(path) { return this.$api.getImageUrl(path) },
		async loadCategories() {
			try {
				const res = await this.$api.categoryAPI.list()
				this.categories = Array.isArray(res) ? res : (res.records || res.list || [])
			} catch (e) {}
		},
		selectCat(id) {
			this.selectedCatId = id
			if (this.keyword) this.search(this.keyword)
		},
		_preloadImages(list) {
			;(list || []).forEach(product => {
				const url = this.$api.getImageUrl(product.image)
				if (!url) return
				loadImage(url).then(localPath => {
					if (localPath) this.$set(product, 'localImg', localPath)
				}).catch(() => {})
			})
		},
			// 加载搜索历史
			loadHistory() {
				const history = uni.getStorageSync('searchHistory') || []
				this.historyList = history
			},
			// 保存搜索历史
			saveHistory(keyword) {
				if (!keyword) return
				
				let history = uni.getStorageSync('searchHistory') || []
				// 去重
				history = history.filter(item => item !== keyword)
				// 添加到最前面
				history.unshift(keyword)
				// 最多保存10条
				if (history.length > 10) {
					history = history.slice(0, 10)
				}
				
				uni.setStorageSync('searchHistory', history)
				this.historyList = history
			},
			// 清空关键词
			clearKeyword() {
				this.keyword = ''
				this.searched = false
				this.resultList = []
			},
			// 清空历史
			clearHistory() {
				uni.showModal({
					title: '提示',
					content: '确认清空搜索历史？',
					success: (res) => {
						if (res.confirm) {
							uni.removeStorageSync('searchHistory')
							this.historyList = []
							uni.showToast({
						title: '已清空',
								icon: 'success'
							})
						}
					}
				})
			},
			// 输入时的建议
			onInput() {
				if (!this.keyword) {
					this.suggestList = []
					this.searched = false
				}
			},
			changeSort(value) {
				if (this.sortBy === value) {
					this.sortOrder = this.sortOrder === 'desc' ? 'asc' : 'desc'
				} else {
					this.sortBy = value
					this.sortOrder = value === 'price' ? 'asc' : 'desc'
				}
			},
			// 搜索
			onSearch() {
				if (!this.keyword.trim()) {
					uni.showToast({ title: '请输入搜索关键词', icon: 'none' })
					return
				}
				this.search(this.keyword)
			},
			// 执行搜索（调用真实后端）
			async search(keyword) {
				this.keyword = keyword
				this.searched = true
				this.suggestList = []
				this.saveHistory(keyword)
				const bgColors = ['#C8E6C9','#FFCDD2','#FFE0B2','#B3E5FC','#FFF9C4','#E1BEE7','#F0F4C3','#B2EBF2']
				try {
					const params = { keyword, page: 1, size: 50 }
				if (this.selectedCatId) params.categoryId = this.selectedCatId
				const res = await this.$api.productAPI.search(params)
				const list = res.records || res || []
			this.resultList = list.map((p, i) => ({
				id: p.id,
				name: p.name,
				desc: p.spec || p.description || '',
				price: parseFloat(p.price) || 0,
				sales: p.sales || 0,
				image: p.image || '',
				localImg: '',
				emoji: '🛒',
				bgColor: bgColors[i % bgColors.length],
				merchantName: p.merchantName || '',
				merchantId: p.merchantId,
				categoryId: p.categoryId
			}))
			this._preloadImages(this.resultList)
				} catch (e) {
					this.resultList = []
				}
			},
			// 点击历史记录
			searchHistory(keyword) {
				this.search(keyword)
			},
			// 点击热门搜索
			searchHot(keyword) {
				this.search(keyword)
			},
			// 点击搜索建议
			searchSuggest(keyword) {
				this.search(keyword)
			},
			// 高亮关键词
			highlightKeyword(text) {
				// 简单实现，实际可以用 rich-text 组件
				return text
			},
			// 查看详情
			goDetail(product) {
				uni.navigateTo({
					url: '/pages/product/detail?id=' + product.id
				})
			},
			goShopById(product) {
				if (!product.merchantId) return
				uni.navigateTo({
					url: '/pages/shop/index?id=' + product.merchantId + '&name=' + encodeURIComponent(product.merchantName || '商家')
				})
			},
			// 加入购物车
			addToCart(product) {
				uni.showToast({
					title: '已加入购物车',
					icon: 'success'
				})
			},
			// 返回
			goBack() {
				uni.navigateBack()
			}
		}
	}
</script>

<style lang="scss" scoped>
	.search-page {
		min-height: 100vh;
		background: #F5F5F5;
	}

/* 搜索栏 */
	.search-header {
		background: #fff;
		padding: 20rpx 30rpx;
		display: flex;
		align-items: center;
		gap: 20rpx;
		position: sticky;
		top: 0;
		z-index: 100;
	}

	.search-box {
		flex: 1;
		background: #F5F5F5;
		height: 70rpx;
		border-radius: 35rpx;
		display: flex;
		align-items: center;
		padding: 0 30rpx;
	}

	.search-icon {
		font-size: 32rpx;
		margin-right: 15rpx;
	}

	.search-input {
		flex: 1;
		font-size: 28rpx;
	}

	.clear-btn {
		width: 36rpx;
		height: 36rpx;
		background: #ccc;
		border-radius: 50%;
		display: flex;
		align-items: center;
		justify-content: center;
		color: #fff;
		font-size: 20rpx;
	}

	.cancel-btn {
		font-size: 28rpx;
		color: #666;
	}

	/* 搜索历史 */
	.search-history {
		background: #fff;
		margin: 20rpx;
		padding: 30rpx;
		border-radius: 16rpx;
	}

	.history-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 20rpx;
	}

	.history-title {
		font-size: 30rpx;
		font-weight: 600;
		color: #333;
	}

	.clear-history {
		font-size: 24rpx;
		color: #999;
	}

	.history-tags {
		display: flex;
		flex-wrap: wrap;
		gap: 20rpx;
	}

	.history-tag {
		background: #F5F5F5;
		padding: 12rpx 30rpx;
		border-radius: 30rpx;
		font-size: 26rpx;
		color: #666;
	}

	/* 热门搜索 */
	.hot-search {
		background: #fff;
		margin: 20rpx;
		padding: 30rpx;
		border-radius: 16rpx;
	}

	.hot-header {
		margin-bottom: 20rpx;
	}

	.hot-title {
		font-size: 30rpx;
		font-weight: 600;
		color: #333;
	}

	.hot-tags {
		display: flex;
		flex-wrap: wrap;
		gap: 20rpx;
	}

	.hot-tag {
		background: linear-gradient(135deg, #FFE5E5, #FFF0F0);
		padding: 12rpx 30rpx;
		border-radius: 30rpx;
		font-size: 26rpx;
		color: #FF4444;
	}

	/* 搜索建议 */
	.search-suggest {
		background: #fff;
	}

	.suggest-item {
		padding: 30rpx;
		display: flex;
		align-items: center;
		border-bottom: 1rpx solid #F5F5F5;
	}

	.suggest-icon {
		font-size: 32rpx;
		margin-right: 20rpx;
	}

	.suggest-text {
		font-size: 28rpx;
		color: #333;
	}

	/* 分类筛选条 */
	.cat-filter-bar {
		background: #fff;
		white-space: nowrap;
		border-bottom: 1rpx solid #F0F0F0;
	}
	.cat-filter-list {
		display: inline-flex;
		padding: 16rpx 20rpx;
		gap: 16rpx;
	}
	.cat-filter-item {
		display: inline-block;
		padding: 10rpx 24rpx;
		border-radius: 30rpx;
		font-size: 24rpx;
		color: #666;
		background: #F5F5F5;
		white-space: nowrap;
		flex-shrink: 0;
	}
	.cat-filter-item.active {
		background: #4CAF50;
		color: #fff;
	}

	/* 搜索结果 */
	.search-result {
		padding: 20rpx;
	}

	.sort-bar {
		display: flex;
		background: #fff;
		border-bottom: 1rpx solid #f0f0f0;
		margin-bottom: 2rpx;
	}
	.sort-item {
		flex: 1;
		display: flex;
		align-items: center;
		justify-content: center;
		gap: 4rpx;
		padding: 20rpx 0;
		font-size: 26rpx;
		color: #666;
		&.active { color: #4CAF50; font-weight: 600; }
	}
	.sort-arrow { font-size: 22rpx; }

	.result-header {
		margin-bottom: 20rpx;
	}

	.result-count {
		font-size: 26rpx;
		color: #999;
	}

	/* 商品列表 */
	.product-list {
		display: flex;
		flex-direction: column;
		gap: 20rpx;
	}

	.product-item {
		background: #fff;
		border-radius: 16rpx;
		padding: 24rpx;
		display: flex;
		gap: 20rpx;
	}

	.product-img {
		width: 160rpx;
		height: 160rpx;
		border-radius: 12rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		flex-shrink: 0;
	}

	.product-emoji {
		font-size: 64rpx;
	}

	.product-real-img {
		width: 160rpx;
		height: 160rpx;
		border-radius: 12rpx;
	}

	.product-info {
		flex: 1;
		display: flex;
		flex-direction: column;
		justify-content: space-between;
	}

	.product-name {
		font-size: 30rpx;
		font-weight: 700;
		color: #1a1a1a;
		margin-bottom: 6rpx;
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
	}

	.product-footer {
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
	.empty-result {
		padding: 150rpx 0;
		display: flex;
		flex-direction: column;
		align-items: center;
	}

	.empty-icon {
		font-size: 120rpx;
		margin-bottom: 30rpx;
		opacity: 0.5;
	}

	.empty-text {
		font-size: 28rpx;
		color: #999;
		margin-bottom: 10rpx;
	}

	.empty-tip {
		font-size: 24rpx;
		color: #ccc;
	}
</style>


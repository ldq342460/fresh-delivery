<template>
	<view class="page">
	<!-- 搜索栏 -->
		<view class="search-bar">
			<input class="search-input" v-model="keyword" placeholder="搜索商品名称" @confirm="loadData" />
			<view class="search-btn" @click="loadData">搜索</view>
		</view>

		<!-- 统计概览 -->
		<view class="stat-row">
			<view class="stat-chip">全部 {{ total }}</view>
			<view class="stat-chip green">上架 {{ onCount }}</view>
			<view class="stat-chip red">下架 {{ offCount }}</view>
		</view>

		<!-- 商品列表 -->
		<view class="list">
			<view class="product-card" v-for="(item, i) in list" :key="i">
				<view class="card-left">
					<view class="product-thumb">
						<image v-if="item.localImg" :src="item.localImg" mode="aspectFill" style="width:100rpx;height:100rpx;border-radius:12rpx;display:block;" />
						<text v-else class="thumb-emoji">🥦</text>
					</view>
				</view>
				<view class="card-info">
					<text class="product-name">{{ item.name }}</text>
					<text class="product-price">¥{{ item.price }}</text>
					<text class="product-merchant">🏪 商户ID: {{ item.merchantId }}</text>
					<text class="product-stock">库存: {{ item.stock }}</text>
				</view>
				<view class="card-right">
					<text :class="['status-tag', item.status === 1 ? 'on' : 'off']">
						{{ item.status === 1 ? '上架' : '下架' }}
					</text>
				</view>
			</view>
		</view>

		<view class="empty" v-if="list.length === 0 && !loading">
			<text>🥦 暂无商品数据</text>
		</view>

		<view class="pagination">
			<text class="page-btn" @click="prevPage" :class="{disabled: page===1}">上一页</text>
			<text class="page-info">第 {{ page }} 页，共 {{ total }} 条</text>
			<text class="page-btn" @click="nextPage" :class="{disabled: page>=totalPages}">下一页</text>
		</view>
	</view>
</template>

<script>
import { loadImage } from '@/utils/imageLoader.js'
export default {
	data() {
		return { list: [], page: 1, total: 0, size: 15, loading: false, keyword: '', onCount: 0, offCount: 0 }
	},
	computed: {
		totalPages() { return Math.max(1, Math.ceil(this.total / this.size)) }
	},
	onLoad() { this.loadData() },
	methods: {
		async loadData() {
			this.loading = true
			try {
				const params = { page: this.page, size: this.size }
				if (this.keyword) params.keyword = this.keyword
				const res = await this.$api.adminAPI.products(params)
				this.list = (res.records || []).map(p => ({ ...p, localImg: '' }))
				this.total = res.total || 0
				this.onCount = this.list.filter(p => p.status === 1).length
				this.offCount = this.list.filter(p => p.status !== 1).length
				this._preloadImages()
			} catch (e) {} finally { this.loading = false }
		},
		_preloadImages() {
			for (const product of this.list) {
				const url = this.$api.getImageUrl(product.image)
				if (!url) continue
				loadImage(url).then(localPath => {
					if (localPath) this.$set(product, 'localImg', localPath)
				}).catch(() => {})
			}
		},
		prevPage() { if (this.page > 1) { this.page--; this.loadData() } },
		nextPage() { if (this.page < this.totalPages) { this.page++; this.loadData() } }
	}
}
</script>

<style lang="scss" scoped>
.page { min-height: 100vh; background: #F0F4FF; padding-bottom: 40rpx; }
.search-bar { display: flex; gap: 16rpx; padding: 20rpx 24rpx; background: #fff; }
.search-input { flex: 1; height: 72rpx; background: #F5F7FA; border-radius: 10rpx; padding: 0 20rpx; font-size: 26rpx; }
.search-btn { height: 72rpx; padding: 0 28rpx; background: #1976D2; color: #fff; border-radius: 10rpx; display: flex; align-items: center; font-size: 26rpx; }

.stat-row { display: flex; gap: 16rpx; padding: 16rpx 24rpx; }
.stat-chip { font-size: 24rpx; padding: 8rpx 20rpx; border-radius: 20rpx; background: #E3F2FD; color: #1565C0; }
.stat-chip.green { background: #E8F5E9; color: #388E3C; }
.stat-chip.red { background: #FFEBEE; color: #D32F2F; }

.list { padding: 0 24rpx; display: flex; flex-direction: column; gap: 12rpx; }
.product-card {
	background: #fff; border-radius: 16rpx; padding: 20rpx;
	display: flex; align-items: center; gap: 16rpx;
	box-shadow: 0 2rpx 8rpx rgba(0,0,0,0.05);
}
.card-left { flex-shrink: 0; }
.product-thumb {
	width: 100rpx; height: 100rpx; border-radius: 12rpx;
	background: #F0F4FF; display: flex; align-items: center; justify-content: center;
}
.thumb-emoji { font-size: 48rpx; }
.card-info { flex: 1; display: flex; flex-direction: column; gap: 6rpx; }
.product-name { font-size: 28rpx; font-weight: 600; color: #222; }
.product-price { font-size: 26rpx; color: #FF6B35; font-weight: 500; }
.product-merchant { font-size: 22rpx; color: #999; }
.product-stock { font-size: 22rpx; color: #888; }
.card-right { flex-shrink: 0; }
.status-tag {
	font-size: 22rpx; padding: 6rpx 16rpx; border-radius: 20rpx;
	&.on { background: #E8F5E9; color: #388E3C; }
	&.off { background: #F5F5F5; color: #999; }
}
.empty { text-align: center; padding: 80rpx; font-size: 28rpx; color: #aaa; }
.pagination { display: flex; justify-content: center; align-items: center; gap: 30rpx; padding: 24rpx; }
.page-btn { font-size: 26rpx; color: #1976D2; &.disabled { color: #ccc; } }
.page-info { font-size: 24rpx; color: #666; }
</style>

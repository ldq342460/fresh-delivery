<template>
	<view class="page">
	<!-- 状态筛选 -->
		<view class="filter-bar">
			<view v-for="(f, i) in filters" :key="i"
				:class="['filter-item', filterStatus === f.value ? 'active' : '']"
				@click="filterStatus = f.value; page = 1; loadData()">
				{{ f.label }}
			</view>
		</view>

		<!-- 订单列表 -->
		<view class="list">
			<view class="order-card" v-for="(item, i) in list" :key="i">
				<view class="order-top">
					<text class="order-no">订单 #{{ item.orderNo || item.id }}</text>
					<text :class="['status-tag', 'st-' + item.status]">{{ statusText(item.status) }}</text>
				</view>
				<view class="order-info">
					<text class="info-row">🏪 商户ID：{{ item.merchantId }}</text>
					<text class="info-row">💰 实付：¥{{ item.payAmount || item.totalAmount || 0 }}</text>
					<text class="info-row">⏰ {{ formatDate(item.createdAt) }}</text>
				</view>
			</view>
		</view>

		<view class="empty" v-if="list.length === 0 && !loading">
			<text>📦 暂无订单数据</text>
		</view>

		<view class="pagination">
			<text class="page-btn" @click="prevPage" :class="{disabled: page===1}">上一页</text>
			<text class="page-info">第 {{ page }} 页，共 {{ total }} 条</text>
			<text class="page-btn" @click="nextPage" :class="{disabled: page>=totalPages}">下一页</text>
		</view>
	</view>
</template>

<script>
const STATUS_MAP = { 0: '待付款', 1: '待接单', 2: '已接单', 3: '配送中', 4: '已完成', 5: '已取消 '}

export default {
	data() {
		return {
			list: [], page: 1, total: 0, size: 15, loading: false,
			filterStatus: null,
			filters: [
				{ label: '全部', value: null },
				{ label: '待付款', value: 0 },
				{ label: '待接单', value: 1 },
				{ label: '配送中', value: 3 },
				{ label: '已完成', value: 4 },
				{ label: '已取消', value: 5 },
			]
		}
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
				if (this.filterStatus !== null) params.status = this.filterStatus
				const res = await this.$api.adminAPI.orders(params)
				this.list = res.records || []
				this.total = res.total || 0
			} catch (e) {} finally { this.loading = false }
		},
		statusText(s) { return STATUS_MAP[s] || '未知' },
		formatDate(dt) { return dt ? String(dt).slice(0, 16).replace('T', ' ') : '-' },
		prevPage() { if (this.page > 1) { this.page--; this.loadData() } },
		nextPage() { if (this.page < this.totalPages) { this.page++; this.loadData() } }
	}
}
</script>

<style lang="scss" scoped>
.page { min-height: 100vh; background: #F0F4FF; padding-bottom: 40rpx; }
.filter-bar { display: flex; background: #fff; padding: 16rpx 20rpx; gap: 12rpx; overflow-x: scroll; border-bottom: 1rpx solid #eee; }
.filter-bar::-webkit-scrollbar { display: none; }
.filter-item {
	flex-shrink: 0; padding: 10rpx 24rpx; border-radius: 20rpx;
	font-size: 24rpx; color: #666; background: #F5F5F5;
	&.active { background: #1976D2; color: #fff; }
}
.list { padding: 16rpx 24rpx; display: flex; flex-direction: column; gap: 12rpx; }
.order-card { background: #fff; border-radius: 16rpx; padding: 24rpx; box-shadow: 0 2rpx 8rpx rgba(0,0,0,0.05); }
.order-top { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12rpx; }
.order-no { font-size: 26rpx; font-weight: 600; color: #222; }
.status-tag {
	font-size: 22rpx; padding: 4rpx 14rpx; border-radius: 20rpx;
	&.st-0 { background: #FFF3E0; color: #F57C00; }
	&.st-1 { background: #E3F2FD; color: #1565C0; }
	&.st-2 { background: #F3E5F5; color: #6A1B9A; }
	&.st-3 { background: #E8F5E9; color: #1B5E20; }
	&.st-4 { background: #F5F5F5; color: #757575; }
	&.st-5 { background: #FFEBEE; color: #B71C1C; }
}
.order-info { display: flex; flex-direction: column; gap: 6rpx; }
.info-row { font-size: 24rpx; color: #666; }
.empty { text-align: center; padding: 80rpx; font-size: 28rpx; color: #aaa; }
.pagination { display: flex; justify-content: center; align-items: center; gap: 30rpx; padding: 24rpx; }
.page-btn { font-size: 26rpx; color: #1976D2; &.disabled { color: #ccc; } }
.page-info { font-size: 24rpx; color: #666; }
</style>

<template>
	<view class="page">
		<view class="search-bar">
			<input class="search-input" v-model="keyword" placeholder="搜索手机号" @input="loadData" />
		</view>

		<view class="table-header">
			<text class="col-id">ID</text>
			<text class="col-name">昵称/手机号</text>
			<text class="col-time">注册时间</text>
			<text class="col-status">状态</text>
			<text class="col-action">操作</text>
		</view>

		<view class="list">
			<view class="row" v-for="(item, i) in list" :key="i">
				<text class="col-id">{{ item.id }}</text>
				<view class="col-name">
					<text class="name">{{ item.nickname || '-' }}</text>
					<text class="phone">{{ item.phone }}</text>
				</view>
				<text class="col-time">{{ formatDate(item.createdAt) }}</text>
				<view class="col-status">
					<text :class="['status-tag', item.status === 1 ? 'active' : 'banned']">
						{{ item.status === 1 ? '正常' : '禁用' }}
					</text>
				</view>
				<view class="col-action">
					<text
						:class="['btn', item.status === 1 ? 'btn-danger' : 'btn-success']"
						@click="toggleStatus(item)"
					>{{ item.status === 1 ? '禁用' : '启用' }}</text>
				</view>
			</view>
		</view>

		<view class="pagination">
			<text class="page-btn" @click="prevPage" :class="{disabled: page===1}">上一页</text>
			<text class="page-info">{{ page }} / {{ totalPages }}</text>
			<text class="page-btn" @click="nextPage" :class="{disabled: page>=totalPages}">下一页</text>
		</view>
	</view>
</template>

<script>
export default {
	data() {
		return { list: [], keyword: '', page: 1, total: 0, size: 15 }
	},
	computed: {
		totalPages() { return Math.max(1, Math.ceil(this.total / this.size)) }
	},
	onLoad() { this.loadData() },
	methods: {
		async loadData() {
			try {
				const res = await this.$api.adminAPI.users({ page: this.page, size: this.size, keyword: this.keyword || undefined })
				this.list = res.records || []
				this.total = res.total || 0
			} catch (e) {}
		},
		async toggleStatus(item) {
			const newStatus = item.status === 1 ? 0 : 1
			await this.$api.adminAPI.updateUserStatus(item.id, { status: newStatus })
			item.status = newStatus
			uni.showToast({ title: newStatus === 1 ? '已启用' : '已禁用', icon: 'success' })
		},
		formatDate(dt) {
			if (!dt) return '-'
			return String(dt).slice(0, 10)
		},
		prevPage() { if (this.page > 1) { this.page--; this.loadData() } },
		nextPage() { if (this.page < this.totalPages) { this.page++; this.loadData() } }
	}
}
</script>

<style lang="scss" scoped>
.page { min-height: 100vh; background: #F0F4FF; }
.search-bar { padding: 20rpx 24rpx; background: #fff; }
.search-input {
	background: #F5F7FA; border-radius: 10rpx;
	padding: 16rpx 24rpx; font-size: 26rpx; width: 100%; box-sizing: border-box;
}
.table-header {
	display: flex; background: #E3F2FD;
	padding: 16rpx 20rpx; font-size: 22rpx; color: #1565C0; font-weight: 600;
}
.row {
	display: flex; background: #fff;
	padding: 20rpx; border-bottom: 1rpx solid #F0F0F0; align-items: center;
}
.col-id { width: 80rpx; font-size: 24rpx; color: #999; }
.col-name { flex: 1; display: flex; flex-direction: column; gap: 4rpx;
	.name { font-size: 26rpx; color: #333; }
	.phone { font-size: 22rpx; color: #999; }
}
.col-time { width: 180rpx; font-size: 22rpx; color: #666; }
.col-status { width: 100rpx; }
.col-action { width: 100rpx; }
.status-tag {
	font-size: 22rpx; padding: 4rpx 12rpx; border-radius: 20rpx;
	&.active { background: #E8F5E9; color: #388E3C; }
	&.banned { background: #FFEBEE; color: #D32F2F; }
}
.btn {
	font-size: 22rpx; padding: 6rpx 14rpx; border-radius: 8rpx;
	&.btn-danger { background: #FFEBEE; color: #D32F2F; }
	&.btn-success { background: #E8F5E9; color: #388E3C; }
}
.pagination {
	display: flex; justify-content: center; align-items: center;
	gap: 40rpx; padding: 30rpx;
}
.page-btn { font-size: 26rpx; color: #1976D2; &.disabled { color: #ccc; } }
.page-info { font-size: 26rpx; color: #666; }
</style>

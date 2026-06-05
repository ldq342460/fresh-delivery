<template>
	<view class="page">
		<!-- 搜索过滤 -->
		<view class="filter-area">
			<view class="filter-row">
				<input class="filter-input" v-model="keyword" placeholder="搜索操作描述" @confirm="loadData" />
				<view class="search-btn" @click="loadData">搜索</view>
			</view>
			<view class="filter-selects">
				<picker mode="selector" :range="modules" @change="onModuleChange">
					<view class="picker-item">
						<text>{{ filterModule || '全部模块' }}</text><text>▶</text>
					</view>
				</picker>
				<picker mode="selector" :range="actions" @change="onActionChange">
					<view class="picker-item">
						<text>{{ filterAction || '全部操作' }}</text><text>▶</text>
					</view>
				</picker>
				<view class="clear-btn" @click="clearFilter">重置</view>
			</view>
		</view>

		<!-- 日志列表 -->
		<view class="log-list">
			<view class="log-item" v-for="(log, i) in list" :key="i">
				<view class="log-header">
					<view class="log-badges">
						<text class="badge-module">{{ log.module }}</text>
						<text :class="['badge-action', 'action-' + log.action]">{{ log.action }}</text>
						<text :class="['badge-result', log.result === 'SUCCESS' ? 'result-ok' : 'result-fail']">
							{{ log.result === 'SUCCESS' ? '成功' : '失败' }}
						</text>
					</view>
					<text class="log-time">{{ formatTime(log.createdAt) }}</text>
				</view>
				<text class="log-desc">{{ log.description }}</text>
				<text class="log-operator">操作人：{{ log.operatorName || '-' }}（{{ log.operatorRole || '-' }}）</text>
			</view>
			<view class="empty" v-if="list.length === 0">
				<text>📋 暂无操作日志</text>
			</view>
		</view>

		<view class="pagination">
			<text class="page-btn" @click="prevPage" :class="{disabled: page===1}">上一页</text>
			<text class="page-info">第 {{ page }} 页，共 {{ total }} 条</text>
			<text class="page-btn" @click="nextPage" :class="{disabled: page>=totalPages}">下一页</text>
		</view>

		<view class="clear-logs-btn" @click="clearOldLogs">🗑️ 清理30天前日志</view>
	</view>
</template>

<script>
export default {
	data() {
		return {
			list: [], page: 1, total: 0, size: 20,
			keyword: '', filterModule: '', filterAction: '',
			modules: ['全部', '用户管理', '商户管理', '骑手管理', '订单管理', '促销活动', '操作日志', '系统配置', '管理员'],
			actions: ['全部', 'LOGIN', 'CREATE', 'UPDATE', 'DELETE', 'AUDIT']
		}
	},
	computed: {
		totalPages() { return Math.max(1, Math.ceil(this.total / this.size)) }
	},
	onLoad() { this.loadData() },
	methods: {
		async loadData() {
			const res = await this.$api.adminAPI.logs({
				page: this.page, size: this.size,
				module: this.filterModule || undefined,
				action: this.filterAction || undefined,
				keyword: this.keyword || undefined
			})
			this.list = res.records || []
			this.total = res.total || 0
		},
		onModuleChange(e) {
			const val = this.modules[e.detail.value]
			this.filterModule = val === '全部' ? '' : val
			this.page = 1; this.loadData()
		},
		onActionChange(e) {
			const val = this.actions[e.detail.value]
			this.filterAction = val === '全部' ? '' : val
			this.page = 1; this.loadData()
		},
		clearFilter() {
			this.keyword = ''; this.filterModule = ''; this.filterAction = ''
			this.page = 1; this.loadData()
		},
		async clearOldLogs() {
			uni.showModal({ title: '确认', content: '清理30天前的日志？',
				success: async (res) => {
					if (res.confirm) {
						await this.$api.adminAPI.clearLogs()
						uni.showToast({ title: '清理完成', icon: 'success' })
						this.loadData()
					}
				}
			})
		},
		formatTime(dt) { return dt ? String(dt).slice(0, 19).replace('T', ' ') : '-' },
		prevPage() { if (this.page > 1) { this.page--; this.loadData() } },
		nextPage() { if (this.page < this.totalPages) { this.page++; this.loadData() } }
	}
}
</script>

<style lang="scss" scoped>
.page { min-height: 100vh; background: #F0F4FF; padding-bottom: 40rpx; }
.filter-area { background: #fff; padding: 20rpx 24rpx; margin-bottom: 16rpx; }
.filter-row { display: flex; gap: 16rpx; margin-bottom: 16rpx; }
.filter-input {
	flex: 1; height: 72rpx; background: #F5F7FA; border-radius: 10rpx;
	padding: 0 20rpx; font-size: 26rpx;
}
.search-btn {
	height: 72rpx; padding: 0 28rpx; background: #1976D2; color: #fff;
	border-radius: 10rpx; display: flex; align-items: center; font-size: 26rpx;
}
.filter-selects { display: flex; gap: 16rpx; align-items: center; }
.picker-item {
	display: flex; gap: 6rpx; align-items: center;
	background: #F5F7FA; padding: 10rpx 16rpx; border-radius: 10rpx;
	font-size: 24rpx; color: #555;
}
.clear-btn { font-size: 24rpx; color: #D32F2F; padding: 10rpx 16rpx; }

.log-list { padding: 0 24rpx; display: flex; flex-direction: column; gap: 12rpx; }
.log-item {
	background: #fff; border-radius: 16rpx; padding: 24rpx;
	box-shadow: 0 2rpx 8rpx rgba(0,0,0,0.05);
}
.log-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12rpx; }
.log-badges { display: flex; gap: 8rpx; flex-wrap: wrap; }
.badge-module { font-size: 20rpx; padding: 4rpx 12rpx; background: #E3F2FD; color: #1565C0; border-radius: 6rpx; }
.badge-action {
	font-size: 20rpx; padding: 4rpx 12rpx; border-radius: 6rpx;
	&.action-LOGIN { background: #E8F5E9; color: #388E3C; }
	&.action-CREATE { background: #E3F2FD; color: #1565C0; }
	&.action-UPDATE { background: #FFF3E0; color: #F57C00; }
	&.action-DELETE { background: #FFEBEE; color: #D32F2F; }
	&.action-AUDIT { background: #F3E5F5; color: #7B1FA2; }
}
.badge-result {
	font-size: 20rpx; padding: 4rpx 12rpx; border-radius: 6rpx;
	&.result-ok { background: #E8F5E9; color: #388E3C; }
	&.result-fail { background: #FFEBEE; color: #D32F2F; }
}
.log-time { font-size: 20rpx; color: #999; }
.log-desc { font-size: 26rpx; color: #333; margin-bottom: 8rpx; display: block; }
.log-operator { font-size: 22rpx; color: #999; }
.empty { text-align: center; padding: 80rpx; font-size: 28rpx; color: #999; }
.pagination { display: flex; justify-content: center; align-items: center; gap: 30rpx; padding: 24rpx; }
.page-btn { font-size: 26rpx; color: #1976D2; &.disabled { color: #ccc; } }
.page-info { font-size: 24rpx; color: #666; }
.clear-logs-btn { text-align: center; font-size: 26rpx; color: #D32F2F; padding: 16rpx; }
</style>

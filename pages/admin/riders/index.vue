<template>
	<view class="page">
		<view class="list">
			<view class="rider-card" v-for="(item, i) in list" :key="i">
				<view class="card-top">
					<view class="rider-info">
						<text class="rider-name">🚴 {{ item.name }}</text>
						<text class="rider-phone">{{ item.phone }}</text>
					</view>
					<view class="status-badges">
						<text :class="['badge', item.status === 1 ? 'badge-ok' : 'badge-off']">
							{{ item.status === 1 ? '正常' : '禁用' }}
						</text>
						<text :class="['badge', item.isOnline === 1 ? 'badge-online' : 'badge-offline']">
							{{ item.isOnline === 1 ? '在线' : '离线' }}
						</text>
					</view>
				</view>
				<view class="card-stats">
					<text class="stat">📦 累计配送 {{ item.totalDelivery || 0 }} 单</text>
				</view>
				<view class="card-actions">
					<view :class="['action-btn', item.status === 1 ? 'btn-danger' : 'btn-success']"
						@click="toggleStatus(item)">
						{{ item.status === 1 ? '禁用账号' : '恢复账号' }}
					</view>
				</view>
			</view>
		</view>

		<view class="fab" @click="showAdd = true">+ 新增骑手</view>
		<view class="dialog-mask" v-if="showAdd" @click="showAdd = false">
			<view class="dialog" @click.stop>
				<text class="dialog-title">新增骑手</text>
				<input class="form-input" v-model="form.name" placeholder="真实姓名" />
				<input class="form-input" v-model="form.phone" placeholder="手机号" />
				<input class="form-input" v-model="form.password" password placeholder="初始密码" />
				<view class="dialog-btns">
					<view class="btn-cancel" @click="showAdd = false">取消</view>
					<view class="btn-confirm" @click="addRider">确认添加</view>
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
		return { list: [], page: 1, total: 0, size: 10, showAdd: false, form: { name: '', phone: '', password: '123456' } }
	},
	computed: {
		totalPages() { return Math.max(1, Math.ceil(this.total / this.size)) }
	},
	onLoad() { this.loadData() },
	methods: {
		async loadData() {
			const res = await this.$api.adminAPI.riders({ page: this.page, size: this.size })
			this.list = res.records || []
			this.total = res.total || 0
		},
		async toggleStatus(item) {
			const s = item.status === 1 ? 0 : 1
			await this.$api.adminAPI.updateRiderStatus(item.id, { status: s })
			item.status = s
			uni.showToast({ title: '操作成功', icon: 'success' })
		},
		async addRider() {
			if (!this.form.name || !this.form.phone) return uni.showToast({ title: '请填写完整', icon: 'none' })
			await this.$api.adminAPI.addRider(this.form)
			uni.showToast({ title: '添加成功', icon: 'success' })
			this.showAdd = false; this.loadData()
		},
		prevPage() { if (this.page > 1) { this.page--; this.loadData() } },
		nextPage() { if (this.page < this.totalPages) { this.page++; this.loadData() } }
	}
}
</script>

<style lang="scss" scoped>
.page { min-height: 100vh; background: #F0F4FF; padding-bottom: 120rpx; }
.list { padding: 16rpx 24rpx; display: flex; flex-direction: column; gap: 16rpx; }
.rider-card { background: #fff; border-radius: 16rpx; padding: 24rpx; box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06); }
.card-top { display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 12rpx; }
.rider-info { display: flex; flex-direction: column; gap: 6rpx; }
.rider-name { font-size: 28rpx; font-weight: 600; color: #222; }
.rider-phone { font-size: 24rpx; color: #888; }
.status-badges { display: flex; gap: 8rpx; }
.badge {
	font-size: 20rpx; padding: 4rpx 12rpx; border-radius: 20rpx;
	&.badge-ok { background: #E8F5E9; color: #388E3C; }
	&.badge-off { background: #FFEBEE; color: #D32F2F; }
	&.badge-online { background: #E3F2FD; color: #1565C0; }
	&.badge-offline { background: #F5F5F5; color: #999; }
}
.card-stats { font-size: 22rpx; color: #666; margin-bottom: 16rpx; }
.card-actions { display: flex; gap: 16rpx; }
.action-btn {
	font-size: 24rpx; padding: 10rpx 28rpx; border-radius: 10rpx;
	&.btn-danger { background: #FFEBEE; color: #D32F2F; }
	&.btn-success { background: #E8F5E9; color: #388E3C; }
}
.fab { position: fixed; bottom: 50rpx; right: 40rpx; background: #1976D2; color: #fff; font-size: 28rpx; padding: 20rpx 40rpx; border-radius: 50rpx; box-shadow: 0 8rpx 24rpx rgba(25,118,210,0.4); }
.dialog-mask { position: fixed; top: 0; left: 0; right: 0; bottom: 0; background: rgba(0,0,0,0.5); display: flex; align-items: center; justify-content: center; z-index: 100; }
.dialog { width: 620rpx; background: #fff; border-radius: 20rpx; padding: 40rpx; }
.dialog-title { font-size: 32rpx; font-weight: 600; color: #222; text-align: center; display: block; margin-bottom: 32rpx; }
.form-input { width: 100%; height: 88rpx; background: #F5F7FA; border-radius: 12rpx; padding: 0 24rpx; font-size: 28rpx; margin-bottom: 20rpx; box-sizing: border-box; }
.dialog-btns { display: flex; gap: 20rpx; margin-top: 16rpx; }
.btn-cancel { flex: 1; height: 88rpx; background: #F5F5F5; border-radius: 12rpx; display: flex; align-items: center; justify-content: center; font-size: 28rpx; color: #666; }
.btn-confirm { flex: 1; height: 88rpx; background: #1976D2; border-radius: 12rpx; display: flex; align-items: center; justify-content: center; font-size: 28rpx; color: #fff; }
.pagination { display: flex; justify-content: center; align-items: center; gap: 40rpx; padding: 30rpx; }
.page-btn { font-size: 26rpx; color: #1976D2; &.disabled { color: #ccc; } }
.page-info { font-size: 26rpx; color: #666; }
</style>

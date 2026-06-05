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

		<view class="list">
			<view class="merchant-card" v-for="(item, i) in list" :key="i">
				<view class="card-top">
					<view class="merchant-info">
						<text class="merchant-name">{{ item.name }}</text>
						<text class="merchant-phone">📞 {{ item.phone }}</text>
					</view>
					<view :class="['audit-tag', auditClass(item.status)]">{{ auditText(item.status) }}</view>
				</view>
				<view class="card-stats">
					<text class="stat-item">📦 订单 {{ item.totalOrders || 0 }}</text>
					<text class="stat-item">💰 销售额：¥{{ item.totalSales || 0 }}</text>
					<text class="stat-item">{{ item.isOpen ? '🟢 营业中' : '🔴 打烊' }}</text>
				</view>
				<view class="card-actions">
					<!-- 待审核-->
					<view class="action-btn approve" v-if="item.status === 0" @click="audit(item, 1)">✔通过</view>
					<view class="action-btn reject" v-if="item.status === 0" @click="audit(item, 2)">❌ 拒绝</view>
					<!-- 已通过 -->
					<view class="action-btn disable" v-if="item.status === 1" @click="audit(item, 3)">🚫 禁用</view>
				<!-- 已拒绝 -->
					<view class="action-btn enable" v-if="item.status === 2" @click="audit(item, 1)">✔重新通过</view>
					<!-- 已禁用-->
					<view class="action-btn enable" v-if="item.status === 3" @click="audit(item, 1)">✔解除禁用</view>
				</view>
				<!-- 拒绝原因展示 -->
				<view class="reject-reason" v-if="item.status === 2 && item.rejectReason">
					<text class="reason-label">拒绝原因：</text>
					<text class="reason-text">{{ item.rejectReason }}</text>
				</view>
			</view>
		</view>

	<!-- 拒绝原因弹窗 -->
	<view class="dialog-mask" v-if="showReject" @click="showReject = false">
		<view class="dialog" @click.stop>
			<text class="dialog-title">填写拒绝原因</text>
			<text class="reject-hint">请告知商户拒绝的理由，商户登录时将看到此原因</text>
			<textarea class="form-textarea" v-model="rejectReason" placeholder="请输入拒绝原因（如：资质不够、信息不完整等）" maxlength="100" />
			<view class="dialog-btns">
				<view class="btn-cancel" @click="showReject = false">取消</view>
				<view class="btn-confirm btn-reject" @click="confirmReject">确认拒绝</view>
			</view>
		</view>
	</view>

	<!-- 新增商户弹窗 -->
	<view class="fab" @click="showAdd = true">+ 新增商户</view>
		<view class="dialog-mask" v-if="showAdd" @click="showAdd = false">
			<view class="dialog" @click.stop>
				<text class="dialog-title">新增商户</text>
				<input class="form-input" v-model="form.name" placeholder="店铺名称" />
				<input class="form-input" v-model="form.phone" placeholder="手机号" />
				<input class="form-input" v-model="form.password" password placeholder="初始密码" />
				<view class="dialog-btns">
					<view class="btn-cancel" @click="showAdd = false">取消</view>
					<view class="btn-confirm" @click="addMerchant">确认添加</view>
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
		return {
			list: [], filterStatus: null, page: 1, total: 0, size: 10,
			showAdd: false,
			form: { name: '', phone: '', password: '123456' },
			// 拒绝原因弹窗
			showReject: false,
			rejectTarget: null,
			rejectReason: '',
			filters: [
				{ label: '全部', value: null },
				{ label: '待审核', value: 0 },
				{ label: '已通过', value: 1 },
				{ label: '已拒绝', value: 2 },
				{ label: '已禁用', value: 3 }
			]
		}
	},
	computed: {
		totalPages() { return Math.max(1, Math.ceil(this.total / this.size)) }
	},
	onLoad() { this.loadData() },
	methods: {
		async loadData() {
			const res = await this.$api.adminAPI.merchants({
				page: this.page, size: this.size,
				status: this.filterStatus !== null ? this.filterStatus : undefined
			})
			this.list = res.records || []
			this.total = res.total || 0
		},
		auditText(s) { return { 0:'待审核', 1:'已通过', 2:'已拒绝', 3:'已禁用' }[s] || '未知' },
		auditClass(s) { return { 0:'pending', 1:'approved', 2:'rejected', 3:'disabled' }[s] || '' },
		async audit(item, status) {
			if (status === 2) {
				// 拒绝时需要填写原因
				this.rejectTarget = item
				this.rejectReason = ''
				this.showReject = true
				return
			}
			await this.$api.adminAPI.auditMerchant(item.id, { status })
			item.status = status
			uni.showToast({ title: '操作成功', icon: 'success' })
		},
		async confirmReject() {
			if (!this.rejectTarget) return
			await this.$api.adminAPI.auditMerchant(this.rejectTarget.id, {
				status: 2,
				rejectReason: this.rejectReason || '不符合入驻要求'
			})
			this.rejectTarget.status = 2
			this.rejectTarget.rejectReason = this.rejectReason
				uni.showToast({ title: '已拒绝', icon: 'none' })
			this.showReject = false
			this.rejectTarget = null
		},
		async addMerchant() {
			if (!this.form.name || !this.form.phone) return uni.showToast({ title: '请填写完整', icon: 'none' })
			await this.$api.adminAPI.addMerchant({ ...this.form, status: 1, isOpen: 0 })
			uni.showToast({ title: '添加成功', icon: 'success' })
			this.showAdd = false
			this.loadData()
		},
		prevPage() { if (this.page > 1) { this.page--; this.loadData() } },
		nextPage() { if (this.page < this.totalPages) { this.page++; this.loadData() } }
	}
}
</script>

<style lang="scss" scoped>
.page { min-height: 100vh; background: #F0F4FF; padding-bottom: 120rpx; }
.filter-bar { display: flex; background: #fff; padding: 16rpx 20rpx; gap: 16rpx; border-bottom: 1rpx solid #eee; }
.filter-item {
	padding: 10rpx 24rpx; border-radius: 20rpx; font-size: 24rpx; color: #666;
	background: #F5F5F5;
	&.active { background: #1976D2; color: #fff; }
}
.list { padding: 16rpx 24rpx; display: flex; flex-direction: column; gap: 16rpx; }
.merchant-card {
	background: #fff; border-radius: 16rpx; padding: 24rpx;
	box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06);
}
.card-top { display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 16rpx; }
.merchant-info { display: flex; flex-direction: column; gap: 6rpx; }
.merchant-name { font-size: 30rpx; font-weight: 600; color: #222; }
.merchant-phone { font-size: 24rpx; color: #888; }
.audit-tag {
	font-size: 22rpx; padding: 4rpx 16rpx; border-radius: 20rpx;
	&.pending  { background: #FFF3E0; color: #F57C00; }
	&.approved { background: #E8F5E9; color: #388E3C; }
	&.rejected { background: #FFEBEE; color: #D32F2F; }
	&.disabled { background: #F5F5F5; color: #9E9E9E; }
}
.reject-reason {
	display: flex; align-items: flex-start; gap: 8rpx;
	padding: 12rpx 0 0; margin-top: 8rpx;
	border-top: 1rpx dashed #f0f0f0;
}
.reason-label { font-size: 22rpx; color: #D32F2F; white-space: nowrap; }
.reason-text { font-size: 22rpx; color: #888; flex: 1; }
.card-stats { display: flex; gap: 20rpx; font-size: 22rpx; color: #666; margin-bottom: 16rpx; }
.card-actions { display: flex; gap: 16rpx; flex-wrap: wrap; }
.action-btn {
	font-size: 24rpx; padding: 10rpx 24rpx; border-radius: 10rpx;
	&.approve { background: #E8F5E9; color: #388E3C; }
	&.reject { background: #FFEBEE; color: #D32F2F; }
	&.disable { background: #FFEBEE; color: #D32F2F; }
	&.enable { background: #E8F5E9; color: #388E3C; }
}
.fab {
	position: fixed; bottom: 50rpx; right: 40rpx;
	background: #1976D2; color: #fff; font-size: 28rpx;
	padding: 20rpx 40rpx; border-radius: 50rpx;
	box-shadow: 0 8rpx 24rpx rgba(25,118,210,0.4);
}
.dialog-mask {
	position: fixed; top: 0; left: 0; right: 0; bottom: 0;
	background: rgba(0,0,0,0.5); display: flex; align-items: center; justify-content: center; z-index: 100;
}
.dialog {
	width: 620rpx; background: #fff; border-radius: 20rpx; padding: 40rpx;
}
.dialog-title { font-size: 32rpx; font-weight: 600; color: #222; text-align: center; display: block; margin-bottom: 32rpx; }
.form-input {
	width: 100%; height: 88rpx; background: #F5F7FA; border-radius: 12rpx;
	padding: 0 24rpx; font-size: 28rpx; margin-bottom: 20rpx; box-sizing: border-box;
}
.form-textarea {
	width: 100%; height: 160rpx; background: #F5F7FA; border-radius: 12rpx;
	padding: 20rpx 24rpx; font-size: 28rpx; margin-bottom: 20rpx; box-sizing: border-box;
}
.reject-hint { font-size: 24rpx; color: #999; display: block; margin-bottom: 20rpx; text-align: center; }
.btn-reject { background: #D32F2F !important; }
.dialog-btns { display: flex; gap: 20rpx; margin-top: 16rpx; }
.btn-cancel { flex: 1; height: 88rpx; background: #F5F5F5; border-radius: 12rpx; display: flex; align-items: center; justify-content: center; font-size: 28rpx; color: #666; }
.btn-confirm { flex: 1; height: 88rpx; background: #1976D2; border-radius: 12rpx; display: flex; align-items: center; justify-content: center; font-size: 28rpx; color: #fff; }
.pagination { display: flex; justify-content: center; align-items: center; gap: 40rpx; padding: 30rpx; }
.page-btn { font-size: 26rpx; color: #1976D2; &.disabled { color: #ccc; } }
.page-info { font-size: 26rpx; color: #666; }
</style>

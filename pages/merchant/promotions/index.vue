<template>
	<view class="promo-page">
		<!-- 顶部 Tab -->
		<view class="page-tabs">
			<view :class="['page-tab', activeTab === 0 ? 'tab-active' : '']" @click="switchTab(0)">活动管理</view>
			<view :class="['page-tab', activeTab === 1 ? 'tab-active' : '']" @click="switchTab(1)">效果统计</view>
		</view>

		<!-- ─── Tab 0：活动管理 ─── -->
		<block v-if="activeTab === 0">

		<!-- 统计概览 -->
		<view class="stats-bar">
			<view class="stat-item">
				<text class="stat-num">{{ list.length }}</text>
				<text class="stat-label">总活动</text>
			</view>
			<view class="stat-item">
				<text class="stat-num">{{ activeCount }}</text>
				<text class="stat-label">进行中</text>
			</view>
			<view class="stat-item" v-for="(t, i) in typeCount" :key="i">
				<text class="stat-num">{{ t.count }}</text>
				<text class="stat-label">{{ ['限时折扣','满减','满赠'][i] }}</text>
			</view>
		</view>

		<!-- 活动类型说明 -->
		<view class="type-tips">
			<view class="type-chip chip-1">⏰ 限时折扣</view>
			<view class="type-chip chip-2">💰 满减活动</view>
			<view class="type-chip chip-3">🎁 满赠活动</view>
		</view>

		<!-- 活动列表 -->
		<view class="list">
			<view class="promo-card" v-for="(item, i) in list" :key="i">
				<view class="card-header">
					<view class="type-badge" :class="'type-' + item.type">{{ typeName(item.type) }}</view>
					<text class="promo-name">{{ item.name }}</text>
					<view :class="['status-tag', item.status === 1 ? 'on' : 'off']">
						{{ item.status === 1 ? '进行中' : '已关闭' }}
					</view>
				</view>
				<text class="promo-desc" v-if="item.description">{{ item.description }}</text>
				<view class="promo-detail">
					<text v-if="item.type === 1">折扣：{{ (item.discount * 10).toFixed(1) }} 折</text>
					<text v-if="item.type === 2">满¥{{ item.minAmount }} 减¥{{ item.reduceAmount }}</text>
					<text v-if="item.type === 3">满¥{{ item.minAmount }} 赠{{ item.giftName }}</text>
				</view>
				<view class="promo-time">
					<text>⏰ {{ formatDate(item.startTime) }} ~ {{ formatDate(item.endTime) }}</text>
				</view>
				<view class="card-actions">
					<view class="btn-toggle" :class="item.status === 1 ? 'btn-off' : 'btn-on'"
						@click="toggleStatus(item)">
						{{ item.status === 1 ? '关闭活动' : '开启活动' }}
					</view>
					<view class="btn-edit" @click="editPromo(item)">编辑</view>
					<view class="btn-del" @click="deletePromo(item)">删除</view>
				</view>
			</view>
		<view class="empty" v-if="list.length === 0">
			<text class="empty-icon">🎉</text>
			<text class="empty-text">暂无促销活动，点击下方新建</text>
		</view>
	</view>

	<!-- 新增按钮 -->
	<view class="fab" @click="showDialog('new')">+ 新建活动</view>

	</block><!-- end Tab 0 -->

	<!-- ─── Tab 1：效果统计 ─── -->
	<block v-if="activeTab === 1">
		<view class="stats-loading" v-if="statsLoading">
			<text>加载统计数据...</text>
		</view>
		<view class="stats-empty" v-else-if="statsList.length === 0">
			<text class="empty-icon">📊</text>
			<text class="empty-text">暂无活动统计数据</text>
		</view>
		<view v-else class="stats-list">
			<view class="stats-card" v-for="(s, i) in statsList" :key="i">
				<!-- 标题行 -->
				<view class="sc-header">
					<view class="sc-type-badge" :class="'sc-type-' + s.type">{{ typeName(s.type) }}</view>
					<text class="sc-name">{{ s.name }}</text>
					<view :class="['sc-status', s.status === 1 ? 'sc-on' : 'sc-off']">{{ s.status === 1 ? '进行中' : '已结束' }}</view>
				</view>
				<!-- 时间 -->
				<view class="sc-time">
					<text>📅 {{ formatDate(s.startTime) }} ~ {{ formatDate(s.endTime) }}</text>
				</view>
				<!-- 指标行 -->
				<view class="sc-metrics">
					<view class="sc-metric" v-if="s.type === 1">
						<text class="sc-metric-num">{{ s.orderCount }}</text>
						<text class="sc-metric-label">活动期订单数</text>
					</view>
					<view class="sc-metric" v-if="s.type === 1">
						<text class="sc-metric-num">¥{{ s.totalAmount }}</text>
						<text class="sc-metric-label">已完成销售额</text>
					</view>
					<view class="sc-metric" v-if="s.type !== 1">
						<text class="sc-metric-num">{{ s.orderCount }}</text>
						<text class="sc-metric-label">优惠券使用次数</text>
					</view>
					<view class="sc-metric" v-if="s.type !== 1">
						<text class="sc-metric-num">{{ s.totalClaimed }}</text>
						<text class="sc-metric-label">已领取数量</text>
					</view>
					<view class="sc-metric">
						<text class="sc-metric-num price-text">¥{{ s.discountTotal || '0.00' }}</text>
						<text class="sc-metric-label">总优惠金额</text>
					</view>
				</view>
				<!-- 进度条（仅限时折扣显示） -->
				<view class="sc-progress-wrap" v-if="s.type !== 1 && s.totalClaimed > 0">
					<view class="sc-progress-label">
						<text>领取进度</text>
						<text>{{ s.orderCount }}/{{ s.totalClaimed }}</text>
					</view>
					<view class="sc-progress-bg">
						<view class="sc-progress-bar" :style="'width:' + Math.min(100, s.totalClaimed > 0 ? s.orderCount / s.totalClaimed * 100 : 0) + '%'"></view>
					</view>
				</view>
			</view>
		</view>
	</block><!-- end Tab 1 -->

		<!-- 新增/编辑弹窗 -->
		<view class="dialog-mask" v-if="showForm" @click="showForm = false">
			<scroll-view class="dialog" scroll-y @click.stop>
				<text class="dialog-title">{{ editId ? '编辑促销活动' : '新建促销活动' }}</text>

				<text class="form-label">活动类型</text>
				<view class="type-selector">
					<view v-for="(t, i) in types" :key="i"
						:class="['type-option', form.type === t.value ? 'selected' : '']"
						@click="form.type = t.value">
						{{ t.label }}
					</view>
				</view>

				<text class="form-label">活动名称 *</text>
				<input class="form-input" v-model="form.name" placeholder="如：周末特惠8折" />

				<text class="form-label">活动描述</text>
				<textarea class="form-textarea" v-model="form.description" placeholder="活动说明（选填）？" />

				<block v-if="form.type === 1">
					<text class="form-label">折扣率* （如0.8=8折）</text>
					<input class="form-input" type="digit" v-model="form.discount" placeholder="0.1 ~ 0.99" />
				</block>
				<block v-if="form.type === 2 || form.type === 3">
					<text class="form-label">满减/满赠门槛(元)</text>
					<input class="form-input" type="digit" v-model="form.minAmount" placeholder="如：30" />
				</block>
				<block v-if="form.type === 2">
					<text class="form-label">减免金额（元）</text>
					<input class="form-input" type="digit" v-model="form.reduceAmount" placeholder="如：5" />
				</block>
				<block v-if="form.type === 3">
					<text class="form-label">赠品名称 *</text>
					<input class="form-input" v-model="form.giftName" placeholder="如：土鸡蛋、苹果" />
				</block>

				<text class="form-label">活动开始时间 *</text>
				<picker mode="date" :value="form.startDate" @change="e => form.startDate = e.detail.value">
					<view class="picker-btn">{{ form.startDate || '选择日期' }}</view>
				</picker>

				<text class="form-label">活动结束时间 *</text>
				<picker mode="date" :value="form.endDate" @change="e => form.endDate = e.detail.value">
					<view class="picker-btn">{{ form.endDate || '选择日期' }}</view>
				</picker>

				<view class="dialog-btns">
					<view class="btn-cancel" @click="showForm = false">取消</view>
					<view class="btn-confirm" @click="savePromo">{{ editId ? '保存修改' : '立即创建' }}</view>
				</view>
			</scroll-view>
		</view>
	</view>
</template>

<script>
export default {
	data() {
		return {
			activeTab: 0,
			list: [],
			statsList: [],
			statsLoading: false,
			showForm: false,
			editId: null,
			form: { type: 1, name: '', description: '', discount: '', minAmount: '', reduceAmount: '', giftName: '', startDate: '', endDate: '' },
			types: [
				{ value: 1, label: '⏰ 限时折扣' },
				{ value: 2, label: '💰 满减' },
				{ value: 3, label: '🎁 满赠' }
			]
		}
	},
	computed: {
		activeCount() { return this.list.filter(p => p.status === 1).length },
		typeCount() {
			return [1,2,3].map(t => ({ type: t, count: this.list.filter(p => p.type === t).length }))
		}
	},
	onShow() { this.loadData() },
	methods: {
		switchTab(idx) {
			this.activeTab = idx
			if (idx === 1 && this.statsList.length === 0) this.loadStats()
		},
		async loadStats() {
			this.statsLoading = true
			try { this.statsList = await this.$api.merchantAPI.promotionStats() } catch (e) {}
			this.statsLoading = false
		},
		async loadData() {
			try { this.list = await this.$api.merchantAPI.promotionList() } catch (e) {}
		},
		typeName(t) { return ['','限时折扣', '满减', '满赠'][t] || '未知' },
		formatDate(dt) { return dt ? String(dt).slice(0, 10) : '-' },
		showDialog(mode, item) {
			if (mode === 'edit' && item) {
				this.editId = item.id
				this.form = {
					type: item.type, name: item.name, description: item.description || '',
					discount: item.discount ? String(item.discount) : '',
					minAmount: item.minAmount ? String(item.minAmount) : '',
					reduceAmount: item.reduceAmount ? String(item.reduceAmount) : '',
					giftName: item.giftName || '',
					startDate: item.startTime ? String(item.startTime).slice(0,10) : '',
					endDate: item.endTime ? String(item.endTime).slice(0,10) : ''
				}
			} else {
				this.editId = null
				this.form = { type: 1, name: '', description: '', discount: '', minAmount: '', reduceAmount: '', giftName: '', startDate: '', endDate: '' }
			}
			this.showForm = true
		},
		editPromo(item) { this.showDialog('edit', item) },
		async savePromo() {
			if (!this.form.name) return uni.showToast({ title: '请输入活动名称', icon: 'none' })
			if (!this.form.startDate || !this.form.endDate) return uni.showToast({ title: '请选择活动时间', icon: 'none' })
			const data = {
				type: this.form.type,
				name: this.form.name,
				description: this.form.description,
				discount: this.form.discount ? parseFloat(this.form.discount) : null,
				minAmount: this.form.minAmount ? parseFloat(this.form.minAmount) : 0,
				reduceAmount: this.form.reduceAmount ? parseFloat(this.form.reduceAmount) : null,
				giftName: this.form.giftName || null,
				startTime: this.form.startDate + 'T00:00:00',
				endTime: this.form.endDate + 'T23:59:59',
				status: 1
			}
			if (this.editId) {
				await this.$api.merchantAPI.updatePromotion(this.editId, data)
			} else {
				await this.$api.merchantAPI.addPromotion(data)
			}
			uni.showToast({ title: '保存成功', icon: 'success' })
			this.showForm = false; this.loadData()
		},
		async toggleStatus(item) {
			const s = item.status === 1 ? 0 : 1
			await this.$api.merchantAPI.togglePromotion(item.id, { status: s })
			item.status = s
			uni.showToast({ title: s === 1 ? '已开启' : '已关闭', icon: 'success' })
		},
		deletePromo(item) {
			uni.showModal({ title: '删除确认', content: '确定删除活动：' + item.name + '？',
				success: async (res) => {
					if (res.confirm) {
						await this.$api.merchantAPI.deletePromotion(item.id)
					uni.showToast({ title: '已删除', icon: 'success' })
						this.loadData()
					}
				}
			})
		}
	}
}
</script>

<style lang="scss" scoped>
.promo-page { min-height: 100vh; background: #FFF8F5; padding-bottom: 120rpx; }

.stats-bar {
	background: linear-gradient(135deg, #FF6B35, #FF8C42);
	padding: 32rpx 40rpx; display: flex; justify-content: space-around;
}
.stat-item { text-align: center; }
.stat-num { font-size: 44rpx; font-weight: 700; color: #fff; display: block; }
.stat-label { font-size: 22rpx; color: rgba(255,255,255,0.8); }

.type-tips { display: flex; gap: 16rpx; padding: 20rpx 24rpx; background: #fff; }
.type-chip { font-size: 22rpx; padding: 8rpx 20rpx; border-radius: 20rpx; }
.chip-1 { background: #FFF3E0; color: #E65100; }
.chip-2 { background: #E8F5E9; color: #1B5E20; }
.chip-3 { background: #F3E5F5; color: #4A148C; }

.list { padding: 16rpx 24rpx; display: flex; flex-direction: column; gap: 16rpx; }
.promo-card { background: #fff; border-radius: 20rpx; padding: 28rpx; box-shadow: 0 4rpx 16rpx rgba(0,0,0,0.06); }

.card-header { display: flex; align-items: center; gap: 12rpx; margin-bottom: 12rpx; }
.type-badge {
	font-size: 20rpx; padding: 4rpx 14rpx; border-radius: 10rpx; flex-shrink: 0;
	&.type-1 { background: #FFF3E0; color: #E65100; }
	&.type-2 { background: #E8F5E9; color: #1B5E20; }
	&.type-3 { background: #F3E5F5; color: #4A148C; }
}
.promo-name { flex: 1; font-size: 30rpx; font-weight: 600; color: #222; }
.status-tag {
	font-size: 22rpx; padding: 4rpx 16rpx; border-radius: 20rpx;
	&.on { background: #E8F5E9; color: #388E3C; }
	&.off { background: #F5F5F5; color: #999; }
}
.promo-desc { font-size: 24rpx; color: #888; margin-bottom: 12rpx; display: block; }
.promo-detail { font-size: 26rpx; color: #333; margin-bottom: 8rpx; }
.promo-time { font-size: 22rpx; color: #aaa; margin-bottom: 16rpx; }
.card-actions { display: flex; gap: 16rpx; }
.btn-toggle {
	font-size: 24rpx; padding: 10rpx 24rpx; border-radius: 10rpx;
	&.btn-off { background: #FFEBEE; color: #D32F2F; }
	&.btn-on { background: #E8F5E9; color: #388E3C; }
}
.btn-edit { font-size: 24rpx; padding: 10rpx 24rpx; background: #E3F2FD; color: #1565C0; border-radius: 10rpx; }
.btn-del { font-size: 24rpx; padding: 10rpx 24rpx; background: #F5F5F5; color: #999; border-radius: 10rpx; }

.empty { display: flex; flex-direction: column; align-items: center; padding: 100rpx 0; }
.empty-icon { font-size: 100rpx; }
.empty-text { font-size: 28rpx; color: #aaa; margin-top: 20rpx; }

.fab { position: fixed; bottom: 50rpx; right: 40rpx; background: #FF6B35; color: #fff; font-size: 28rpx; padding: 20rpx 40rpx; border-radius: 50rpx; box-shadow: 0 8rpx 24rpx rgba(255,107,53,0.4); }

.dialog-mask { position: fixed; top: 0; left: 0; right: 0; bottom: 0; background: rgba(0,0,0,0.5); display: flex; align-items: flex-end; justify-content: center; z-index: 100; }
.dialog { width: 100%; max-height: 85vh; background: #fff; border-radius: 32rpx 32rpx 0 0; padding: 40rpx 40rpx 60rpx; box-sizing: border-box; }
.dialog-title { font-size: 32rpx; font-weight: 700; color: #222; text-align: center; display: block; margin-bottom: 32rpx; }
.form-label { font-size: 26rpx; color: #555; margin-bottom: 10rpx; display: block; margin-top: 20rpx; }
.form-input { width: 100%; height: 88rpx; background: #F5F7FA; border-radius: 12rpx; padding: 0 24rpx; font-size: 28rpx; box-sizing: border-box; }
.form-textarea { width: 100%; height: 120rpx; background: #F5F7FA; border-radius: 12rpx; padding: 16rpx 24rpx; font-size: 26rpx; box-sizing: border-box; }
.type-selector { display: flex; gap: 16rpx; margin-bottom: 8rpx; }
.type-option {
	flex: 1; height: 72rpx; background: #F5F5F5; border-radius: 12rpx;
	display: flex; align-items: center; justify-content: center;
	font-size: 24rpx; color: #666;
	&.selected { background: #FF6B35; color: #fff; }
}
.picker-btn {
	height: 88rpx; background: #F5F7FA; border-radius: 12rpx;
	padding: 0 24rpx; font-size: 28rpx; color: #333;
	display: flex; align-items: center;
}
.dialog-btns { display: flex; gap: 20rpx; margin-top: 32rpx; }
.btn-cancel { flex: 1; height: 96rpx; background: #F5F5F5; border-radius: 16rpx; display: flex; align-items: center; justify-content: center; font-size: 30rpx; color: #666; }
.btn-confirm { flex: 1; height: 96rpx; background: #FF6B35; border-radius: 16rpx; display: flex; align-items: center; justify-content: center; font-size: 30rpx; color: #fff; }

/* 页面 Tab */
.page-tabs { display: flex; background: #fff; border-bottom: 1rpx solid #f0f0f0; }
.page-tab { flex: 1; text-align: center; padding: 28rpx 0; font-size: 28rpx; color: #aaa; }
.tab-active { color: #FF6B35; font-weight: 700; border-bottom: 4rpx solid #FF6B35; }

/* 效果统计 */
.stats-loading, .stats-empty { display: flex; flex-direction: column; align-items: center; padding: 120rpx 0; gap: 20rpx; font-size: 28rpx; color: #bbb; }
.stats-list { padding: 20rpx 24rpx; display: flex; flex-direction: column; gap: 20rpx; padding-bottom: 60rpx; }
.stats-card { background: #fff; border-radius: 20rpx; padding: 28rpx; box-shadow: 0 4rpx 16rpx rgba(0,0,0,0.06); }

.sc-header { display: flex; align-items: center; gap: 12rpx; margin-bottom: 12rpx; }
.sc-type-badge { font-size: 20rpx; padding: 4rpx 14rpx; border-radius: 10rpx; flex-shrink: 0; }
.sc-type-1 { background: #FFF3E0; color: #E65100; }
.sc-type-2 { background: #E8F5E9; color: #1B5E20; }
.sc-type-3 { background: #F3E5F5; color: #4A148C; }
.sc-name { flex: 1; font-size: 30rpx; font-weight: 600; color: #222; }
.sc-status { font-size: 22rpx; padding: 4rpx 16rpx; border-radius: 20rpx; }
.sc-on { background: #E8F5E9; color: #388E3C; }
.sc-off { background: #F5F5F5; color: #999; }
.sc-time { font-size: 22rpx; color: #aaa; margin-bottom: 20rpx; }

.sc-metrics { display: flex; gap: 0; border-top: 1rpx solid #f5f5f5; padding-top: 20rpx; }
.sc-metric { flex: 1; text-align: center; display: flex; flex-direction: column; gap: 8rpx; border-right: 1rpx solid #f5f5f5; }
.sc-metric:last-child { border-right: none; }
.sc-metric-num { font-size: 36rpx; font-weight: 700; color: #FF6B35; }
.sc-metric-label { font-size: 22rpx; color: #aaa; }
.price-text { color: #E53935; }

.sc-progress-wrap { margin-top: 20rpx; }
.sc-progress-label { display: flex; justify-content: space-between; font-size: 22rpx; color: #888; margin-bottom: 10rpx; }
.sc-progress-bg { height: 12rpx; background: #f0f0f0; border-radius: 6rpx; overflow: hidden; }
.sc-progress-bar { height: 100%; background: linear-gradient(90deg, #FF6B35, #FF8C42); border-radius: 6rpx; transition: width 0.5s; }
</style>

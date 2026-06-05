<template>
	<view class="admin-home">
		<!-- 顶部欢迎栏 -->
		<view class="header">
			<view class="header-left">
				<text class="welcome">👋 欢迎，{{ adminName }}</text>
				<text class="role-tag">超级管理员</text>
			</view>
			<view class="logout-btn" @click="logout">退出</view>
		</view>

		<!-- 待审核商户提醒-->
		<view class="pending-banner" v-if="stats.pendingMerchants > 0" @click="go('/pages/admin/merchants/index')">
			<text class="pending-icon">🔔</text>
			<text class="pending-text">有 {{ stats.pendingMerchants }} 个商户申请待审核，点击处理 ›</text>
		</view>

		<!-- 数据概览 -->
		<view class="stat-grid">
			<view class="stat-card blue" @click="go('/pages/admin/users/index')">
				<text class="stat-num">{{ stats.totalUsers || 0 }}</text>
				<text class="stat-label">注册用户</text>
				<text class="stat-icon">👤</text>
			</view>
			<view class="stat-card orange" @click="go('/pages/admin/merchants/index')">
				<text class="stat-num">{{ stats.totalMerchants || 0 }}</text>
				<text class="stat-label">入驻商户</text>
				<view class="pending-badge" v-if="stats.pendingMerchants > 0">
					<text>{{ stats.pendingMerchants }}寰呭</text>
				</view>
				<text class="stat-icon">🏪</text>
			</view>
			<view class="stat-card green" @click="go('/pages/admin/riders/index')">
				<text class="stat-num">{{ stats.totalRiders || 0 }}</text>
				<text class="stat-label">配送骑手</text>
				<text class="stat-icon">🚴</text>
			</view>
			<view class="stat-card red" @click="go('/pages/admin/orders/index')">
				<text class="stat-num">{{ stats.totalOrders || 0 }}</text>
				<text class="stat-label">总订单</text>
				<text class="stat-icon">📦</text>
			</view>
			<view class="stat-card purple" @click="go('/pages/admin/orders/index')">
				<text class="stat-num">{{ stats.todayOrders || 0 }}</text>
				<text class="stat-label">今日订单</text>
				<text class="stat-icon">🔥</text>
			</view>
			<view class="stat-card teal" @click="go('/pages/admin/products/index')">
				<text class="stat-num">{{ stats.totalProducts || 0 }}</text>
				<text class="stat-label">上架商品</text>
				<text class="stat-icon">🥦</text>
			</view>
		</view>

		<!-- API 接口监控 -->
		<view class="section-card">
			<view class="section-header">
				<text class="section-title">接口监控</text>
				<text class="section-sub">今日 {{ apiStats.todayCount || 0 }} 次操作</text>
			</view>
			<view class="monitor-row">
				<view class="monitor-item">
					<text class="monitor-val green">{{ apiStats.successCount || 0 }}</text>
					<text class="monitor-key">今日成功</text>
				</view>
				<view class="monitor-item">
					<text class="monitor-val red">{{ apiStats.failCount || 0 }}</text>
					<text class="monitor-key">今日失败</text>
				</view>
				<view class="monitor-item">
					<text class="monitor-val blue">{{ apiStats.successRate || 100 }}%</text>
					<text class="monitor-key">成功率</text>
				</view>
				<view class="monitor-item">
					<text class="monitor-val purple">{{ apiStats.totalCount || 0 }}</text>
					<text class="monitor-key">累计操作</text>
				</view>
			</view>
			<!-- 近7天趋势小图 -->
			<view class="trend-row" v-if="apiStats.trend && apiStats.trend.length">
				<view class="trend-bar-wrap" v-for="(d, i) in apiStats.trend" :key="i">
					<view class="trend-bar" :style="'height:' + trendBarH(d.count) + 'rpx'"></view>
					<text class="trend-label">{{ d.date }}</text>
				</view>
			</view>
			<!-- 模块分布 -->
			<view class="module-list" v-if="apiStats.modules && apiStats.modules.length">
				<view class="module-row" v-for="(m, i) in apiStats.modules" :key="i">
					<text class="module-name">{{ m.module }}</text>
					<view class="module-bar-bg">
						<view class="module-bar-fill" :style="'width:' + moduleBarW(m.count) + '%'"></view>
					</view>
					<text class="module-count">{{ m.count }}</text>
				</view>
			</view>
			<view class="empty-hint" v-if="!apiStats.todayCount">暂无今日操作记录</view>
		</view>

		<!-- 数据库备份与恢复 -->
		<view class="section-card">
			<view class="section-header">
				<text class="section-title">数据库备份与恢复</text>
				<view class="backup-btn" :class="{ loading: backupLoading }" @click="doBackup">
					<text>{{ backupLoading ? '备份中...' : '立即备份' }}</text>
				</view>
			</view>
			<view class="backup-tip">备份文件保存于服务器 backups/ 目录，点击「恢复」可将数据库还原至该时间点</view>
			<view class="backup-list" v-if="backupFiles.length">
				<view class="backup-item" v-for="(f, i) in pagedBackupFiles" :key="i">
					<text class="backup-icon">🗄️</text>
					<view class="backup-info">
						<text class="backup-name">{{ f.filename }}</text>
						<text class="backup-meta">{{ f.time }} · {{ f.size }}</text>
					</view>
					<view class="restore-btn" :class="{ loading: restoreLoading === f.filename }" @click="doRestore(f)">
						<text>{{ restoreLoading === f.filename ? '恢复中' : '恢复' }}</text>
					</view>
				</view>
			</view>
			<view class="empty-hint" v-else>暂无备份文件</view>
			<!-- 分页控制 -->
			<view class="backup-pager" v-if="backupFiles.length > backupPageSize">
				<view class="pager-btn" :class="{ disabled: backupPage <= 1 }" @click="backupPage > 1 && backupPage--">‹ 上一页</view>
				<text class="pager-info">第 {{ backupPage }} 页 / 共 {{ backupTotalPages }} 页</text>
				<view class="pager-btn" :class="{ disabled: backupPage >= backupTotalPages }" @click="backupPage < backupTotalPages && backupPage++">下一页 ›</view>
			</view>
		</view>

		<!-- 功能菜单 -->
		<view class="menu-section">
			<text class="section-title">管理功能</text>
			<view class="menu-grid">
				<view class="menu-item" v-for="(item, i) in menus" :key="i" @click="go(item.path)">
					<text class="menu-icon" :style="'background:' + item.color">{{ item.icon }}</text>
					<text class="menu-name">{{ item.name }}</text>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
export default {
	data() {
		return {
			adminName: uni.getStorageSync('adminName') || '管理员',
			stats: {},
			apiStats: {},
		backupFiles: [],
		backupLoading: false,
		restoreLoading: '',
		backupPage: 1,
		backupPageSize: 5,
			menus: [
				{ name: '用户管理', icon: '👤', color: '#E3F2FD', path: '/pages/admin/users/index' },
				{ name: '商户管理', icon: '🏪', color: '#FFF3E0', path: '/pages/admin/merchants/index' },
				{ name: '骑手管理', icon: '🚴', color: '#E8F5E9', path: '/pages/admin/riders/index' },
				{ name: '分类&轮播', icon: '🗂️', color: '#F3E5F5', path: '/pages/admin/categories/index' },
				{ name: '操作日志', icon: '📋', color: '#E0F7FA', path: '/pages/admin/logs/index' },
				{ name: '系统配置', icon: '⚙️', color: '#FBE9E7', path: '/pages/admin/config/index' },
			]
		}
	},
	computed: {
		trendMax() {
			if (!this.apiStats.trend || !this.apiStats.trend.length) return 1
			return Math.max(1, ...this.apiStats.trend.map(d => d.count))
		},
		moduleMax() {
			if (!this.apiStats.modules || !this.apiStats.modules.length) return 1
			return Math.max(1, ...this.apiStats.modules.map(m => m.count))
		},
		pagedBackupFiles() {
			const start = (this.backupPage - 1) * this.backupPageSize
			return this.backupFiles.slice(start, start + this.backupPageSize)
		},
		backupTotalPages() {
			return Math.ceil(this.backupFiles.length / this.backupPageSize)
		}
	},
	onShow() {
		if (!uni.getStorageSync('adminToken')) {
			return uni.reLaunch({ url: '/pages/admin/login/index' })
		}
		this.loadDashboard()
		this.loadApiStats()
		this.loadBackupList()
	},
	methods: {
		async loadDashboard() {
			try {
				this.stats = await this.$api.adminAPI.dashboard()
			} catch (e) {}
		},
		async loadApiStats() {
			try {
				this.apiStats = await this.$api.adminAPI.apiStats()
			} catch (e) {}
		},
		async loadBackupList() {
			try {
				this.backupFiles = await this.$api.adminAPI.backupList() || []
			} catch (e) {}
		},
		async doBackup() {
			if (this.backupLoading) return
			this.backupLoading = true
			try {
				const res = await this.$api.adminAPI.backup()
				uni.showToast({ title: `备份成功：${res.size}`, icon: 'none' })
				await this.loadBackupList()
			} catch (e) {
				uni.showModal({ title: '备份失败', content: String(e && e.message || e), showCancel: false })
			} finally {
				this.backupLoading = false
			}
		},
		doRestore(f) {
			uni.showModal({
				title: '⚠️ 确认恢复数据库',
				content: `将用「${f.filename}」覆盖当前数据库，所有在此之后的数据将丢失，确认继续？`,
				confirmText: '确认恢复',
				confirmColor: '#f5433d',
				success: async (res) => {
					if (!res.confirm) return
					this.restoreLoading = f.filename
					uni.showLoading({ title: '恢复中，请勿关闭...', mask: true })
					try {
						await this.$api.adminAPI.restore(f.filename)
						uni.hideLoading()
						uni.showToast({ title: '数据库恢复成功', icon: 'success', duration: 2000 })
					} catch (e) {
						uni.hideLoading()
						uni.showModal({ title: '恢复失败', content: String(e && e.message || e), showCancel: false })
					} finally {
						this.restoreLoading = ''
					}
				}
			})
		},
		trendBarH(count) {
			const max = this.trendMax
			return Math.max(4, Math.round((count / max) * 60))
		},
		moduleBarW(count) {
			const max = this.moduleMax
			return Math.round((count / max) * 100)
		},
		go(path) { uni.navigateTo({ url: path }) },
		logout() {
			uni.showModal({
				title: '确认退出', content: '确定要退出管理后台吗？',
				success: (res) => {
					if (res.confirm) {
						uni.removeStorageSync('adminToken')
						uni.removeStorageSync('userRole')
						uni.reLaunch({ url: '/pages/admin/login/index' })
					}
				}
			})
		}
	}
}
</script>

<style lang="scss" scoped>
.admin-home { min-height: 100vh; background: #F0F4FF; padding-bottom: 40rpx; }

.header {
	background: linear-gradient(135deg, #1565C0, #42A5F5);
	padding: 80rpx 32rpx 40rpx;
	display: flex;
	justify-content: space-between;
	align-items: flex-end;
}
.header-left { display: flex; flex-direction: column; gap: 8rpx; }
.welcome { font-size: 32rpx; color: #fff; font-weight: 600; }
.role-tag {
	font-size: 22rpx; color: rgba(255,255,255,0.9);
	background: rgba(255,255,255,0.2); padding: 4rpx 16rpx; border-radius: 20rpx;
	align-self: flex-start;
}
.logout-btn {
	font-size: 26rpx; color: rgba(255,255,255,0.9);
	background: rgba(255,255,255,0.2);
	padding: 10rpx 24rpx; border-radius: 20rpx;
}

/* 待审核告彁閱掓潯 */
.pending-banner {
	display: flex;
	align-items: center;
	gap: 12rpx;
	background: #FFF3E0;
	border-left: 8rpx solid #FF9800;
	padding: 20rpx 24rpx;
	margin: 16rpx 24rpx 0;
	border-radius: 0 12rpx 12rpx 0;
}
.pending-icon { font-size: 30rpx; }
.pending-text { font-size: 26rpx; color: #E65100; font-weight: 500; }
.pending-badge {
	position: absolute;
	top: 10rpx; right: 10rpx;
	background: #FF3D00;
	color: #fff;
	font-size: 18rpx;
	padding: 2rpx 10rpx;
	border-radius: 20rpx;
}

.stat-grid {
	display: grid;
	grid-template-columns: repeat(3, 1fr);
	gap: 16rpx;
	padding: 24rpx 24rpx 8rpx;
}
.stat-card {
	border-radius: 16rpx;
	padding: 24rpx 20rpx;
	display: flex;
	flex-direction: column;
	position: relative;
	overflow: hidden;
	&.blue { background: #1976D2; }
	&.orange { background: #F57C00; }
	&.green { background: #388E3C; }
	&.red { background: #D32F2F; }
	&.purple { background: #7B1FA2; }
	&.teal { background: #00796B; }
}
.stat-num { font-size: 44rpx; font-weight: 700; color: #fff; }
.stat-label { font-size: 22rpx; color: rgba(255,255,255,0.8); margin-top: 4rpx; }
.stat-icon { position: absolute; right: 12rpx; top: 12rpx; font-size: 40rpx; opacity: 0.5; }

/* ---- 通用卡片区块 ---- */
.section-card {
	background: #fff;
	border-radius: 16rpx;
	padding: 28rpx 24rpx 20rpx;
	margin: 16rpx 24rpx 0;
	box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06);
}
.section-header {
	display: flex;
	justify-content: space-between;
	align-items: center;
	margin-bottom: 20rpx;
}
.section-sub { font-size: 22rpx; color: #999; }

/* ---- 监控数字行 ---- */
.monitor-row {
	display: flex;
	gap: 0;
	margin-bottom: 20rpx;
}
.monitor-item {
	flex: 1;
	display: flex;
	flex-direction: column;
	align-items: center;
	gap: 6rpx;
}
.monitor-val { font-size: 36rpx; font-weight: 700; }
.monitor-val.green { color: #388E3C; }
.monitor-val.red   { color: #D32F2F; }
.monitor-val.blue  { color: #1976D2; }
.monitor-val.purple { color: #7B1FA2; }
.monitor-key { font-size: 20rpx; color: #999; }

/* ---- 7天趋势小图 ---- */
.trend-row {
	display: flex;
	align-items: flex-end;
	gap: 6rpx;
	height: 90rpx;
	margin-bottom: 20rpx;
	padding: 0 4rpx;
}
.trend-bar-wrap {
	flex: 1;
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: flex-end;
	gap: 4rpx;
}
.trend-bar {
	width: 100%;
	background: #42A5F5;
	border-radius: 4rpx 4rpx 0 0;
	min-height: 4rpx;
}
.trend-label { font-size: 16rpx; color: #bbb; white-space: nowrap; }

/* ---- 模块分布 ---- */
.module-list { display: flex; flex-direction: column; gap: 12rpx; }
.module-row { display: flex; align-items: center; gap: 12rpx; }
.module-name { font-size: 22rpx; color: #555; width: 120rpx; flex-shrink: 0; }
.module-bar-bg { flex: 1; height: 14rpx; background: #F0F4FF; border-radius: 8rpx; overflow: hidden; }
.module-bar-fill { height: 100%; background: linear-gradient(90deg, #42A5F5, #1565C0); border-radius: 8rpx; }
.module-count { font-size: 22rpx; color: #333; width: 40rpx; text-align: right; }

/* ---- 备份区块 ---- */
.backup-btn {
	background: #1565C0;
	color: #fff;
	font-size: 24rpx;
	padding: 10rpx 28rpx;
	border-radius: 24rpx;
	&.loading { background: #90CAF9; }
}
.backup-tip { font-size: 22rpx; color: #aaa; margin-bottom: 16rpx; }
.backup-list { display: flex; flex-direction: column; gap: 12rpx; }
.backup-item {
	display: flex;
	align-items: center;
	gap: 16rpx;
	background: #F8FAFF;
	border-radius: 10rpx;
	padding: 14rpx 16rpx;
}
.backup-icon { font-size: 36rpx; }
.backup-info { display: flex; flex-direction: column; gap: 4rpx; flex: 1; }
.backup-name { font-size: 24rpx; color: #333; }
.backup-meta { font-size: 20rpx; color: #999; }
.restore-btn {
	flex-shrink: 0;
	padding: 10rpx 28rpx;
	background: #FF6B35;
	color: #fff;
	border-radius: 30rpx;
	font-size: 22rpx;
	font-weight: 600;
}
.restore-btn.loading {
	background: #bbb;
}

.empty-hint { font-size: 24rpx; color: #bbb; text-align: center; padding: 20rpx 0; }
.backup-pager {
	display: flex; align-items: center; justify-content: space-between;
	margin-top: 20rpx; padding-top: 16rpx; border-top: 1rpx solid #f0f0f0;
}
.pager-btn {
	font-size: 24rpx; color: #1565C0; padding: 8rpx 20rpx;
	background: #E3F2FD; border-radius: 20rpx;
	&.disabled { color: #bbb; background: #f5f5f5; }
}
.pager-info { font-size: 22rpx; color: #999; }

.menu-section { padding: 24rpx; }
.section-title { font-size: 28rpx; font-weight: 600; color: #333; margin-bottom: 20rpx; display: block; }
.menu-grid {
	display: grid;
	grid-template-columns: repeat(3, 1fr);
	gap: 20rpx;
}
.menu-item {
	background: #fff;
	border-radius: 16rpx;
	padding: 28rpx 16rpx;
	display: flex;
	flex-direction: column;
	align-items: center;
	gap: 12rpx;
	box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06);
}
.menu-icon {
	width: 80rpx; height: 80rpx;
	border-radius: 20rpx;
	display: flex; align-items: center; justify-content: center;
	font-size: 40rpx;
}
.menu-name { font-size: 24rpx; color: #333; }
</style>

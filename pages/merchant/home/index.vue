<template>
	<view class="merchant-home">
		<!-- 加载骨架屏 -->
		<skeleton v-if="pageLoading" type="dashboard" style="padding:20rpx"></skeleton>

		<!-- 店铺信息头部 -->
		<view class="shop-header">
			<view class="shop-info">
				<view class="shop-logo" @click="showEditDialog">
					<image v-if="shopInfo.logo" :src="shopLogoUrl" class="logo-img" mode="aspectFill" />
					<text v-else class="logo-emoji">🏪</text>
					<view class="logo-edit-badge"><text>✏️</text></view>
				</view>
				<view class="shop-detail">
					<text class="shop-name">{{ shopInfo.name || '我的店铺' }}</text>
					<text class="shop-desc">{{ shopInfo.description || '点击头像编辑店铺信息' }}</text>
				</view>
			</view>
			<view :class="['open-toggle', shopInfo.isOpen ? 'open' : 'closed']" @click="toggleOpen">
				<text>{{ shopInfo.isOpen ? '营业中' : '已打烊' }}</text>
			</view>
		</view>

		<!-- 编辑店铺信息弹窗 -->
	<view class="dialog-mask" v-if="showEdit" @click="showEdit = false">
		<view class="edit-dialog" @click.stop>
			<text class="dialog-title">编辑店铺信息</text>

			<!-- 店铺 Logo -->
			<view class="form-item">
				<text class="form-label">店铺头像</text>
				<view class="logo-upload" @click="chooseLogoImage">
					<image v-if="editForm.logo" :src="logoPreviewUrl" class="logo-preview" mode="aspectFill" />
					<view v-else class="logo-placeholder">
						<text>🏪</text>
						<text class="upload-tip">点击上传</text>
					</view>
				</view>
			</view>

				<!-- 店铺名称 -->
				<view class="form-item">
					<text class="form-label">店铺名称</text>
					<input class="form-input" v-model="editForm.name" placeholder="请输入店铺名称" maxlength="20" />
				</view>

				<!-- 店铺描述 -->
				<view class="form-item">
					<text class="form-label">店铺描述</text>
					<input class="form-input" v-model="editForm.description" placeholder="一句话介绍你的店铺" maxlength="50" />
				</view>

				<!-- 店铺地址 -->
				<view class="form-item">
					<text class="form-label">店铺地址</text>
					<input class="form-input" v-model="editForm.shopAddress" placeholder="请输入店铺地址（骑手导航用）" maxlength="200" />
				</view>

				<!-- 店铺公告 -->
				<view class="form-item">
					<text class="form-label">店铺公告</text>
					<textarea class="form-textarea" v-model="editForm.notice" placeholder="活动信息、营业时间等（选填）" maxlength="100" />
				</view>

				<view class="dialog-btns">
					<view class="dialog-btn cancel" @click="showEdit = false">取消</view>
					<view class="dialog-btn confirm" @click="saveShopInfo">保存</view>
				</view>
			</view>
		</view>

		<!-- 数据看板 -->
		<view class="dashboard-section">
			<text class="section-title">数据看板</text>
			<!-- 今日数据 -->
			<view class="dash-group-title">今日</view>
			<view class="data-grid">
				<view class="data-card" v-for="(item, i) in todayData" :key="i">
					<text class="data-value" :style="'color:' + item.color">{{ item.value }}</text>
					<text class="data-label">{{ item.label }}</text>
				</view>
			</view>
			<!-- 累计数据 -->
			<view class="dash-group-title" style="margin-top:24rpx;">累计</view>
			<view class="data-grid">
				<view class="data-card" v-for="(item, i) in totalData" :key="i">
					<text class="data-value" :style="'color:' + item.color">{{ item.value }}</text>
					<text class="data-label">{{ item.label }}</text>
				</view>
			</view>
		</view>

	<!-- 近7日趋势图表 -->
	<view class="trend-section card">
		<view class="chart-header">
			<text class="section-title" style="margin:0">近7日趋势</text>
			<view class="chart-legend">
				<view class="legend-item"><view class="legend-dot dot-order"></view><text>订单数</text></view>
				<view class="legend-item"><view class="legend-dot dot-sales"></view><text>销售额</text></view>
			</view>
		</view>

		<!-- 柱状图 -->
		<view class="bar-chart">
			<view class="bar-y-axis">
				<text class="y-label">{{ maxSales }}</text>
				<text class="y-label">{{ Math.round(maxSales / 2) }}</text>
				<text class="y-label">0</text>
			</view>
			<view class="bar-area">
				<!-- 网格线 -->
				<view class="grid-line" style="top:0%"></view>
				<view class="grid-line" style="top:50%"></view>
				<view class="grid-line" style="top:100%"></view>

				<view class="bar-group" v-for="(day, i) in weeklyData" :key="i">
					<view class="bar-cols">
						<!-- 订单柱 -->
						<view class="bar-col bar-order"
							:style="'height:' + orderBarH(day.orders) + '%'"
							:class="i === 6 ? 'bar-today' : ''">
						</view>
						<!-- 销售额柱 -->
						<view class="bar-col bar-sales"
							:style="'height:' + barWidth(day.sales) + '%'"
							:class="i === 6 ? 'bar-today' : ''">
						</view>
					</view>
					<text class="bar-date" :class="i === 6 ? 'date-today' : ''">{{ day.date }}</text>
				</view>
			</view>
		</view>

		<!-- 数字汇总行 -->
		<view class="chart-summary">
			<view class="cs-item" v-for="(day, i) in weeklyData" :key="i" :class="i === 6 ? 'cs-today' : ''">
				<text class="cs-orders">{{ day.orders }}</text>
				<text class="cs-sales">¥{{ day.sales }}</text>
			</view>
		</view>
	</view>

		<!-- 待处理订单提醒-->
		<view class="pending-section card" v-if="pendingOrders.length > 0" @click="goOrders(1)">
			<view class="pending-header">
				<text class="pending-title">🔔 待接单</text>
				<text class="pending-badge">{{ pendingOrders.length }}绗</text>
			</view>
			<view class="pending-item" v-for="(order, i) in pendingOrders.slice(0,2)" :key="i">
				<text class="pending-no">{{ order.orderNo }}</text>
				<text class="pending-amount">¥{{ order.payAmount }}</text>
			</view>
			<text class="pending-more" v-if="pendingOrders.length > 2">查看全部 ›</text>
		</view>

		<!-- 低库存提醒 -->
		<view class="warning-section card" v-if="lowStockList.length > 0">
			<view class="warning-header">
				<text class="warning-title">⚠️ 库存预警</text>
				<text class="warning-count">{{ lowStockList.length }} 件商品</text>
			</view>
			<view class="warning-item" v-for="(item, i) in lowStockList.slice(0,3)" :key="i">
				<text class="warning-name">{{ item.name }}</text>
				<text class="warning-stock" style="color:#FF4444">剩余{{ item.stock }}{{ item.unit }}</text>
			</view>
		</view>

		<!-- 快捷功能入口 -->
		<view class="quick-menu card">
			<text class="section-title" style="padding: 20rpx 30rpx 10rpx; display: block;">管理功能</text>
			<view class="menu-grid">
				<view class="menu-item" v-for="(item, i) in menuList" :key="i" @click="goPage(item.path)">
					<view class="menu-icon" :style="'background:' + item.color">
						<text class="menu-emoji">{{ item.icon }}</text>
					</view>
					<text class="menu-name">{{ item.name }}</text>
					<view class="menu-badge" v-if="item.badge">
						<text>{{ item.badge }}</text>
					</view>
				</view>
			</view>
		</view>

		<!-- 退出登录-->
		<view class="logout-btn" @click="logout">
			<text>退出商户端</text>
		</view>
	</view>
</template>

<script>
	import Skeleton from '@/components/skeleton/skeleton.vue'
	import { getImageUrl } from '@/utils/api.js'
	export default {
		components: { Skeleton },
		data() {
			return {
				pageLoading: false,
				showEdit: false,
		editForm: { name: '', description: '', notice: '', logo: '', shopAddress: '' },
		shopInfo: { name: '', description: '', notice: '', logo: '', shopAddress: '', isOpen: false },
				todayData: [
					{ label: '今日订单', value: '-', color: '#FF6B35' },
					{ label: '今日销售额(¥)', value: '-', color: '#4CAF50' },
					{ label: '待接单', value: '-', color: '#FF4444' }
				],
				totalData: [
					{ label: '总订单', value: '-', color: '#2196F3' },
					{ label: '总营收', value: '-', color: '#9C27B0' },
					{ label: '商品总数', value: '-', color: '#FF9800' }
				],
				weeklyData: [],
				pendingOrders: [],
			lowStockList: [],
			stockAlertShown: false,
			menuList: [
					{ name: '商品管理', icon: '📦', color: '#FF6B35', path: '/pages/merchant/products/index', badge: '' },
					{ name: '订单管理', icon: '📋', color: '#4CAF50', path: '/pages/merchant/orders/index', badge: '' },
					{ name: '优惠券', icon: '🎫', color: '#9C27B0', path: '/pages/merchant/coupons/index', badge: '' },
					{ name: '促销活动', icon: '🎁', color: '#FF5722', path: '/pages/merchant/promotions/index', badge: '' },
			{ name: '库存盘点', icon: '📊', color: '#00BCD4', path: '/pages/merchant/stocktake/index', badge: '' },
			{ name: '评价管理', icon: '⭐', color: '#FFB300', path: '/pages/merchant/reviews/index', badge: '' },
			{ name: '用户消息', icon: '💬', color: '#2196F3', path: '/pages/chat/list', badge: '' },
			{ name: '账号设置', icon: '👤', color: '#607D8B', path: '/pages/merchant/account/index', badge: '' }
				]
			}
		},
	computed: {
		maxSales() {
			if (!this.weeklyData.length) return 0
			return Math.max(...this.weeklyData.map(d => Math.round(parseFloat(d.sales) || 0)))
		},
		logoPreviewUrl() {
			const logo = this.editForm.logo
			if (!logo) return ''
			return getImageUrl(logo) || logo
		},
		shopLogoUrl() {
			const logo = this.shopInfo.logo
			if (!logo) return ''
			return getImageUrl(logo) || logo
		}
	},
		onShow() {
			this.loadData()
		},
		methods: {
		async loadData() {
			this.pageLoading = true
			try {
				const [info, dash, pending, lowStock] = await Promise.all([
						this.$api.merchantAPI.info(),
						this.$api.merchantAPI.dashboard(),
						this.$api.merchantAPI.orderList({ status: 1, page: 1, size: 5 }),
						this.$api.merchantAPI.lowStock()
					])
			// 店铺信息
			this.shopInfo = { name: info.name || '我的店铺', description: info.description || '', notice: info.notice || '', logo: info.logo || '', shopAddress: info.shopAddress || '', isOpen: info.isOpen === 1 }
				// 数据看板 - 今日
				this.todayData[0].value = String(dash.todayOrders || 0)
				this.todayData[1].value = '¥' + (dash.todaySales || '0.00')
				this.todayData[2].value = String(dash.pendingOrders || 0)
				// 数据看板 - 累计
				this.totalData[0].value = String(dash.totalOrders || 0)
				this.totalData[1].value = '¥' + (dash.totalSales || '0.00')
				this.totalData[2].value = String(dash.totalProducts || 0)
				// 功能
				this.weeklyData = (dash.weekly || []).map(d => ({
					date: d.date,
					orders: d.orders || 0,
					sales: d.sales || '0.00'
				}))
			// 待接单
			const records = pending.records || []
			this.pendingOrders = records.map(r => r.order || r)
			this.menuList[1].badge = dash.pendingOrders > 0 ? String(dash.pendingOrders) : ''
			// 低库存
			this.lowStockList = lowStock || []
				this.menuList[3].badge = this.lowStockList.length > 0 ? String(this.lowStockList.length) : ''
			// 库存预警弹窗（每次进入首页只弹一次）
			if (this.lowStockList.length > 0 && !this.stockAlertShown) {
				this.stockAlertShown = true
				const names = this.lowStockList.slice(0, 3).map(p => p.name).join('、')
				const extra = this.lowStockList.length > 3 ? ` 等 ${this.lowStockList.length} 件` : ''
				uni.showModal({
					title: '⚠️ 库存预警',
					content: `${names}${extra}库存不足，请及时补货！`,
					confirmText: '去处理',
					cancelText: '稍后',
					success: (res) => {
						if (res.confirm) uni.navigateTo({ url: '/pages/merchant/products/index' })
					}
				})
			}
			} catch (e) {
				console.error('加载商户数据失败', e)
			} finally {
				this.pageLoading = false
			}
		},
		async toggleOpen() {
				try {
					const res = await this.$api.merchantAPI.toggleOpen()
					this.shopInfo.isOpen = res.isOpen === 1
					uni.showToast({ title: this.shopInfo.isOpen ? '店铺已开始营业' : '店铺已打烊', icon: 'none' })
				} catch (e) {}
			},
			goOrders(status) {
				uni.navigateTo({ url: '/pages/merchant/orders/index?status=' + status })
			},
		showEditDialog() {
			this.editForm = {
				name: this.shopInfo.name,
				description: this.shopInfo.description,
				notice: this.shopInfo.notice,
				logo: this.shopInfo.logo,
				shopAddress: this.shopInfo.shopAddress
			}
			this.showEdit = true
		},
			async chooseLogoImage() {
				uni.chooseImage({
					count: 1, sizeType: ['compressed'], sourceType: ['album', 'camera'],
					success: async (res) => {
						uni.showLoading({ title: '上传中...' })
						try {
							const url = await this.$api.uploadImage(res.tempFilePaths[0])
							this.editForm.logo = url
						} catch (e) {
							uni.showToast({ title: '上传失败', icon: 'none' })
						} finally { uni.hideLoading() }
					}
				})
			},
			async saveShopInfo() {
				if (!this.editForm.name.trim()) {
					uni.showToast({ title: '店铺名称不能为空', icon: 'none' })
					return
				}
				try {
				await this.$api.merchantAPI.updateInfo({
					name: this.editForm.name.trim(),
					description: this.editForm.description.trim(),
					notice: this.editForm.notice.trim(),
					logo: this.editForm.logo,
					shopAddress: this.editForm.shopAddress.trim()
				})
				// 更新本地显示
				this.shopInfo.name = this.editForm.name.trim()
				this.shopInfo.description = this.editForm.description.trim()
				this.shopInfo.notice = this.editForm.notice.trim()
				this.shopInfo.logo = this.editForm.logo
				this.shopInfo.shopAddress = this.editForm.shopAddress.trim()
					this.showEdit = false
					uni.showToast({ title: '保存成功', icon: 'success' })
				} catch (e) {
					uni.showToast({ title: '保存失败', icon: 'none' })
				}
			},
		barWidth(sales) {
			if (!this.weeklyData.length) return 0
			const max = Math.max(...this.weeklyData.map(d => parseFloat(d.sales) || 0))
			if (max === 0) return 4 // 最小高度避免全零时不可见
			return Math.max(4, Math.round((parseFloat(sales) / max) * 90))
		},
		orderBarH(orders) {
			if (!this.weeklyData.length) return 0
			const max = Math.max(...this.weeklyData.map(d => parseInt(d.orders) || 0))
			if (max === 0) return 4
			return Math.max(4, Math.round((parseInt(orders) / max) * 90))
		},
			goPage(path) {
				if (path) uni.navigateTo({ url: path })
			},
			logout() {
				uni.showModal({
					title: '提示',
					content: '确认退出商户端？',
					success: (res) => {
						if (res.confirm) {
							uni.removeStorageSync('merchantToken')
							uni.reLaunch({ url: '/pages/login/login' })
						}
					}
				})
			}
		}
	}
</script>

<style scoped>
.merchant-home {
	min-height: 100vh;
	background: #F5F5F5;
	padding-bottom: 40rpx;
}

.shop-header {
	background: linear-gradient(135deg, #FF6B35, #FF8C5A);
	padding: 40rpx 30rpx;
	display: flex;
	align-items: center;
	justify-content: space-between;
}

.shop-info {
	display: flex;
	align-items: center;
	gap: 20rpx;
}

.shop-logo {
	width: 90rpx;
	height: 90rpx;
	background: rgba(255,255,255,0.25);
	border-radius: 50%;
	display: flex;
	align-items: center;
	justify-content: center;
}

.logo-emoji { font-size: 48rpx; }

.shop-name {
	font-size: 34rpx;
	font-weight: bold;
	color: #fff;
	display: block;
}

.shop-desc {
	font-size: 24rpx;
	color: rgba(255,255,255,0.8);
	margin-top: 6rpx;
	display: block;
}

.open-toggle {
	padding: 12rpx 28rpx;
	border-radius: 40rpx;
	font-size: 26rpx;
	font-weight: bold;
}

.open-toggle.open {
	background: #4CAF50;
	color: #fff;
}

.open-toggle.closed {
	background: rgba(255,255,255,0.3);
	color: #fff;
}

.dashboard-section {
	background: #fff;
	margin: 20rpx;
	border-radius: 20rpx;
	padding: 30rpx;
}

.section-title {
	font-size: 30rpx;
	font-weight: bold;
	color: #333;
	display: block;
	margin-bottom: 24rpx;
}

.data-grid {
	display: grid;
	grid-template-columns: repeat(4, 1fr);
	gap: 20rpx;
}

.data-card {
	text-align: center;
	background: #FFF8F5;
	border-radius: 12rpx;
	padding: 20rpx 10rpx;
}

.data-value {
	font-size: 36rpx;
	font-weight: bold;
	display: block;
}

.data-label {
	font-size: 22rpx;
	color: #999;
	margin-top: 6rpx;
	display: block;
}

.dash-group-title {
	font-size: 22rpx;
	color: #FF6B35;
	font-weight: 600;
	margin-bottom: 12rpx;
	padding-left: 4rpx;
}

/* 趋势表格 */
.trend-section {
	margin: 0 20rpx 20rpx;
	padding: 24rpx 30rpx;
	background: #fff;
	border-radius: 20rpx;
}

/* 图表头部 */
.chart-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 24rpx; }
.chart-legend { display: flex; gap: 20rpx; }
.legend-item { display: flex; align-items: center; gap: 8rpx; font-size: 22rpx; color: #888; }
.legend-dot { width: 16rpx; height: 16rpx; border-radius: 4rpx; }
.dot-order { background: #FF6B35; }
.dot-sales { background: #4CAF50; }

/* 柱状图主体 */
.bar-chart { display: flex; height: 280rpx; }
.bar-y-axis {
	width: 72rpx; display: flex; flex-direction: column; justify-content: space-between;
	align-items: flex-end; padding-right: 10rpx; padding-bottom: 40rpx;
}
.y-label { font-size: 18rpx; color: #ccc; }
.bar-area {
	flex: 1; display: flex; align-items: flex-end; gap: 10rpx;
	position: relative; border-left: 1rpx solid #f0f0f0; padding-bottom: 40rpx;
}
.grid-line {
	position: absolute; left: 0; right: 0; height: 1rpx;
	background: #f5f5f5; pointer-events: none;
}
.bar-group {
	flex: 1; display: flex; flex-direction: column; align-items: center;
	height: 100%; justify-content: flex-end;
}
.bar-cols { display: flex; gap: 4rpx; align-items: flex-end; width: 100%; justify-content: center; }
.bar-col {
	width: 18rpx; border-radius: 4rpx 4rpx 0 0;
	transition: height 0.4s cubic-bezier(.22,.61,.36,1);
}
.bar-order { background: linear-gradient(180deg, #FF6B35, #FFB347); }
.bar-sales { background: linear-gradient(180deg, #4CAF50, #81C784); }
.bar-today .bar-order, .bar-today { opacity: 1; }
.bar-date { font-size: 18rpx; color: #bbb; margin-top: 8rpx; white-space: nowrap; }
.date-today { color: #FF6B35; font-weight: 700; }

/* 汇总行 */
.chart-summary { display: flex; margin-top: 16rpx; border-top: 1rpx solid #f5f5f5; padding-top: 12rpx; }
.cs-item { flex: 1; display: flex; flex-direction: column; align-items: center; gap: 4rpx; }
.cs-orders { font-size: 20rpx; color: #FF6B35; font-weight: 600; }
.cs-sales { font-size: 18rpx; color: #4CAF50; }
.cs-today .cs-orders, .cs-today .cs-sales { font-weight: 700; }

.pending-section {
	margin: 0 20rpx 20rpx;
	padding: 24rpx 30rpx;
	background: #fff;
	border-radius: 20rpx;
	border-left: 6rpx solid #FF4444;
}

.pending-header {
	display: flex;
	justify-content: space-between;
	align-items: center;
	margin-bottom: 16rpx;
}

.pending-title { font-size: 30rpx; font-weight: bold; color: #333; }

.pending-badge {
	background: #FF4444;
	color: #fff;
	font-size: 22rpx;
	padding: 4rpx 16rpx;
	border-radius: 20rpx;
}

.pending-item {
	display: flex;
	justify-content: space-between;
	padding: 10rpx 0;
	border-bottom: 1rpx solid #f5f5f5;
}

.pending-no { font-size: 26rpx; color: #666; }
.pending-amount { font-size: 26rpx; color: #FF4444; font-weight: bold; }
.pending-more { font-size: 24rpx; color: #FF6B35; margin-top: 12rpx; display: block; text-align: right; }

.warning-section {
	margin: 0 20rpx 20rpx;
	padding: 24rpx 30rpx;
	background: #fff;
	border-radius: 20rpx;
	border-left: 6rpx solid #FF9800;
}

.warning-header {
	display: flex;
	justify-content: space-between;
	margin-bottom: 16rpx;
}

.warning-title { font-size: 30rpx; font-weight: bold; color: #333; }
.warning-count { font-size: 24rpx; color: #FF9800; }

.warning-item {
	display: flex;
	justify-content: space-between;
	padding: 10rpx 0;
	border-bottom: 1rpx solid #f5f5f5;
}

.warning-name { font-size: 26rpx; color: #666; }
.warning-stock { font-size: 26rpx; font-weight: bold; }

.quick-menu {
	margin: 0 20rpx 20rpx;
	background: #fff;
	border-radius: 20rpx;
	padding-bottom: 20rpx;
}

.menu-grid {
	display: grid;
	grid-template-columns: repeat(4, 1fr);
	gap: 20rpx;
	padding: 10rpx 20rpx 20rpx;
}

.menu-item {
	display: flex;
	flex-direction: column;
	align-items: center;
	gap: 10rpx;
	position: relative;
}

.menu-icon {
	width: 100rpx;
	height: 100rpx;
	border-radius: 24rpx;
	display: flex;
	align-items: center;
	justify-content: center;
}

.menu-emoji { font-size: 48rpx; }
.menu-name { font-size: 24rpx; color: #555; }

.menu-badge {
	position: absolute;
	top: -8rpx;
	right: 8rpx;
	background: #FF4444;
	color: #fff;
	font-size: 18rpx;
	padding: 2rpx 10rpx;
	border-radius: 20rpx;
	min-width: 32rpx;
	text-align: center;
}

.logout-btn {
	margin: 0 20rpx;
	background: #fff;
	border-radius: 16rpx;
	height: 88rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	font-size: 30rpx;
	color: #FF4444;
}

/* 店铺头像 */
.logo-img {
	width: 90rpx; height: 90rpx;
	border-radius: 50%; object-fit: cover;
}
.logo-edit-badge {
	position: absolute; bottom: -4rpx; right: -4rpx;
	background: #fff; border-radius: 50%;
	width: 34rpx; height: 34rpx;
	display: flex; align-items: center; justify-content: center;
	font-size: 18rpx;
}
.shop-logo { position: relative; cursor: pointer; }

/* 编辑弹窗 */
.dialog-mask {
	position: fixed; inset: 0;
	background: rgba(0,0,0,0.5);
	z-index: 999;
	display: flex; align-items: center; justify-content: center;
}
.edit-dialog {
	width: 660rpx; background: #fff;
	border-radius: 24rpx; padding: 40rpx 36rpx;
	max-height: 90vh; overflow-y: auto;
}
.dialog-title {
	font-size: 34rpx; font-weight: 700; color: #333;
	text-align: center; display: block; margin-bottom: 36rpx;
}
.form-item { margin-bottom: 28rpx; }
.form-label { font-size: 26rpx; color: #666; display: block; margin-bottom: 12rpx; }
.form-input {
	width: 100%; height: 80rpx; background: #f8f8f8;
	border-radius: 12rpx; padding: 0 24rpx;
	font-size: 28rpx; color: #333; box-sizing: border-box;
}
.form-textarea {
	width: 100%; height: 120rpx; background: #f8f8f8;
	border-radius: 12rpx; padding: 16rpx 24rpx;
	font-size: 28rpx; color: #333; box-sizing: border-box;
}
.logo-upload {
	width: 120rpx; height: 120rpx;
	border-radius: 16rpx; overflow: hidden;
}
.logo-preview { width: 100%; height: 100%; object-fit: cover; }
.logo-placeholder {
	width: 100%; height: 100%;
	background: #f0f0f0;
	display: flex; flex-direction: column;
	align-items: center; justify-content: center;
	font-size: 40rpx; gap: 6rpx;
}
.upload-tip { font-size: 20rpx; color: #999; }
.dialog-btns {
	display: flex; gap: 20rpx; margin-top: 36rpx;
}
.dialog-btn {
	flex: 1; height: 88rpx; border-radius: 44rpx;
	display: flex; align-items: center; justify-content: center;
	font-size: 30rpx; font-weight: 600;
}
.dialog-btn.cancel { background: #f5f5f5; color: #666; }
.dialog-btn.confirm { background: #FF6B35; color: #fff; }
</style>

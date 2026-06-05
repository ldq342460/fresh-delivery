<template>
	<view class="profile-page">

		<!-- ===== 游客态 ===== -->
		<view v-if="!isLoggedIn" class="guest-wrap">
			<!-- 顶部绿色区域 -->
			<view class="guest-header">
				<view class="guest-avatar-box">
					<!-- CSS 绿芽头像 -->
					<view class="sprout-avatar">
						<view class="sprout-stem"></view>
						<view class="sprout-leaf sprout-leaf-l"></view>
						<view class="sprout-leaf sprout-leaf-r"></view>
						<view class="sprout-top"></view>
					</view>
				</view>
				<view class="guest-info">
					<text class="guest-title">登录 / 注册</text>
					<text class="guest-sub">登录后享受购物、优惠券等全部服务</text>
				</view>
				<view class="guest-login-btn" @click="goLogin">
					<text class="guest-login-txt">去登录</text>
					<text class="guest-login-arr">›</text>
				</view>
			</view>

			<!-- 订单状态（未登录态，点击跳转登录） -->
			<view class="order-section card">
				<view class="section-header">
					<text class="section-title">我的订单</text>
					<text class="more-btn" @click="goLogin">全部订单 ›</text>
				</view>
				<view class="order-status-grid">
					<view class="status-item" v-for="(item, index) in orderStatus" :key="index" @click="goLogin">
						<view class="status-icon guest-status-icon" :style="'background:' + item.color">
							<text class="icon-emoji">{{ item.icon }}</text>
						</view>
						<text class="status-name">{{ item.name }}</text>
					</view>
				</view>
			</view>

			<!-- 完整菜单（未登录态，点击跳转登录） -->
			<view class="menu-section card">
				<view class="menu-item" v-for="(item, index) in menuList" :key="index" @click="guestGoPage(item.path)">
					<view class="menu-left">
						<text class="menu-icon">{{ item.icon }}</text>
						<text class="menu-name">{{ item.name }}</text>
					</view>
					<view class="menu-right"><text class="menu-arrow">›</text></view>
				</view>
			</view>
		</view>

		<!-- ===== 已登录态 ===== -->
		<block v-else>
		<!-- 个人信息头部 -->
		<view class="profile-header" @click="goEditProfile">
			<view class="user-info">
				<view class="avatar">
					<image v-if="userInfo.avatar" :src="fullAvatarUrl" class="avatar-img" mode="aspectFill" />
					<text v-else class="avatar-emoji">👤</text>
				</view>
				<view class="user-detail">
					<text class="user-name">{{ userInfo.name }}</text>
					<text class="user-phone">{{ userInfo.phone }}</text>
				</view>
			</view>
			<view class="edit-btn">
				<text class="edit-text">编辑资料 ›</text>
			</view>
		</view>

		<!-- 订单状态 -->
		<view class="order-section card">
			<view class="section-header">
				<text class="section-title">我的订单</text>
				<text class="more-btn" @click="goOrderList">全部订单 ›</text>
			</view>
			<view class="order-status-grid">
				<view class="status-item" v-for="(item, index) in orderStatus" :key="index" @click="goOrderList(item.status)">
					<view class="status-icon" :style="'background:' + item.color">
						<text class="icon-emoji">{{ item.icon }}</text>
					</view>
					<text class="status-name">{{ item.name }}</text>
					<view class="status-badge" v-if="item.count > 0">
						<text>{{ item.count }}</text>
					</view>
				</view>
			</view>
		</view>

		<!-- 功能菜单 -->
		<view class="menu-section card">
			<view class="menu-item" v-for="(item, index) in menuList" :key="index" @click="goPage(item.path)">
				<view class="menu-left">
					<text class="menu-icon">{{ item.icon }}</text>
					<text class="menu-name">{{ item.name }}</text>
				</view>
				<view class="menu-right">
					<text class="menu-badge" v-if="item.badge">{{ item.badge }}</text>
					<text class="menu-arrow">›</text>
				</view>
			</view>
		</view>

		<!-- 退出登录-->
		<view class="logout-section">
			<view class="logout-btn" @click="logout">
				<text>退出登录</text>
			</view>
		</view>
		</block>

		<!-- 关于我们弹窗 -->
		<!-- 系统设置弹窗 -->
		<view class="about-mask" v-if="showSettings" @click.self="showSettings = false">
			<view class="about-modal settings-modal">
				<view class="settings-title">⚙️ 系统设置</view>
				<view class="settings-item">
					<view class="settings-label-col">
						<text class="settings-label">订单状态通知</text>
						<text class="settings-sub">订单接单、发货等状态变更提醒</text>
					</view>
					<view :class="['toggle', notifyOrder ? 'on' : '']" @click="toggleNotifyOrder">
						<view class="toggle-thumb"></view>
					</view>
				</view>
				<view class="settings-item">
					<view class="settings-label-col">
						<text class="settings-label">促销活动通知</text>
						<text class="settings-sub">优惠券到期、限时折扣等活动提醒</text>
					</view>
					<view :class="['toggle', notifyPromo ? 'on' : '']" @click="toggleNotifyPromo">
						<view class="toggle-thumb"></view>
					</view>
				</view>
				<view class="settings-divider"></view>
				<view class="settings-item" @click="clearCache">
					<text class="settings-label">清除缓存</text>
					<text class="settings-arrow">›</text>
				</view>
				<view class="about-close" @click="showSettings = false"><text>关闭</text></view>
			</view>
		</view>

		<view class="about-mask" v-if="showAbout" @click="showAbout = false">
			<view class="about-modal">
				<view class="about-header">
					<text class="about-logo">🥬</text>
					<text class="about-app-name">社区生鲜订购配送系统</text>
					<text class="about-version">版本 v1.0.0</text>
				</view>
				<view class="about-divider"></view>
				<view class="about-body">
					<view class="about-item">
						<text class="about-label">项目简介</text>
						<text class="about-value">基于微信小程序的社区生鲜订购配送系统，支持用户下单、商家管理、骑手配送全流程闭环。</text>
					</view>
					<view class="about-item">
						<text class="about-label">技术栈</text>
						<text class="about-value">前端：UniApp + Vue2 ｜ 后端：Spring Boot 3 + MyBatis-Plus ｜ 数据库：MySQL 8</text>
					</view>
					<view class="about-item">
						<text class="about-label">功能特色</text>
						<text class="about-value">多商户支持、实时库存管理、优惠券系统、骑手地图导航、订单全状态追踪</text>
					</view>
					<view class="about-item">
						<text class="about-label">开发者</text>
						<text class="about-value">ldq · 桂林电子科技大学 · 毕业设计作品</text>
					</view>
				</view>
				<view class="about-close" @click="showAbout = false">
					<text>关闭</text>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	import { getImageUrl } from '@/utils/api.js'
	export default {
		data() {
			return {
				isLoggedIn: false,
				showAbout: false,
				showSettings: false,
				notifyOrder: true,
				notifyPromo: true,
			userInfo: { name: '', phone: '', avatar: '', isVip: false },
			orderStatus: [
				{ name: '待付款', icon: '💳', status: 0, count: 0, color: '#FF4444' },
				{ name: '待发货', icon: '📦', status: 1, count: 0, color: '#FF9800' },
				{ name: '配送中', icon: '🚚', status: 3, count: 0, color: '#2196F3' },
				{ name: '已完成', icon: '✔', status: 4, count: 0, color: '#4CAF50' }
			],
				menuList: [
					{ name: '我的优惠券', icon: '🎫', path: '/pages/coupon/list', badge: '' },
					{ name: '我的收藏', icon: '❤️', path: '/pages/favorite/favorite', badge: '' },
					{ name: '收货地址', icon: '📍', path: '/pages/address/list', badge: '' },
					{ name: '个人资料', icon: '✏️', path: '/pages/profile/edit', badge: '' },
				{ name: '我的消息', icon: '💬', path: '/pages/chat/list', badge: '', msgEntry: true },
				{ name: '系统设置', icon: '⚙️', path: '__settings__', badge: '' },
				{ name: '关于我们', icon: 'ℹ️', path: '__about__', badge: '' }
			]
			}
		},
		computed: {
			fullAvatarUrl() {
				const av = this.userInfo.avatar
				if (!av) return ''
				return getImageUrl(av) || av
			}
		},
		onShow() {
			const token = uni.getStorageSync('token')
			this.isLoggedIn = !!token
			if (token) {
				this.loadUserInfo()
				this.loadUnreadCount()
			}
		},
		methods: {
			async loadUnreadCount() {
				try {
					const res = await this.$api.messageAPI.unread(1) // role=1 用户
					const count = res && res.count ? res.count : 0
					const msgItem = this.menuList.find(i => i.msgEntry)
					if (msgItem) {
						this.$set(msgItem, 'badge', count > 0 ? (count > 99 ? '99+' : String(count)) : '')
					}
				// TabBar 角标（fail 回调防止非 TabBar 页面报错）
				const noop = () => {}
				if (count > 0) uni.setTabBarBadge({ index: 3, text: count > 99 ? '99+' : String(count), fail: noop })
				else uni.removeTabBarBadge({ index: 3, fail: noop })
				} catch (e) {}
			},
			async loadUserInfo() {
				try {
					const res = await this.$api.authAPI.getInfo()
					this.userInfo = {
						name: res.nickname || res.name || '用户',
						phone: res.phone ? res.phone.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2') : '',
						avatar: res.avatar || '',
						isVip: false
					}
					// 加载各状态订单数量
					this.loadOrderCounts()
				} catch (e) {
					const local = uni.getStorageSync('userInfo')
					if (local) {
						const u = JSON.parse(local)
						this.userInfo = { name: u.nickname || '用户', phone: '', avatar: u.avatar || '', isVip: false }
					}
				}
			},
		async loadOrderCounts() {
			try {
				// 待发货需要合并 status=1(待接单) + status=2(已接单) 两种状态的数量
				const statusGroups = [
					{ idx: 0, statuses: [0] },   // 待付款
					{ idx: 1, statuses: [1, 2] }, // 待发货
					{ idx: 2, statuses: [3] },    // 配送中
					{ idx: 3, statuses: [4] },    // 已完成
				]
				for (const group of statusGroups) {
					let total = 0
					for (const st of group.statuses) {
						const res = await this.$api.orderAPI.list({ status: st, page: 1, size: 1 })
						total += res.total || 0
					}
					const s = this.orderStatus[group.idx]
					this.orderStatus[group.idx] = { ...s, count: total }
				}
			} catch (e) {}
		},
		goLogin() {
			uni.navigateTo({ url: '/pages/login/login' })
		},
		guestGoPage(path) {
			if (path === '__settings__') {
				this.notifyOrder = uni.getStorageSync('notifyOrder') !== false
				this.notifyPromo = uni.getStorageSync('notifyPromo') !== false
				this.showSettings = true
			} else if (path === '__about__') {
				this.showAbout = true
			} else {
				uni.showModal({
					title: '请先登录',
					content: '登录后可使用该功能',
					confirmText: '去登录',
					cancelText: '取消',
					success: (res) => { if (res.confirm) this.goLogin() }
				})
			}
		},
		goLoginAs(role) {
			// 带预选角色跳转登录页，登录页通过 query 参数自动跳到对应角色
			uni.navigateTo({ url: '/pages/login/login?role=' + role })
		},
		goOrderList(status) {
			const query = (status !== undefined && status !== null && status !== '') ? '?status=' + status : ''
			uni.navigateTo({ url: '/pages/order/order' + query })
		},
			goEditProfile() {
				uni.navigateTo({ url: '/pages/profile/edit' })
			},
			goPage(path) {
				if (path === '__about__') {
					this.showAbout = true
				} else if (path === '__settings__') {
					// 读取已存储的设置
					this.notifyOrder = uni.getStorageSync('notifyOrder') !== false
					this.notifyPromo = uni.getStorageSync('notifyPromo') !== false
					this.showSettings = true
				} else if (path) {
					uni.navigateTo({ url: path })
				} else {
					uni.showToast({ title: '功能开发中', icon: 'none' })
				}
			},
			toggleNotifyOrder() {
				this.notifyOrder = !this.notifyOrder
				uni.setStorageSync('notifyOrder', this.notifyOrder)
			},
			toggleNotifyPromo() {
				this.notifyPromo = !this.notifyPromo
				uni.setStorageSync('notifyPromo', this.notifyPromo)
			},
			clearCache() {
				uni.showModal({
					title: '清除缓存',
					content: '确定清除本地缓存数据吗？',
					success: (res) => {
						if (res.confirm) {
							uni.clearStorageSync()
							uni.showToast({ title: '缓存已清除', icon: 'success' })
						}
					}
				})
			},
			logout() {
				uni.showModal({
					title: '提示', content: '确认退出登录？',
					success: (res) => {
						if (res.confirm) {
							uni.removeStorageSync('token')
							uni.removeStorageSync('userInfo')
							uni.removeStorageSync('userRole')
							this.userInfo = { name: '点击登录', phone: '未登录', avatar: '', isVip: false }
							uni.showToast({ title: '已退出', icon: 'success' })
							setTimeout(() => uni.reLaunch({ url: '/pages/login/login' }), 800)
						}
					}
				})
			}
		}
	}
</script>

<style lang="scss" scoped>
	.profile-page {
		min-height: 100vh;
		background: #f4f6f9;
		padding-bottom: 40rpx;
	}

	/* 个人信息头部 */
	.profile-header {
		background: linear-gradient(135deg, #2e7d32, #4CAF50, #81C784);
		padding: 70rpx 36rpx 48rpx;
		display: flex;
		justify-content: space-between;
		align-items: center;
	}

	.user-info {
		display: flex;
		align-items: center;
	}

	.avatar {
		width: 128rpx;
		height: 128rpx;
		background: rgba(255,255,255,0.3);
		border-radius: 50%;
		display: flex;
		align-items: center;
		justify-content: center;
		margin-right: 28rpx;
		border: 4rpx solid rgba(255,255,255,0.6);
		box-shadow: 0 4rpx 16rpx rgba(0,0,0,0.12);
	}

	.avatar-emoji {
		font-size: 62rpx;
	}

	.avatar-img {
		width: 128rpx;
		height: 128rpx;
		border-radius: 50%;
	}

	.edit-btn {
		background: rgba(255,255,255,0.2);
		border-radius: 30rpx;
		padding: 10rpx 28rpx;
		border: 1rpx solid rgba(255,255,255,0.4);
	}
	.edit-text {
		font-size: 24rpx;
		color: rgba(255,255,255,0.95);
		font-weight: 500;
	}

	.user-detail {
		display: flex;
		flex-direction: column;
	}

	.user-name {
		font-size: 38rpx;
		font-weight: 700;
		color: #fff;
		margin-bottom: 10rpx;
		text-shadow: 0 1rpx 4rpx rgba(0,0,0,0.1);
	}

	.user-phone {
		font-size: 26rpx;
		color: rgba(255, 255, 255, 0.85);
	}

	.vip-badge {
		background: rgba(255, 255, 255, 0.25);
		padding: 10rpx 20rpx;
		border-radius: 30rpx;
		font-size: 24rpx;
		color: #fff;
	}

/* 订单状态 */
	.order-section {
		margin: 24rpx 20rpx 0;
		padding: 30rpx;
		border-radius: 20rpx;
		box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.05);
	}

	.section-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 28rpx;
	}

	.section-title {
		font-size: 32rpx;
		font-weight: 700;
		color: #1a1a1a;
	}

	.more-btn {
		font-size: 24rpx;
		color: #4CAF50;
		font-weight: 500;
	}

	.order-status-grid {
		display: grid;
		grid-template-columns: repeat(4, 1fr);
		gap: 16rpx;
	}

	.status-item {
		display: flex;
		flex-direction: column;
		align-items: center;
		position: relative;
	}

	.status-icon {
		width: 96rpx;
		height: 96rpx;
		border-radius: 24rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		margin-bottom: 12rpx;
	}

	.icon-emoji {
		font-size: 38rpx;
		filter: brightness(0) invert(1);
	}

	.status-name {
		font-size: 22rpx;
		color: #888;
	}

	.status-badge {
		position: absolute;
		top: -6rpx;
		right: 10rpx;
		background: #f5433d;
		color: #fff;
		min-width: 32rpx;
		height: 32rpx;
		border-radius: 16rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		font-size: 20rpx;
		padding: 0 8rpx;
	}

	/* 功能菜单 */
	.menu-section {
		margin: 20rpx 20rpx 0;
		padding: 0;
		overflow: hidden;
		border-radius: 20rpx;
		box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.05);
	}

	.menu-item {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding: 28rpx 28rpx;
		border-bottom: 1rpx solid #f5f5f5;
		background: #fff;

		&:last-child {
			border-bottom: none;
		}
	}

	.menu-left {
		display: flex;
		align-items: center;
	}

	.menu-icon {
		font-size: 38rpx;
		margin-right: 22rpx;
		width: 60rpx;
		text-align: center;
	}

	.menu-name {
		font-size: 30rpx;
		color: #1a1a1a;
		font-weight: 500;
	}

	.menu-right {
		display: flex;
		align-items: center;
	}

	.menu-badge {
		background: #f5433d;
		color: #fff;
		font-size: 20rpx;
		padding: 4rpx 12rpx;
		border-radius: 20rpx;
		margin-right: 10rpx;
	}

	.menu-arrow {
		font-size: 34rpx;
		color: #ddd;
	}

	/* 退出登录*/
	.logout-section {
		margin: 32rpx 20rpx;
	}

	.logout-btn {
		background: #fff;
		text-align: center;
		padding: 32rpx;
		border-radius: 20rpx;
		font-size: 30rpx;
		color: #f5433d;
		font-weight: 600;
		box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.05);
	}

	/* 关于我们弹窗 */
	.about-mask {
		position: fixed;
		top: 0; left: 0; right: 0; bottom: 0;
		background: rgba(0,0,0,0.5);
		display: flex;
		align-items: center;
		justify-content: center;
		z-index: 999;
	}

	.about-modal {
		width: 640rpx;
		background: #fff;
		border-radius: 24rpx;
		overflow: hidden;
	}

	.about-header {
		background: linear-gradient(135deg, #4CAF50, #81C784);
		padding: 48rpx 40rpx 36rpx;
		display: flex;
		flex-direction: column;
		align-items: center;
		gap: 10rpx;
	}

	.about-logo { font-size: 80rpx; }

	.about-app-name {
		font-size: 34rpx;
		font-weight: 700;
		color: #fff;
	}

	.about-version {
		font-size: 22rpx;
		color: rgba(255,255,255,0.8);
		background: rgba(255,255,255,0.2);
		padding: 4rpx 20rpx;
		border-radius: 20rpx;
	}

	.about-divider {
		height: 1rpx;
		background: #f0f0f0;
	}

	.about-body {
		padding: 30rpx 40rpx;
		display: flex;
		flex-direction: column;
		gap: 20rpx;
	}

	.about-item {
		display: flex;
		flex-direction: column;
		gap: 6rpx;
	}

	.about-label {
		font-size: 22rpx;
		color: #4CAF50;
		font-weight: 600;
	}

	.about-value {
		font-size: 24rpx;
		color: #555;
		line-height: 1.6;
	}

	.about-close {
		margin: 0 40rpx 36rpx;
		background: #4CAF50;
		text-align: center;
		padding: 24rpx;
		border-radius: 50rpx;
		font-size: 28rpx;
		color: #fff;
		font-weight: 600;
	}

	/* 系统设置弹窗 */
	.settings-modal { padding-bottom: 20rpx; }
	.settings-title {
		font-size: 34rpx; font-weight: 700; color: #1a1a1a;
		padding: 36rpx 40rpx 28rpx; text-align: center;
	}
	.settings-item {
		display: flex; justify-content: space-between; align-items: center;
		padding: 28rpx 40rpx; border-bottom: 1rpx solid #f5f5f5;
	}
	.settings-label-col { display: flex; flex-direction: column; gap: 6rpx; }
	.settings-label { font-size: 30rpx; color: #1a1a1a; font-weight: 500; }
	.settings-sub { font-size: 22rpx; color: #aaa; }
	.settings-arrow { font-size: 36rpx; color: #ccc; }
	.settings-divider { height: 16rpx; background: #f5f7fa; }

	.toggle {
		width: 100rpx; height: 52rpx; border-radius: 26rpx;
		background: #ddd; display: flex; align-items: center;
		padding: 4rpx; transition: background 0.25s; flex-shrink: 0;
	}
	.toggle.on { background: #4CAF50; }
	.toggle-thumb {
		width: 44rpx; height: 44rpx; border-radius: 22rpx;
		background: #fff; box-shadow: 0 2rpx 8rpx rgba(0,0,0,0.15);
		transition: transform 0.25s;
	}
	.toggle.on .toggle-thumb { transform: translateX(48rpx); }

	/* ===== 游客态样式 ===== */
	.guest-wrap { min-height: 100vh; background: #f4f6f9; }
	.guest-header {
		background: linear-gradient(135deg, #43A047, #66BB6A);
		padding: 80rpx 32rpx 48rpx;
		display: flex; align-items: center; gap: 24rpx;
	}
	.guest-avatar-box {
		width: 120rpx; height: 120rpx; border-radius: 60rpx;
		background: rgba(255,255,255,0.22);
		display: flex; align-items: center; justify-content: center;
		flex-shrink: 0; border: 3rpx solid rgba(255,255,255,0.4);
	}
	/* CSS 绿芽造型头像 */
	.sprout-avatar { position: relative; width: 56rpx; height: 64rpx; }
	.sprout-stem {
		position: absolute; bottom: 0; left: 50%; transform: translateX(-50%);
		width: 8rpx; height: 36rpx; background: #fff; border-radius: 4rpx;
	}
	.sprout-top {
		position: absolute; top: 0; left: 50%; transform: translateX(-50%);
		width: 20rpx; height: 20rpx; background: #fff; border-radius: 50%;
	}
	.sprout-leaf {
		position: absolute; width: 24rpx; height: 16rpx;
		background: rgba(255,255,255,0.85); border-radius: 50%;
		top: 20rpx;
	}
	.sprout-leaf-l { left: 4rpx; transform: rotate(-30deg); }
	.sprout-leaf-r { right: 4rpx; transform: rotate(30deg); }
	.guest-info { flex: 1; }
	.guest-title { display: block; font-size: 38rpx; font-weight: 700; color: #fff; margin-bottom: 8rpx; }
	.guest-sub { display: block; font-size: 24rpx; color: rgba(255,255,255,0.85); }
	.guest-login-btn {
		display: flex; align-items: center; gap: 4rpx;
		background: rgba(255,255,255,0.22); border: 2rpx solid rgba(255,255,255,0.5);
		border-radius: 40rpx; padding: 14rpx 28rpx; flex-shrink: 0;
	}
	.guest-login-txt { font-size: 26rpx; color: #fff; font-weight: 600; }
	.guest-login-arr { font-size: 30rpx; color: #fff; }

	.guest-status-icon { opacity: 0.45; }
</style>


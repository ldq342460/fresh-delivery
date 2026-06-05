<template>
	<view class="rider-home">
		<!-- 顶部状态栏 -->
		<view class="header-bg">
			<view class="header-top">
				<view class="rider-profile" @click="showEditModal">
				<view class="avatar-wrap">
					<image v-if="riderInfo.avatar" :src="riderAvatarUrl" class="avatar-img" mode="aspectFill" />
					<view v-else class="avatar-placeholder">
						<text class="avatar-icon">🏍</text>
					</view>
					<view class="avatar-edit-dot"></view>
				</view>
					<view class="rider-meta">
						<view class="rider-name-row">
							<text class="rider-name">{{ riderInfo.name || '骑手' }}</text>
							<view class="level-tag"><text>配送员</text></view>
						</view>
						<text class="rider-phone">{{ riderInfo.phoneMasked }}</text>
					</view>
				</view>
				<view :class="['status-switch', riderInfo.isOnline ? 'online' : 'offline']" @click="toggleOnline">
					<view class="switch-dot"></view>
					<text class="switch-text">{{ riderInfo.isOnline ? '接单中' : '已下线' }}</text>
				</view>
			</view>

			<!-- 今日数据 -->
			<view class="stats-row">
				<view class="stat-block" v-for="(s, i) in stats" :key="i">
					<text class="stat-val">{{ s.value }}</text>
					<text class="stat-lab">{{ s.label }}</text>
				</view>
			</view>
		</view>

	<!-- 当前配送任务（支持多单折叠）-->
	<view v-if="currentTasks.length > 0" class="cur-task-section">
		<!-- 标题栏 -->
		<view class="cur-section-hd" @click="tasksExpanded = !tasksExpanded">
			<view class="cur-badge-wrap">
				<view class="cur-badge"><text>配送中</text></view>
				<text class="cur-count" v-if="currentTasks.length > 1">共 {{ currentTasks.length }} 单</text>
			</view>
			<view class="cur-expand-btn">
				<text class="expand-arrow" :class="tasksExpanded ? 'arrow-up' : ''">›</text>
			</view>
		</view>

		<!-- 任务卡片列表 -->
		<view
			v-for="(task, idx) in tasksExpanded ? currentTasks : currentTasks.slice(0,1)"
			:key="task.id"
			class="cur-task-card"
			@click="goOrderDetail(task.id)"
		>
			<view class="cur-task-top">
				<text class="cur-no">{{ task.orderNo }}</text>
				<text class="cur-time">{{ task.elapsed }}</text>
			</view>
			<view class="route-block">
				<view class="route-row">
					<view class="dot dot-blue"></view>
					<text class="route-text">取货：{{ task.shopName }}</text>
				</view>
				<view class="route-line"></view>
				<view class="route-row">
					<view class="dot dot-green"></view>
					<text class="route-text">送达：{{ task.address }}</text>
				</view>
			</view>
			<view class="cur-footer">
				<view class="cur-user">
					<text class="cur-user-name">{{ task.userName }}</text>
					<text class="cur-phone">{{ task.phone }}</text>
				</view>
				<view class="cur-actions">
					<view class="ic-btn call-ic" @click.stop="makeCall(task.phone)">
						<text>📞</text>
					</view>
					<view class="ic-btn nav-ic" @click.stop="openNav(task)">
						<text>🗺</text>
					</view>
					<view class="arrive-btn" @click.stop="confirmDelivery(task)">
						<text>确认送达</text>
					</view>
				</view>
			</view>
		</view>

		<!-- 折叠提示 -->
		<view class="cur-fold-tip" v-if="!tasksExpanded && currentTasks.length > 1" @click="tasksExpanded = true">
			<text>还有 {{ currentTasks.length - 1 }} 单配送中，点击展开</text>
		</view>
	</view>

		<!-- 可抢单区 -->
		<view class="section-wrap" v-if="riderInfo.isOnline">
			<view class="section-hd">
				<text class="sec-title">📦 附近待取单</text>
				<view class="count-badge" v-if="availableOrders.length > 0">
					<text>{{ availableOrders.length }}单</text>
				</view>
			</view>

			<view class="grab-card" v-for="(o, i) in availableOrders" :key="i">
				<view class="grab-top">
					<view class="grab-no-wrap">
						<text class="grab-no">{{ o.orderNo }}</text>
					</view>
					<text class="grab-amount">¥{{ o.amount }}</text>
				</view>
				<view class="grab-route">
					<view class="gr-row">
						<view class="gr-dot blue"></view>
						<text class="gr-text">{{ o.shopAddr }}</text>
					</view>
					<view class="gr-dash"></view>
					<view class="gr-row">
						<view class="gr-dot green"></view>
						<text class="gr-text">{{ o.deliverAddr }}</text>
					</view>
				</view>
				<view class="grab-footer">
					<text class="grab-dist">{{ o.distance || '--' }}km · 预计{{ o.time || '--' }}分钟</text>
					<view class="grab-footer-btns">
						<view class="reject-btn" @click="rejectOrder(o, i)">
							<text>拒绝</text>
						</view>
						<view class="grab-btn" @click="grabOrder(o, i)">
							<text>立即抢单</text>
						</view>
					</view>
				</view>
			</view>

			<view class="empty-tip" v-if="availableOrders.length === 0 && currentTasks.length === 0">
				<text class="empty-icon">🛵</text>
				<text class="empty-txt">暂无可接订单，请耐心等待...</text>
			</view>
		</view>

		<!-- 下线提示 -->
		<view class="offline-wrap" v-if="!riderInfo.isOnline">
			<view class="offline-card">
				<text class="offline-icon">💤</text>
				<text class="offline-title">您已下线</text>
				<text class="offline-sub">开启接单后即可收到配送订单</text>
				<view class="go-online-btn" @click="toggleOnline">
					<text>立即上线开始接单</text>
				</view>
			</view>
		</view>

		<!-- 功能入口 -->
		<view class="func-grid">
			<view class="func-item" @click="goTaskList">
				<view class="func-icon blue-bg"><text>📋</text></view>
				<text class="func-name">我的任务</text>
				<view class="func-badge" v-if="delivering > 0"><text>{{ delivering }}</text></view>
			</view>
			<view class="func-item" @click="showStatsDetail">
				<view class="func-icon purple-bg"><text>📊</text></view>
				<text class="func-name">收益统计</text>
			</view>
			<view class="func-item" @click="showEditModal">
				<view class="func-icon orange-bg"><text>👤</text></view>
				<text class="func-name">个人信息</text>
			</view>
			<view class="func-item" @click="goChat">
				<view class="func-icon blue-bg"><text>💬</text></view>
				<text class="func-name">用户消息</text>
			</view>
			<view class="func-item" @click="logout">
				<view class="func-icon gray-bg"><text>🚪</text></view>
				<text class="func-name">退出登录</text>
			</view>
		</view>

		<!-- 收益统计弹窗 -->
		<view class="modal-mask" v-if="statsVisible" @click="statsVisible = false">
			<view class="stats-modal">
				<text class="modal-title">📊 收益统计</text>
			<view class="stats-detail-grid">
				<view class="sd-item">
					<text class="sd-val blue">{{ stats[0].value }}</text>
					<text class="sd-lab">今日完成</text>
				</view>
				<view class="sd-item">
					<text class="sd-val green">{{ stats[1].value }}</text>
					<text class="sd-lab">累计配送</text>
				</view>
				<view class="sd-item">
					<text class="sd-val orange">{{ stats[2].value }}</text>
					<text class="sd-lab">今日收益</text>
				</view>
				<view class="sd-item">
					<text class="sd-val purple">{{ stats[3].value }}</text>
					<text class="sd-lab">累计收益</text>
				</view>
			</view>
			<!-- 准时率统计 -->
			<view class="ontime-bar">
				<view class="ontime-item">
					<text :class="['ontime-val', parseFloat(onTimeRate) >= 90 ? 'green' : parseFloat(onTimeRate) >= 70 ? 'orange' : 'red']">{{ onTimeRate }}</text>
					<text class="ontime-lab">准时率</text>
				</view>
				<view class="ontime-divider"></view>
				<view class="ontime-item">
					<text :class="['ontime-val', timeoutCount === 0 ? 'green' : timeoutCount <= 3 ? 'orange' : 'red']">{{ timeoutCount }}</text>
					<text class="ontime-lab">超时次数</text>
				</view>
				<view class="ontime-divider"></view>
				<view class="ontime-item">
					<text class="ontime-val blue">90分钟</text>
					<text class="ontime-lab">配送时限</text>
				</view>
			</view>
			<view class="earnings-tip">
					<text>超时配送收入打九折，保持准时保障收益</text>
				</view>
						<view class="modal-close" @click="statsVisible = false"><text>关闭</text></view>
			</view>
		</view>

	<!-- 编辑个人信息弹窗 -->
	<view class="modal-mask" v-if="editVisible" @click="editVisible = false">
		<view class="edit-modal" @click.stop>
			<text class="modal-title">编辑个人信息</text>

			<!-- 头像上传 -->
			<view class="avatar-edit-row" @click="chooseAvatar">
				<view class="avatar-edit-wrap">
					<image v-if="editForm.avatar" :src="avatarPreviewUrl" class="avatar-edit-img" mode="aspectFill" />
					<view v-else class="avatar-edit-placeholder"><text>🏍</text></view>
					<view class="avatar-edit-badge"><text>📷</text></view>
				</view>
				<text class="avatar-edit-tip">点击更换头像</text>
			</view>

			<view class="form-item">
				<text class="form-label">姓名</text>
				<input class="form-input" v-model="editForm.name" placeholder="请输入真实姓名" />
			</view>
			<view class="form-item">
				<text class="form-label">手机号</text>
				<input class="form-input" :value="riderInfo.phone" disabled placeholder="不可修改" style="color:#aaa" />
			</view>
			<view class="form-item">
				<text class="form-label">紧急联系人</text>
				<input class="form-input" v-model="editForm.emergency" placeholder="紧急联系人姓名（选填）" />
			</view>
			<view class="modal-btns">
				<view class="modal-btn cancel" @click="editVisible = false"><text>取消</text></view>
				<view class="modal-btn confirm" @click="saveRiderInfo"><text>保存</text></view>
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
		riderInfo: { name: '', phone: '', phoneMasked: '', avatar: '', isOnline: false },
		delivering: 0,
		onTimeRate: '100%',
		timeoutCount: 0,
		stats: [
				{ label: '今日完成', value: '0', color: '#2196F3' },
				{ label: '累计配送', value: '0', color: '#4CAF50' },
				{ label: '今日收益', value: '¥0.00', color: '#FF9800' },
				{ label: '累计收益', value: '¥0.00', color: '#9C27B0' }
			],
			currentTasks: [],
			tasksExpanded: false,
			availableOrders: [],
			statsVisible: false,
			editVisible: false,
			editForm: { name: '', emergency: '', avatar: '' }
			}
		},
		computed: {
			avatarPreviewUrl() {
				const a = this.editForm.avatar
				if (!a) return ''
				return getImageUrl(a) || a
			},
			riderAvatarUrl() {
				const a = this.riderInfo.avatar
				if (!a) return ''
				return getImageUrl(a) || a
			}
		},
		onShow() {
			this.loadData()
		},
		methods: {
			async loadData() {
				try {
					const [info, stats, available, myOrders] = await Promise.all([
						this.$api.riderAPI.info(),
						this.$api.riderAPI.statistics(),
						this.$api.riderAPI.availableOrders(),
						this.$api.riderAPI.myOrders({ status: 3 })
					])
					const phone = info.phone || ''
					this.riderInfo = {
						name: info.name || '骑手',
						phone: phone,
						phoneMasked: phone.length > 7 ? phone.substring(0,3) + '****' + phone.substring(7) : phone,
						avatar: info.avatar || '',
						isOnline: info.isOnline === 1
					}
			this.stats[0].value = String(stats.todayDelivery || 0)
			this.stats[1].value = String(stats.totalDelivery || 0)
			this.stats[2].value = '¥' + (stats.todayEarnings || '0.00')
			this.stats[3].value = '¥' + (stats.totalEarnings || '0.00')
			this.delivering = stats.delivering || 0
			this.onTimeRate = stats.onTimeRate || '100%'
			this.timeoutCount = stats.timeoutCount || 0
					this.availableOrders = (available || []).map(item => {
						const o = item.order || item
						let addr = {}
						try { addr = JSON.parse(o.addressInfo || o.address_info || '{}') } catch(e) {}
						return {
							id: o.id,
							orderNo: o.orderNo || o.order_no,
							amount: o.payAmount || o.pay_amount || '0',
							deliverAddr: addr.detail || o.deliverAddress || '配送地址',
							shopAddr: '社区生鲜超市'
						}
					})
				const tasks = myOrders || []
				this.currentTasks = tasks.map(item => {
					const t = item.order || item
					let addr = {}
					try { addr = JSON.parse(t.addressInfo || t.address_info || '{}') } catch(e) {}
					const delivery = item.delivery || {}
					return {
						id: t.id,
						orderNo: t.orderNo || t.order_no,
						shopName: '社区生鲜超市',
						address: addr.detail || t.deliverAddress || '',
						latitude: addr.latitude || null,
						longitude: addr.longitude || null,
						userName: addr.name || t.receiverName || '用户',
						phone: addr.phone || t.receiverPhone || '',
						elapsed: delivery.pickupTime ? '配送中' : '待取货'
					}
				})
				} catch (e) {
					console.error('加载骑手数据失败', e)
				}
			},
			async toggleOnline() {
				try {
					const res = await this.$api.riderAPI.toggleOnline()
					this.riderInfo.isOnline = res.isOnline === 1
					uni.showToast({ title: this.riderInfo.isOnline ? '已上线，开始接单' : '已下线', icon: 'none' })
				} catch (e) {}
			},
			async grabOrder(order, idx) {
				uni.showModal({
					title: '确认抢单', content: '确认接收订单 ' + order.orderNo + '？',
					success: async (res) => {
						if (res.confirm) {
							try {
								await this.$api.riderAPI.grabOrder(order.id)
								this.availableOrders.splice(idx, 1)
								uni.showToast({ title: '抢单成功', icon: 'success' })
								setTimeout(() => this.loadData(), 500)
							} catch (e) {}
						}
					}
				})
			},
			rejectOrder(order, idx) {
				// 仅从本地列表移除（不接单），不需要调后端				uni.showToast({ title: '已跳过该订单', icon: 'none' })
				this.availableOrders.splice(idx, 1)
			},
		goOrderDetail(id) {
			uni.navigateTo({ url: '/pages/rider/order/detail?id=' + id })
		},
		goTaskList() {
			uni.navigateTo({ url: '/pages/rider/task/index' })
		},
			goChat() {
				uni.navigateTo({ url: '/pages/chat/list' })
			},
			makeCall(phone) {
				const p = (phone || '').replace(/\*/g, '0')
				if (p) uni.makePhoneCall({ phoneNumber: p })
			},
		openNav(task) {
			const lat = parseFloat(task.latitude)
			const lng = parseFloat(task.longitude)
			const addr = task.address || task.userName + ' 收货地址'
			if (lat && lng && !isNaN(lat) && !isNaN(lng)) {
				uni.openLocation({ latitude: lat, longitude: lng, name: task.userName + ' 收货地址', address: addr,
					fail: () => uni.setClipboardData({ data: addr, success: () => uni.showToast({ title: '地址已复制', icon: 'none' }) })
				})
			} else {
				uni.setClipboardData({ data: addr, success: () => uni.showToast({ title: '地址已复制，请在地图中搜索', icon: 'none', duration: 2500 }) })
			}
		},
			confirmDelivery(task) {
				uni.showModal({
					title: '确认送达', content: '扫码成功后确认取货，或直接确认送达',
					success: (res) => {
						if (!res.confirm) return
						uni.showActionSheet({
							itemList: ['拍照上传凭证', '直接确认'],
							success: (action) => {
								if (action.tapIndex === 0) {
									uni.chooseImage({ count: 1, sourceType: ['camera'],
										success: async (img) => {
											uni.showLoading({ title: '上传中...' })
											try {
												const url = await this.$api.uploadImage(img.tempFilePaths[0])
												await this.$api.riderAPI.deliverOrder(task.id, { photo: url })
												uni.hideLoading()
												uni.showToast({ title: '配送完成！', icon: 'success' })
												setTimeout(() => this.loadData(), 500)
											} catch(e) { uni.hideLoading() }
										}
									})
								} else {
									this.$api.riderAPI.deliverOrder(task.id, {}).then(() => {
										uni.showToast({ title: '配送完成！', icon: 'success' })
										setTimeout(() => this.loadData(), 500)
									}).catch(() => {})
								}
							}
						})
					}
				})
			},
			showStatsDetail() {
				this.statsVisible = true
			},
		showEditModal() {
			this.editForm = { name: this.riderInfo.name, emergency: '', avatar: this.riderInfo.avatar || '' }
			this.editVisible = true
		},
		async chooseAvatar() {
			uni.chooseImage({
				count: 1, sizeType: ['compressed'], sourceType: ['album', 'camera'],
				success: async (res) => {
					uni.showLoading({ title: '上传中...' })
					try {
						const url = await this.$api.uploadImage(res.tempFilePaths[0])
						this.editForm.avatar = url
					} catch (e) {
						uni.showToast({ title: '上传失败', icon: 'none' })
					} finally { uni.hideLoading() }
				}
			})
		},
		async saveRiderInfo() {
			if (!this.editForm.name.trim()) {
				uni.showToast({ title: '姓名不能为空', icon: 'none' })
				return
			}
			try {
				const payload = { name: this.editForm.name.trim() }
				if (this.editForm.avatar) payload.avatar = this.editForm.avatar
				await this.$api.riderAPI.updateInfo(payload)
				this.riderInfo.name = this.editForm.name.trim()
				if (this.editForm.avatar) this.riderInfo.avatar = this.editForm.avatar
				this.editVisible = false
				uni.showToast({ title: '保存成功', icon: 'success' })
			} catch (e) {
				uni.showToast({ title: '保存失败', icon: 'none' })
			}
		},
			logout() {
				uni.showModal({
					title: '提示', content: '确认退出骑手端？',
					success: (res) => {
						if (res.confirm) {
							uni.removeStorageSync('riderToken')
							uni.removeStorageSync('userRole')
							uni.reLaunch({ url: '/pages/login/login' })
						}
					}
				})
			}
		}
	}
</script>

<style lang="scss" scoped>
.rider-home {
	min-height: 100vh;
	background: #F0F4FF;
	padding-bottom: 60rpx;
}

/* ===== 顶部头部 ===== */
.header-bg {
	background: linear-gradient(145deg, #1565C0, #2196F3, #42A5F5);
	padding: 50rpx 30rpx 40rpx;
}
.header-top {
	display: flex;
	justify-content: space-between;
	align-items: center;
	margin-bottom: 40rpx;
}
.rider-profile { display: flex; align-items: center; gap: 20rpx; }
.avatar-wrap {
	position: relative;
	width: 100rpx; height: 100rpx;
}
.avatar-img {
	width: 100rpx; height: 100rpx;
	border-radius: 50%; border: 4rpx solid rgba(255,255,255,0.6);
}
.avatar-placeholder {
	width: 100rpx; height: 100rpx;
	background: rgba(255,255,255,0.2);
	border-radius: 50%;
	display: flex; align-items: center; justify-content: center;
	border: 4rpx solid rgba(255,255,255,0.4);
}
.avatar-icon { font-size: 54rpx; }
.avatar-edit-dot {
	position: absolute; bottom: 2rpx; right: 2rpx;
	width: 24rpx; height: 24rpx;
	background: #4CAF50; border-radius: 50%;
	border: 3rpx solid #fff;
}
.rider-name-row { display: flex; align-items: center; gap: 12rpx; margin-bottom: 6rpx; }
.rider-name { font-size: 34rpx; font-weight: 700; color: #fff; }
.level-tag {
	background: rgba(255,255,255,0.25);
	padding: 2rpx 14rpx; border-radius: 20rpx;
	font-size: 20rpx; color: rgba(255,255,255,0.9);
}
.rider-phone { font-size: 24rpx; color: rgba(255,255,255,0.75); }

.status-switch {
	display: flex; align-items: center; gap: 10rpx;
	padding: 16rpx 28rpx; border-radius: 50rpx;
	font-size: 26rpx; font-weight: 600;
}
.status-switch.online { background: #4CAF50; color: #fff; }
.status-switch.offline { background: rgba(255,255,255,0.15); color: rgba(255,255,255,0.8); }
.switch-dot {
	width: 16rpx; height: 16rpx; border-radius: 50%;
	background: #fff;
}
.switch-text { color: #fff; }

/* 统计栏 */
.stats-row {
	display: grid;
	grid-template-columns: repeat(4, 1fr);
	background: rgba(255,255,255,0.1);
	border-radius: 16rpx;
	overflow: hidden;
}
.stat-block {
	padding: 20rpx 10rpx;
	text-align: center;
	border-right: 1rpx solid rgba(255,255,255,0.1);
	&:last-child { border-right: none; }
}
.stat-val { font-size: 36rpx; font-weight: 700; color: #fff; display: block; }
.stat-lab { font-size: 20rpx; color: rgba(255,255,255,0.7); margin-top: 4rpx; display: block; }

/* ===== 当前任务区 ===== */
.cur-task-section { margin: 16rpx 20rpx 0; }

.cur-section-hd {
	display: flex; justify-content: space-between; align-items: center;
	padding: 16rpx 28rpx;
	background: linear-gradient(90deg, #1565C0, #2196F3);
	border-radius: 16rpx 16rpx 0 0;
}
.cur-badge-wrap { display: flex; align-items: center; gap: 16rpx; }
.cur-count { font-size: 22rpx; color: rgba(255,255,255,0.85); }
.cur-expand-btn { width: 44rpx; height: 44rpx; display: flex; align-items: center; justify-content: center; }
.expand-arrow {
	font-size: 40rpx; color: #fff; font-weight: 700;
	display: block; transform: rotate(90deg);
	transition: transform 0.2s;
}
.expand-arrow.arrow-up { transform: rotate(-90deg); }

.cur-task-card {
	background: #fff;
	border-radius: 0;
	padding: 24rpx 28rpx;
	box-shadow: 0 2rpx 8rpx rgba(33,150,243,0.08);
	border-left: 1rpx solid #e3f2fd;
	border-right: 1rpx solid #e3f2fd;
	border-bottom: 1rpx solid #f0f4ff;
	&:last-of-type { border-radius: 0 0 16rpx 16rpx; }
}

.cur-fold-tip {
	text-align: center;
	padding: 16rpx;
	background: #f0f7ff;
	border: 1rpx solid #e3f2fd;
	border-top: none;
	border-radius: 0 0 16rpx 16rpx;
	font-size: 24rpx;
	color: #2196F3;
}
.cur-task-top {
	display: flex; align-items: center; gap: 16rpx; margin-bottom: 20rpx;
}
.cur-badge {
	background: linear-gradient(90deg, #2196F3, #42A5F5);
	color: #fff; font-size: 22rpx;
	padding: 4rpx 20rpx; border-radius: 20rpx;
}
.cur-no { font-size: 26rpx; color: #666; flex: 1; }
.cur-time { font-size: 22rpx; color: #2196F3; font-weight: 600; }

.route-block { margin-bottom: 20rpx; }
.route-row { display: flex; align-items: center; gap: 14rpx; padding: 8rpx 0; }
.route-line {
	width: 2rpx; height: 24rpx; background: #ddd;
	margin-left: 11rpx; margin-bottom: 2rpx;
}
.dot {
	width: 20rpx; height: 20rpx; border-radius: 50%;
	flex-shrink: 0;
}
.dot-blue { background: #2196F3; }
.dot-green { background: #4CAF50; }
.route-text { font-size: 26rpx; color: #333; flex: 1; }

.cur-footer {
	display: flex; justify-content: space-between; align-items: center;
	padding-top: 16rpx; border-top: 1rpx solid #f0f0f0;
}
.cur-user { display: flex; flex-direction: column; gap: 4rpx; }
.cur-user-name { font-size: 26rpx; font-weight: 600; color: #333; }
.cur-phone { font-size: 22rpx; color: #999; }

.cur-actions { display: flex; align-items: center; gap: 16rpx; }
.ic-btn {
	width: 68rpx; height: 68rpx;
	border-radius: 50%;
	display: flex; align-items: center; justify-content: center;
	font-size: 32rpx;
}
.call-ic { background: #E8F5E9; }
.nav-ic { background: #E3F2FD; }
.arrive-btn {
	background: linear-gradient(90deg, #2196F3, #42A5F5);
	color: #fff; font-size: 26rpx; font-weight: 600;
	padding: 16rpx 30rpx; border-radius: 40rpx;
}

/* ===== 抢单区===== */
.section-wrap { margin: 0 20rpx 20rpx; }
.section-hd {
	display: flex; align-items: center; gap: 12rpx;
	padding: 20rpx 0 12rpx;
}
.sec-title { font-size: 30rpx; font-weight: 700; color: #333; }
.count-badge {
	background: #FF4444; color: #fff;
	font-size: 20rpx; padding: 2rpx 14rpx; border-radius: 20rpx;
}

.grab-card {
	background: #fff; border-radius: 16rpx;
	padding: 24rpx 28rpx; margin-bottom: 16rpx;
	box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06);
}
.grab-top { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16rpx; }
.grab-no { font-size: 24rpx; color: #999; }
.grab-amount { font-size: 36rpx; font-weight: 700; color: #FF4444; }

.grab-route { margin-bottom: 16rpx; }
.gr-row { display: flex; align-items: center; gap: 12rpx; padding: 6rpx 0; }
.gr-dash { width: 2rpx; height: 20rpx; background: #e0e0e0; margin-left: 7rpx; }
.gr-dot { width: 16rpx; height: 16rpx; border-radius: 50%; flex-shrink: 0; }
.gr-dot.blue { background: #2196F3; }
.gr-dot.green { background: #4CAF50; }
.gr-text { font-size: 26rpx; color: #444; flex: 1; }

.grab-footer {
	display: flex; justify-content: space-between; align-items: center;
	padding-top: 16rpx; border-top: 1rpx solid #f5f5f5;
}
.grab-dist { font-size: 24rpx; color: #999; }
.grab-footer-btns { display: flex; align-items: center; gap: 14rpx; }
.reject-btn {
	border: 2rpx solid #bbb; color: #999; font-size: 24rpx;
	padding: 12rpx 28rpx; border-radius: 40rpx; background: #f9f9f9;
}
.grab-btn {
	background: linear-gradient(90deg, #FF6B35, #FF8C5A);
	color: #fff; font-size: 26rpx; font-weight: 700;
	padding: 14rpx 36rpx; border-radius: 40rpx;
}

/* 下线提示 */
.empty-tip {
	display: flex; flex-direction: column; align-items: center;
	padding: 80rpx 0; gap: 16rpx;
}
.empty-icon { font-size: 100rpx; }
.empty-txt { font-size: 28rpx; color: #999; }

.offline-wrap { padding: 0 20rpx 20rpx; }
.offline-card {
	background: #fff; border-radius: 20rpx; padding: 60rpx 40rpx;
	display: flex; flex-direction: column; align-items: center; gap: 16rpx;
	box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06);
}
.offline-icon { font-size: 100rpx; }
.offline-title { font-size: 34rpx; font-weight: 700; color: #333; }
.offline-sub { font-size: 26rpx; color: #999; }
.go-online-btn {
	margin-top: 16rpx;
	background: linear-gradient(90deg, #2196F3, #42A5F5);
	color: #fff; font-size: 30rpx; font-weight: 700;
	padding: 24rpx 80rpx; border-radius: 50rpx;
}

/* ===== 功能入口 ===== */
.func-grid {
	display: grid; grid-template-columns: repeat(4, 1fr);
	gap: 20rpx; padding: 0 20rpx;
	background: #fff; margin: 0 20rpx;
	border-radius: 20rpx;
	padding: 30rpx 20rpx;
	box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06);
}
.func-item {
	display: flex; flex-direction: column; align-items: center; gap: 12rpx;
	position: relative;
}
.func-icon {
	width: 100rpx; height: 100rpx; border-radius: 24rpx;
	display: flex; align-items: center; justify-content: center;
	font-size: 48rpx;
}
.blue-bg { background: #E3F2FD; }
.purple-bg { background: #F3E5F5; }
.orange-bg { background: #FFF3E0; }
.gray-bg { background: #FAFAFA; }
.func-name { font-size: 24rpx; color: #555; font-weight: 500; }
.func-badge {
	position: absolute; top: -8rpx; right: 10rpx;
	background: #FF4444; color: #fff;
	font-size: 18rpx; padding: 2rpx 10rpx;
	border-radius: 20rpx; min-width: 32rpx; text-align: center;
}

/* ===== 弹窗 ===== */
.modal-mask {
	position: fixed; inset: 0;
	background: rgba(0,0,0,0.5); z-index: 999;
	display: flex; align-items: center; justify-content: center;
}
.stats-modal, .edit-modal {
	width: 640rpx; background: #fff;
	border-radius: 24rpx; padding: 40rpx 36rpx;
	max-height: 85vh; overflow-y: auto;
}
/* 头像编辑 */
.avatar-edit-row {
	display: flex; flex-direction: column; align-items: center; gap: 12rpx;
	margin-bottom: 32rpx;
}
.avatar-edit-wrap {
	position: relative; width: 120rpx; height: 120rpx;
}
.avatar-edit-img { width: 120rpx; height: 120rpx; border-radius: 50%; border: 3rpx solid #eee; }
.avatar-edit-placeholder {
	width: 120rpx; height: 120rpx; border-radius: 50%;
	background: linear-gradient(135deg, #1976D2, #64B5F6);
	display: flex; align-items: center; justify-content: center; font-size: 52rpx;
}
.avatar-edit-badge {
	position: absolute; bottom: 0; right: 0;
	width: 40rpx; height: 40rpx; background: #1976D2; border-radius: 50%;
	display: flex; align-items: center; justify-content: center; font-size: 20rpx;
	border: 3rpx solid #fff;
}
.avatar-edit-tip { font-size: 22rpx; color: #1976D2; }
.modal-title {
	font-size: 34rpx; font-weight: 700; color: #333;
	text-align: center; display: block; margin-bottom: 36rpx;
}
.stats-detail-grid {
	display: grid; grid-template-columns: repeat(2, 1fr); gap: 24rpx;
	margin-bottom: 36rpx;
}
.sd-item {
	background: #F8F9FF; border-radius: 16rpx;
	padding: 28rpx; text-align: center;
}
.sd-val { font-size: 48rpx; font-weight: 700; display: block; margin-bottom: 8rpx; }
.sd-val.blue { color: #2196F3; }
.sd-val.green { color: #4CAF50; }
.sd-val.orange { color: #FF9800; }
.sd-val.purple { color: #9C27B0; }
.sd-val.red { color: #f44336; }
.sd-lab { font-size: 24rpx; color: #999; }

/* 准时率 */
.ontime-bar {
	display: flex; align-items: center; justify-content: space-around;
	background: #f5f7fa; border-radius: 16rpx;
	padding: 20rpx 10rpx; margin: 16rpx 0 8rpx;
}
.ontime-item { flex: 1; text-align: center; }
.ontime-divider { width: 2rpx; height: 48rpx; background: #e0e0e0; }
.ontime-val { font-size: 36rpx; font-weight: 800; display: block; margin-bottom: 4rpx; }
.ontime-lab { font-size: 22rpx; color: #999; }

.earnings-tip {
	text-align: center;
	margin: 8rpx 0 20rpx;
	font-size: 22rpx;
	color: #bbb;
	background: #f9f9f9;
	padding: 10rpx 20rpx;
	border-radius: 8rpx;
}

.modal-close {
	background: #2196F3; color: #fff;
	text-align: center; padding: 24rpx;
	border-radius: 50rpx; font-size: 28rpx; font-weight: 600;
}

.form-item { margin-bottom: 28rpx; }
.form-label { font-size: 26rpx; color: #666; display: block; margin-bottom: 12rpx; }
.form-input {
	width: 100%; height: 80rpx; background: #f8f8f8;
	border-radius: 12rpx; padding: 0 24rpx;
	font-size: 28rpx; color: #333; box-sizing: border-box;
}
.modal-btns { display: flex; gap: 20rpx; margin-top: 10rpx; }
.modal-btn {
	flex: 1; height: 88rpx; border-radius: 44rpx;
	display: flex; align-items: center; justify-content: center;
	font-size: 30rpx; font-weight: 600;
}
.modal-btn.cancel { background: #f5f5f5; color: #666; }
.modal-btn.confirm { background: linear-gradient(90deg, #2196F3, #42A5F5); color: #fff; }
</style>

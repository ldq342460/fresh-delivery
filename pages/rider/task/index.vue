<template>
	<view class="rider-task">
		<!-- 顶部 Tab -->
		<view class="status-tabs">
			<view v-for="(tab, i) in tabs" :key="i"
				:class="['tab-item', currentTab === i ? 'active' : '']"
				@click="currentTab = i">
				<text>{{ tab.label }}</text>
				<view class="tab-count" v-if="tabCount(i) > 0">
					<text>{{ tabCount(i) }}</text>
				</view>
			</view>
		</view>

	<!-- 任务列表 -->
	<scroll-view scroll-y :style="'height:' + listHeight + 'px'" @scrolltolower="onScrollBottom">
		<skeleton v-if="loading" type="rider" :count="3"></skeleton>
		<view v-else-if="filteredTasks.length === 0" class="empty-box">
				<text class="empty-icon">🛵</text>
				<text class="empty-title">暂无{{ tabs[currentTab].label }}任务</text>
				<text class="empty-sub" v-if="currentTab === 0">接单后任务将显示在这里</text>
			</view>

			<view class="task-card" v-for="(task, i) in filteredTasks" :key="i" @click="goDetail(task)">
		<!-- 卡头：订单号 + 状态-->
			<view class="task-top">
				<view class="task-no-wrap">
					<text class="task-no-label">订单</text>
					<text class="task-no">{{ task.orderNo }}</text>
					<text class="fresh-badge">🥬 生鲜</text>
				</view>
				<view :class="['task-status-badge', 'status-' + task.localStatus]">
					<text>{{ task.statusText }}</text>
				</view>
			</view>

			<!-- 时效倒计时条 -->
			<view v-if="task.localStatus === 'pickup'" :class="['timeout-bar', pickupRemain(task) !== null && pickupRemain(task) < 0 ? 'timeout-danger' : pickupRemain(task) !== null && pickupRemain(task) <= 10 ? 'timeout-warn' : 'timeout-ok']">
				<text class="timeout-icon">{{ pickupRemain(task) !== null && pickupRemain(task) < 0 ? '🔴' : pickupRemain(task) !== null && pickupRemain(task) <= 10 ? '🟠' : '🟢' }}</text>
				<view class="timeout-content">
					<text class="timeout-text">
						{{ pickupRemain(task) === null ? '生鲜订单，请尽快取货' :
						   pickupRemain(task) < 0 ? '⚠️ 取货已超时 ' + Math.abs(pickupRemain(task)) + ' 分钟！' :
						   '取货剩余 ' + pickupRemain(task) + ' 分钟（限30分钟）' }}
					</text>
					<view v-if="pickupRemain(task) !== null" class="timeout-progress-wrap">
						<view class="timeout-progress-bg">
							<view :class="['timeout-progress-fill', pickupRemain(task) < 0 ? 'fill-danger' : pickupRemain(task) <= 10 ? 'fill-warn' : 'fill-ok']"
								:style="'width:' + Math.min(100, Math.max(0, ((30 - pickupRemain(task)) / 30) * 100)) + '%'"></view>
						</view>
					</view>
				</view>
			</view>
			<view v-if="task.localStatus === 'delivering'" :class="['timeout-bar', deliverRemain(task) !== null && deliverRemain(task) < 0 ? 'timeout-danger' : deliverRemain(task) !== null && deliverRemain(task) <= 15 ? 'timeout-warn' : 'timeout-ok']">
				<text class="timeout-icon">{{ deliverRemain(task) !== null && deliverRemain(task) < 0 ? '🔴' : deliverRemain(task) !== null && deliverRemain(task) <= 15 ? '🟠' : '🟢' }}</text>
				<view class="timeout-content">
					<text class="timeout-text">
						{{ deliverRemain(task) === null ? '生鲜配送中，请尽快送达' :
						   deliverRemain(task) < 0 ? '⚠️ 配送已超时 ' + Math.abs(deliverRemain(task)) + ' 分钟！将扣10%收入' :
						   '送达剩余 ' + deliverRemain(task) + ' 分钟（限60分钟）' }}
					</text>
					<view v-if="deliverRemain(task) !== null" class="timeout-progress-wrap">
						<view class="timeout-progress-bg">
							<view :class="['timeout-progress-fill', deliverRemain(task) < 0 ? 'fill-danger' : deliverRemain(task) <= 15 ? 'fill-warn' : 'fill-ok']"
								:style="'width:' + Math.min(100, Math.max(0, ((60 - deliverRemain(task)) / 60) * 100)) + '%'"></view>
						</view>
					</view>
				</view>
			</view>

		<!-- 配送路线 -->
				<view class="addr-block">
					<view class="addr-row">
						<view class="addr-dot orange-dot"></view>
						<view class="addr-info">
							<text class="addr-tag">取货</text>
							<text class="addr-text">{{ task.shopName }}</text>
						</view>
					</view>
					<view class="addr-dash-line"></view>
					<view class="addr-row">
						<view class="addr-dot blue-dot"></view>
						<view class="addr-info">
							<text class="addr-tag">送达</text>
							<text class="addr-text">{{ task.address }}</text>
						</view>
					</view>
				</view>

				<!-- 商品摘要 -->
				<view class="products-summary">
					<text class="products-icon">🛒</text>
					<text class="products-text">{{ task.products || '暂无商品信息' }}</text>
				</view>

				<!-- 用户费用行 -->
				<view class="user-fee-row">
					<view class="user-info-left">
						<text class="user-name">👤 {{ task.userName }}</text>
						<text class="delivery-fee" v-if="task.riderEarning != null && task.riderEarning !== ''">本单收入 ¥{{ task.riderEarning }}</text>
						<text class="user-fee-hint" v-if="task.deliveryFee !== '' && task.deliveryFee != null && Number(task.deliveryFee) > 0">用户运费 ¥{{ task.deliveryFee }}</text>
					</view>
					<view class="call-btn" @click.stop="makeCall(task.phone)">
						<text class="call-icon">📞</text>
						<text class="call-text">{{ task.phone || '暂无号码' }}</text>
					</view>
				</view>

				<!-- 备注 -->
				<view class="remark-row" v-if="task.remark">
					<text class="remark-badge">备注</text>
					<text class="remark-text">{{ task.remark }}</text>
				</view>

				<!-- 时间行-->
				<view class="time-row">
					<text class="time-item">下单 {{ task.orderTime }}</text>
					<text class="time-item" v-if="task.pickupTime">取货 {{ task.pickupTime }}</text>
					<text class="time-item" v-if="task.deliverTime">送达 {{ task.deliverTime }}</text>
				</view>

				<!-- 操作按钮（待取货/配送中） -->
				<view class="task-actions" v-if="task.localStatus !== 'done'" @click.stop>
					<view class="act-btn btn-nav" @click.stop="openNavigation(task)">
						<text>🗺️ 导航</text>
					</view>
					<view v-if="task.localStatus === 'pickup'" class="act-btn btn-scan" @click.stop="photoPickup(task)">
						<text>📷 拍照取货</text>
					</view>
					<view v-if="task.localStatus === 'delivering'" class="act-btn btn-deliver" @click.stop="confirmDelivery(task)">
						<text>✔确认送达</text>
					</view>
					<view v-if="task.localStatus === 'pickup'" class="act-btn btn-drop" @click.stop="dropOrder(task)">
						<text>🚫 放弃</text>
					</view>
					<view v-if="task.localStatus === 'delivering'" class="act-btn btn-exception" @click.stop="markException(task)">
						<text>⚠️ 异常</text>
					</view>
				</view>

			<!-- 已完成-->
			<view class="done-row" v-if="task.localStatus === 'done'">
				<text class="done-text">✔配送完成</text>
				<text class="timeout-badge" v-if="task.isTimeout">⏰ 超时{{ task.timeoutMinutes }}分钟</text>
				<text class="done-fee" v-if="task.riderEarning != null && task.riderEarning !== ''">+¥{{ task.riderEarning }}</text>
			</view>

				<!-- 右侧简介 -->
				<view class="card-arrow">›</view>
			</view>

			<view class="list-bottom-tip" v-if="filteredTasks.length > 0">
				<text>共 {{ filteredTasks.length }} 个任务</text>
			</view>
		</scroll-view>
	</view>
</template>

<script>
	import { BASE_URL } from '@/utils/api.js'
	import Skeleton from '@/components/skeleton/skeleton.vue'
	export default {
		components: { Skeleton },
		data() {
			return {
				loading: false,
				listHeight: 0,
				currentTab: 0,
				tabs: [
					{ label: '全部' },
					{ label: '待取货' },
					{ label: '配送中' },
					{ label: '已完成 '}
				],
			tasks: [],
			now: Date.now(),
			_timer: null
		}
	},
		computed: {
			filteredTasks() {
				if (this.currentTab === 0) return this.tasks
				const statusKeys = ['','pickup', 'delivering', 'done']
				return this.tasks.filter(t => t.localStatus === statusKeys[this.currentTab])
			}
		},
		onLoad() {
			const info = uni.getSystemInfoSync()
			this.listHeight = info.windowHeight - info.statusBarHeight - 44 - 88
		},
		onShow() {
			this.loadTasks()
			this._timer = setInterval(() => { this.now = Date.now() }, 30000)
		},
		onHide() { clearInterval(this._timer) },
		onUnload() { clearInterval(this._timer) },
		methods: {
			tabCount(i) {
				if (i === 0) return 0
				const statusKeys = ['','pickup', 'delivering', 'done']
				return this.tasks.filter(t => t.localStatus === statusKeys[i]).length
			},
		async loadTasks() {
			this.loading = true
			try {
				const list = await this.$api.riderAPI.myOrders()
					this.tasks = (list || []).map(item => {
						const o = item.order || item
						const items = item.items || []
						const delivery = item.delivery || {}
						let addrInfo = {}
						try { addrInfo = JSON.parse(o.addressInfo || o.address_info || '{}') } catch (e) {}
						const isPickedUp = !!delivery.pickupTime
						const isDone = o.status === 4
						return {
							id: o.id,
							orderNo: o.orderNo || o.order_no || String(o.id).padStart(12, '0'),
							orderStatus: o.status,
							localStatus: isDone ? 'done' : (isPickedUp ? 'delivering' : 'pickup'),
							statusText: isDone ? '已完成' : (isPickedUp ? '配送中' : '待取货'),
							shopName: '社区生鲜超市',
						address: addrInfo.detail || addrInfo.address || o.deliverAddress || '暂无地址',
						latitude: addrInfo.latitude || null,
						longitude: addrInfo.longitude || null,
						province: addrInfo.province || '',
						city: addrInfo.city || '',
						district: addrInfo.district || '',
						userName: addrInfo.name || o.receiverName || '用户',
						phone: addrInfo.phone || o.receiverPhone || '',
							products: items.map(p => (p.productName || p.product_name) + '×' + p.quantity).join('】'),
							remark: o.remark || '',
							deliveryFee: o.deliveryFee != null ? o.deliveryFee : '',
							riderEarning: item.riderEarning != null ? item.riderEarning : (o.riderIncome != null ? o.riderIncome : ''),
					orderTime: this.fmtTime(o.createdAt),
					createdAtRaw: o.createdAt || null,
					pickupTime: delivery.pickupTime ? this.fmtTime(delivery.pickupTime) : null,
					pickupTimeRaw: delivery.pickupTime || null,
					deliverTime: delivery.deliverTime ? this.fmtTime(delivery.deliverTime) : null,
					isTimeout: delivery.isTimeout === 1,
					timeoutMinutes: delivery.timeoutMinutes || 0,
				}
					})
			} catch (e) {
				console.error('加载任务失败', e)
			} finally {
				this.loading = false
			}
		},
		// iOS 兼容的日期解析：将 "2026-06-05T11:11:44" 转为 "2026/06/05 11:11:44"
		parseDate(str) {
			if (!str) return NaN
			return new Date(String(str).replace('T', ' ').replace(/-/g, '/')).getTime()
		},
		fmtTime(t) {
			if (!t) return ''
			return String(t).replace('T', ' ').substring(5, 16)
		},
		// 取货剩余分钟（正数=还有时间，负数=已超时）取货限时30分钟
		pickupRemain(task) {
			if (!task.createdAtRaw || task.localStatus !== 'pickup') return null
			const start = this.parseDate(task.createdAtRaw)
			if (isNaN(start)) return null
			const elapsed = Math.floor((this.now - start) / 60000)
			return 30 - elapsed
		},
		// 配送剩余分钟（正数=还有时间，负数=已超时）配送限时60分钟
		deliverRemain(task) {
			if (!task.pickupTimeRaw || task.localStatus !== 'delivering') return null
			const start = this.parseDate(task.pickupTimeRaw)
			if (isNaN(start)) return null
			const elapsed = Math.floor((this.now - start) / 60000)
			return 60 - elapsed
		},
			goDetail(task) {
				uni.navigateTo({ url: '/pages/rider/order/detail?id=' + task.id })
			},
			makeCall(phone) {
				if (!phone) return uni.showToast({ title: '暂无联系电话', icon: 'none' })
				uni.makePhoneCall({ phoneNumber: phone, fail: () => {} })
			},
		openNavigation: function(task) {
			var lat = parseFloat(task.latitude)
			var lng = parseFloat(task.longitude)
			// 构建完整地址（省+市+区+详细），只传 detail 会导致 geocode 失败
			var addr = [task.province, task.city, task.district, task.address].filter(Boolean).join('')
				|| (task.userName || '收货人') + ' 收货地址'
			var label = (task.userName || '收货人') + ' 收货地址'

			function doOpen(la, ln) {
				uni.openLocation({
					latitude: la, longitude: ln, name: label, address: addr, scale: 17,
					fail: function() {
						uni.setClipboardData({ data: addr, success: function() {
							uni.showToast({ title: '地图打开失败，地址已复制', icon: 'none', duration: 2500 })
						}})
					}
				})
			}

		function copyFallback() {
			uni.setClipboardData({ data: addr, success: function() {
				uni.showModal({
					title: '无法自动导航',
					content: '地址坐标解析失败（可能因网络问题）\n已复制：' + addr,
					confirmText: '打开地图搜索',
					cancelText: '关闭',
					success: function(r) {
						if (r.confirm) {
							uni.navigateToMiniProgram({
								appId: 'wx7e1c009a68498fa3',
								extraData: { search: addr },
								fail: function() {
									uni.showToast({ title: '请在地图App中搜索已复制的地址', icon: 'none', duration: 3000 })
								}
							})
						}
					}
				})
			}})
		}

			// 已有坐标直接打开
			if (lat && lng && !isNaN(lat) && !isNaN(lng)) {
				doOpen(lat, lng)
				return
			}

			// 无坐标：后端代理解析（真机和开发者工具均可用）
			var token = uni.getStorageSync('riderToken') || uni.getStorageSync('token') || ''
			uni.showLoading({ title: '地址解析中...' })
			uni.request({
				url: BASE_URL + '/api/geocode',
				method: 'GET',
				data: { address: addr },
				header: { 'Authorization': token ? 'Bearer ' + token : '' },
				success: function(res) {
					uni.hideLoading()
					if (res.statusCode === 200 && res.data && res.data.code === 200 && res.data.data) {
						doOpen(res.data.data.lat, res.data.data.lng)
					} else {
						copyFallback()
					}
				},
				fail: function() {
					uni.hideLoading()
					copyFallback()
				}
			})
		},
			photoPickup(task) {
				uni.showActionSheet({
					itemList: ['📷 拍照取货（推荐）', '✔直接确认取货'],
					success: (sheet) => {
						if (sheet.tapIndex === 0) {
							uni.chooseImage({
								count: 1,
								sourceType: ['camera'],
								success: async (imgRes) => {
									uni.showLoading({ title: '上传取货照片...' })
									try {
										const photoUrl = await this.$api.uploadImage(imgRes.tempFilePaths[0])
										await this.$api.riderAPI.pickupOrder(task.id, { pickupPhoto: photoUrl })
										uni.hideLoading()
										uni.showToast({ title: '取货成功，开始配送！', icon: 'success' })
										this.loadTasks()
									} catch (e) {
										uni.hideLoading()
									uni.showToast({ title: '上传失败，请重试', icon: 'none' })
									}
								},
								fail: () => {}
							})
						} else {
							uni.showModal({
								title: '确认取货',
								content: '确认已从商家处取得订单商品？',
								success: async (res) => {
									if (res.confirm) {
										try {
											await this.$api.riderAPI.pickupOrder(task.id, {})
											uni.showToast({ title: '取货成功！', icon: 'success' })
											this.loadTasks()
										} catch (e) {}
									}
								}
							})
						}
					}
				})
			},
			confirmDelivery(task) {
				uni.showActionSheet({
					itemList: ['📷 拍照上传凭证', '✔直接确认送达'],
					success: (res) => {
						if (res.tapIndex === 0) {
							uni.chooseImage({
								count: 1,
								sourceType: ['camera', 'album'],
								success: async (imgRes) => {
									uni.showLoading({ title: '上传凭证中...' })
									try {
										const photoUrl = await this.$api.uploadImage(imgRes.tempFilePaths[0])
										await this.$api.riderAPI.deliverOrder(task.id, { photo: photoUrl })
										uni.hideLoading()
										uni.showToast({ title: '配送完成！', icon: 'success' })
										this.loadTasks()
									} catch (e) {
										uni.hideLoading()
									uni.showToast({ title: '上传失败，请重试', icon: 'none' })
									}
								},
								fail: () => {}
							})
						} else {
							uni.showModal({
								title: '确认送达',
							content: '确认已将订单送达 ' + task.userName + '？',
								success: async (res) => {
									if (res.confirm) {
										try {
											await this.$api.riderAPI.deliverOrder(task.id, {})
											uni.showToast({ title: '配送完成！', icon: 'success' })
											this.loadTasks()
										} catch (e) {}
									}
								}
							})
						}
					}
				})
			},
			async dropOrder(task) {
				uni.showModal({
					title: '放弃订单',
					content: '确认放弃该订单？放弃后该单将重新变为待接单状态',
					success: async (res) => {
						if (res.confirm) {
							try {
								await this.$api.riderAPI.dropOrder(task.id)
								uni.showToast({ title: '已放弃订单', icon: 'none' })
								this.loadTasks()
							} catch (e) {}
						}
					}
				})
			},
			markException(task) {
				uni.showActionSheet({
					itemList: ['📷 拍照记录异常', '✏️ 文字说明异常'],
					success: (res) => {
						if (res.tapIndex === 0) {
							uni.chooseImage({
								count: 1,
								sourceType: ['camera', 'album'],
								success: async (imgRes) => {
									uni.showModal({
										title: '异常说明',
										editable: true,
										placeholderText: '请描述异常情况（可选）',
										success: async (modal) => {
											uni.showLoading({ title: '上传中...' })
											try {
												const photoUrl = await this.$api.uploadImage(imgRes.tempFilePaths[0])
												const remark = (modal.content || '配送异常') + '【凭证：' + photoUrl + '】'
												await this.$api.riderAPI.markException(task.id, { remark })
												uni.hideLoading()
										uni.showToast({ title: '异常已记录', icon: 'none' })
											} catch (e) { uni.hideLoading() }
										}
									})
								},
								fail: () => {}
							})
						} else {
							uni.showModal({
								title: '标记异常',
								editable: true,
								placeholderText: '请输入异常原因（如：无人接门、地址错误等）',
								success: async (res) => {
									if (res.confirm && res.content) {
										try {
											await this.$api.riderAPI.markException(task.id, { remark: res.content })
									uni.showToast({ title: '异常已记录', icon: 'none' })
										} catch (e) {}
									}
								}
							})
						}
					}
				})
			},
			onScrollBottom() {}
		}
	}
</script>

<style scoped>
.rider-task { background: #f0f4f9; min-height: 100vh; }

/* Tab 栏*/
.status-tabs {
	background: #fff;
	display: flex;
	padding: 0 8rpx;
	position: sticky; top: 0; z-index: 10;
	box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06);
}
.tab-item {
	flex: 1; text-align: center; padding: 26rpx 0; font-size: 26rpx; color: #aaa;
	position: relative; display: flex; align-items: center; justify-content: center; gap: 8rpx;
}
.tab-item.active { color: #1976D2; font-weight: 700; }
.tab-item.active::after {
	content: ''; position: absolute; bottom: 0; left: 50%; transform: translateX(-50%);
	width: 44rpx; height: 6rpx; background: linear-gradient(90deg, #1976D2, #42A5F5);
	border-radius: 3rpx;
}
.tab-count {
	background: #E53935; color: #fff; font-size: 18rpx;
	min-width: 32rpx; height: 32rpx; border-radius: 16rpx; padding: 0 8rpx;
	display: flex; align-items: center; justify-content: center;
}

/* 空状态*/
.empty-box {
	display: flex; flex-direction: column; align-items: center;
	padding-top: 180rpx; gap: 16rpx;
}
.empty-icon { font-size: 100rpx; opacity: 0.3; }
.empty-title { font-size: 30rpx; color: #bbb; font-weight: 600; }
.empty-sub { font-size: 24rpx; color: #ccc; }

/* 任务卡片 */
.task-card {
	background: #fff;
	margin: 20rpx 24rpx 0;
	border-radius: 20rpx;
	overflow: hidden;
	box-shadow: 0 2rpx 16rpx rgba(0,0,0,0.07);
	position: relative;
}

.task-top {
	display: flex; justify-content: space-between; align-items: center;
	padding: 20rpx 28rpx 16rpx;
	background: #fafafa; border-bottom: 1rpx solid #f0f0f0;
}
.task-no-wrap { display: flex; align-items: center; gap: 10rpx; flex-wrap: wrap; }
.task-no-label { font-size: 20rpx; color: #bbb; padding: 4rpx 12rpx; background: #f0f0f0; border-radius: 8rpx; }
.task-no { font-size: 22rpx; color: #888; font-family: monospace; }
.fresh-badge { font-size: 20rpx; color: #4CAF50; background: #edfaf0; padding: 4rpx 14rpx; border-radius: 20rpx; font-weight: 700; }

/* 时效提示条 */
.timeout-bar {
	display: flex; align-items: center; gap: 10rpx;
	padding: 12rpx 28rpx;
	font-size: 24rpx;
}
.timeout-ok   { background: #edfaf0; }
.timeout-warn { background: #fff8e1; }
.timeout-danger { background: #fff0ee; }
.timeout-icon { font-size: 22rpx; flex-shrink: 0; }
.timeout-content { flex: 1; }
.timeout-text { font-size: 24rpx; font-weight: 600; display: block; }
.timeout-ok .timeout-text   { color: #4CAF50; }
.timeout-warn .timeout-text { color: #FF9800; }
.timeout-danger .timeout-text { color: #f44336; }
/* 进度条 */
.timeout-progress-wrap { margin-top: 8rpx; }
.timeout-progress-bg { height: 6rpx; background: #e0e0e0; border-radius: 4rpx; overflow: hidden; }
.timeout-progress-fill { height: 100%; border-radius: 4rpx; transition: width 0.3s; }
.fill-ok     { background: #4CAF50; }
.fill-warn   { background: #FF9800; }
.fill-danger { background: #f44336; }
.task-status-badge { font-size: 22rpx; padding: 6rpx 20rpx; border-radius: 20rpx; font-weight: 700; }
.status-pickup { color: #FF9800; background: #fff8ec; }
.status-delivering { color: #1976D2; background: #e8f1fb; }
.status-done { color: #4CAF50; background: #edfaf0; }

/* 地址块*/
.addr-block { margin: 18rpx 28rpx 14rpx; }
.addr-row { display: flex; align-items: flex-start; gap: 16rpx; padding: 8rpx 0; }
.addr-dot { width: 18rpx; height: 18rpx; border-radius: 50%; margin-top: 6rpx; flex-shrink: 0; }
.orange-dot { background: #FF9800; box-shadow: 0 0 0 4rpx rgba(255,152,0,0.18); }
.blue-dot { background: #1976D2; box-shadow: 0 0 0 4rpx rgba(25,118,210,0.18); }
.addr-dash-line { width: 2rpx; height: 22rpx; background: repeating-linear-gradient(to bottom, #ddd 0px, #ddd 4px, transparent 4px, transparent 8px); margin-left: 7rpx; }
.addr-info { display: flex; flex-direction: column; gap: 2rpx; }
.addr-tag { font-size: 20rpx; color: #bbb; font-weight: 600; letter-spacing: 1rpx; }
.addr-text { font-size: 26rpx; color: #222; font-weight: 500; line-height: 1.4; }

/* 商品摘要 */
.products-summary {
	display: flex; align-items: flex-start; gap: 12rpx;
	margin: 0 28rpx 14rpx;
	background: #f7f9fc; border-radius: 12rpx; padding: 12rpx 16rpx;
}
.products-icon { font-size: 28rpx; flex-shrink: 0; }
.products-text { font-size: 24rpx; color: #666; line-height: 1.5; flex: 1; }

/* 用户+费用行 */
.user-fee-row {
	display: flex; justify-content: space-between; align-items: center;
	padding: 0 28rpx 14rpx;
}
.user-info-left { display: flex; flex-direction: column; gap: 6rpx; }
.user-name { font-size: 28rpx; color: #1a1a1a; font-weight: 700; }
.delivery-fee { font-size: 22rpx; color: #4CAF50; font-weight: 600; }
.user-fee-hint { font-size: 20rpx; color: #999; }
.call-btn {
	display: flex; align-items: center; gap: 8rpx;
	background: linear-gradient(135deg, #e8f1fb, #dceeff);
	color: #1976D2; font-size: 24rpx; padding: 10rpx 22rpx;
	border-radius: 30rpx; font-weight: 600;
}
.call-icon { font-size: 24rpx; }
.call-text { font-size: 22rpx; }

/* 备注 */
.remark-row { display: flex; align-items: center; gap: 12rpx; padding: 0 28rpx 12rpx; }
.remark-badge { background: #FFF3E0; color: #FF9800; font-size: 20rpx; padding: 4rpx 14rpx; border-radius: 8rpx; font-weight: 600; white-space: nowrap; }
.remark-text { font-size: 24rpx; color: #FF9800; flex: 1; }

/* 时间行*/
.time-row {
	display: flex; flex-wrap: wrap; gap: 0;
	padding: 12rpx 28rpx; border-top: 1rpx solid #f5f5f5; background: #fafafa;
}
.time-item { font-size: 22rpx; color: #bbb; padding-right: 24rpx; line-height: 2; }

/* 操作按钮 */
.task-actions { display: flex; gap: 14rpx; padding: 14rpx 28rpx 22rpx; flex-wrap: wrap; }
.act-btn {
	flex: 1; min-width: 140rpx; height: 76rpx;
	border-radius: 38rpx;
	display: flex; align-items: center; justify-content: center;
	font-size: 24rpx; font-weight: 700;
}
.btn-nav { border: 2rpx solid #1976D2; color: #1976D2; background: #f5f9ff; }
.btn-scan {
	background: linear-gradient(135deg, #FF9800, #F57C00);
	color: #fff; box-shadow: 0 4rpx 14rpx rgba(255,152,0,0.35);
}
.btn-deliver {
	background: linear-gradient(135deg, #1976D2, #1565C0);
	color: #fff; box-shadow: 0 4rpx 14rpx rgba(25,118,210,0.35);
}
.btn-drop { border: 2rpx solid #E53935; color: #E53935; background: #fff3f3; }
.btn-exception { border: 2rpx solid #FF9800; color: #FF9800; background: #fff8ec; }

/* 已完成追 */
.done-row {
	display: flex; justify-content: space-between; align-items: center;
	padding: 14rpx 28rpx 20rpx; border-top: 1rpx solid #f5f5f5;
}
.done-text { font-size: 26rpx; color: #4CAF50; font-weight: 600; }
.done-fee { font-size: 28rpx; color: #4CAF50; font-weight: 700; }
.timeout-badge { font-size: 22rpx; color: #f44336; background: #fff0ee; padding: 4rpx 14rpx; border-radius: 20rpx; font-weight: 600; }

/* 绠ご */
.card-arrow {
	position: absolute; right: 24rpx; top: 50%; transform: translateY(-50%);
	font-size: 40rpx; color: #ddd; pointer-events: none;
}

/* 底部提示 */
.list-bottom-tip {
	text-align: center; padding: 32rpx 0 48rpx;
	font-size: 22rpx; color: #ccc;
}
</style>

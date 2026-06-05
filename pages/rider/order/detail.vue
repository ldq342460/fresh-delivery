<template>
	<view class="rider-detail">
		<!-- 骨架屏 -->
		<view class="skeleton" v-if="loading">
			<view class="sk-bar"></view>
			<view class="sk-card"></view>
			<view class="sk-card short"></view>
		</view>

		<block v-else-if="order.id">
		<!-- 状态栏 -->
		<view :class="['status-banner', 'banner-' + deliveryStatus]">
			<view class="banner-icon">{{ statusIcon }}</view>
			<view class="banner-info">
				<text class="banner-title">{{ statusTitle }}</text>
				<text class="banner-sub">{{ statusSub }}</text>
			</view>
			<view class="banner-badge">{{ statusBadge }}</view>
		</view>

		<!-- 生鲜时效提示条 -->
		<view v-if="order.status !== 4 && remainMinutes !== null" :class="['freshness-alert', freshnessAlertLevel]">
			<view class="freshness-alert-left">
				<text class="freshness-alert-icon">🥬</text>
				<view class="freshness-alert-info">
					<text class="freshness-alert-title">{{ freshnessAlertTitle }}</text>
					<text class="freshness-alert-sub">{{ freshnessAlertSub }}</text>
					<!-- 进度条 -->
					<view class="fa-progress-bg">
						<view :class="['fa-progress-fill', freshnessAlertLevel === 'alert-danger' ? 'fa-fill-danger' : freshnessAlertLevel === 'alert-warn' ? 'fa-fill-warn' : 'fa-fill-ok']"
							:style="'width:' + timeProgressPct + '%'"></view>
					</view>
				</view>
			</view>
			<view class="freshness-alert-timer">
				<text :class="['freshness-timer-num', remainMinutes < 0 ? 'timer-danger' : remainMinutes <= (deliveryStatus === 0 ? 10 : 15) ? 'timer-warn' : 'timer-ok']">
					{{ remainMinutes < 0 ? '+' + Math.abs(remainMinutes) : remainMinutes }}
				</text>
				<text class="freshness-timer-unit">{{ remainMinutes < 0 ? '分超时' : '分可用' }}</text>
			</view>
		</view>

	<!-- 配送导航地图卡片 -->
		<view class="nav-card">
			<view class="nav-map-wrap" v-if="mapLat && mapLng">
				<map class="nav-map"
					:latitude="mapCenterLat"
					:longitude="mapCenterLng"
					:scale="mapScale"
					:markers="mapMarkers"
					:polyline="mapPolyline"
					show-location
					enable-zoom
					enable-scroll>
				</map>
				<!-- 信息覆盖层（cover-view 可浮于原生地图之上）-->
				<cover-view class="nav-info-bar">
					<cover-view class="nav-stat-row">
						<cover-view class="nav-stat-item">
							<cover-view class="nav-stat-label">预计时间</cover-view>
							<cover-view class="nav-stat-val">{{ estimatedDuration }}</cover-view>
						</cover-view>
						<cover-view class="nav-stat-sep"></cover-view>
						<cover-view class="nav-stat-item">
							<cover-view class="nav-stat-label">配送距离</cover-view>
							<cover-view class="nav-stat-val">{{ estimatedDistance }}</cover-view>
						</cover-view>
						<cover-view class="nav-stat-sep"></cover-view>
						<cover-view class="nav-stat-item">
							<cover-view class="nav-stat-label">预计送达</cover-view>
							<cover-view class="nav-stat-val">{{ estimatedArrival }}</cover-view>
						</cover-view>
					</cover-view>
				</cover-view>
				<!-- 右下角导航按钮 -->
				<cover-view class="nav-float-btn" @tap="openNavigation">
					<cover-view class="nav-float-text">导航</cover-view>
				</cover-view>
			</view>
			<view v-else class="map-box" @click="openNavigation">
				<view class="map-overlay">
					<text class="map-tap-hint">📍 点击打开导航</text>
				</view>
			</view>
				<!-- 路线信息 -->
				<view class="addr-route">
					<view class="route-item">
						<view class="route-dot orange"></view>
						<view class="route-info">
							<text class="route-label">取货</text>
							<text class="route-addr">{{ shopInfo.name || order.shopName || '商家' }}</text>
							<text class="route-sub" v-if="shopInfo.address">{{ shopInfo.address }}</text>
						</view>
						<view class="nav-sm-btn" @click="openShopNavigation" v-if="shopInfo.address">
							<text>导航</text>
						</view>
					</view>
					<view class="route-dashes"></view>
					<view class="route-item">
						<view class="route-dot blue"></view>
						<view class="route-info">
							<text class="route-label">送达</text>
							<text class="route-addr">{{ addrInfo.detail || order.deliverAddress || '暂无地址' }}</text>
						</view>
					</view>
				</view>
			</view>

			<!-- 收货人信息 -->
			<view class="card customer-card">
				<view class="card-hd">
					<text class="card-title">收货人信息</text>
				</view>
				<view class="customer-body">
					<view class="cust-avatar">
						<image v-if="userAvatarUrl" :src="userAvatarUrl" class="cust-avatar-img" mode="aspectFill" />
						<text v-else class="cust-avatar-txt">{{ (addrInfo.name || '用').charAt(0) }}</text>
					</view>
					<view class="customer-info">
						<text class="customer-name">{{ addrInfo.name || '用户' }}</text>
						<text class="customer-phone">{{ addrInfo.phone || '暂无电话' }}</text>
					</view>
					<view class="call-btn" @click="makeCall(addrInfo.phone)">
						<text class="call-icon">📞</text>
						<text class="call-text">拨打</text>
					</view>
				</view>
				<view class="remark-row" v-if="order.remark">
					<text class="remark-label">备注：</text>
					<text class="remark-val">{{ order.remark }}</text>
				</view>
			</view>

			<!-- 商品清单 -->
			<view class="card products-card">
				<view class="card-hd">
					<text class="card-title">商品清单</text>
					<text class="products-count">共 {{ items.length }} 种</text>
				</view>
				<view class="product-list">
					<view class="product-row" v-for="(item, i) in items" :key="i">
						<view class="product-thumb">
							<image v-if="item.localImg" :src="item.localImg" class="product-img" mode="aspectFill" />
							<image v-else-if="item.productImage" :src="getImgUrl(item.productImage)" class="product-img" mode="aspectFill" />
							<view v-else class="product-emoji-box">
								<text>🥦</text>
							</view>
						</view>
						<view class="product-info">
							<text class="product-name">{{ item.productName || item.product_name }}</text>
							<text class="product-spec" v-if="item.spec">{{ item.spec }}</text>
						</view>
						<view class="product-right">
							<text class="product-qty">x{{ item.quantity }}</text>
							<text class="product-price">¥{{ item.price }}</text>
						</view>
					</view>
				</view>
				<view class="order-total-row">
					<text class="total-label">用户支付运费</text>
					<text class="delivery-fee">{{ (order.deliveryFee == null || order.deliveryFee === 0 || order.deliveryFee === '0') ? '免运费' : ('¥' + order.deliveryFee) }}</text>
				</view>
				<view class="order-total-row">
					<text class="total-label">本单收入</text>
					<text class="delivery-fee income">+¥{{ riderEarningText }}</text>
				</view>
				<view class="order-total-row">
					<text class="total-label">订单合计</text>
					<text class="total-amount">¥{{ order.totalAmount || '0.00' }}</text>
				</view>
			</view>

			<!-- 时间轴 -->
			<view class="card timeline-card">
				<view class="card-hd">
					<text class="card-title">配送时间轴</text>
				</view>
				<view class="timeline">
					<view :class="['tl-item', order.createdAt ? 'done' : '']">
						<view class="tl-dot"></view>
						<view class="tl-body">
							<text class="tl-title">用户下单</text>
							<text class="tl-time">{{ formatTime(order.createdAt) }}</text>
						</view>
					</view>
					<view :class="['tl-item', deliveryInfo.pickupTime ? 'done' : (deliveryStatus >= 1 ? 'active' : '')]">
						<view class="tl-dot"></view>
						<view class="tl-body">
							<text class="tl-title">确认取货</text>
							<text class="tl-time">{{ deliveryInfo.pickupTime ? formatTime(deliveryInfo.pickupTime) : (deliveryStatus >= 1 ? '配送中...' : '待取货') }}</text>
						</view>
					</view>
					<view :class="['tl-item', deliveryInfo.deliverTime ? 'done' : (deliveryStatus === 2 ? 'active' : '')]">
						<view class="tl-dot"></view>
						<view class="tl-body">
							<text class="tl-title">确认送达</text>
							<text class="tl-time">{{ deliveryInfo.deliverTime ? formatTime(deliveryInfo.deliverTime) : '待送达' }}</text>
						</view>
					</view>
				</view>
			</view>

			<!-- 异常记录 -->
			<view class="card exception-card" v-if="deliveryInfo.remark">
				<view class="card-hd">
					<text class="card-title exception-title">异常记录</text>
				</view>
				<text class="exception-text">{{ deliveryInfo.remark }}</text>
			</view>

			<!-- 操作区 -->
			<view class="action-panel" v-if="order.status !== 4">
				<block v-if="deliveryStatus === 0">
					<view class="action-btn btn-scan" @click="photoPickup">
						<text class="btn-text">拍照确认取货</text>
					</view>
					<view class="action-row-two">
						<view class="action-btn btn-nav" @click="openNavigation">
							<text class="btn-text-dark">地图导航</text>
						</view>
						<view class="action-btn btn-drop" @click="dropOrder">
							<text class="btn-text-red">放弃订单</text>
						</view>
					</view>
				</block>
				<block v-if="deliveryStatus === 1">
					<view class="action-btn btn-deliver" @click="confirmDelivery">
						<text class="btn-text">确认送达（上传凭证）</text>
					</view>
					<view class="action-row-two">
						<view class="action-btn btn-nav" @click="openNavigation">
							<text class="btn-text-dark">地图导航</text>
						</view>
						<view class="action-btn btn-exception" @click="markException">
							<text class="btn-text-orange">标记异常</text>
						</view>
					</view>
				</block>
			</view>

			<!-- 已完成 -->
			<view class="complete-footer" v-if="order.status === 4">
				<view class="complete-badge">
					<text class="complete-icon">🎉</text>
					<text class="complete-title">配送完成</text>
					<text class="complete-sub">感谢您的服务！配送费已入收益</text>
				</view>
				<view class="delivery-photo-box" v-if="deliveryInfo.photo">
					<text class="photo-label">送达凭证</text>
					<image class="delivery-photo" :src="deliveryInfo.photo" mode="widthFix" @click="previewPhoto"></image>
				</view>
			</view>
		</block>

		<!-- 加载失败 -->
		<view class="empty-page" v-else>
			<text class="empty-icon">📦</text>
			<text class="empty-text">订单数据加载失败</text>
		</view>
	</view>
</template>

<script>
	import { getImageUrl, BASE_URL } from '@/utils/api.js'
// 腾讯地图 Key（在此处统一修改）
var TXMapKey = 'WLFBZ-KZKLI-TN5GV-UOX7H-MOJM2-WTFGU'
var loadImageUtil = null
try { loadImageUtil = require('@/utils/imageLoader.js') } catch(e) {}

function doLoadImage(url) {
	if (loadImageUtil && loadImageUtil.loadImage) return loadImageUtil.loadImage(url)
	if (loadImageUtil && loadImageUtil.default && loadImageUtil.default.loadImage) return loadImageUtil.default.loadImage(url)
	return Promise.resolve('')
}

export default {
	data() {
		return {
		orderId: 0,
		order: {},
		items: [],
		deliveryInfo: {},
		addrInfo: {},
		shopInfo: {},
		userInfo: {},
		now: Date.now(),
		_timer: null,
			userAvatarUrl: '',
			mapLat: 0,
			mapLng: 0,
			riderLat: 0,
			riderLng: 0,
		locationTimer: null,
		routeInfo: null,
		routeFetched: false,
		loading: true,
		riderEarning: null
		}
	},
	computed: {
		mapMarkers() {
			var markers = []
			// 收货地址标记
			if (this.mapLat && this.mapLng) {
				markers.push({
					id: 1,
					latitude: this.mapLat,
					longitude: this.mapLng,
					iconPath: '/static/tabbar/home.png',
					width: 40,
					height: 40,
					anchor: { x: 0.5, y: 1 },
					label: {
						content: this.addrInfo.name || '收货地址',
						color: '#ffffff',
						fontSize: 11,
						borderRadius: 6,
						bgColor: '#1976D2',
						padding: 5,
						anchorX: 0,
						anchorY: -8,
						textAlign: 'center'
					}
				})
			}
			// 骑手位置标记
			if (this.riderLat && this.riderLng) {
				markers.push({
					id: 2,
					latitude: this.riderLat,
					longitude: this.riderLng,
					iconPath: '/static/tabbar/profile.png',
					width: 36,
					height: 36,
					anchor: { x: 0.5, y: 0.5 },
					label: {
						content: '骑手',
						color: '#ffffff',
						fontSize: 11,
						borderRadius: 6,
						bgColor: '#FF9800',
						padding: 5,
						anchorX: 0,
						anchorY: -8,
						textAlign: 'center'
					}
				})
			}
			return markers
		},
		mapPolyline() {
			// 有真实路线优先用，否则实线直连（演示效果更好看）
			if (this.routeInfo && this.routeInfo.points && this.routeInfo.points.length > 1) {
				return [{ points: this.routeInfo.points, color: '#1565C0', width: 7, dottedLine: false, arrowLine: true }]
			}
			if (!this.riderLat || !this.riderLng || !this.mapLat || !this.mapLng) return []
			return [{
				points: [
					{ latitude: this.riderLat, longitude: this.riderLng },
					{ latitude: this.mapLat,   longitude: this.mapLng   }
				],
				color: '#1976D2',
				width: 6,
				dottedLine: false,
				arrowLine: true
			}]
		},
		mapCenterLat() {
			if (this.riderLat && this.mapLat) return (this.riderLat + this.mapLat) / 2
			return this.mapLat || 39.9042
		},
		mapCenterLng() {
			if (this.riderLng && this.mapLng) return (this.riderLng + this.mapLng) / 2
			return this.mapLng || 116.4074
		},
		mapScale() {
			if (!this.riderLat || !this.mapLat) return 16
			var d = this.haversineKm(this.riderLat, this.riderLng, this.mapLat, this.mapLng)
			if (d < 0.5) return 17
			if (d < 1)   return 16
			if (d < 3)   return 14
			if (d < 8)   return 13
			return 12
		},
	estimatedDuration() {
		if (this.routeInfo) {
			var m = Math.ceil(this.routeInfo.duration)
			return m + ' 分钟'
		}
		if (!this.riderLat || !this.mapLat) return '--'
		var km = this.haversineKm(this.riderLat, this.riderLng, this.mapLat, this.mapLng)
		return Math.ceil(km / 20 * 60) + ' 分钟'
	},
		estimatedDistance() {
			if (this.routeInfo) {
				var km = (this.routeInfo.distance / 1000).toFixed(1)
				return km + ' 公里'
			}
			if (!this.riderLat || !this.mapLat) return '--'
			var km2 = this.haversineKm(this.riderLat, this.riderLng, this.mapLat, this.mapLng)
			return km2.toFixed(1) + ' 公里'
		},
	estimatedArrival() {
		var mins = 0
		if (this.routeInfo) {
			mins = Math.ceil(this.routeInfo.duration)
		} else if (this.riderLat && this.mapLat) {
				var km = this.haversineKm(this.riderLat, this.riderLng, this.mapLat, this.mapLng)
				mins = Math.ceil(km / 20 * 60)
			}
			if (!mins) return '--'
			var d = new Date()
			d.setMinutes(d.getMinutes() + mins)
			var h = d.getHours().toString().padStart(2, '0')
			var min = d.getMinutes().toString().padStart(2, '0')
			return h + ':' + min
		},
		deliveryStatus() {
			if (this.order.status === 4) return 2
			if (this.deliveryInfo.pickupTime) return 1
			return 0
		},
		remainMinutes() {
			// 待取货：30分钟限 从下单算；配送中：60分钟限 从取货算
			if (this.deliveryStatus === 0) {
				if (!this.order.createdAt) return 30
				const t = new Date(String(this.order.createdAt).replace('T', ' ').replace(/-/g, '/')).getTime()
				if (isNaN(t)) return 30
				return 30 - Math.floor((this.now - t) / 60000)
			} else if (this.deliveryStatus === 1) {
				if (!this.deliveryInfo.pickupTime) return 60
				const t = new Date(String(this.deliveryInfo.pickupTime).replace('T', ' ').replace(/-/g, '/')).getTime()
				if (isNaN(t)) return 60
				return 60 - Math.floor((this.now - t) / 60000)
			}
			return null
		},
		// 进度百分比（用于进度条）
		timeProgressPct() {
			if (this.deliveryStatus === 0) return Math.min(100, Math.max(0, ((30 - this.remainMinutes) / 30) * 100))
			if (this.deliveryStatus === 1) return Math.min(100, Math.max(0, ((60 - this.remainMinutes) / 60) * 100))
			return 0
		},
		elapsedMinutes() { return this.remainMinutes !== null ? -this.remainMinutes : 0 },
		freshnessAlertLevel() {
			const r = this.remainMinutes
			if (r === null) return 'alert-ok'
			return r < 0 ? 'alert-danger' : r <= (this.deliveryStatus === 0 ? 10 : 15) ? 'alert-warn' : 'alert-ok'
		},
		freshnessAlertTitle() {
			const r = this.remainMinutes
			if (r === null) return '✔ 配送完成'
			if (this.deliveryStatus === 0) {
				return r < 0 ? '⚠️ 取货已超时 ' + Math.abs(r) + ' 分钟！' : r <= 10 ? '⏰ 仅剩 ' + r + ' 分钟取货！' : '🥬 生鲜订单 · 取货倒计时'
			}
			return r < 0 ? '⚠️ 配送已超时 ' + Math.abs(r) + ' 分钟，将扣10%收入' : r <= 15 ? '⏰ 仅剩 ' + r + ' 分钟须送达！' : '🥬 生鲜配送中 · 送达倒计时'
		},
		freshnessAlertSub() {
			if (this.deliveryStatus === 0) return '取货限时30分钟，超时不扣款但影响准时率'
			return '配送限时60分钟，超时扣除10%本单收入'
		},
		statusIcon() {
			return ['🟡', '🔵', '✔'][this.deliveryStatus] || '✓'
		},
		statusTitle() {
			return ['待取货', '配送中', '已完成'][this.deliveryStatus] || '未知'
		},
		statusSub() {
			return [
				'请前往商家取货',
				'请尽快送达：' + (this.addrInfo.detail || ''),
				'配送已完成，感谢服务'
			][this.deliveryStatus] || ''
		},
		statusBadge() {
			return ['待取货', '配送中', '已完成'][this.deliveryStatus]
		},
		riderEarningText() {
			if (this.riderEarning != null && this.riderEarning !== '') return this.riderEarning
			if (this.order.riderIncome != null && this.order.riderIncome !== '') return this.order.riderIncome
			return '0.00'
		}
	},
	onLoad(options) {
		this.orderId = options.id
		this._timer = setInterval(() => { this.now = Date.now() }, 30000)
		var self = this
		this.loadDetail().then(function() {
			self.startLocationTracking()
		})
	},
	onUnload() {
		clearInterval(this._timer)
		if (this.locationTimer) {
			clearInterval(this.locationTimer)
			this.locationTimer = null
		}
	},
	onHide() {
		clearInterval(this._timer)
		if (this.locationTimer) {
			clearInterval(this.locationTimer)
			this.locationTimer = null
		}
	},
	onShow() {
		this._timer = setInterval(() => { this.now = Date.now() }, 30000)
		if (this.order && this.order.status !== 4) {
			this.startLocationTracking()
		}
	},
	methods: {
		getImgUrl(path) {
			if (!path) return ''
			if (path.startsWith('wxfile') || path.startsWith('/tmp')) return path
			return getImageUrl(path)
		},
		async loadDetail() {
			this.loading = true
			try {
				var data = await this.$api.riderAPI.orderDetail(this.orderId)
				var o = data.order || data
				this.order = o
				this.deliveryInfo = data.delivery || {}
				this.shopInfo = data.shop || {}
				this.userInfo = data.userInfo || {}
				this.riderEarning = data.riderEarning != null ? data.riderEarning : null
				// 解析地址
				try {
					this.addrInfo = JSON.parse(o.addressInfo || o.address_info || '{}')
				} catch (e) {
					this.addrInfo = {}
				}
				// 坐标
				this.mapLat = parseFloat(this.addrInfo.latitude || 0) || 0
				this.mapLng = parseFloat(this.addrInfo.longitude || 0) || 0
				// 若无坐标，尝试后端地理编码
				if (!this.mapLat || !this.mapLng) {
					this.tryGeocodeAddr()
				}
				// 商品列表（带 localImg 占位）
				this.items = (data.items || []).map(function(p) {
					return { productName: p.productName || p.product_name, productImage: p.productImage || p.product_image, spec: p.spec, quantity: p.quantity, price: p.price, localImg: '' }
				})
				// 异步预加载图片
				this.preloadImages()
			} catch (e) {
				uni.showToast({ title: '加载失败', icon: 'none' })
			} finally {
				this.loading = false
			}
		},
		tryGeocodeAddr() {
			// 构建完整地址（省+市+区+详细），不能只传详细地址
			var a = this.addrInfo
			var addr = [a.province, a.city, a.district, a.detail].filter(Boolean).join('')
			if (!addr) addr = this.order.deliverAddress || this.order.deliver_address || ''
			if (!addr) return
			var self = this
			var token = uni.getStorageSync('riderToken') || ''
			uni.request({
				url: BASE_URL + '/api/geocode',
				method: 'GET',
				data: { address: addr },
				header: { 'Authorization': token ? 'Bearer ' + token : '' },
				success: function(res) {
					if (res.statusCode === 200 && res.data && res.data.code === 200 && res.data.data) {
						self.mapLat = res.data.data.lat
						self.mapLng = res.data.data.lng
					}
				}
			})
		},
		startLocationTracking() {
			var self = this
			// 先申请权限，成功后开始追踪
			uni.getSetting({
				success: function(settingRes) {
					var auth = settingRes.authSetting['scope.userLocation']
					if (auth === true) {
						self.beginTracking()
					} else if (auth === false) {
						// 权限被拒：弹窗引导，但不阻断页面
						uni.showModal({
							title: '需要位置权限',
							content: '开启位置权限后可在地图上显示您的实时位置和路线，是否前往设置？',
							confirmText: '去设置',
							cancelText: '跳过',
							success: function(r) {
								if (r.confirm) uni.openSetting({
									success: function(s) {
										if (s.authSetting['scope.userLocation']) self.beginTracking()
									}
								})
							}
						})
					} else {
						// 未请求过：主动申请
						uni.authorize({
							scope: 'scope.userLocation',
							success: function() { self.beginTracking() },
							fail: function() {
								// 拒绝了也没关系，地图还可以只显示收货地址
							}
						})
					}
				},
				fail: function() { self.beginTracking() }
			})
		},
	beginTracking() {
		var self = this
		this.updateRiderLocation()
		if (this.order.status === 4) return
		if (this.locationTimer) clearInterval(this.locationTimer)
		// 每 10s 更新骑手坐标，但路线只在首次获取坐标时拉取一次
		this.locationTimer = setInterval(function() {
			self.updateRiderLocation()
		}, 10000)
	},
	updateRiderLocation() {
		var self = this
		uni.getLocation({
			type: 'gcj02',
			isHighAccuracy: true,
			highAccuracyExpireTime: 3000,
			success: function(res) {
				self.riderLat = res.latitude
				self.riderLng = res.longitude
				// 路线只请求一次（节省 API 配额）
				if (!self.routeFetched && self.mapLat && self.mapLng) {
					self.routeFetched = true
					self.fetchRoute()
				}
				// 上报位置到后端（用户端可看到 ETA）
				if (self.order && self.order.id && self.mapLat && self.mapLng) {
					uni.request({
						url: BASE_URL + '/api/rider/orders/' + self.order.id + '/location',
						method: 'POST',
						data: {
							lat: res.latitude, lng: res.longitude,
							destLat: self.mapLat, destLng: self.mapLng
						},
						header: { 'Authorization': 'Bearer ' + (uni.getStorageSync('riderToken') || '') },
						fail: function() {}
					})
				}
			},
			fail: function() {}
		})
	},
		fetchRoute() {
			if (!this.riderLat || !this.riderLng || !this.mapLat || !this.mapLng) return
			var self = this
			// 方案1：小程序端直调腾讯地图（开发者工具 urlCheck:false 有效）
			uni.request({
				url: 'https://apis.map.qq.com/ws/direction/v1/driving/',
				method: 'GET',
				data: {
					from:   self.riderLat + ',' + self.riderLng,
					to:     self.mapLat   + ',' + self.mapLng,
					key:    TXMapKey,
					output: 'json'
				},
				success: function(res) {
					if (res.statusCode === 200 && res.data && res.data.status === 0
						&& res.data.result && res.data.result.routes
						&& res.data.result.routes.length) {
						self.applyRoutePoints(res.data.result.routes[0])
					} else {
						// 方案2：走后端代理（真机可用）
						self.fetchRouteViaBackend()
					}
				},
				fail: function() { self.fetchRouteViaBackend() }
			})
		},
		fetchRouteViaBackend() {
			var self = this
			var token = uni.getStorageSync('riderToken') || ''
			uni.request({
				url: BASE_URL + '/api/geocode/route',
				method: 'GET',
				data: {
					fromLat: self.riderLat, fromLng: self.riderLng,
					toLat:   self.mapLat,   toLng:   self.mapLng
				},
				header: { 'Authorization': token ? 'Bearer ' + token : '' },
				success: function(res) {
					if (res.statusCode === 200 && res.data && res.data.code === 200 && res.data.data) {
						self.applyRoutePoints(res.data.data)
					}
				},
				fail: function() {}
			})
		},
	applyRoutePoints(route) {
		var raw = route.polyline || []
		if (raw.length < 2) return
		var points = []
		// 腾讯地图驾车路线 polyline 使用差分压缩编码：
		// 前两个值是起点绝对坐标，后续每对值是相对前一点的增量（单位：1e-6 度）
		var lat = raw[0]
		var lng = raw[1]
		points.push({ latitude: lat, longitude: lng })
		for (var i = 2; i + 1 < raw.length; i += 2) {
			lat = lat + raw[i] / 1e6
			lng = lng + raw[i + 1] / 1e6
			points.push({ latitude: lat, longitude: lng })
		}
		if (points.length > 1) {
			this.routeInfo = {
				distance: route.distance,
				duration: route.duration,
				points: points
			}
		}
	},
		haversineKm(lat1, lng1, lat2, lng2) {
			var R = 6371
			var dLat = (lat2 - lat1) * Math.PI / 180
			var dLng = (lng2 - lng1) * Math.PI / 180
			var a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
				+ Math.cos(lat1 * Math.PI / 180) * Math.cos(lat2 * Math.PI / 180)
				* Math.sin(dLng / 2) * Math.sin(dLng / 2)
			return R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
		},
		preloadImages() {
			var self = this
			// 预加载商品图片
			this.items.forEach(function(p, idx) {
				var url = self.getImgUrl(p.productImage)
				if (!url) return
				doLoadImage(url).then(function(local) {
					if (local) self.items[idx].localImg = local
				})
			})
			// 预加载用户头像
			if (this.userInfo && this.userInfo.avatar) {
				var avatarUrl = this.getImgUrl(this.userInfo.avatar)
				doLoadImage(avatarUrl).then(function(local) {
					self.userAvatarUrl = local || avatarUrl
				})
			}
		},
		openNavigation() {
			this.doNav(this.addrInfo, this.addrInfo.name || '收货地址')
		},
		openShopNavigation() {
			if (!this.shopInfo.address) {
				uni.showToast({ title: '商家暂未填写地址', icon: 'none' })
				return
			}
			this.doNav({ detail: this.shopInfo.address }, this.shopInfo.name || '商家')
		},
	doNav(addrInfo, label) {
		var lat = parseFloat(addrInfo.latitude)
		var lng = parseFloat(addrInfo.longitude)
		// 构建完整地址用于 geocode（只传 detail 省市区缺失会解析失败）
		var addr = [addrInfo.province, addrInfo.city, addrInfo.district, addrInfo.detail]
			.filter(Boolean).join('') || label

		function doOpen(la, ln) {
			uni.navigateTo({
				url: '/pages/map-nav/index?lat=' + la + '&lng=' + ln +
					'&name=' + encodeURIComponent(label) +
					'&addr=' + encodeURIComponent(addr)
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
							// 用腾讯地图 App 搜索地址
							var encoded = encodeURIComponent(addr)
							uni.navigateToMiniProgram({
								appId: 'wx7e1c009a68498fa3', // 腾讯地图小程序 AppID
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
		makeCall(phone) {
			if (!phone) return uni.showToast({ title: '暂无联系电话', icon: 'none' })
			uni.makePhoneCall({ phoneNumber: phone, fail: function() {} })
		},
		photoPickup() {
			var self = this
			uni.showActionSheet({
				itemList: ['拍照确认取货', '直接确认取货'],
				success: function(sheet) {
					if (sheet.tapIndex === 0) {
						uni.chooseImage({
							count: 1, sourceType: ['camera'],
							success: function(imgRes) {
								uni.showLoading({ title: '上传中...' })
								self.$api.uploadImage(imgRes.tempFilePaths[0]).then(function(url) {
									return self.$api.riderAPI.pickupOrder(self.orderId, { pickupPhoto: url })
								}).then(function() {
									uni.hideLoading()
									uni.showToast({ title: '取货成功，开始配送！', icon: 'success' })
									self.loadDetail()
								}).catch(function() {
									uni.hideLoading()
									uni.showToast({ title: '上传失败，请重试', icon: 'none' })
								})
							},
							fail: function() {}
						})
					} else {
						uni.showModal({
							title: '确认取货', content: '确认已从商家处取得订单商品？',
							success: function(res) {
								if (res.confirm) {
									self.$api.riderAPI.pickupOrder(self.orderId, {}).then(function() {
										uni.showToast({ title: '取货成功，开始配送！', icon: 'success' })
										self.loadDetail()
									}).catch(function() {})
								}
							}
						})
					}
				}
			})
		},
		confirmDelivery() {
			var self = this
			uni.showActionSheet({
				itemList: ['拍照上传凭证', '直接确认送达'],
				success: function(res) {
					if (res.tapIndex === 0) {
						uni.chooseImage({
							count: 1, sourceType: ['camera', 'album'],
							success: function(imgRes) {
								uni.showLoading({ title: '上传凭证中...' })
								self.$api.uploadImage(imgRes.tempFilePaths[0]).then(function(url) {
									return self.$api.riderAPI.deliverOrder(self.orderId, { photo: url })
								}).then(function() {
									uni.hideLoading()
									uni.showToast({ title: '配送完成！', icon: 'success' })
									self.loadDetail()
								}).catch(function() {
									uni.hideLoading()
									uni.showToast({ title: '上传失败，请重试', icon: 'none' })
								})
							},
							fail: function() {}
						})
					} else {
						uni.showModal({
							title: '确认送达', content: '确认已将订单送达 ' + (self.addrInfo.name || '收货人') + '？',
							success: function(res) {
								if (res.confirm) {
									self.$api.riderAPI.deliverOrder(self.orderId, {}).then(function() {
										uni.showToast({ title: '配送完成！', icon: 'success' })
										self.loadDetail()
									}).catch(function() {})
								}
							}
						})
					}
				}
			})
		},
		dropOrder() {
			var self = this
			uni.showModal({
				title: '放弃订单', content: '确认放弃该订单？放弃后该单将重新变为待接单状态',
				success: function(res) {
					if (res.confirm) {
						self.$api.riderAPI.dropOrder(self.orderId).then(function() {
							uni.showToast({ title: '已放弃订单', icon: 'none' })
							setTimeout(function() { uni.navigateBack() }, 1200)
						}).catch(function() {})
					}
				}
			})
		},
		markException() {
			var self = this
			uni.showActionSheet({
				itemList: ['拍照记录异常', '文字说明异常'],
				success: function(res) {
					if (res.tapIndex === 0) {
						uni.chooseImage({
							count: 1, sourceType: ['camera', 'album'],
							success: function(imgRes) {
								uni.showModal({
									title: '异常说明', editable: true, placeholderText: '请描述异常情况（可选）',
									success: function(modal) {
										uni.showLoading({ title: '上传中...' })
										self.$api.uploadImage(imgRes.tempFilePaths[0]).then(function(url) {
											var remark = (modal.content || '配送异常') + '【凭证：' + url + '】'
											return self.$api.riderAPI.markException(self.orderId, { remark: remark })
										}).then(function() {
											uni.hideLoading()
											uni.showToast({ title: '异常已记录', icon: 'none' })
											self.loadDetail()
										}).catch(function() { uni.hideLoading() })
									}
								})
							},
							fail: function() {}
						})
					} else {
						uni.showModal({
							title: '标记异常', editable: true, placeholderText: '请输入异常原因',
							success: function(res) {
								if (res.confirm && res.content) {
									self.$api.riderAPI.markException(self.orderId, { remark: res.content }).then(function() {
										uni.showToast({ title: '异常已记录', icon: 'none' })
										self.loadDetail()
									}).catch(function() {})
								}
							}
						})
					}
				}
			})
		},
		previewPhoto() {
			if (this.deliveryInfo.photo) uni.previewImage({ urls: [this.deliveryInfo.photo] })
		},
		formatTime(t) {
			if (!t) return ''
			return String(t).replace('T', ' ').replace(/-/g, '/').substring(0, 16)
		}
	}
}
</script>

<style scoped>
.rider-detail { background: #f0f4f9; min-height: 100vh; padding-bottom: 40rpx; }

.skeleton { padding: 24rpx; }
.sk-bar { height: 160rpx; background: #e0e0e0; border-radius: 20rpx; margin-bottom: 20rpx; }
.sk-card { height: 240rpx; background: #e8e8e8; border-radius: 20rpx; margin-bottom: 20rpx; }
.sk-card.short { height: 140rpx; }

/* 生鲜时效提示条 */
.freshness-alert {
	display: flex; align-items: center; justify-content: space-between;
	padding: 16rpx 28rpx; gap: 16rpx;
}
.alert-ok     { background: #edfaf0; }
.alert-warn   { background: #fff8e1; }
.alert-danger { background: #fff0ee; }
.freshness-alert-left { display: flex; align-items: center; gap: 14rpx; flex: 1; }
.freshness-alert-icon { font-size: 36rpx; }
.freshness-alert-title { display: block; font-size: 26rpx; font-weight: 700; }
.alert-ok .freshness-alert-title     { color: #2e7d32; }
.alert-warn .freshness-alert-title   { color: #e65100; }
.alert-danger .freshness-alert-title { color: #c62828; }
.freshness-alert-sub { display: block; font-size: 20rpx; color: #888; margin-top: 4rpx; }
.fa-progress-bg { height: 8rpx; background: rgba(0,0,0,0.1); border-radius: 4rpx; overflow: hidden; margin-top: 10rpx; }
.fa-progress-fill { height: 100%; border-radius: 4rpx; }
.fa-fill-ok     { background: #4CAF50; }
.fa-fill-warn   { background: #FF9800; }
.fa-fill-danger { background: #f44336; }
.freshness-alert-timer { text-align: center; flex-shrink: 0; }
.freshness-timer-num { display: block; font-size: 44rpx; font-weight: 800; line-height: 1; }
.timer-ok      { color: #2e7d32; }
.timer-warn    { color: #e65100; }
.timer-danger  { color: #c62828; }
.freshness-timer-unit { font-size: 20rpx; color: #888; }

.status-banner { display: flex; align-items: center; gap: 20rpx; padding: 28rpx 32rpx; margin-bottom: 0; }
.banner-0 { background: linear-gradient(135deg, #FF9800, #F57C00); }
.banner-1 { background: linear-gradient(135deg, #1976D2, #1565C0); }
.banner-2 { background: linear-gradient(135deg, #388E3C, #2E7D32); }
.banner-icon { font-size: 60rpx; }
.banner-info { flex: 1; }
.banner-title { display: block; font-size: 34rpx; color: #fff; font-weight: 700; }
.banner-sub { display: block; font-size: 22rpx; color: rgba(255,255,255,0.85); margin-top: 6rpx; }
.banner-badge { background: rgba(255,255,255,0.25); color: #fff; font-size: 22rpx; padding: 8rpx 20rpx; border-radius: 20rpx; font-weight: 600; }

.card { background: #fff; margin: 20rpx 24rpx 0; border-radius: 20rpx; overflow: hidden; box-shadow: 0 2rpx 16rpx rgba(0,0,0,0.06); }
.card-hd { display: flex; justify-content: space-between; align-items: center; padding: 24rpx 28rpx 16rpx; border-bottom: 1rpx solid #f5f5f5; }
.card-title { font-size: 28rpx; color: #333; font-weight: 700; }

.nav-link { background: linear-gradient(135deg, #1976D2, #1565C0); color: #fff; padding: 10rpx 24rpx; border-radius: 30rpx; }
.nav-text { font-size: 24rpx; color: #fff; }

/* 导航卡片 */
.nav-card { background: #fff; margin: 20rpx 24rpx 0; border-radius: 20rpx; overflow: hidden; box-shadow: 0 4rpx 20rpx rgba(0,0,0,0.10); }
.nav-map-wrap { position: relative; width: 100%; height: 500rpx; }
.nav-map { width: 100%; height: 100%; display: block; }

/* cover-view 信息条 */
.nav-info-bar {
	position: absolute;
	top: 20rpx;
	left: 20rpx;
	right: 20rpx;
	background: rgba(255,255,255,0.96);
	border-radius: 18rpx;
	padding: 24rpx 10rpx;
	box-shadow: 0 4rpx 24rpx rgba(0,0,0,0.18);
}
.nav-stat-row {
	display: flex;
	flex-direction: row;
	align-items: center;
	justify-content: space-around;
}
.nav-stat-item {
	display: flex;
	flex-direction: column;
	align-items: center;
	flex: 1;
}
.nav-stat-label { font-size: 20rpx; color: #999; margin-bottom: 6rpx; }
.nav-stat-val { font-size: 32rpx; color: #1565C0; font-weight: 700; }
.nav-stat-sep {
	width: 2rpx;
	height: 48rpx;
	background: #e8e8e8;
}

/* 右下角导航浮钮 */
.nav-float-btn {
	position: absolute;
	bottom: 24rpx;
	right: 24rpx;
	background: #1976D2;
	border-radius: 40rpx;
	padding: 16rpx 32rpx;
	box-shadow: 0 4rpx 16rpx rgba(25,118,210,0.5);
}
.nav-float-text { font-size: 26rpx; color: #fff; font-weight: 700; }

.map-box { position: relative; height: 120rpx; background: linear-gradient(135deg, #e8f4f8, #ddeeff); display: flex; align-items: center; justify-content: center; border-radius: 0; }
.map-overlay { text-align: center; }
.map-tap-hint { font-size: 26rpx; color: #1976D2; font-weight: 600; }

.addr-route { padding: 20rpx 28rpx; display: flex; flex-direction: column; }
.route-item { display: flex; align-items: flex-start; gap: 20rpx; padding: 12rpx 0; }
.route-dot { width: 20rpx; height: 20rpx; border-radius: 50%; margin-top: 4rpx; flex-shrink: 0; }
.route-dot.orange { background: #FF9800; }
.route-dot.blue { background: #1976D2; }
.route-dashes { width: 2rpx; height: 28rpx; background: #ddd; margin-left: 8rpx; }
.route-info { display: flex; flex-direction: column; gap: 4rpx; flex: 1; }
.route-label { font-size: 20rpx; color: #aaa; font-weight: 600; }
.route-addr { font-size: 28rpx; color: #222; font-weight: 500; }
.route-sub { font-size: 22rpx; color: #aaa; margin-top: 2rpx; }
.nav-sm-btn { flex-shrink: 0; background: #FF9800; color: #fff; font-size: 22rpx; padding: 8rpx 18rpx; border-radius: 20rpx; }

.customer-body { display: flex; align-items: center; padding: 20rpx 28rpx; gap: 20rpx; }
.cust-avatar { width: 80rpx; height: 80rpx; border-radius: 50%; flex-shrink: 0; background: linear-gradient(135deg, #1976D2, #64B5F6); display: flex; align-items: center; justify-content: center; overflow: hidden; }
.cust-avatar-img { width: 80rpx; height: 80rpx; }
.cust-avatar-txt { font-size: 36rpx; color: #fff; font-weight: 700; }
.customer-info { flex: 1; }
.customer-name { display: block; font-size: 30rpx; color: #1a1a1a; font-weight: 700; }
.customer-phone { display: block; font-size: 24rpx; color: #888; margin-top: 6rpx; }
.call-btn { display: flex; flex-direction: column; align-items: center; gap: 6rpx; background: linear-gradient(135deg, #4CAF50, #388E3C); color: #fff; padding: 14rpx 24rpx; border-radius: 16rpx; }
.call-icon { font-size: 32rpx; }
.call-text { font-size: 22rpx; font-weight: 600; color: #fff; }
.remark-row { display: flex; gap: 10rpx; padding: 0 28rpx 20rpx; }
.remark-label { font-size: 24rpx; color: #aaa; }
.remark-val { font-size: 24rpx; color: #FF9800; flex: 1; }

.products-count { font-size: 24rpx; color: #aaa; }
.product-list { padding: 0 28rpx; }
.product-row { display: flex; align-items: center; padding: 18rpx 0; border-bottom: 1rpx dashed #f0f0f0; gap: 16rpx; }
.product-row:last-child { border-bottom: none; }
.product-thumb { width: 72rpx; height: 72rpx; flex-shrink: 0; }
.product-img { width: 72rpx; height: 72rpx; border-radius: 12rpx; }
.product-emoji-box { width: 72rpx; height: 72rpx; background: #f7f9fc; border-radius: 12rpx; display: flex; align-items: center; justify-content: center; font-size: 36rpx; }
.product-info { flex: 1; }
.product-name { display: block; font-size: 28rpx; color: #222; font-weight: 600; }
.product-spec { display: block; font-size: 22rpx; color: #aaa; margin-top: 4rpx; }
.product-right { display: flex; flex-direction: column; align-items: flex-end; gap: 4rpx; }
.product-qty { font-size: 24rpx; color: #888; }
.product-price { font-size: 26rpx; color: #E53935; font-weight: 600; }
.order-total-row { display: flex; justify-content: space-between; padding: 12rpx 28rpx; border-top: 1rpx solid #f5f5f5; }
.total-label { font-size: 26rpx; color: #888; }
.total-amount { font-size: 32rpx; color: #E53935; font-weight: 700; }
.delivery-fee { font-size: 26rpx; color: #4CAF50; font-weight: 600; }
.delivery-fee.income { color: #2E7D32; }

.timeline { padding: 12rpx 28rpx 24rpx; }
.tl-item { display: flex; gap: 20rpx; padding: 16rpx 0; position: relative; }
.tl-item:not(:last-child)::before { content: ''; position: absolute; left: 11rpx; top: 36rpx; width: 2rpx; height: calc(100% - 16rpx); background: #e0e0e0; }
.tl-item.done::before { background: #4CAF50; }
.tl-dot { width: 24rpx; height: 24rpx; border-radius: 50%; border: 3rpx solid #ddd; background: #fff; flex-shrink: 0; margin-top: 4rpx; }
.tl-item.done .tl-dot { background: #4CAF50; border-color: #4CAF50; }
.tl-item.active .tl-dot { background: #1976D2; border-color: #1976D2; }
.tl-body { display: flex; flex-direction: column; gap: 4rpx; }
.tl-title { font-size: 28rpx; color: #333; font-weight: 600; }
.tl-time { font-size: 22rpx; color: #aaa; }

.exception-title { color: #E53935 !important; }
.exception-text { display: block; padding: 12rpx 28rpx 20rpx; font-size: 26rpx; color: #E53935; line-height: 1.6; }

.action-panel { padding: 24rpx 24rpx 0; display: flex; flex-direction: column; gap: 16rpx; }
.action-row-two { display: flex; gap: 16rpx; }
.action-btn { display: flex; align-items: center; justify-content: center; height: 96rpx; border-radius: 48rpx; font-size: 30rpx; font-weight: 700; }
.action-row-two .action-btn { flex: 1; height: 88rpx; }
.btn-scan { background: linear-gradient(135deg, #FF9800, #F57C00); }
.btn-deliver { background: linear-gradient(135deg, #1976D2, #1565C0); }
.btn-nav { background: #f0f7ff; border: 2rpx solid #1976D2; }
.btn-drop { background: #fff3f3; border: 2rpx solid #E53935; }
.btn-exception { background: #fff8ec; border: 2rpx solid #FF9800; }
.btn-text { color: #fff; font-size: 30rpx; font-weight: 700; }
.btn-text-dark { color: #1976D2; font-size: 26rpx; font-weight: 700; }
.btn-text-red { color: #E53935; font-size: 26rpx; font-weight: 700; }
.btn-text-orange { color: #FF9800; font-size: 26rpx; font-weight: 700; }

.complete-footer { margin: 20rpx 24rpx 0; }
.complete-badge { background: linear-gradient(135deg, #4CAF50, #388E3C); border-radius: 20rpx; padding: 32rpx; text-align: center; }
.complete-icon { display: block; font-size: 72rpx; margin-bottom: 8rpx; }
.complete-title { display: block; font-size: 34rpx; color: #fff; font-weight: 700; }
.complete-sub { display: block; font-size: 24rpx; color: rgba(255,255,255,0.85); margin-top: 8rpx; }
.delivery-photo-box { background: #fff; border-radius: 20rpx; padding: 20rpx 28rpx; margin-top: 20rpx; }
.photo-label { display: block; font-size: 26rpx; color: #888; margin-bottom: 16rpx; }
.delivery-photo { width: 100%; border-radius: 12rpx; }

.empty-page { display: flex; flex-direction: column; align-items: center; padding-top: 200rpx; gap: 20rpx; }
.empty-icon { font-size: 100rpx; opacity: 0.3; }
.empty-text { font-size: 28rpx; color: #ccc; }
</style>

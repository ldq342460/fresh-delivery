<template>
	<view class="nav-page">
		<!-- 地图主体 -->
		<map
			class="map"
			:latitude="lat"
			:longitude="lng"
			:markers="markers"
			:scale="15"
			show-location
			enable-zoom
			enable-scroll
		/>

		<!-- 底部目的地信息栏 -->
		<view class="bottom-bar">
			<view class="dest-info">
				<view class="dest-icon">📍</view>
				<view class="dest-text">
					<text class="dest-name">{{ name }}</text>
					<text class="dest-addr">{{ addr }}</text>
				</view>
			</view>
			<view class="nav-btn" @click="startNav">
				<text class="nav-btn-icon">🧭</text>
				<text class="nav-btn-text">去这里</text>
			</view>
		</view>
	</view>
</template>

<script>
export default {
	data() {
		return {
			lat: 39.9042,
			lng: 116.4074,
			name: '目的地',
			addr: '',
			markers: []
		}
	},
	onLoad(options) {
		const lat = parseFloat(options.lat)
		const lng = parseFloat(options.lng)
		this.name = decodeURIComponent(options.name || '目的地')
		this.addr = decodeURIComponent(options.addr || this.name)
		if (lat && lng && !isNaN(lat) && !isNaN(lng)) {
			this.lat = lat
			this.lng = lng
		}
		this.markers = [{
			id: 1,
			latitude: this.lat,
			longitude: this.lng,
			title: this.name,
			callout: {
				content: this.name,
				color: '#333333',
				fontSize: 13,
				borderRadius: 8,
				bgColor: '#ffffff',
				padding: 8,
				display: 'ALWAYS'
			}
		}]
	},
	methods: {
		startNav() {
			uni.openLocation({
				latitude: this.lat,
				longitude: this.lng,
				name: this.name,
				address: this.addr,
				scale: 17,
				fail: () => {
					uni.setClipboardData({
						data: this.addr,
						success: () => uni.showToast({ title: '地址已复制', icon: 'none' })
					})
				}
			})
		}
	}
}
</script>

<style scoped>
.nav-page {
	width: 100%;
	height: 100vh;
	display: flex;
	flex-direction: column;
	background: #f4f6f9;
}

.map {
	flex: 1;
	width: 100%;
}

.bottom-bar {
	background: #fff;
	padding: 28rpx 32rpx;
	padding-bottom: calc(28rpx + env(safe-area-inset-bottom));
	display: flex;
	align-items: center;
	gap: 20rpx;
	box-shadow: 0 -2rpx 16rpx rgba(0,0,0,0.08);
}

.dest-info {
	flex: 1;
	display: flex;
	align-items: center;
	gap: 16rpx;
	min-width: 0;
}

.dest-icon {
	font-size: 44rpx;
	flex-shrink: 0;
}

.dest-text {
	flex: 1;
	min-width: 0;
	display: flex;
	flex-direction: column;
	gap: 6rpx;
}

.dest-name {
	font-size: 30rpx;
	font-weight: 700;
	color: #1a1a1a;
	overflow: hidden;
	text-overflow: ellipsis;
	white-space: nowrap;
	display: block;
}

.dest-addr {
	font-size: 24rpx;
	color: #888;
	overflow: hidden;
	text-overflow: ellipsis;
	white-space: nowrap;
	display: block;
}

.nav-btn {
	flex-shrink: 0;
	background: linear-gradient(135deg, #4CAF50, #43A047);
	border-radius: 48rpx;
	padding: 20rpx 36rpx;
	display: flex;
	align-items: center;
	gap: 8rpx;
}

.nav-btn-icon {
	font-size: 32rpx;
}

.nav-btn-text {
	font-size: 28rpx;
	color: #fff;
	font-weight: 700;
}
</style>

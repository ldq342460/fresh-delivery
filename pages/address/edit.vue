<template>
	<view class="edit-page">
		<view class="form-container">
			<!-- 收货人-->
			<view class="form-item">
				<text class="form-label">收货人</text>
				<input class="form-input" v-model="form.name" placeholder="请输入收货人姓名" />
			</view>

			<!-- 手机号-->
			<view class="form-item">
				<text class="form-label">手机号</text>
				<input class="form-input" v-model="form.phone" type="number" maxlength="11" placeholder="请输入手机号" />
			</view>

	<!-- 所在地区 -->
			<view class="form-item">
				<text class="form-label">所在地区</text>
				<picker mode="region" @change="regionChange">
					<view class="form-value" v-if="form.province">
						<text>{{ form.province }} {{ form.city }} {{ form.district }}</text>
						<text class="arrow">›</text>
					</view>
					<view class="form-placeholder" v-else>
						<text>请选择省市区</text>
						<text class="arrow">›</text>
					</view>
				</picker>
			</view>

		<!-- 详细地址 -->
		<view class="form-item detail-item">
			<text class="form-label">详细地址</text>
			<textarea 
				class="form-textarea" 
				v-model="form.detail" 
				placeholder="街道、楼牌号等详细信息"
				maxlength="100"
			/>
		</view>

		<!-- 地图选点 -->
		<view class="locate-bar" @click="chooseOnMap">
			<view class="locate-inner">
				<text class="locate-icon">🗺️</text>
				<view class="locate-texts">
					<text class="locate-main">在地图上选择位置</text>
					<text class="locate-sub" v-if="form.latitude">已选点：{{ form.detail || '坐标已记录' }}</text>
					<text class="locate-sub" v-else>搜索地点或拖动地图选点，自动填写地址</text>
				</view>
				<view class="locate-status-wrap">
					<text v-if="locating" class="locate-loading">加载中…</text>
					<text v-else-if="form.latitude" class="locate-done">✓</text>
					<text v-else class="locate-arrow">›</text>
				</view>
			</view>
		</view>

		<!-- 设为默认 -->
			<view class="form-item switch-item">
				<text class="form-label">设为默认地址</text>
				<switch :checked="form.isDefault" @change="switchChange" color="#4CAF50" />
			</view>
		</view>

		<!-- 底部按钮 -->
		<view class="bottom-bar">
			<view class="save-btn" @click="saveAddress">
				<text>保存地址</text>
			</view>
		</view>
	</view>
</template>

<script>
		import { addressAPI, BASE_URL } from '@/utils/api.js'

	export default {
		data() {
			return {
				addressId: 0,
				form: {
					name: '',
					phone: '',
					province: '',
					city: '',
					district: '',
					detail: '',
					isDefault: false,
					latitude: null,
					longitude: null
				},
			saving: false,
			locating: false
		}
		},
		onLoad(options) {
			if (options.id) {
				this.addressId = parseInt(options.id)
				this.loadAddress()
			}
		},
		methods: {
			async loadAddress() {
				try {
					const address = await addressAPI.detail(this.addressId)
					if (address) {
						this.form = {
							name: address.name || '',
							phone: address.phone || '',
							province: address.province || '',
							city: address.city || '',
							district: address.district || '',
							detail: address.detail || '',
							isDefault: address.isDefault === 1 || address.isDefault === true,
							latitude: address.latitude || null,
							longitude: address.longitude || null
						}
					}
				} catch (e) {
					uni.showToast({ title: '地址加载失败', icon: 'none' })
				}
			},

			chooseOnMap() {
			if (this.locating) return
			var self = this
			this.locating = true
			// 打开微信原生地图选点（含搜索、拖动选点、周边 POI 列表）
			uni.chooseLocation({
				// 若已有坐标，打开时定位到该位置
				latitude:  self.form.latitude  || undefined,
				longitude: self.form.longitude || undefined,
				success: function(res) {
					// res: { name, address, latitude, longitude }
					self.form.latitude  = res.latitude
					self.form.longitude = res.longitude
					// 优先用 POI 名称，fallback 到完整地址
					var detail = res.name || res.address || ''
					if (detail) self.form.detail = detail
					// 调后端逆解析拿省市区
					self.fillAddrFromCoord(res.latitude, res.longitude, function() {
						self.locating = false
					})
				},
				fail: function(e) {
					self.locating = false
					var msg = (e.errMsg || '')
					if (msg.indexOf('cancel') === -1) {
						// 非主动取消才提示
						if (msg.indexOf('auth') > -1) {
							uni.showModal({
								title: '需要位置权限',
								content: '请前往设置开启小程序的位置权限',
								confirmText: '去设置',
								cancelText: '取消',
								success: function(r) { if (r.confirm) uni.openSetting() }
							})
						} else {
							uni.showToast({ title: '选择位置失败，请手动填写', icon: 'none' })
						}
					}
				}
			})
		},
		fillAddrFromCoord(lat, lng, done) {
			var self = this
			var token = uni.getStorageSync('token') || ''
			uni.request({
				url: BASE_URL + '/api/geocode/reverse',
				method: 'GET',
				data: { lat: lat, lng: lng },
				header: { 'Authorization': token ? 'Bearer ' + token : '' },
				success: function(r) {
					if (r.statusCode === 200 && r.data && r.data.code === 200 && r.data.data) {
						var d = r.data.data
						if (d.province) self.form.province = d.province
						if (d.city)     self.form.city     = d.city
						if (d.district) self.form.district = d.district
						// detail 已由 chooseLocation 的 POI 名称填写，不覆盖
					}
					if (done) done()
				},
				fail: function() { if (done) done() }
			})
		},
		regionChange(e) {
				const values = e.detail.value
				this.form.province = values[0]
				this.form.city = values[1]
				this.form.district = values[2]
			},

			switchChange(e) {
				this.form.isDefault = e.detail.value
			},

			validateForm() {
				if (!this.form.name.trim()) {
					uni.showToast({ title: '请输入收货人姓名', icon: 'none' })
					return false
				}
				if (!this.form.phone) {
					uni.showToast({ title: '请输入手机号', icon: 'none' })
					return false
				}
				if (!/^1[3-9]\d{9}$/.test(this.form.phone)) {
					uni.showToast({ title: '手机号格式不正确', icon: 'none' })
					return false
				}
				if (!this.form.province || !this.form.city || !this.form.district) {
				uni.showToast({ title: '请选择所在地区', icon: 'none' })
					return false
				}
				if (!this.form.detail.trim()) {
					uni.showToast({ title: '请输入详细地址', icon: 'none' })
					return false
				}
				return true
			},

		async autoGeocode(payload) {
			if (payload.latitude && payload.longitude) return
			var fullAddr = [payload.province, payload.city, payload.district, payload.detail].filter(Boolean).join('')
			if (!fullAddr) return
			var token = uni.getStorageSync('token') || ''
			return new Promise(function(resolve) {
				uni.request({
					url: BASE_URL + '/api/geocode',
					method: 'GET',
					data: { address: fullAddr },
					header: { 'Authorization': token ? 'Bearer ' + token : '' },
					success: function(res) {
						if (res.statusCode === 200 && res.data && res.data.code === 200 && res.data.data) {
							payload.latitude = res.data.data.lat
							payload.longitude = res.data.data.lng
						}
						resolve()
					},
					fail: function() { resolve() }
				})
			})
		},
		async saveAddress() {
			if (!this.validateForm() || this.saving) return
			this.saving = true
			uni.showLoading({ title: '保存中...' })

			const payload = {
				name: this.form.name.trim(),
				phone: this.form.phone,
				province: this.form.province,
				city: this.form.city,
				district: this.form.district,
				detail: this.form.detail.trim(),
				isDefault: this.form.isDefault ? 1 : 0,
				latitude: this.form.latitude,
				longitude: this.form.longitude
			}

			await this.autoGeocode(payload)

			try {
				if (this.addressId) {
					await addressAPI.update(this.addressId, payload)
				} else {
					await addressAPI.add(payload)
				}
				uni.hideLoading()
				uni.showToast({ title: '保存成功', icon: 'success', duration: 1200 })
				setTimeout(() => uni.navigateBack(), 1200)
			} catch (e) {
				uni.hideLoading()
			} finally {
				this.saving = false
			}
		}
		}
	}
</script>

<style lang="scss" scoped>
.edit-page {
	min-height: 100vh;
	background: #F5F5F5;
	padding-bottom: 120rpx;
}

.form-container {
	background: #fff;
	margin: 20rpx;
	border-radius: 16rpx;
	overflow: hidden;
	box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06);
}

.form-item {
	padding: 30rpx;
	border-bottom: 1rpx solid #F5F5F5;
	display: flex;
	align-items: center;

	&:last-child { border-bottom: none; }
}

.form-label {
	width: 160rpx;
	font-size: 28rpx;
	color: #333;
	flex-shrink: 0;
}

.form-input {
	flex: 1;
	font-size: 28rpx;
	color: #333;
}

.form-value {
	flex: 1;
	display: flex;
	justify-content: space-between;
	align-items: center;
	font-size: 28rpx;
	color: #333;
}

.form-placeholder {
	flex: 1;
	display: flex;
	justify-content: space-between;
	align-items: center;
	font-size: 28rpx;
	color: #999;
}

.arrow { font-size: 32rpx; color: #ccc; }

.detail-item {
	align-items: flex-start;
	flex-direction: column;
}

.form-textarea {
	width: 100%;
	min-height: 150rpx;
	font-size: 28rpx;
	color: #333;
	margin-top: 20rpx;
}

/* 一键定位 */
.locate-bar {
	margin: 20rpx 20rpx 0;
	background: linear-gradient(135deg, #e8f5e9, #f1f8e9);
	border-radius: 16rpx;
	border: 1rpx solid #c8e6c9;
	overflow: hidden;
	active-opacity: 0.7;
}
.locate-inner {
	display: flex; align-items: center; gap: 20rpx; padding: 28rpx 30rpx;
}
.locate-icon { font-size: 48rpx; flex-shrink: 0; }
.locate-texts { flex: 1; display: flex; flex-direction: column; gap: 6rpx; }
.locate-main { font-size: 28rpx; color: #2e7d32; font-weight: 700; }
.locate-sub { font-size: 22rpx; color: #81c784; }
.locate-status-wrap { flex-shrink: 0; }
.locate-loading { font-size: 24rpx; color: #FF9800; }
.locate-done { font-size: 36rpx; color: #4CAF50; font-weight: 700; }
.locate-arrow { font-size: 36rpx; color: #81c784; }

/* 开关 */
.switch-item { justify-content: space-between; }

/* 底部按钮 */
.bottom-bar {
	position: fixed;
	bottom: 0;
	left: 0;
	right: 0;
	background: #fff;
	padding: 20rpx 30rpx;
	box-shadow: 0 -4rpx 20rpx rgba(0, 0, 0, 0.08);
	padding-bottom: calc(20rpx + env(safe-area-inset-bottom));
}

.save-btn {
	background: linear-gradient(135deg, #4CAF50, #388E3C);
	color: #fff;
	text-align: center;
	padding: 26rpx;
	border-radius: 50rpx;
	font-size: 30rpx;
	font-weight: 700;
	box-shadow: 0 6rpx 20rpx rgba(76,175,80,0.35);
}
</style>

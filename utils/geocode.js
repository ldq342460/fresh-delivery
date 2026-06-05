/**
 * 地理编码工具（不依赖 api.js，使用 uni.request 直接调用后端代理）
 * 避免在小程序编译时出现 webpack 模块注册错误
 */

import { BASE_URL } from './api.js'

/**
 * 将地址文字解析为经纬度（调用自己的后端代理）
 */
function geocodeAddress(address) {
	if (!address) return Promise.reject(new Error('地址为空'))
	return new Promise((resolve, reject) => {
		const role = uni.getStorageSync('userRole') || 'rider'
		let token = ''
		if (role === 'merchant') token = uni.getStorageSync('merchantToken')
		else if (role === 'rider') token = uni.getStorageSync('riderToken')
		else token = uni.getStorageSync('token')

		uni.request({
			url: BASE_URL + '/api/geocode',
			method: 'GET',
			data: { address },
			header: { 'Authorization': token ? 'Bearer ' + token : '' },
			success: (res) => {
				if (res.statusCode === 200 && res.data && res.data.code === 200) {
					resolve(res.data.data)
				} else {
					reject(new Error('地理编码失败'))
				}
			},
			fail: (err) => reject(err)
		})
	})
}

/**
 * 拼接完整地址字符串（省+市+区+详细）
 */
export function buildFullAddress(addrInfo) {
	const parts = [
		addrInfo.province || '',
		addrInfo.city     || '',
		addrInfo.district || '',
		addrInfo.detail   || ''
	]
	return parts.filter(Boolean).join('')
}

/**
 * 打开微信内置地图导航
 * 优先使用已存储坐标，否则通过腾讯地图解析地址，失败则复制地址
 */
export async function openMapNavigation(addrInfo, label) {
	const fullAddr = buildFullAddress(addrInfo)
	const displayName = label || addrInfo.name || '收货地址'

	let lat = parseFloat(addrInfo.latitude)
	let lng = parseFloat(addrInfo.longitude)

	// 已有坐标直接导航
	if (lat && lng && !isNaN(lat) && !isNaN(lng)) {
		_doOpenLocation(lat, lng, displayName, fullAddr)
		return
	}

	// 无坐标：调用腾讯地图解析
	uni.showLoading({ title: '地址解析中...' })
	try {
		const coords = await geocodeAddress(fullAddr)
		uni.hideLoading()
		_doOpenLocation(coords.lat, coords.lng, displayName, fullAddr)
	} catch (e) {
		uni.hideLoading()
		// 解析失败降级：复制地址
		uni.showModal({
			title: '无法自动定位',
			content: '已复制地址，请在地图App中手动搜索',
			showCancel: false,
			success: () => {
				uni.setClipboardData({
					data: fullAddr,
					success: () => uni.showToast({ title: '地址已复制', icon: 'none', duration: 2000 })
				})
			}
		})
	}
}

function _doOpenLocation(lat, lng, name, address) {
	uni.openLocation({
		latitude: lat,
		longitude: lng,
		name: name,
		address: address,
		scale: 17,
		fail: () => {
			uni.setClipboardData({
				data: address,
				success: () => uni.showToast({ title: '地图打开失败，地址已复制', icon: 'none', duration: 2500 })
			})
		}
	})
}

export default { openMapNavigation, buildFullAddress }

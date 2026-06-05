/**
 * 全局 API 请求工具
 * BASE_URL 指向后端地址（本地开发用 localhost:8080）
 * 切换 USE_MOCK = false 即可对接真实后端
 */

// 开发者工具（电脑）调试：用 localhost，不受 VPN/IP 变化影响
// 手机真机预览：改为电脑当前局域网 IP（在电脑命令行输入 ipconfig 查看）
export const BASE_URL = 'http://10.33.102.34:8080'

// 将相对路径 /uploads/... 转为完整可访问 URL（与 BASE_URL 一致，避免页面写死 localhost 导致真机图片裂图）
export function getImageUrl(path) {
	if (!path) return ''
	let s = String(path).trim()
	// 历史数据里可能存了完整 localhost URL，真机无法访问，统一改写成当前 BASE_URL
	if (/^http:\/\/(localhost|127\.0\.0\.1)(:\d+)?\//.test(s)) {
		s = s.replace(/^http:\/\/(localhost|127\.0\.0\.1)(:\d+)?/, '')
	}
	if (s.startsWith('https://')) return s
	if (s.startsWith('http://')) return s
	if (s.startsWith('wxfile://') || s.startsWith('/tmp/')) return s
	if (s.startsWith('/')) return BASE_URL + s
	return ''
}
const USE_MOCK = false  // 改为 false 即连接真实后端

// 防止 401 重复跳转
let _redirecting = false

// ===== 请求封装 =====
function request(method, url, data = {}) {
	return new Promise((resolve, reject) => {
		// 过滤掉 undefined / null 参数，防止发送 "undefined" 字符串
		if (data && typeof data === 'object') {
			data = Object.fromEntries(
				Object.entries(data).filter(([, v]) => v !== undefined && v !== null)
			)
		}
		// 根据角色取对应 token
		const role = uni.getStorageSync('userRole') || 'user'
		let token = ''
		if (role === 'merchant') {
			token = uni.getStorageSync('merchantToken')
		} else if (role === 'rider') {
			token = uni.getStorageSync('riderToken')
		} else if (role === 'admin') {
			token = uni.getStorageSync('adminToken')
		} else {
			token = uni.getStorageSync('token')
		}

		uni.request({
			url: BASE_URL + url,
			method: method,
			data: data,
			header: {
				'Content-Type': 'application/json',
				'Authorization': token ? `Bearer ${token}` : ''
			},
			success: (res) => {
				if (res.data && res.data.code === 200) {
					resolve(res.data.data)
			} else if (res.data && res.data.code === 401) {
				// 防止多个并发请求同时触发跳转
				if (!_redirecting) {
					_redirecting = true
					uni.showToast({ title: '登录已过期，请重新登录', icon: 'none', duration: 1500 })
					setTimeout(() => {
						_redirecting = false
						// 跳转前再清除 token，避免其他请求提前把 token 删掉
						uni.removeStorageSync('token')
						uni.removeStorageSync('merchantToken')
						uni.removeStorageSync('riderToken')
						uni.removeStorageSync('userRole')
						uni.reLaunch({ url: '/pages/login/login' })
					}, 1500)
				}
				reject(new Error('未登录'))
				} else {
					uni.showToast({ title: res.data?.message || '请求失败', icon: 'none' })
					reject(new Error(res.data?.message))
				}
			},
			fail: () => {
				uni.showToast({ title: '网络连接失败，请检查后端服务', icon: 'none', duration: 2000 })
				reject(new Error('网络失败'))
			}
		})
	})
}

export const get  = (url, data) => request('GET', url, data)
export const post = (url, data) => request('POST', url, data)
export const put  = (url, data) => request('PUT', url, data)
export const del  = (url, data) => request('DELETE', url, data)

// ===============================
// 用户端 API
// ===============================

// 认证
export const authAPI = {
	login:            (data) => post('/api/auth/login', data),
	register:         (data) => post('/api/auth/register', data),
	merchantRegister: (data) => post('/api/auth/merchant/register', data),
	riderRegister:    (data) => post('/api/auth/rider/register', data),
	getInfo:          ()     => get('/api/auth/info'),
	updateProfile:    (data) => put('/api/auth/profile', data),
	changePassword:   (data) => put('/api/auth/password', data),
	peerInfo:         (id, role) => get('/api/auth/peer-info', { id, role }),
	wxLogin:          (data)    => post('/api/auth/wx-login', data),
}

// 商品
export const productAPI = {
	list:     (params) => get('/api/products', params),
	detail:   (id)     => get(`/api/products/${id}`),
	hot:      ()       => get('/api/products/hot'),
	newList:  ()       => get('/api/products/new'),
	search:   (params) => get('/api/products/search', params),
	compare:  (params) => get('/api/products/compare', params),
}

// 分类
export const categoryAPI = {
	list: () => get('/api/categories'),
}

// 公开商家列表（用户端）
export const shopAPI = {
	list:     ()                   => get('/api/merchant/all'),
	info:     (id)                 => get(`/api/merchant/${id}/info`),
	products: (id, params)         => get(`/api/merchant/${id}/products`, params),
}

// 轮播图
export const bannerAPI = {
	list: () => get('/api/banners'),
}

// 购物车
export const cartAPI = {
	list:   ()              => get('/api/cart'),
	add:    (data)          => post('/api/cart', data),
	update: (id, data)      => put(`/api/cart/${id}`, data),
	remove: (id)            => del(`/api/cart/${id}`),
	clear:  ()              => del('/api/cart/clear'),
	count:  ()              => get('/api/cart/count'),
}

// 地址
export const addressAPI = {
	list:       ()         => get('/api/addresses'),
	detail:     (id)       => get(`/api/addresses/${id}`),
	add:        (data)     => post('/api/addresses', data),
	update:     (id, data) => put(`/api/addresses/${id}`, data),
	remove:     (id)       => del(`/api/addresses/${id}`),
	setDefault: (id)       => put(`/api/addresses/${id}/default`),
}

// 订单
export const orderAPI = {
	create:       (data)     => post('/api/orders', data),
	list:         (params)   => get('/api/orders', params),
	detail:       (id)       => get(`/api/orders/${id}`),
	pay:          (id, data) => post(`/api/orders/${id}/pay`, data),
	cancel:       (id, data) => put(`/api/orders/${id}/cancel`, data),
	confirm:      (id)       => put(`/api/orders/${id}/confirm`),
	remove:       (id)       => del(`/api/orders/${id}`),
	applyRefund:  (id, data) => post(`/api/orders/${id}/refund`, data),
}

// 消息/聊天
export const messageAPI = {
	history:       (params) => get('/api/messages', params),
	send:          (data)   => post('/api/messages', data),
	conversations: (myRole) => get('/api/messages/conversations', { myRole }),
	unread:        (myRole) => get('/api/messages/unread', { myRole }),
}

// 优惠券
export const couponAPI = {
	myCoupons: (params) => get('/api/coupons', params),
	available: ()       => get('/api/coupons/available'),
	claim:     (id)     => post(`/api/coupons/${id}/claim`),
}

// 公开促销活动（用户端查询商户当前有效活动）
export const promotionPublicAPI = {
	active: (merchantId) => get(`/api/merchant/${merchantId}/promotions`),
}

// 评价
export const reviewAPI = {
	submit:          (data)       => post('/api/reviews', data),
	product:         (id)         => get(`/api/reviews/product/${id}`),
	order:           (id)         => get(`/api/reviews/order/${id}`),
	merchantList:    (params)     => get('/api/reviews/merchant', params),
	reply:           (id, data)   => post(`/api/reviews/${id}/reply`, data),
	append:          (id, data)   => post(`/api/reviews/${id}/append`, data),
	reviewedOrders:  ()           => get('/api/reviews/reviewed-orders'),
}

// 收藏
export const favoriteAPI = {
	list:   ()   => get('/api/favorites'),
	toggle: (id) => post(`/api/favorites/${id}`),
	check:  (id) => get(`/api/favorites/${id}/check`),
}

// ===============================
// 商户端 API
// ===============================
export const merchantAPI = {
	// 商户信息
	info:           ()         => get('/api/merchant/info'),
	updateInfo:     (data)     => put('/api/merchant/info', data),
	toggleOpen:     ()         => put('/api/merchant/toggle-open'),
	dashboard:      ()         => get('/api/merchant/dashboard'),
	changePassword: (data)     => put('/api/merchant/password', data),

	// 商品管理
	productList:  (params)   => get('/api/merchant/products', params),
	addProduct:   (data)     => post('/api/merchant/products', data),
	updateProduct:(id, data) => put(`/api/merchant/products/${id}`, data),
	deleteProduct:(id)       => del(`/api/merchant/products/${id}`),
	toggleProduct:(id, data) => put(`/api/merchant/products/${id}/status`, data),
	adjustStock:  (id, data) => put(`/api/merchant/products/${id}/stock`, data),

	// 订单管理
	orderList:    (params)   => get('/api/merchant/orders', params),
	orderDetail:  (id)       => get(`/api/merchant/orders/${id}`),
	acceptOrder:  (id)       => put(`/api/merchant/orders/${id}/accept`),
	packOrder:    (id)       => put(`/api/merchant/orders/${id}/pack`, {}),
	rejectOrder:  (id, data) => put(`/api/merchant/orders/${id}/reject`, data),
	dispatchOrder:(id) => put(`/api/merchant/orders/${id}/dispatch`, {}),

	// 优惠券管理
	couponList:   ()         => get('/api/merchant/coupons'),
	addCoupon:    (data)     => post('/api/merchant/coupons', data),
	toggleCoupon: (id, data) => put(`/api/merchant/coupons/${id}/status`, data),

	// 库存管理
	lowStock:     ()         => get('/api/merchant/products/low-stock'),
	inventoryLog: (id)       => get(`/api/merchant/products/${id}/inventory-logs`),

	// 可用骑手
	availableRiders: ()      => get('/api/merchant/riders'),

	// 促销活动
	promotionList:   ()         => get('/api/merchant/promotions'),
	addPromotion:    (data)     => post('/api/merchant/promotions', data),
	updatePromotion: (id, data) => put(`/api/merchant/promotions/${id}`, data),
	togglePromotion: (id, data) => put(`/api/merchant/promotions/${id}/status`, data),
	deletePromotion: (id)       => del(`/api/merchant/promotions/${id}`),
	promotionStats:  ()         => get('/api/merchant/promotions/stats'),
	newOrderCount:   ()         => get('/api/merchant/orders/new-count'),
	exportProducts:  ()         => get('/api/merchant/products/export'),
	importProducts:  (rows)     => post('/api/merchant/products/import', rows),
	refundOrder:     (id, data) => post(`/api/merchant/orders/${id}/refund`, data),
}

// ===============================
// 管理员端 API
// ===============================
export const adminAPI = {
	login:    (data) => post('/api/auth/login', { ...data, role: 'admin' }),
	dashboard: ()   => get('/api/admin/dashboard'),

	// 用户管理
	users:         (params) => get('/api/admin/users', params),
	updateUserStatus: (id, data) => put(`/api/admin/users/${id}/status`, data),

	// 商户管理
	merchants:      (params) => get('/api/admin/merchants', params),
	addMerchant:    (data)   => post('/api/admin/merchants', data),
	auditMerchant:  (id, data) => put(`/api/admin/merchants/${id}/status`, data),

	// 骑手管理
	riders:         (params) => get('/api/admin/riders', params),
	addRider:       (data)   => post('/api/admin/riders', data),
	updateRiderStatus: (id, data) => put(`/api/admin/riders/${id}/status`, data),

	// 分类管理
	addCategory:    (data)   => post('/api/admin/categories', data),
	updateCategory: (id, data) => put(`/api/admin/categories/${id}`, data),
	deleteCategory: (id)     => del(`/api/admin/categories/${id}`),

	// 轮播图管理
	banners:        ()       => get('/api/admin/banners'),
	addBanner:      (data)   => post('/api/admin/banners', data),
	updateBanner:   (id, data) => put(`/api/admin/banners/${id}`, data),
	deleteBanner:   (id)     => del(`/api/admin/banners/${id}`),

	// 商品管理
	products:       (params) => get('/api/admin/products', params),

	// 订单管理
	orders:         (params) => get('/api/admin/orders', params),

	// 促销活动
	promotions:     (params) => get('/api/admin/promotions', params),
	togglePromotion:(id, data) => put(`/api/admin/promotions/${id}/status`, data),

	// 操作日志
	logs:           (params) => get('/api/admin/logs', params),
	clearLogs:      ()       => del('/api/admin/logs'),

	// 系统配置
	configs:        (group)  => get('/api/admin/config', group ? { group } : {}),
	updateConfig:   (key, data) => put(`/api/admin/config/${key}`, data),
	addConfig:      (data)   => post('/api/admin/config', data),

	// 管理员账号
	admins:         ()       => get('/api/admin/admins'),
	addAdmin:       (data)   => post('/api/admin/admins', data),
	updateAdminStatus: (id, data) => put(`/api/admin/admins/${id}/status`, data),

	// API 监控
	apiStats:       ()       => get('/api/admin/api-stats'),

	// 数据库备份
	backup:         ()            => post('/api/admin/backup', {}),
	backupList:     ()            => get('/api/admin/backups'),
	restore:        (filename)    => post('/api/admin/restore', { filename }),
}

// ===============================
// 评价追评
// ===============================
export const appendReview = (id, data) => post(`/api/reviews/${id}/append`, data)

// ===============================
// 文件上传
// ===============================
export function uploadImage(filePath) {
	return new Promise((resolve, reject) => {
		const role = uni.getStorageSync('userRole') || 'user'
		let token = ''
		if (role === 'merchant') token = uni.getStorageSync('merchantToken')
		else if (role === 'rider') token = uni.getStorageSync('riderToken')
		else if (role === 'admin') token = uni.getStorageSync('adminToken')
		else token = uni.getStorageSync('token')

		const uploadUrl = BASE_URL + '/api/upload/image'
		console.log('[upload] url=', uploadUrl, 'role=', role, 'hasToken=', !!token, 'filePath=', filePath)

		uni.uploadFile({
			url: uploadUrl,
			filePath: filePath,
			name: 'file',
			header: { 'Authorization': token ? `Bearer ${token}` : '' },
			success: (res) => {
				console.log('[upload] statusCode=', res.statusCode, 'data=', res.data)
				try {
					const data = JSON.parse(res.data)
					if (data.code === 200) {
						// 只存相对路径 /uploads/...，展示时再拼 BASE_URL
						resolve(data.data.url)
					} else {
						const msg = data.message || `上传失败(${res.statusCode})`
						uni.showToast({ title: msg, icon: 'none', duration: 3000 })
						reject(new Error(msg))
					}
				} catch (e) {
					uni.showToast({ title: `响应解析失败: ${res.statusCode}`, icon: 'none', duration: 3000 })
					reject(e)
				}
			},
			fail: (err) => {
				console.error('[upload] fail=', JSON.stringify(err))
				const msg = err.errMsg || '网络连接失败'
				uni.showToast({ title: msg, icon: 'none', duration: 3000 })
				reject(new Error(msg))
			}
		})
	})
}

// ===============================
// 骑手端 API
// ===============================
export const riderAPI = {
	// 骑手信息
	info:           ()         => get('/api/rider/info'),
	updateInfo:     (data)     => put('/api/rider/info', data),
	toggleOnline:   ()         => put('/api/rider/toggle-online'),
	statistics:     ()         => get('/api/rider/statistics'),

	// 任务管理
	availableOrders:()         => get('/api/rider/orders/available'),
	myOrders:       (params)   => get('/api/rider/orders', params),
	orderDetail:    (id)       => get(`/api/rider/orders/${id}`),
	grabOrder:      (id)       => post(`/api/rider/orders/${id}/grab`),
	pickupOrder:    (id, data) => put(`/api/rider/orders/${id}/pickup`, data || {}),
	deliverOrder:   (id, data) => put(`/api/rider/orders/${id}/deliver`, data),
	markException:  (id, data) => put(`/api/rider/orders/${id}/exception`, data),
	dropOrder:      (id)       => del(`/api/rider/orders/${id}/drop`),
}

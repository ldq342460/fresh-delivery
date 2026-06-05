<template>
	<view class="order-detail">
		<view v-if="loading" class="loading-box">
			<text>加载中...</text>
		</view>

		<block v-else-if="order">
			<!-- 状态头部 -->
			<view class="status-header" :class="'status-bg-' + order.status">
				<text class="status-icon">{{ statusIcon }}</text>
				<text class="status-text">{{ statusText }}</text>
				<text class="status-sub">{{ statusDesc }}</text>
			</view>

			<!-- 收货地址 -->
			<view class="section-card">
				<view class="section-row">
					<text class="section-label">📍 配送地址</text>
				</view>
				<text class="addr-user" v-if="address.receiverName || address.receiverPhone">
					{{ address.receiverName }}　{{ address.receiverPhone }}
				</text>
				<text class="addr-main">{{ address.fullAddress || order.addressInfo || '暂无地址' }}</text>
			</view>

			<!-- 商品清单 -->
			<view class="section-card">
				<text class="section-title">🛒 商品清单</text>
				<view class="product-row" v-for="(p, i) in order.items" :key="i">
				<image v-if="p.localImg || p.productImage"
					:src="p.localImg || getImgUrl(p.productImage)" class="product-img" mode="aspectFill" />
				<view v-else class="product-img-placeholder">
					<text>🥦</text>
				</view>
					<view class="product-info">
						<text class="product-name">{{ p.productName }}</text>
						<text class="product-spec" v-if="p.spec">{{ p.spec }}</text>
					</view>
					<view class="product-right">
						<text class="product-price">¥{{ p.price }}</text>
						<text class="product-qty">x{{ p.quantity }}</text>
					</view>
				</view>
			</view>

			<!-- 订单信息 -->
			<view class="section-card">
				<text class="section-title">📋 订单信息</text>
				<view class="info-row">
					<text class="info-label">订单编号</text>
					<text class="info-val order-no" @click="copyOrderNo">{{ order.orderNo }} 复制</text>
				</view>
				<view class="info-row">
					<text class="info-label">下单时间</text>
					<text class="info-val">{{ order.createdAt }}</text>
				</view>
				<view class="info-row" v-if="order.deliveryTime">
					<text class="info-label">期望送达</text>
					<text class="info-val">{{ order.deliveryTime }}</text>
				</view>
				<view class="info-row" v-if="order.remark">
					<text class="info-label">买家备注</text>
					<text class="info-val remark">{{ order.remark }}</text>
				</view>
				<view class="info-row" v-if="order.refundStatus === 1">
					<text class="info-label">退款原因</text>
					<text class="info-val refund-reason">{{ order.refundReason || '用户未填写' }}</text>
				</view>
			</view>

			<!-- 费用明细 -->
			<view class="section-card">
				<text class="section-title">💰 费用明细</text>
				<view class="info-row">
					<text class="info-label">商品合计</text>
					<text class="info-val">¥{{ order.totalAmount || order.totalPrice }}</text>
				</view>
				<view class="info-row" v-if="order.deliveryFee > 0">
					<text class="info-label">配送费</text>
					<text class="info-val">¥{{ order.deliveryFee }}</text>
				</view>
				<view class="info-row" v-if="order.discountAmount > 0">
					<text class="info-label">优惠</text>
					<text class="info-val discount">-¥{{ order.discountAmount }}</text>
				</view>
				<view class="divider"></view>
				<view class="info-row">
					<text class="info-label total-label">实付金额</text>
					<text class="info-val total-val">¥{{ order.payAmount || order.totalPrice }}</text>
				</view>
			</view>

			<!-- 操作按钮 -->
			<view class="action-bar">
				<view class="action-btn print-btn" @click="showPrintPreview">🖨️ 打印预览</view>
				<view class="action-btn accept-btn" v-if="order.status === 1" @click="acceptOrder">接单</view>
				<view class="action-btn dispatch-btn" v-if="order.status === 2" @click="dispatchOrder">出库配送</view>
				<view class="action-btn refund-reject-btn" v-if="order.refundStatus === 1" @click="handleRefund(false)">拒绝退款</view>
				<view class="action-btn refund-approve-btn" v-if="order.refundStatus === 1" @click="handleRefund(true)">同意退款</view>
			</view>
		</block>

		<!-- 打印预览弹窗 -->
		<view class="print-mask" v-if="showPrint" @click.self="showPrint = false">
			<view class="print-dialog">
				<view class="print-header">
					<text class="print-shop">{{ shopName }}</text>
					<text class="print-title">订单收据</text>
				</view>
				<view class="print-divider">- - - - - - - - - - - - - - -</view>
				<view class="print-row">
					<text>订单号：{{ order && order.orderNo }}</text>
				</view>
				<view class="print-row">
					<text>时间：{{ printTime }}</text>
				</view>
				<view class="print-divider">- - - - - - - - - - - - - - -</view>
				<view class="print-item-row" v-for="(p, i) in (order && order.items || [])" :key="i">
					<text class="pi-name">{{ p.productName }}</text>
					<text class="pi-qty">x{{ p.quantity }}</text>
					<text class="pi-price">¥{{ p.subtotal || p.price }}</text>
				</view>
				<view class="print-divider">- - - - - - - - - - - - - - -</view>
				<view class="print-row" v-if="order && order.discountAmount > 0">
					<text>优惠：-¥{{ order.discountAmount }}</text>
				</view>
				<view class="print-row total-row">
					<text>实付：¥{{ order && order.payAmount }}</text>
				</view>
				<view class="print-divider">- - - - - - - - - - - - - - -</view>
				<view class="print-row" v-if="printAddr.name">
					<text>收货人：{{ printAddr.name }}  {{ printAddr.phone }}</text>
				</view>
				<view class="print-row">
					<text>地址：{{ printAddr.fullAddr || '暂无地址' }}</text>
				</view>
				<view class="print-row" v-if="order && order.remark">
					<text>备注：{{ order.remark }}</text>
				</view>
				<view class="print-divider">- - - - - - - - - - - - - - -</view>
				<view class="print-tip">截图保存可用于打印</view>
				<view class="print-close-btn" @click="showPrint = false">关闭</view>
			</view>
		</view>
	</view>
</template>

<script>
	import { getImageUrl } from '@/utils/api.js'
import { loadImage } from '@/utils/imageLoader.js'

const STATUS_TEXT = { 0: '待付款', 1: '待接单', 2: '已接单', 3: '配送中', 4: '已完成', 5: '已取消' }
const STATUS_ICON = { 0: '⏳', 1: '🔔', 2: '✅', 3: '🚴', 4: '🎉', 5: '❌' }
const STATUS_DESC = {
	0: '等待买家付款', 1: '新订单，请尽快接单', 2: '已接单，请打包商品',
	3: '骑手配送中', 4: '订单已完成', 5: '订单已取消'
}

export default {
	data() {
		return {
			orderId: null,
			order: null,
			address: {},
			loading: true,
			showPrint: false,
			shopName: uni.getStorageSync('merchantName') || '社区生鲜'
		}
	},
	computed: {
		statusText() { return this.order ? STATUS_TEXT[this.order.status] || '未知' : '' },
		statusIcon() { return this.order ? STATUS_ICON[this.order.status] || '📦' : '' },
		statusDesc() { return this.order ? STATUS_DESC[this.order.status] || '' : '' },
		printTime() {
			const raw = this.order && this.order.createdAt
			if (!raw) return ''
			// 把 "2026-04-24T15:20:42" 格式化为 "2026-04-24 15:20"
			return String(raw).replace('T', ' ').substring(0, 16)
		},
		printAddr() {
			// 优先用 this.address（已解析对象），其次解析 order.addressInfo
			const a = this.address && Object.keys(this.address).length ? this.address : (() => {
				try { return JSON.parse(this.order && this.order.addressInfo || '{}') } catch { return {} }
			})()
			const province = a.province || ''
			const city     = a.city     || ''
			const district = a.district || ''
			const detail   = a.detail   || ''
			return {
				name:     a.name     || a.receiverName || '',
				phone:    a.phone    || a.receiverPhone || '',
				fullAddr: [province, city, district, detail].filter(Boolean).join('') || a.fullAddress || ''
			}
		}
	},
	onLoad(options) {
		this.orderId = options.id
		this.loadDetail()
	},
	methods: {
		getImgUrl(path) {
			return getImageUrl(path)
		},
		async loadDetail() {
			this.loading = true
			try {
				const res = await this.$api.merchantAPI.orderDetail(this.orderId)
				const o = res.order || res
				o.items = (res.items || []).map(p => ({ ...p, localImg: '' }))
				this.order = o
				this.address = res.address || {}
				// 预加载商品图片到本地路径（绕过 WeChat HTTP 限制）
				this._preloadItemImages(o.items)
			} catch (e) {
				uni.showToast({ title: '加载失败', icon: 'none' })
			} finally {
				this.loading = false
			}
		},
		_preloadItemImages(items) {
			(items || []).forEach(p => {
				const url = this.getImgUrl(p.productImage)
				if (!url) return
				loadImage(url).then(localPath => {
					if (localPath) this.$set(p, 'localImg', localPath)
				}).catch(() => {})
			})
		},
		copyOrderNo() {
			uni.setClipboardData({ data: this.order.orderNo, success: () => uni.showToast({ title: '已复制', icon: 'success' }) })
		},
		showPrintPreview() {
			this.showPrint = true
		},
		async acceptOrder() {
			try {
				await this.$api.merchantAPI.acceptOrder(this.orderId)
				uni.showToast({ title: '接单成功', icon: 'success' })
				this.loadDetail()
			} catch (e) { uni.showToast({ title: '操作失败', icon: 'none' }) }
		},
		async dispatchOrder() {
			try {
				await this.$api.merchantAPI.dispatchOrder(this.orderId)
				uni.showToast({ title: '已出库', icon: 'success' })
				this.loadDetail()
			} catch (e) { uni.showToast({ title: '操作失败', icon: 'none' }) }
		},
		async handleRefund(approve) {
			const title = approve ? '确认同意退款？同意后将自动回滚库存' : '确认拒绝退款？'
			uni.showModal({
				title: '确认操作', content: title,
				success: async (res) => {
					if (!res.confirm) return
					try {
						await this.$api.merchantAPI.refundOrder(this.orderId, { approve })
						uni.showToast({ title: approve ? '已同意退款' : '已拒绝退款', icon: 'success' })
						this.loadDetail()
					} catch (e) { uni.showToast({ title: '操作失败', icon: 'none' }) }
				}
			})
		}
	}
}
</script>

<style lang="scss" scoped>
.order-detail { min-height: 100vh; background: #F5F7FA; padding-bottom: 40rpx; }
.loading-box { display: flex; justify-content: center; padding: 100rpx; color: #999; }

/* 状态头部 */
.status-header {
	padding: 60rpx 32rpx 40rpx;
	display: flex; flex-direction: column; align-items: center; gap: 8rpx;
}
.status-bg-1 { background: linear-gradient(135deg, #FF6B35, #FF9A5C); }
.status-bg-2 { background: linear-gradient(135deg, #4CAF50, #66BB6A); }
.status-bg-3 { background: linear-gradient(135deg, #2196F3, #42A5F5); }
.status-bg-4 { background: linear-gradient(135deg, #9C27B0, #AB47BC); }
.status-bg-5 { background: linear-gradient(135deg, #9E9E9E, #BDBDBD); }
.status-bg-0 { background: linear-gradient(135deg, #FF9800, #FFB74D); }
.status-icon { font-size: 64rpx; }
.status-text { font-size: 40rpx; font-weight: 700; color: #fff; }
.status-sub  { font-size: 24rpx; color: rgba(255,255,255,0.85); }

/* 卡片 */
.section-card {
	background: #fff; margin: 16rpx 24rpx 0;
	border-radius: 16rpx; padding: 28rpx 28rpx 20rpx;
	box-shadow: 0 2rpx 10rpx rgba(0,0,0,0.05);
}
.section-title { font-size: 28rpx; font-weight: 600; color: #333; display: block; margin-bottom: 20rpx; }
.section-label { font-size: 24rpx; color: #666; display: block; margin-bottom: 8rpx; }

/* 地址 */
.addr-main { font-size: 28rpx; color: #222; display: block; }
.addr-user { font-size: 24rpx; color: #666; display: block; margin-top: 8rpx; }

/* 商品 */
.product-row { display: flex; align-items: center; gap: 16rpx; padding: 12rpx 0; border-bottom: 1rpx solid #F5F5F5; }
.product-row:last-child { border-bottom: none; }
.product-img { width: 80rpx; height: 80rpx; border-radius: 10rpx; flex-shrink: 0; }
.product-img-placeholder { width: 80rpx; height: 80rpx; border-radius: 10rpx; background: #F0F4FF; display: flex; align-items: center; justify-content: center; font-size: 36rpx; flex-shrink: 0; }
.product-info { flex: 1; }
.product-name { font-size: 26rpx; color: #333; display: block; }
.product-spec { font-size: 22rpx; color: #999; display: block; margin-top: 4rpx; }
.product-right { display: flex; flex-direction: column; align-items: flex-end; gap: 4rpx; }
.product-price { font-size: 26rpx; color: #E53935; font-weight: 600; }
.product-qty { font-size: 22rpx; color: #999; }

/* 信息行 */
.info-row { display: flex; justify-content: space-between; align-items: flex-start; padding: 10rpx 0; }
.info-label { font-size: 26rpx; color: #888; flex-shrink: 0; }
.info-val { font-size: 26rpx; color: #333; max-width: 380rpx; text-align: right; }
.info-val.order-no { color: #1976D2; font-size: 22rpx; }
.info-val.remark { color: #FF6B35; }
.info-val.refund-reason { color: #E53935; }
.info-val.discount { color: #4CAF50; }
.total-label { font-size: 28rpx; font-weight: 600; color: #333; }
.total-val { font-size: 34rpx; font-weight: 700; color: #E53935; }
.divider { height: 1rpx; background: #F0F0F0; margin: 8rpx 0; }

/* 操作按钮 */
.action-bar { display: flex; gap: 16rpx; padding: 24rpx; flex-wrap: wrap; }
.action-btn {
	flex: 1; min-width: 160rpx; text-align: center;
	padding: 24rpx 16rpx; border-radius: 14rpx; font-size: 26rpx;
}
.print-btn           { background: #E3F2FD; color: #1976D2; }
.accept-btn          { background: #E8F5E9; color: #388E3C; }
.dispatch-btn        { background: #FFF3E0; color: #F57C00; }
.refund-approve-btn  { background: #FFEBEE; color: #E53935; }
.refund-reject-btn   { background: #F5F5F5; color: #666; }

/* 打印预览 */
.print-mask {
	position: fixed; top: 0; left: 0; right: 0; bottom: 0;
	background: rgba(0,0,0,0.6); z-index: 999;
	display: flex; align-items: center; justify-content: center;
}
.print-dialog {
	background: #fff; width: 640rpx; border-radius: 12rpx;
	padding: 32rpx 28rpx; max-height: 80vh; overflow-y: auto;
}
.print-header { text-align: center; margin-bottom: 12rpx; }
.print-shop { font-size: 28rpx; font-weight: 700; color: #333; display: block; }
.print-title { font-size: 24rpx; color: #666; display: block; margin-top: 4rpx; }
.print-divider { font-size: 20rpx; color: #bbb; text-align: center; margin: 10rpx 0; letter-spacing: 2rpx; display: block; }
.print-row { font-size: 24rpx; color: #333; margin: 6rpx 0; display: block; }
.print-item-row { display: flex; justify-content: space-between; margin: 8rpx 0; }
.pi-name { font-size: 24rpx; color: #333; flex: 1; }
.pi-qty  { font-size: 24rpx; color: #666; width: 80rpx; text-align: center; }
.pi-price { font-size: 24rpx; color: #E53935; width: 100rpx; text-align: right; }
.total-row { font-size: 28rpx; font-weight: 700; color: #E53935; }
.print-tip { font-size: 20rpx; color: #999; text-align: center; margin-top: 16rpx; display: block; }
.print-close-btn {
	margin-top: 20rpx; text-align: center; padding: 20rpx;
	background: #1976D2; color: #fff; border-radius: 10rpx; font-size: 26rpx;
}
</style>

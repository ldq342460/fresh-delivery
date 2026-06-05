<template>
	<view class="order-page">
		<!-- 加载骨架屏 -->
		<skeleton v-if="loading" type="order" :count="3"></skeleton>

		<!-- 页面内容 -->
		<view v-else>
		<!-- 全部状态标签 -->
		<view class="status-tabs">
			<view 
				class="tab-item" 
				v-for="(tab, index) in tabs" 
				:key="index"
				:class="{active: currentTab === index}"
				@click="switchTab(index)"
			>
				<text>{{ tab }}</text>
			</view>
		</view>

		<!-- 订单列表 -->
		<scroll-view class="order-list" scroll-y :style="'height:' + listHeight + 'px'">
			<view class="order-item" v-for="(order, index) in filteredOrders" :key="index" @click="goDetail(order)">
				<!-- 订单头部 -->
				<view class="order-header">
					<text class="order-no">订单号：{{ order.orderNo }}</text>
					<view class="header-right">
						<text class="reviewed-badge" v-if="reviewedOrderIds.includes(order.id)">✅ 已评价</text>
						<text class="order-status" :style="'color:' + order.statusColor">{{ order.statusText }}</text>
					</view>
				</view>

				<!-- 商品信息 -->
				<view class="order-products">
					<view class="product-row" v-for="(product, pIndex) in order.products" :key="pIndex">
					<view class="product-img" :style="'background:' + product.bgColor">
						<image v-if="product.localImg" :src="product.localImg" mode="aspectFill" style="width:100%;height:100%;border-radius:8rpx;display:block;" />
						<text v-else class="product-emoji">🛒</text>
					</view>
						<view class="product-info">
							<text class="product-name">{{ product.name }}</text>
							<text class="product-spec">{{ product.spec }}</text>
						</view>
						<view class="product-right">
							<text class="product-price">¥{{ product.price }}</text>
							<text class="product-qty">x{{ product.quantity }}</text>
						</view>
					</view>
				</view>

					<!-- 配送信息 -->
				<view class="delivery-info" v-if="order.deliveryTime">
					<text class="delivery-text">📦 {{ order.deliveryTime }}</text>
				</view>

				<!-- 订单底部 -->
			<view class="order-footer">
				<view class="order-total">
					<text class="total-label">共{{ order.totalQty }}份，合计：</text>
					<text class="total-price">¥{{ order.totalPrice }}</text>
				</view>
				<view class="order-actions">
					<view class="action-btn chat-btn" @click.stop="contactMerchant(order)">
						<text>💬 联系商家</text>
					</view>
					<view
						v-for="(btn, bIndex) in order.buttons" :key="bIndex"
						:class="['action-btn', btn.danger ? 'btn-danger' : '', btn.disabled ? 'btn-disabled' : '']"
						@click.stop="btn.disabled ? null : handleAction(btn.action, order)"
					>
						<text>{{ (btn.action === 'review' && reviewedOrderIds.includes(order.id)) ? '查看评价' : btn.text }}</text>
					</view>
				</view>
			</view>
			</view>

		<!-- 空状态 -->
		<empty-state v-if="filteredOrders.length === 0"
			icon="📋" title="暂无订单" sub="购买商品后，订单将在这里显示" />
		</scroll-view>
		</view>
	</view>
</template>

<script>
	import Skeleton from '@/components/skeleton/skeleton.vue'
	import { loadImage } from '@/utils/imageLoader.js'
	
	export default {
		components: {
			Skeleton
		},
		data() {
			return {
				loading: true,
				currentTab: 0,
				listHeight: 0,
				tabs: ['全部', '待付款', '待发货', '配送中', '已完成'],
				orders: [],
				reviewedOrderIds: []   // 当前用户已评价的订单ID
			}
		},
	onLoad(options) {
		const info = uni.getSystemInfoSync()
		this.listHeight = info.windowHeight - info.statusBarHeight - 44 - 44 - 50
		// 外部跳转携带 status 参数时自动切换 Tab
		if (options && options.status) {
			const s = parseInt(options.status)
			// tabs: 0=全部 1=待付款 2=待发货 3=配送中 4=已完成
			// order.status: 0=待付款 1=待接单 2=已接单 3=配送中 4=已完成 5=已取消
			const tabMap = { 0: 1, 1: 2, 2: 2, 3: 3, 4: 4, 5: 0 }
			this.currentTab = tabMap[s] !== undefined ? tabMap[s] : 0
		}
	},
		onShow() {
			this.loadData()
			this.checkUnread()
			this.loadReviewedOrders()
		},
		computed: {
			filteredOrders() {
				if (this.currentTab === 0) return this.orders
				// 后端 status: 0=待付款 1=待接单 2=已接单 3=配送中 4=已完成 5=已取消
				// Tab:         1=待付款  2=待发货(1,2)       3=配送中  4=已完成
				const tabStatusMap = { 1: [0], 2: [1, 2], 3: [3], 4: [4] }
				const statuses = tabStatusMap[this.currentTab] || []
				return this.orders.filter(order => statuses.includes(order.status))
			}
		},
		methods: {
			async loadData() {
				this.loading = true
				try {
					const statusMap = { 0: '待付款', 1: '待接单', 2: '已接单', 3: '配送中', 4: '已完成', 5: '已取消' }
					const colorMap = { 0: '#FF4444', 1: '#2196F3', 2: '#2196F3', 3: '#FF9800', 4: '#4CAF50', 5: '#999' }
					const res = await this.$api.orderAPI.list({ page: 1, size: 50 })
					const records = (res.records || res.list || res || [])
					this.orders = records.map(item => {
						const o = item.order || item
						const items = item.items || []
						return {
							id: o.id,
							orderNo: o.orderNo || o.order_no,
							status: o.status,
							statusText: statusMap[o.status] || '未知',
							statusColor: colorMap[o.status] || '#999',
							deliveryTime: o.status === 4 ? ('已完成') : '',
						totalQty: items.reduce((s, p) => s + (p.quantity || 0), 0),
						totalPrice: o.payAmount || o.pay_amount || '0',
						merchantId: o.merchantId || o.merchant_id || 0,
						products: items.map(p => ({
							name: p.productName || p.product_name,
							spec: p.spec || '',
							price: p.price,
							quantity: p.quantity,
							productImage: p.productImage || p.product_image || '',
							localImg: '',
							bgColor: '#F5F5F5'
						})),
						buttons: (() => {
								if (o.status === 4) {
									const btns = [{ text: '再来一单', action: 'reorder' }, { text: '评价', action: 'review' }]
									if (!o.refundStatus || o.refundStatus === 0)
										btns.push({ text: '申请退款', action: 'refund', danger: true })
									else if (o.refundStatus === 1)
										btns.push({ text: '退款审核中', action: 'none', disabled: true })
									else if (o.refundStatus === 2)
										btns.push({ text: '已退款', action: 'none', disabled: true })
									return btns
								}
								if (o.status === 1) return [{ text: '取消订单', action: 'cancel' }]
								return [{ text: '查看详情', action: 'detail' }]
							})(),
						refundStatus: o.refundStatus || 0
						}
					})
					this._preloadImages()
				} catch (e) {
					console.error('加载订单失败', e)
				} finally {
					this.loading = false
				}
			},
			async loadReviewedOrders() {
				try {
					const ids = await this.$api.reviewAPI.reviewedOrders()
					this.reviewedOrderIds = ids || []
				} catch (e) {}
			},
			_preloadImages() {
				for (const order of this.orders) {
					for (const product of order.products) {
						const url = this.$api.getImageUrl(product.productImage)
						if (!url) continue
						loadImage(url).then(localPath => {
							if (localPath) this.$set(product, 'localImg', localPath)
						}).catch(() => {})
					}
				}
			},
			switchTab(index) {
				this.currentTab = index
				this.loadData()
			},
			goDetail(order) {
				uni.navigateTo({ url: '/pages/order/detail?id=' + order.id })
			},
			async checkUnread() {
				const token = uni.getStorageSync('token')
				if (!token) return
				try {
					const res = await this.$api.messageAPI.unread(1)
					const count = (res && res.count) ? res.count : 0
					const noop = () => {}
					if (count > 0) uni.setTabBarBadge({ index: 3, text: count > 99 ? '99+' : String(count), fail: noop })
					else uni.removeTabBarBadge({ index: 3, fail: noop })
				} catch (e) {}
			},
			contactMerchant(order) {
				uni.navigateTo({
					url: `/pages/chat/room?toId=${order.merchantId}&toRole=2&toName=${encodeURIComponent('商家客服')}&orderId=${order.id}`
				})
			},
			handleAction(action, order) {
				switch(action) {
					case 'cancel':
						uni.showModal({ title: '提示', content: '确认取消订单？',
							success: async (res) => {
								if (res.confirm) {
									try {
										await this.$api.orderAPI.cancel(order.id)
										uni.showToast({ title: '订单已取消', icon: 'success' })
										this.loadData()
									} catch(e) {}
								}
							}
						})
						break
					case 'review':
						uni.navigateTo({ url: '/pages/order/review?orderId=' + order.id })
						break
					case 'reorder':
						uni.showToast({ title: '已加入购物车', icon: 'success' })
						break
				case 'detail':
					this.goDetail(order)
					break
				case 'refund':
					uni.showModal({
						title: '申请退款', content: '请填写退款原因',
						editable: true, placeholderText: '如：商品与描述不符',
						success: async (res) => {
							if (res.confirm) {
								if (!res.content || !res.content.trim()) {
									return uni.showToast({ title: '请填写退款原因', icon: 'none' })
								}
								try {
									await this.$api.orderAPI.applyRefund(order.id, { reason: res.content })
									uni.showToast({ title: '退款申请已提交，等待商家处理', icon: 'success', duration: 2500 })
									this.loadData()
								} catch(e) {
									uni.showToast({ title: e.message || '申请失败', icon: 'none' })
								}
							}
						}
					})
					break
			}
		}
		}
	}
</script>

<style lang="scss" scoped>
	.order-page {
		min-height: 100vh;
		background: #f4f6f9;
	}

/* 状态标签 */
	.status-tabs {
		background: #fff;
		display: flex;
		padding: 0 16rpx;
		position: sticky;
		top: 0;
		z-index: 10;
		box-shadow: 0 2rpx 8rpx rgba(0,0,0,0.04);
	}

	.tab-item {
		flex: 1;
		text-align: center;
		padding: 28rpx 0;
		font-size: 26rpx;
		color: #999;
		position: relative;

		&.active {
			color: #4CAF50;
			font-weight: 700;

			&::after {
				content: '';
				position: absolute;
				bottom: 0;
				left: 50%;
				transform: translateX(-50%);
				width: 40rpx;
				height: 6rpx;
				background: #4CAF50;
				border-radius: 3rpx;
			}
		}
	}

	/* 订单列表 */
	.order-list {
		padding: 20rpx 24rpx;
	}

	.order-item {
		background: #fff;
		border-radius: 20rpx;
		margin-bottom: 20rpx;
		overflow: hidden;
		box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.05);
	}

	/* 订单头部 */
	.order-header {
		padding: 24rpx 28rpx;
		display: flex;
		justify-content: space-between;
		align-items: center;
		border-bottom: 1rpx solid #f5f5f5;
		background: #fafafa;
	}

	.order-no {
		font-size: 22rpx;
		color: #bbb;
		font-family: monospace;
	}

	.header-right {
		display: flex; align-items: center; gap: 12rpx;
	}
	.reviewed-badge {
		font-size: 20rpx; color: #4CAF50;
		background: #E8F5E9; border-radius: 20rpx;
		padding: 4rpx 12rpx;
	}
	.order-status {
		font-size: 26rpx;
		font-weight: 700;
	}

	/* 商品信息 */
	.order-products {
		padding: 20rpx 28rpx;
		border-bottom: 1rpx solid #f5f5f5;
	}

	.product-row {
		display: flex;
		align-items: center;
		margin-bottom: 18rpx;

		&:last-child {
			margin-bottom: 0;
		}
	}

	.product-img {
		width: 108rpx;
		height: 108rpx;
		border-radius: 12rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		flex-shrink: 0;
		margin-right: 20rpx;
		background: #f5f7fa;
	}

	.product-emoji {
		font-size: 44rpx;
	}

	.product-info {
		flex: 1;
	}

	.product-name {
		font-size: 28rpx;
		color: #1a1a1a;
		font-weight: 500;
		margin-bottom: 6rpx;
	}

	.product-spec {
		font-size: 22rpx;
		color: #bbb;
	}

	.product-right {
		display: flex;
		flex-direction: column;
		align-items: flex-end;
	}

	.product-price {
		font-size: 26rpx;
		color: #555;
		margin-bottom: 8rpx;
		font-weight: 500;
	}

	.product-qty {
		font-size: 22rpx;
		color: #bbb;
	}

/* 配送信息 */
	.delivery-info {
		padding: 16rpx 28rpx;
		background: #f9fbf9;
	}

	.delivery-text {
		font-size: 22rpx;
		color: #4CAF50;
		font-weight: 500;
	}

	/* 订单底部 */
	.order-footer {
		padding: 20rpx 28rpx;
		display: flex;
		justify-content: space-between;
		align-items: center;
	}

	.order-total {
		display: flex;
		align-items: baseline;
		flex-direction: column;
	}

	.total-label {
		font-size: 22rpx;
		color: #bbb;
		margin-bottom: 4rpx;
	}

	.total-price {
		color: #f5433d;
		font-size: 34rpx;
		font-weight: 800;
	}

	.order-actions {
		display: flex;
		gap: 16rpx;
	}

	.action-btn {
		padding: 14rpx 28rpx;
		border: 1rpx solid #e0e0e0;
		border-radius: 30rpx;
		font-size: 24rpx;
		color: #666;

		&:last-child {
			background: linear-gradient(135deg, #4CAF50, #43A047);
			border-color: transparent;
			color: #fff;
			font-weight: 600;
			box-shadow: 0 4rpx 12rpx rgba(76,175,80,0.3);
		}
		&.btn-danger {
			border-color: #f5433d;
			color: #f5433d;
		}
		&.btn-disabled {
			border-color: #ddd;
			color: #bbb;
			background: #f9f9f9;
		}
		&.chat-btn {
			border-color: #2196F3;
			color: #2196F3;
		}
	}

	/* 空状态*/
	.empty-order {
		padding-top: 200rpx;
		display: flex;
		flex-direction: column;
		align-items: center;
	}

	.empty-icon {
		font-size: 110rpx;
		margin-bottom: 30rpx;
		opacity: 0.35;
	}

	.empty-text {
		font-size: 28rpx;
		color: #ccc;
	}
</style>


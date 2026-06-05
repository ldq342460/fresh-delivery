<template>
	<view class="merchant-orders">
	<!-- 语音播报工具栏 -->
		<view class="voice-bar">
			<text class="voice-title">🔔 新订单语音播报</text>
			<view :class="['voice-switch', voiceEnabled ? 'switch-on' : 'switch-off']" @click="toggleVoice">
				<view class="switch-dot"></view>
			</view>
			<text class="voice-tip">{{ voiceEnabled ? '已开启（每10秒轮询）' : '已关闭' }}</text>
			<view class="voice-test-btn" @click="testVoice">试音</view>
		</view>

		<!-- 状态筛选 -->
		<view class="status-tabs">
			<view
				v-for="(tab, i) in tabs" :key="i"
			:class="['tab-item', currentTab === i ? 'active' : '']"
			@click="switchTab(i)"
			>
				<text>{{ tab.label }}</text>
				<text class="tab-count" v-if="tab.count > 0">{{ tab.count }}</text>
			</view>
		</view>

		<!-- 订单列表 -->
		<scroll-view scroll-y :style="'height:' + listHeight + 'px'">
			<view v-if="filteredOrders.length === 0" class="empty-box">
				<text class="empty-icon">📋</text>
				<text class="empty-text">暂无订单</text>
			</view>

			<view class="order-card" v-for="(order, i) in filteredOrders" :key="i">
				<view class="order-top">
				<text class="order-no">{{ order.orderNo }}</text>
				<view style="display:flex;align-items:center;gap:8rpx;">
					<text :class="['order-status', 'status-' + order.status]">{{ order.statusText }}</text>
					<text v-if="order.refundStatus === 1" class="refund-badge">退款中</text>
					<text v-else-if="order.refundStatus === 2" class="refund-badge refund-done">已退款</text>
					<text v-else-if="order.refundStatus === 3" class="refund-badge refund-reject">退款拒绝</text>
				</view>
				</view>

				<view class="order-addr">
					<text class="addr-icon">📍</text>
					<text class="addr-text">{{ order.address }}</text>
				</view>

				<view class="order-products">
					<view class="product-row" v-for="(p, pi) in order.products" :key="pi">
						<view class="product-thumb">
							<image v-if="p.image" :src="getImgUrl(p.image)" class="product-thumb-img" mode="aspectFill" @error="p.image=''" />
							<text v-else class="product-thumb-fallback">🛒</text>
						</view>
						<text class="product-name">{{ p.name }} x{{ p.qty }}</text>
						<text class="product-price">¥{{ p.price }}</text>
					</view>
				</view>

				<view class="order-bottom">
					<view class="order-meta">
						<text class="order-time">{{ order.time }}</text>
						<text class="order-remark" v-if="order.remark">备注：{{ order.remark }}</text>
					</view>
					<text class="order-total">合计 ¥{{ order.total }}</text>
				</view>

			<!-- 操作按钮 -->
			<view class="order-actions">
				<view class="action-btn detail-btn" @click="goDetail(order)">
					<text>查看详情</text>
				</view>
				<view
					v-for="(btn, bi) in getButtons(order)" :key="bi"
					:class="['action-btn', btn.primary ? 'primary-btn' : 'default-btn']"
					@click="handleAction(btn.action, order)"
				>
					<text>{{ btn.text }}</text>
				</view>
			</view>
			</view>
		</scroll-view>
	<!-- 退款审批弹窗 -->
	<view class="dialog-mask" v-if="showRefundDialog" @click.self="showRefundDialog = false">
		<view class="refund-dialog" @click.stop>
			<text class="dialog-title">🔔 退款申请</text>
			<view class="refund-info-row">
				<text class="ri-label">订单编号</text>
				<text class="ri-val">{{ refundOrder && refundOrder.orderNo }}</text>
			</view>
			<view class="refund-info-row">
				<text class="ri-label">订单金额</text>
				<text class="ri-val price">¥{{ refundOrder && refundOrder.total }}</text>
			</view>
			<view class="refund-info-row">
				<text class="ri-label">申请原因</text>
				<text class="ri-val reason">{{ refundOrder && refundOrder.refundReason || '用户未填写' }}</text>
			</view>
			<view class="refund-reject-row" v-if="refundAction === 'reject'">
				<text class="form-label">拒绝原因（必填）</text>
				<textarea class="form-textarea" v-model="rejectReason" placeholder="请告知用户拒绝理由" :auto-height="false" />
			</view>
			<view class="refund-action-tabs">
				<view :class="['ra-tab', refundAction === 'approve' ? 'active-approve' : '']" @click="refundAction = 'approve'">同意退款</view>
				<view :class="['ra-tab', refundAction === 'reject' ? 'active-reject' : '']" @click="refundAction = 'reject'">拒绝退款</view>
			</view>
			<view class="dialog-btns">
				<view class="d-btn cancel" @click="showRefundDialog = false">取消</view>
				<view class="d-btn confirm" @click="confirmRefund">确认提交</view>
			</view>
		</view>
	</view>
	</view>
</template>

<script>
	const STATUS_MAP = { 0: '待付款', 1: '待接单', 2: '已接单', 3: '配送中', 4: '已完成', 5: '已取消', 6: '打包中' }

	export default {
		data() {
			return {
				listHeight: 0,
				currentTab: 0,
			tabs: [
				{ label: '全部', status: null, count: 0 },
				{ label: '待接单', status: 1, count: 0 },
				{ label: '已接单', status: 2, count: 0 },
				{ label: '打包中', status: 6, count: 0 },
				{ label: '配送中', status: 3, count: 0 },
				{ label: '已完成', status: 4, count: 0 }
			],
				orders: [],
				voiceEnabled: true,
				_lastNewOrderCount: -1,
				_pollTimer: null,
				_audioCtx: null,
			showRefundDialog: false,
			refundOrder: null,
			refundAction: 'approve',
			rejectReason: ''
			}
		},
		computed: {
			filteredOrders() {
				return this.orders || []
			}
		},
		onLoad(options) {
			const info = uni.getSystemInfoSync()
			this.listHeight = info.windowHeight - info.statusBarHeight - 44 - 88
			if (options.status) this.currentTab = parseInt(options.status)
		},
		onShow() {
			this.loadOrders()
			this._startVoicePoll()
		},
		onHide() { this._stopVoicePoll() },
		onUnload() { this._stopVoicePoll() },
	methods: {
		getImgUrl(path) { return this.$api.getImageUrl(path) },
		async loadOrders() {
				try {
					const status = this.tabs[this.currentTab].status
					const res = await this.$api.merchantAPI.orderList({ page: 1, size: 50, ...(status ? { status } : {}) })
					const records = res.records || []
					this.orders = records.map(item => {
						const o = item.order || item
						const items = item.items || []
						return {
							id: o.id,
							orderNo: o.orderNo || o.order_no,
							status: o.status,
							statusText: STATUS_MAP[o.status] || '未知',
							address: (() => { try { const a = JSON.parse(o.addressInfo || o.address_info || '{}'); return a.detail || a.address || '' } catch(e) { return '' } })(),
							time: (o.createdAt || o.created_at || '').toString().substring(0, 16).replace('T', ' '),
						remark: o.remark || '',
						total: o.payAmount || o.pay_amount || '0',
						refundStatus: o.refundStatus || 0,
						refundReason: o.refundReason || '',
						products: items.map(p => ({
							name: p.productName || p.product_name,
							qty: p.quantity,
							price: p.subtotal,
							image: p.productImage || p.product_image || ''
						}))
						}
					})
					// 更新各状态数量
					const allRes = await this.$api.merchantAPI.orderList({ page: 1, size: 200 })
					const allOrders = (allRes.records || []).map(r => r.order || r)
					this.tabs.forEach(tab => {
						if (tab.status) tab.count = allOrders.filter(o => o.status === tab.status).length
					})
				} catch (e) { console.error('加载订单失败', e) }
			},
			switchTab(i) {
				this.currentTab = i
				this.loadOrders()
			},

			// ======== 语音播报 =========
		_startVoicePoll() {
			this._stopVoicePoll()
			// 进入页面 1 秒后立即检测一次，之后每 10 秒轮询
			setTimeout(() => this._checkNewOrders(), 1000)
			this._pollTimer = setInterval(() => this._checkNewOrders(), 10000)
		},
			_stopVoicePoll() {
				if (this._pollTimer) { clearInterval(this._pollTimer); this._pollTimer = null }
			},
		async _checkNewOrders() {
			if (!this.voiceEnabled) return
			try {
				const res = await this.$api.merchantAPI.newOrderCount()
				// 后端直接返回数字，兼容对象格式
				const count = typeof res === 'number' ? res : (res?.count ?? res?.data ?? 0)
				console.log('[VoicePoll] pending count:', count, 'last:', this._lastNewOrderCount)
				if (this._lastNewOrderCount >= 0 && count > this._lastNewOrderCount) {
					const diff = count - this._lastNewOrderCount
					this._playVoice(diff)
					this.loadOrders()
				}
				this._lastNewOrderCount = count
			} catch (e) {
				console.error('[VoicePoll] error:', e)
			}
		},
		_playVoice(count) {
			try {
				if (this._audioCtx) {
					try { this._audioCtx.stop(); this._audioCtx.destroy() } catch(e) {}
				}
				const ctx = uni.createInnerAudioContext()
				ctx.obeyMuteSwitch = false
				ctx.src = '/static/audio/new_order.mp3'
				ctx.onError(() => {
					// 回退 WAV
					const ctx2 = uni.createInnerAudioContext()
					ctx2.obeyMuteSwitch = false
					ctx2.src = '/static/audio/new_order.wav'
					ctx2.play()
					this._audioCtx = ctx2
				})
				ctx.play()
				this._audioCtx = ctx
			} catch (e) {}
			uni.showToast({ title: `🔔 新订单+${count}，请及时处理！`, icon: 'none', duration: 3000 })
			uni.vibrateLong()
		},
		testVoice() {
			this._playVoice(1)
		},
		toggleVoice() {
			this.voiceEnabled = !this.voiceEnabled
			uni.showToast({
				title: this.voiceEnabled ? '语音播报已开启' : '语音播报已关闭',
				icon: 'none'
			})
			if (this.voiceEnabled) this._startVoicePoll()
			else this._stopVoicePoll()
		},
		getButtons(order) {
			if (order.status === 1) return [{ text: '拒绝', action: 'reject', primary: false }, { text: '接单', action: 'accept', primary: true }]
			if (order.status === 2) return [{ text: '开始打包', action: 'pack', primary: true }]
			if (order.status === 6) return [{ text: '出库配送', action: 'dispatch', primary: true }]
			if (order.status === 4 && order.refundStatus === 1)
				return [{ text: '🔔退款待审批', action: 'refund', primary: true, warn: true }]
			return []
		},
			goDetail(order) {
			uni.navigateTo({ url: '/pages/merchant/orders/detail?id=' + order.id })
		},
		handleAction(action, order) {
				if (action === 'accept') {
					uni.showModal({ title: '接单确认', content: '确认接收订单 ' + order.orderNo + '？',
						success: async (res) => {
							if (res.confirm) {
								try { await this.$api.merchantAPI.acceptOrder(order.id); uni.showToast({ title: '接单成功', icon: 'success' }); this.loadOrders() } catch(e) {}
							}
						}
					})
				} else if (action === 'reject') {
					uni.showModal({ title: '拒绝订单', content: '确认拒绝该订单？', editable: true,
						success: async (res) => {
							if (res.confirm) {
								try { await this.$api.merchantAPI.rejectOrder(order.id, { reason: res.content || '商家拒绝' }); uni.showToast({ title: '已拒绝', icon: 'none' }); this.loadOrders() } catch(e) {}
							}
						}
					})
			} else if (action === 'pack') {
				uni.showModal({ title: '开始打包', content: '确认开始打包该订单？',
					success: async (res) => {
						if (res.confirm) {
							try { await this.$api.merchantAPI.packOrder(order.id); uni.showToast({ title: '已标记打包中', icon: 'success' }); this.loadOrders() } catch(e) { uni.showToast({ title: '操作失败', icon: 'none' }) }
						}
					}
				})
			} else if (action === 'dispatch') {
				uni.showModal({ title: '出库配送', content: '确认出库并开始配送？',
					success: async (res) => {
						if (res.confirm) {
							try { await this.$api.merchantAPI.dispatchOrder(order.id); uni.showToast({ title: '已出库，等待骑手接单', icon: 'success' }); this.loadOrders() } catch(e) { uni.showToast({ title: '操作失败', icon: 'none' }) }
						}
					}
				})
			} else if (action === 'refund') {
				this.refundOrder = order
				this.refundAction = 'approve'
				this.rejectReason = ''
				this.showRefundDialog = true
			}
			},
		async confirmRefund() {
			const approve = this.refundAction === 'approve'
			if (!approve && !this.rejectReason.trim()) {
				return uni.showToast({ title: '请填写拒绝原因', icon: 'none' })
			}
			try {
				await this.$api.merchantAPI.refundOrder(this.refundOrder.id, {
					approve,
					rejectReason: approve ? '' : this.rejectReason
				})
				uni.showToast({ title: approve ? '已同意退款' : '已拒绝退款', icon: 'success' })
				this.showRefundDialog = false
				this.loadOrders()
			} catch (e) {
				uni.showToast({ title: '操作失败，请稍后重试', icon: 'none' })
			}
		}
		}
	}
</script>

<style scoped>
.merchant-orders {
	background: #f4f6f9;
	min-height: 100vh;
}

.status-tabs {
	background: #fff;
	display: flex;
	overflow-x: auto;
	padding: 0 12rpx;
	position: sticky;
	top: 0;
	z-index: 10;
	box-shadow: 0 2rpx 8rpx rgba(0,0,0,0.05);
}

.tab-item {
	flex-shrink: 0;
	padding: 28rpx 24rpx;
	font-size: 26rpx;
	color: #aaa;
	display: flex;
	align-items: center;
	gap: 8rpx;
	position: relative;
}

.tab-item.active {
	color: #FF6B35;
	font-weight: 700;
}

.tab-item.active::after {
	content: '';
	position: absolute;
	bottom: 0;
	left: 50%;
	transform: translateX(-50%);
	width: 40rpx;
	height: 6rpx;
	background: #FF6B35;
	border-radius: 3rpx;
}

.tab-count {
	background: #f5433d;
	color: #fff;
	font-size: 18rpx;
	padding: 2rpx 10rpx;
	border-radius: 20rpx;
	font-weight: 600;
	min-width: 28rpx;
	text-align: center;
}

.empty-box {
	display: flex;
	flex-direction: column;
	align-items: center;
	padding-top: 200rpx;
	gap: 16rpx;
}

.empty-icon { font-size: 100rpx; opacity: 0.3; }
.empty-text { font-size: 28rpx; color: #ccc; }

.order-card {
	background: #fff;
	margin: 20rpx 24rpx 0;
	border-radius: 20rpx;
	overflow: hidden;
	box-shadow: 0 2rpx 16rpx rgba(0,0,0,0.05);
}

.order-top {
	display: flex;
	justify-content: space-between;
	align-items: center;
	padding: 20rpx 28rpx;
	border-bottom: 1rpx solid #f5f5f5;
	background: #fafafa;
}

.order-no { font-size: 22rpx; color: #bbb; font-family: monospace; }

.order-status {
	font-size: 22rpx;
	font-weight: 700;
	padding: 6rpx 20rpx;
	border-radius: 20rpx;
}

.status-1 { color: #f5433d; background: #fff0ee; }
.status-2 { color: #FF9800; background: #fff8ec; }
.status-6 { color: #9C27B0; background: #f3e5f5; }
.status-3 { color: #2196F3; background: #edf6ff; }
.status-4 { color: #4CAF50; background: #edfaf0; }

.order-addr {
	padding: 14rpx 28rpx;
	display: flex;
	align-items: center;
	gap: 10rpx;
	background: #f9fbff;
}

.addr-icon { font-size: 26rpx; }
.addr-text { font-size: 24rpx; color: #555; flex: 1; line-height: 1.5; }

.order-products { padding: 16rpx 28rpx; }

.product-row {
	display: flex;
	align-items: center;
	gap: 16rpx;
	padding: 10rpx 0;
	border-bottom: 1rpx dashed #f0f0f0;
}
.product-row:last-child { border-bottom: none; }

.product-thumb {
	width: 64rpx; height: 64rpx; border-radius: 10rpx;
	background: #f5f5f5; overflow: hidden; flex-shrink: 0;
	display: flex; align-items: center; justify-content: center;
}
.product-thumb-img { width: 64rpx; height: 64rpx; }
.product-thumb-fallback { font-size: 32rpx; }

.product-name { flex: 1; font-size: 26rpx; color: #333; font-weight: 500; }
.product-price { font-size: 26rpx; color: #f5433d; font-weight: 600; }

.order-bottom {
	padding: 14rpx 28rpx;
	display: flex;
	justify-content: space-between;
	align-items: center;
	border-top: 1rpx solid #f5f5f5;
	background: #fafafa;
}

.order-time { font-size: 22rpx; color: #bbb; display: block; }
.order-remark { font-size: 22rpx; color: #FF9800; margin-top: 4rpx; display: block; }

.order-total { font-size: 32rpx; font-weight: 800; color: #f5433d; }

.order-actions {
	display: flex;
	justify-content: flex-end;
	gap: 16rpx;
	padding: 16rpx 28rpx 20rpx;
}

.action-btn {
	padding: 14rpx 36rpx;
	border-radius: 40rpx;
	font-size: 26rpx;
	font-weight: 600;
}

.detail-btn {
	border: 1rpx solid #90CAF9;
	color: #1976D2;
	background: #E3F2FD;
}
.default-btn {
	border: 1rpx solid #e0e0e0;
	color: #888;
	background: #fff;
}

.primary-btn {
	background: linear-gradient(135deg, #FF6B35, #e85a25);
	color: #fff;
	box-shadow: 0 4rpx 14rpx rgba(255,107,53,0.35);
}

.voice-bar {
	display: flex;
	align-items: center;
	gap: 16rpx;
	background: #FFF8F2;
	padding: 16rpx 28rpx;
	border-bottom: 1rpx solid #FFE0CC;
}
.voice-title { font-size: 24rpx; color: #555; flex-shrink: 0; }
.voice-tip { font-size: 22rpx; color: #888; flex: 1; }
.voice-test-btn {
	font-size: 22rpx; color: #FF6B35;
	border: 1rpx solid #FF6B35; border-radius: 20rpx;
	padding: 4rpx 16rpx; margin-left: 12rpx;
}
.voice-switch {
	width: 88rpx; height: 48rpx; border-radius: 24rpx;
	position: relative; flex-shrink: 0;
}
.voice-switch.switch-on { background: #FF6B35; }
.voice-switch.switch-off { background: #ccc; }
.switch-dot {
	position: absolute; top: 6rpx; width: 36rpx; height: 36rpx;
	border-radius: 50%; background: #fff;
}
.switch-on .switch-dot { right: 6rpx; }
.switch-off .switch-dot { left: 6rpx; }

/* 退款弹窗 */
.dialog-mask {
	position: fixed; top: 0; left: 0; right: 0; bottom: 0;
	background: rgba(0,0,0,0.45); z-index: 200;
	display: flex; align-items: center; justify-content: center;
}
.refund-dialog {
	background: #fff; border-radius: 24rpx;
	width: 680rpx; padding: 40rpx; box-sizing: border-box;
}
.dialog-title { font-size: 34rpx; font-weight: 700; display: block; margin-bottom: 20rpx; }
.refund-info-row { display: flex; margin-bottom: 16rpx; align-items: flex-start; }
.ri-label { font-size: 26rpx; color: #888; width: 150rpx; flex-shrink: 0; }
.ri-val { font-size: 26rpx; color: #333; flex: 1; word-break: break-all; }
.ri-val.price { color: #f5433d; font-weight: 700; font-size: 30rpx; }
.ri-val.reason { color: #555; }
.refund-reject-row { margin-top: 12rpx; margin-bottom: 12rpx; }
.refund-action-tabs { display: flex; gap: 16rpx; margin: 24rpx 0 8rpx; }
.ra-tab {
	flex: 1; height: 80rpx; border-radius: 40rpx; display: flex; align-items: center; justify-content: center;
	font-size: 28rpx; font-weight: 600; border: 2rpx solid #eee; color: #aaa;
}
.ra-tab.active-approve { background: linear-gradient(135deg, #4CAF50, #43A047); border-color: transparent; color: #fff; }
.ra-tab.active-reject { background: linear-gradient(135deg, #f44336, #d32f2f); border-color: transparent; color: #fff; }
.refund-badge {
	font-size: 20rpx; padding: 4rpx 12rpx; border-radius: 20rpx;
	background: #fff3e0; color: #f57c00;
}
.refund-badge.refund-done { background: #e8f5e9; color: #388e3c; }
.refund-badge.refund-reject { background: #fce4ec; color: #c62828; }
.form-label { font-size: 26rpx; color: #555; display: block; margin-bottom: 10rpx; }
.form-textarea {
	width: 100%; height: 130rpx; background: #f7f8fa;
	border-radius: 12rpx; padding: 16rpx 20rpx;
	font-size: 26rpx; color: #222; box-sizing: border-box; border: 1rpx solid #eee;
}
.dialog-btns { display: flex; gap: 20rpx; margin-top: 28rpx; }
.d-btn { flex: 1; height: 88rpx; border-radius: 44rpx; display: flex; align-items: center; justify-content: center; font-size: 28rpx; font-weight: 600; }
.d-btn.cancel { background: #f5f5f5; color: #aaa; }
.d-btn.confirm { background: linear-gradient(135deg, #4CAF50, #43A047); color: #fff; }
</style>

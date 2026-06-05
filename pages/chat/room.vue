<template>
	<view class="chat-room">
		<!-- 顶部导航 -->
		<view class="chat-header">
			<view class="back-btn" @click="goBack">
				<text class="back-icon">‹</text>
			</view>
			<view class="header-info">
				<text class="peer-name">{{ peerName }}</text>
				<text class="peer-status" v-if="online">在线</text>
			</view>
		</view>

	<!-- 消息列表 -->
	<scroll-view
		class="message-list"
		scroll-y
		:scroll-top="scrollTop"
		scroll-with-animation
		@scrolltoupper="loadMore"
	>
			<view class="load-more" v-if="hasMore" @click="loadMore">
				<text>加载更多</text>
			</view>
			<view v-for="(msg, idx) in messages" :key="msg.id || idx">
				<!-- 时间分割线 -->
				<view class="time-divider" v-if="shouldShowTime(idx)">
					<text>{{ formatTime(msg.createdAt) }}</text>
				</view>

				<!-- 对方消息：头像在左，气泡在右 -->
				<view class="msg-row peer-row" v-if="!msg.isMine">
					<view class="msg-avatar-wrap">
						<image v-if="peerLocalAvatar" class="msg-avatar" :src="peerLocalAvatar" mode="aspectFill" />
						<view v-else class="msg-avatar-placeholder peer-placeholder">
							<text>{{ peerInitial }}</text>
						</view>
					</view>
					<view class="peer-content">
						<text class="msg-name">{{ peerName }}</text>
						<view class="msg-bubble peer-bubble">
							<text>{{ msg.content }}</text>
						</view>
					</view>
				</view>

				<!-- 我的消息：头像在右，气泡在左 —— DOM 顺序：头像先，内容后，配合 row-reverse -->
				<view class="msg-row my-row" v-else>
					<view class="msg-avatar-wrap">
						<image v-if="myLocalAvatar" class="msg-avatar" :src="myLocalAvatar" mode="aspectFill" />
						<view v-else class="msg-avatar-placeholder my-placeholder">
							<text>{{ myInitial }}</text>
						</view>
					</view>
					<view class="my-content">
						<view class="msg-bubble my-bubble">
							<text>{{ msg.content }}</text>
						</view>
					</view>
				</view>
			</view>
			<view class="bottom-pad" />
		</scroll-view>

	<!-- 占位：防止输入框遮住消息（键盘收起时撑开底部高度） -->
	<view class="input-placeholder" :style="'height:' + inputBarHeight + 'px'"></view>

	<!-- 输入区 -->
	<view class="input-bar" :style="'bottom:' + keyboardHeight + 'px'">
			<input
				class="msg-input"
				v-model="inputText"
				placeholder="输入消息…"
				confirm-type="send"
				@confirm="sendMessage"
				@focus="onFocus"
				@blur="onBlur"
				:adjust-position="false"
			/>
			<view class="send-btn" :class="inputText.trim() ? 'send-active' : ''" @click="sendMessage">
				<text>发送</text>
			</view>
		</view>
	</view>
</template>

<script>
	import { getImageUrl } from '@/utils/api.js'
	// 用 CommonJS require 引入 imageLoader，避免小程序 ES Module 编译问题
	var _imgLoader = null
	try { _imgLoader = require('@/utils/imageLoader.js') } catch(e) {}

	function loadImg(url) {
		if (!url) return Promise.resolve('')
		var fn = _imgLoader && (_imgLoader.loadImage || (_imgLoader.default && _imgLoader.default.loadImage))
		if (typeof fn === 'function') return fn(url).catch(function() { return '' })
		return Promise.resolve(url)
	}

	export default {
		computed: {
			peerInitial() { return (this.peerName || '?').charAt(0) },
			myInitial()   { return (this.myName   || '我').charAt(0) }
		},
		data() {
			return {
			messages: [],
			inputText: '',
			scrollTop: 99999,
			keyboardHeight: 0,
			inputBarHeight: 60,
				hasMore: false,
				online: true,
				pollTimer: null,
				myId: 0,
				myRole: 1,
				myName: '我',
				myAvatar: '',
				myLocalAvatar: '',   // imageLoader 下载后的本地路径
				peerId: 0,
				peerRole: 2,
				peerName: '',
				peerAvatar: '',
				peerLocalAvatar: '', // imageLoader 下载后的本地路径
				orderId: null
			}
		},
		onLoad(options) {
			this.peerId   = Number(options.toId   || 0)
			this.peerRole = Number(options.toRole || 2)
			this.peerName = decodeURIComponent(options.toName || '对方')
			this.orderId  = options.orderId ? Number(options.orderId) : null

		const role = uni.getStorageSync('userRole') || uni.getStorageSync('role') || 'user'
		this.myRole = role === 'merchant' ? 2 : role === 'rider' ? 3 : 1

		// 按角色读取对应的 storage key
		const infoKey = role === 'rider' ? 'riderInfo' : role === 'merchant' ? 'merchantInfo' : 'userInfo'
		const raw      = uni.getStorageSync(infoKey)
		const userInfo = raw ? (typeof raw === 'string' ? JSON.parse(raw) : raw) : {}
		this.myId   = Number(userInfo.id) || 0
		this.myName = userInfo.nickname || userInfo.name || '我'

		uni.getSystemInfo({ success: (info) => {
			const safeBottom = info.safeArea ? (info.screenHeight - info.safeArea.bottom) : 0
			// 输入栏实际高度 = input(40px) + 上下padding(16px) + 底部安全区
			this.inputBarHeight = 56 + safeBottom
		}})

		uni.setNavigationBarTitle({ title: this.peerName })
		const nameCache = uni.getStorageSync('chatNames') || {}
		nameCache[this.peerRole + '_' + this.peerId] = this.peerName
		uni.setStorageSync('chatNames', nameCache)

		// 加载自己头像
		if (userInfo.avatar) {
			var myUrl = this.getImgUrl(userInfo.avatar)
			loadImg(myUrl).then(function(p) { if (p) this.myLocalAvatar = p }.bind(this))
		}
			// 加载对方头像
			this.loadPeerAvatar()
			this.loadHistory()
		},
		onUnload() {
			if (this.pollTimer) clearInterval(this.pollTimer)
		},
		methods: {
			getImgUrl(path) {
				if (!path) return ''
				if (path.startsWith('wxfile') || path.startsWith('/tmp')) return path
				return getImageUrl(path)
			},
			loadPeerAvatar() {
				if (!this.peerId) return
				var self = this
				this.$api.authAPI.peerInfo(this.peerId, this.peerRole).then(function(res) {
					if (res && res.avatar) {
						var url = self.getImgUrl(res.avatar)
						loadImg(url).then(function(p) { if (p) self.peerLocalAvatar = p })
					}
					if (res && res.name && self.peerName === '对方') {
						self.peerName = res.name
					}
				}).catch(function() {})
			},
			tagMine(msgs) {
				return (msgs || []).map(function(m) {
					// 优先使用后端权威标记的 isMine；回退到前端对比（兼容乐观更新的临时消息）
					var isMine = (typeof m.isMine === 'boolean')
						? m.isMine
						: (Number(m.senderId) === this.myId && Number(m.senderRole) === this.myRole)
					return Object.assign({}, m, { isMine: isMine })
				}.bind(this))
			},
			loadHistory() {
				var self = this
				this.$api.messageAPI.history({
					toId: this.peerId, toRole: this.peerRole, myRole: this.myRole
				}).then(function(res) {
					self.messages = self.tagMine(res)
					self.$nextTick(function() { self.scrollToBottom() })
					self.startPolling()
				}).catch(function(e) {
					console.error('加载消息失败', e)
				})
			},
			startPolling() {
				if (this.pollTimer) clearInterval(this.pollTimer)
				var self = this
				this.pollTimer = setInterval(function() {
					self.$api.messageAPI.history({
						toId: self.peerId, toRole: self.peerRole, myRole: self.myRole
					}).then(function(res) {
						var tagged = self.tagMine(res)
						if (tagged.length > self.messages.length) {
							self.messages = tagged
							self.$nextTick(function() { self.scrollToBottom() })
						}
					}).catch(function() {})
				}, 3000)
			},
			sendMessage() {
				var text = this.inputText.trim()
				if (!text) return
				this.inputText = ''
				var optimistic = {
					id: '_tmp_' + Date.now(), isMine: true,
					senderId: this.myId, senderRole: this.myRole,
					receiverId: this.peerId, receiverRole: this.peerRole,
					content: text, createdAt: new Date().toISOString()
				}
				this.messages.push(optimistic)
				var self = this
				this.$nextTick(function() { self.scrollToBottom() })
				this.$api.messageAPI.send({
					senderRole: this.myRole,
					receiverId: this.peerId,
					receiverRole: this.peerRole,
					content: text,
					orderId: this.orderId
				}).catch(function() {
					uni.showToast({ title: '发送失败', icon: 'none' })
				})
			},
			scrollToBottom() {
				this.scrollTop = 0
				var self = this
				this.$nextTick(function() { self.scrollTop = 999999 })
			},
			shouldShowTime(idx) {
				if (idx === 0) return true
				var cur  = new Date(this.messages[idx].createdAt).getTime()
				var prev = new Date(this.messages[idx - 1].createdAt).getTime()
				return (cur - prev) > 5 * 60 * 1000
			},
			formatTime(t) {
				if (!t) return ''
				var d   = new Date(t)
				var now = new Date()
				var pad = function(n) { return String(n).padStart(2, '0') }
				if (d.toDateString() === now.toDateString())
					return pad(d.getHours()) + ':' + pad(d.getMinutes())
				return (d.getMonth()+1) + '月' + d.getDate() + '日 ' + pad(d.getHours()) + ':' + pad(d.getMinutes())
			},
			goBack()      { uni.navigateBack() },
			loadMore()    {},
			onFocus(e)    { this.keyboardHeight = e.detail.height || 0 },
			onBlur()      { this.keyboardHeight = 0 }
		}
	}
</script>

<style lang="scss" scoped>
.chat-room {
	display: flex; flex-direction: column;
	height: 100vh; background: #f0f2f5; overflow: hidden;
}
.chat-header {
	flex-shrink: 0;
	display: flex; align-items: center; height: 88rpx;
	background: #fff; padding: 0 24rpx;
	border-bottom: 1rpx solid #f0f0f0;
}
.back-btn { padding: 16rpx 16rpx 16rpx 0; }
.back-icon { font-size: 52rpx; color: #333; line-height: 1; }
.header-info { flex: 1; display: flex; flex-direction: column; }
.peer-name { font-size: 32rpx; font-weight: 600; color: #1a1a1a; }
.peer-status { font-size: 22rpx; color: #4CAF50; margin-top: 4rpx; }

/* flex:1 让消息区自动填满除 header 和 input 占位之外的全部空间 */
.message-list { flex: 1; overflow: hidden; padding: 16rpx; box-sizing: border-box; }
.input-placeholder { flex-shrink: 0; }

.time-divider {
	text-align: center; margin: 20rpx 0;
	text { font-size: 22rpx; color: #bbb; background: rgba(0,0,0,0.06); padding: 6rpx 20rpx; border-radius: 20rpx; }
}

.msg-row {
	display: flex; align-items: flex-start;
	margin-bottom: 28rpx; gap: 16rpx;
}
/* 对方：头像→内容，从左往右 */
.peer-row { flex-direction: row; }
/* 我的：DOM 顺序是 [头像, 内容]，row-reverse 让头像贴右边，内容在头像左侧 */
.my-row   { flex-direction: row-reverse; }

.msg-avatar-wrap { flex-shrink: 0; }
.msg-avatar { width: 72rpx; height: 72rpx; border-radius: 36rpx; display: block; }
.msg-avatar-placeholder {
	width: 72rpx; height: 72rpx; border-radius: 36rpx;
	display: flex; align-items: center; justify-content: center;
	text { font-size: 28rpx; font-weight: 700; color: #fff; }
}
.peer-placeholder { background: linear-gradient(135deg, #4CAF50, #43A047); }
.my-placeholder   { background: linear-gradient(135deg, #FF6B35, #f44336); }

.peer-content { display: flex; flex-direction: column; align-items: flex-start; max-width: 65vw; }
.my-content   { display: flex; flex-direction: column; align-items: flex-end;   max-width: 65vw; }

.msg-name { font-size: 22rpx; color: #999; margin-bottom: 8rpx; padding: 0 4rpx; }

.msg-bubble {
	padding: 22rpx 28rpx;
	border-radius: 24rpx; font-size: 28rpx; line-height: 1.6; word-break: break-word;
}
.peer-bubble {
	background: #fff; color: #222;
	border-top-left-radius: 4rpx;
	box-shadow: 0 2rpx 8rpx rgba(0,0,0,0.06);
}
.my-bubble {
	background: #4CAF50; color: #fff;
	border-top-right-radius: 4rpx;
	box-shadow: 0 2rpx 12rpx rgba(76,175,80,0.3);
}

.bottom-pad { height: 0; }

.input-bar {
	position: fixed; left: 0; right: 0; bottom: 0;
	background: #fff; display: flex; align-items: center; gap: 16rpx;
	padding: 16rpx 24rpx;
	padding-bottom: calc(16rpx + env(safe-area-inset-bottom));
	border-top: 1rpx solid #f0f0f0;
	box-shadow: 0 -2rpx 12rpx rgba(0,0,0,0.06);
}
.msg-input {
	flex: 1; height: 80rpx; background: #f7f8fa;
	border-radius: 40rpx; padding: 0 28rpx;
	font-size: 28rpx; color: #333; border: 1rpx solid #eee;
}
.send-btn {
	height: 80rpx; min-width: 120rpx; border-radius: 40rpx;
	display: flex; align-items: center; justify-content: center;
	background: #e0e0e0;
	text { font-size: 28rpx; color: #aaa; font-weight: 600; padding: 0 24rpx; }
}
.send-btn.send-active {
	background: linear-gradient(135deg, #4CAF50, #43A047);
	box-shadow: 0 4rpx 12rpx rgba(76,175,80,0.35);
	text { color: #fff; }
}
.load-more { text-align: center; padding: 20rpx; font-size: 26rpx; color: #bbb; }
</style>

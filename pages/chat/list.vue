<template>
	<view class="chat-list-page">
		<view class="page-header">
			<text class="page-title">消息</text>
			<view class="unread-total" v-if="totalUnread > 0">
				<text>{{ totalUnread > 99 ? '99+' : totalUnread }}</text>
			</view>
		</view>

		<view v-if="loading" class="status-box">
			<text>加载中…</text>
		</view>

		<view v-else-if="conversations.length === 0" class="status-box">
			<text class="empty-icon">💬</text>
			<text class="empty-text">暂无消息</text>
		</view>

		<scroll-view v-else scroll-y class="conv-list">
			<view
				class="conv-item"
				v-for="(conv, i) in conversations"
				:key="i"
				@click="goChat(conv)"
			>
			<view class="conv-avatar-wrap">
				<image v-if="conv.localAvatar" class="conv-avatar-img" :src="conv.localAvatar" mode="aspectFill" />
				<view v-else class="conv-avatar-placeholder">
					<text class="conv-initial">{{ conv.peerName.charAt(0) }}</text>
				</view>
				<view class="unread-dot" v-if="conv.unread > 0">
					<text>{{ conv.unread > 99 ? '99+' : conv.unread }}</text>
				</view>
			</view>
				<view class="conv-info">
					<view class="conv-top">
						<text class="conv-name">{{ conv.peerName }}</text>
						<text class="conv-time">{{ formatTime(conv.createdAt) }}</text>
					</view>
					<text class="conv-last" :class="conv.unread > 0 ? 'unread' : ''">
						{{ conv.lastContent }}
					</text>
				</view>
			</view>
		</scroll-view>
	</view>
</template>

<script>
	import { getImageUrl } from '@/utils/api.js'
	var _imgLoader = null
	try { _imgLoader = require('@/utils/imageLoader.js') } catch(e) {}
	function loadImg(url) {
		if (!url) return Promise.resolve('')
		var fn = _imgLoader && (_imgLoader.loadImage || (_imgLoader.default && _imgLoader.default.loadImage))
		if (typeof fn === 'function') return fn(url).catch(() => '')
		return Promise.resolve(url)
	}

	export default {
		data() {
			return {
				loading: true,
				conversations: [],
				myRole: 2
			}
		},
		computed: {
			totalUnread() {
				return this.conversations.reduce((s, c) => s + (c.unread || 0), 0)
			}
		},
		onLoad() {
			const role  = uni.getStorageSync('userRole') || uni.getStorageSync('role') || 'user'
			this.myRole = role === 'merchant' ? 2 : role === 'rider' ? 3 : 1
		},
		onShow() {
			this.loadConversations()
			// 仅用户端才有 TabBar 角标（骑手/商家是独立页面，调用会报错）
			const role = uni.getStorageSync('userRole') || 'user'
			if (role === 'user') {
				uni.removeTabBarBadge({ index: 3 })
			}
		},
		methods: {
			async loadConversations() {
				this.loading = true
				try {
					const res = await this.$api.messageAPI.conversations(this.myRole)
					const raw = res || []
					const nameCache = uni.getStorageSync('chatNames') || {}
					this.conversations = raw.map(item => ({
						peerId:      item.peerId,
						peerRole:    item.peerRole,
						peerName:    nameCache[`${item.peerRole}_${item.peerId}`] || item.peerName || '对方',
						lastContent: item.lastContent || '',
						createdAt:   item.createdAt,
						unread:      item.unread || 0,
						localAvatar: ''   // 异步加载后填入
					}))
					// 异步并发拉取每个对方头像
					this.conversations.forEach((conv, idx) => {
						this.$api.authAPI.peerInfo(conv.peerId, conv.peerRole)
							.then(info => {
								if (info && info.avatar) {
									const url = getImageUrl(info.avatar) || info.avatar
									loadImg(url).then(local => {
										if (local) this.$set(this.conversations[idx], 'localAvatar', local)
									})
								}
								// 补全名字（后端可能有更准确的名字）
								if (info && info.name && conv.peerName === '对方') {
									this.$set(this.conversations[idx], 'peerName', info.name)
								}
							})
							.catch(() => {})
					})
				} catch (e) {
					console.error('加载会话失败', e)
				} finally {
					this.loading = false
				}
			},
			goChat(conv) {
				conv.unread = 0
				uni.navigateTo({
					url: `/pages/chat/room?toId=${conv.peerId}&toRole=${conv.peerRole}&toName=${encodeURIComponent(conv.peerName)}`
				})
			},
			formatTime(t) {
				if (!t) return ''
				const d   = new Date(t)
				const now = new Date()
				const pad = n => String(n).padStart(2, '0')
				if (d.toDateString() === now.toDateString())
					return `${pad(d.getHours())}:${pad(d.getMinutes())}`
				return `${d.getMonth()+1}-${d.getDate()}`
			}
		}
	}
</script>

<style lang="scss" scoped>
.chat-list-page { min-height: 100vh; background: #f4f6f9; }

.page-header {
	display: flex; align-items: center; padding: 28rpx 32rpx 16rpx;
	background: #fff; border-bottom: 1rpx solid #f0f0f0;
}
.page-title { font-size: 36rpx; font-weight: 700; color: #1a1a1a; flex: 1; }
.unread-total {
	background: #f5433d; min-width: 44rpx; height: 44rpx; border-radius: 22rpx;
	display: flex; align-items: center; justify-content: center; padding: 0 12rpx;
	text { font-size: 22rpx; color: #fff; font-weight: 700; }
}

.status-box {
	display: flex; flex-direction: column; align-items: center;
	justify-content: center; padding-top: 200rpx; gap: 20rpx;
}
.empty-icon { font-size: 80rpx; }
.empty-text { font-size: 28rpx; color: #bbb; }

.conv-list { height: calc(100vh - 120rpx); }

.conv-item {
	display: flex; align-items: center; gap: 24rpx;
	padding: 28rpx 32rpx; background: #fff;
	border-bottom: 1rpx solid #f5f5f5;
	&:active { background: #f9f9f9; }
}

.conv-avatar-wrap { position: relative; flex-shrink: 0; }
.conv-avatar-img {
	width: 96rpx; height: 96rpx; border-radius: 48rpx; display: block;
}
.conv-avatar-placeholder {
	width: 96rpx; height: 96rpx; border-radius: 48rpx;
	background: linear-gradient(135deg, #4CAF50, #43A047);
	display: flex; align-items: center; justify-content: center;
}
.conv-initial { font-size: 36rpx; color: #fff; font-weight: 700; }

.unread-dot {
	position: absolute; top: -6rpx; right: -6rpx;
	background: #f5433d; border-radius: 22rpx; min-width: 38rpx; height: 38rpx;
	display: flex; align-items: center; justify-content: center;
	border: 2rpx solid #fff;
	text { font-size: 20rpx; color: #fff; font-weight: 700; padding: 0 8rpx; }
}

.conv-info { flex: 1; min-width: 0; }
.conv-top { display: flex; align-items: center; margin-bottom: 8rpx; }
.conv-name { font-size: 30rpx; font-weight: 600; color: #222; flex: 1; }
.conv-time { font-size: 22rpx; color: #bbb; flex-shrink: 0; }
.conv-last {
	font-size: 26rpx; color: #999; display: block;
	overflow: hidden; text-overflow: ellipsis; white-space: nowrap;
	&.unread { color: #333; font-weight: 500; }
}
</style>

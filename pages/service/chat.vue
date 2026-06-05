<template>
	<view class="chat-page">
		<!-- 聊天记录 -->
	<scroll-view class="message-list" scroll-y :scroll-top="scrollTop" scroll-with-animation :style="'height:' + chatHeight + 'px'">
		<view class="message-item" v-for="(msg, index) in messages" :key="index">
				<!-- 系统消息 -->
				<view class="system-message" v-if="msg.type === 'system'">
					<text>{{ msg.content }}</text>
				</view>

			<!-- 客服消息 -->
			<view class="service-message" v-else-if="msg.type === 'service'">
				<view class="avatar service-avatar">
					<text class="service-avatar-ico">🤖</text>
				</view>
				<view class="message-content">
					<text class="sender-name">客服小助手</text>
				<view :class="['message-bubble service-bubble', msg.thinking ? 'thinking-bubble' : '']">
					<text>{{ msg.content }}</text>
				</view>
					<text class="message-time">{{ msg.time }}</text>
				</view>
			</view>

			<!-- 用户消息（头像放 DOM 第一位，row-reverse 后显示在最右） -->
			<view class="user-message" v-else>
				<view class="avatar user-avatar">
					<image v-if="userAvatar" :src="userAvatar" class="avatar-img" mode="aspectFill" />
					<text v-else class="user-avatar-txt">{{ userInitial }}</text>
				</view>
				<view class="message-content">
					<view class="message-bubble user-bubble">
						<text>{{ msg.content }}</text>
					</view>
					<text class="message-time" style="text-align:right">{{ msg.time }}</text>
				</view>
			</view>
			</view>
		</scroll-view>

		<!-- 快捷回复 -->
		<view class="quick-reply" v-if="showQuickReply">
			<view class="quick-item" v-for="(item, index) in quickReplies" :key="index" @click="sendQuickReply(item)">
				<text>{{ item }}</text>
			</view>
		</view>

		<!-- 输入栏 -->
		<view class="input-bar">
			<view class="input-wrapper">
				<input 
					class="message-input" 
					v-model="inputText"
					placeholder="请输入消息..."
					confirm-type="send"
					@confirm="sendMessage"
					@focus="onFocus"
					@blur="onBlur"
				/>
			</view>
			<view class="tool-btns">
				<view class="tool-btn" @click="chooseImage">
					<text>📷</text>
				</view>
				<view class="send-btn" :class="{active: inputText}" @click="sendMessage">
					<text>发送</text>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	import { post as apiPost } from '@/utils/api.js'
	export default {
		data() {
			return {
				userAvatar: '',
				userName: '',
				messages: [
					{
						type: 'system',
					content: '欢迎来到社区生鲜客服中心（AI 智能客服）',
						time: '10:00'
					},
					{
						type: 'service',
						content: '您好！我是您的AI小助手🤖，可以帮您查询商品、了解配送政策或推荐食材，请问有什么需要帮助的吗？',
						time: '10:00'
					}
				],
				inputText: '',
				scrollTop: 0,
				chatHeight: 0,
				showQuickReply: true,
				aiLoading: false,
				quickReplies: [
					'有哪些新鲜蔬菜？',
					'配送多长时间？',
					'如何申请退款？',
					'推荐今日特价商品'
				]
			}
		},
		onLoad() {
			const info = uni.getSystemInfoSync()
			// windowHeight 已排除导航栏，只需减去底部输入栏高度
			// 输入栏约 55px + safe area bottom（部分机型有底部横条）
			const safeBottom = (info.safeAreaInsets && info.safeAreaInsets.bottom) || 0
			this.chatHeight = info.windowHeight - 55 - safeBottom
		},
		onShow() {
			try {
				const info = uni.getStorageSync('userInfo')
				if (info) {
					const u = typeof info === 'string' ? JSON.parse(info) : info
					this.userName = u.nickname || u.name || ''
					const avatar = u.avatar || ''
					this.userAvatar = avatar ? this.$api.getImageUrl(avatar) : ''
				}
			} catch (e) {}
		},
		computed: {
			userInitial() {
				return this.userName ? this.userName.charAt(0) : '我'
			}
		},
		methods: {
		// 发送消息
		async sendMessage() {
			const text = this.inputText.trim()
			if (!text || this.aiLoading) return
			// 添加用户消息
			const userMsg = { type: 'user', content: text, time: this.formatTime() }
			this.messages.push(userMsg)
			this.inputText = ''
			this.showQuickReply = false
			this.scrollToBottom()
			// 调用 AI 接口
			await this.callAiChat(text)
		},
		// 调用 AI 客服
		async callAiChat(userText) {
			this.aiLoading = true
			// 加入"正在思考"占位消息
			const thinkingMsg = { type: 'service', content: '正在思考中…', time: this.formatTime(), thinking: true }
			this.messages.push(thinkingMsg)
			this.scrollToBottom()
			try {
				// 取最近 10 条对话构建上下文（排除 system/thinking）
				const history = this.messages
					.filter(m => (m.type === 'user' || m.type === 'service') && !m.thinking)
					.slice(-10)
					.map(m => ({ role: m.type === 'user' ? 'user' : 'assistant', content: m.content }))
				const reply = await apiPost('/api/ai/chat', { messages: history })
				// 替换占位消息
				const idx = this.messages.indexOf(thinkingMsg)
				if (idx !== -1) this.messages.splice(idx, 1, { type: 'service', content: reply, time: this.formatTime() })
			} catch (e) {
				const idx = this.messages.indexOf(thinkingMsg)
				if (idx !== -1) this.messages.splice(idx, 1, { type: 'service', content: '抱歉，AI服务暂时不可用，请稍后再试 😥', time: this.formatTime() })
			} finally {
				this.aiLoading = false
				this.scrollToBottom()
			}
		},
		// 发送快捷回答
		sendQuickReply(text) {
			this.inputText = text
			this.sendMessage()
		},
			// 选择图片
			chooseImage() {
				uni.chooseImage({
					count: 1,
					sizeType: ['compressed'],
					sourceType: ['album', 'camera'],
					success: (res) => {
						const msg = {
							type: 'user',
							content: '[图片]',
							image: res.tempFilePaths[0],
							time: this.formatTime()
						}
						this.messages.push(msg)
						this.scrollToBottom()

						// 模拟客服回复
						setTimeout(() => {
							const reply = {
								type: 'service',
								content: '收到您的图片，客服正在为您处理中...',
								time: this.formatTime()
							}
							this.messages.push(reply)
							this.scrollToBottom()
						}, 1000)
					}
				})
			},
			// 格式化时间
			formatTime() {
				const now = new Date()
				const hours = String(now.getHours()).padStart(2, '0')
				const minutes = String(now.getMinutes()).padStart(2, '0')
				return `${hours}:${minutes}`
			},
			// 滚动到底部
			scrollToBottom() {
				this.$nextTick(() => {
					this.scrollTop = 999999
				})
			},
			// 输入框获得焦点
			onFocus() {
				this.showQuickReply = false
				this.scrollToBottom()
			},
			// 输入框失去焦点
			onBlur() {
				// 可以根据需要决定是否显示快捷回复
			}
		}
	}
</script>

<style lang="scss" scoped>
	.chat-page {
		height: 100vh;
		display: flex;
		flex-direction: column;
		background: #F5F5F5;
	}

	/* 消息列表 - 高度由JS动态设置 */
	.message-list {
		padding: 20rpx;
	}

	.message-item {
		margin-bottom: 30rpx;
	}

	/* 系统消息 */
	.system-message {
		text-align: center;
		padding: 15rpx 0;

		text {
			background: rgba(0, 0, 0, 0.1);
			padding: 8rpx 20rpx;
			border-radius: 20rpx;
			font-size: 22rpx;
			color: #666;
		}
	}

	/* 公共头像 */
	.avatar {
		width: 80rpx;
		height: 80rpx;
		border-radius: 50%;
		flex-shrink: 0;
		display: flex;
		align-items: center;
		justify-content: center;
		overflow: hidden;
	}
	.avatar-img { width: 80rpx; height: 80rpx; border-radius: 50%; }

	/* 客服头像：绿色渐变圆 + 机器人 emoji */
	.service-avatar {
		background: linear-gradient(135deg, #43A047, #66BB6A);
	}
	.service-avatar-ico { font-size: 42rpx; }

	/* 用户头像：绿色底 + 姓名首字 */
	.user-avatar {
		background: linear-gradient(135deg, #27AE60, #1e8449);
	}
	.user-avatar-txt { font-size: 30rpx; color: #fff; font-weight: 700; }

	/* 客服消息（左对齐） */
	.service-message {
		display: flex;
		align-items: flex-start;
		gap: 16rpx;
	}
	.service-message .message-content {
		flex: 1;
		display: flex;
		flex-direction: column;
	}
	.sender-name {
		font-size: 22rpx;
		color: #aaa;
		margin-bottom: 8rpx;
	}
	.service-bubble {
		background: #fff;
		align-self: flex-start;
		box-shadow: 0 2rpx 8rpx rgba(0,0,0,0.06);
	}
	.thinking-bubble {
		color: #aaa !important;
		font-style: italic;
	}

	/* 用户消息（右对齐） */
	.user-message {
		display: flex;
		align-items: flex-start;
		gap: 16rpx;
		flex-direction: row-reverse;
	}
	.user-message .message-content {
		flex: 1;
		display: flex;
		flex-direction: column;
		align-items: flex-end;
	}
	.user-bubble {
		background: #4CAF50;
		color: #fff;
		align-self: flex-end;
	}

	/* 消息气泡 */
	.message-bubble {
		padding: 20rpx 30rpx;
		border-radius: 16rpx;
		max-width: 500rpx;
		word-wrap: break-word;
		font-size: 28rpx;
		line-height: 1.6;
	}

	.message-time {
		font-size: 20rpx;
		color: #999;
		margin-top: 10rpx;
	}

	/* 快捷回复 */
	.quick-reply {
		background: #fff;
		padding: 20rpx;
		display: flex;
		flex-wrap: wrap;
		gap: 20rpx;
		border-top: 1rpx solid #E0E0E0;
	}

	.quick-item {
		padding: 12rpx 30rpx;
		background: #F5F5F5;
		border-radius: 30rpx;
		font-size: 24rpx;
		color: #666;
	}

/* 输入栏 */
	.input-bar {
		background: #fff;
		padding: 16rpx 20rpx;
		padding-bottom: calc(16rpx + constant(safe-area-inset-bottom));
		padding-bottom: calc(16rpx + env(safe-area-inset-bottom));
		display: flex;
		align-items: center;
		gap: 20rpx;
		box-shadow: 0 -2rpx 10rpx rgba(0, 0, 0, 0.05);
		flex-shrink: 0;
	}

	.input-wrapper {
		flex: 1;
		background: #F5F5F5;
		border-radius: 40rpx;
		padding: 0 30rpx;
	}

	.message-input {
		height: 70rpx;
		font-size: 28rpx;
	}

	.tool-btns {
		display: flex;
		align-items: center;
		gap: 15rpx;
	}

	.tool-btn {
		font-size: 40rpx;
	}

	.send-btn {
		background: #E0E0E0;
		color: #999;
		padding: 12rpx 30rpx;
		border-radius: 30rpx;
		font-size: 26rpx;
		transition: all 0.3s;

		&.active {
			background: #4CAF50;
			color: #fff;
		}
	}
</style>


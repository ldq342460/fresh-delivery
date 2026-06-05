<template>
	<view class="ai-menu-page">
		<!-- 顶部介绍卡 -->
		<view class="hero-card">
			<view class="hero-icon">🤖</view>
			<view class="hero-text">
				<text class="hero-title">AI 智能食材推荐</text>
				<text class="hero-sub">告诉我你想做什么菜，我来推荐所需食材</text>
			</view>
		</view>

		<!-- 示例快捷标签 -->
		<view class="tags-section">
			<text class="tags-label">快速选择：</text>
			<scroll-view scroll-x class="tags-scroll">
				<view class="tags-row">
					<view class="tag-item" v-for="(t, i) in examples" :key="i" @click="selectExample(t)">
						<text>{{ t }}</text>
					</view>
				</view>
			</scroll-view>
		</view>

		<!-- 输入区 -->
		<view class="input-card">
			<textarea
				class="demand-input"
				v-model="demand"
				placeholder="例如：我想做红烧肉、今晚想炒几个家常菜、凉拌菜有哪些食材…"
				maxlength="200"
				:disabled="loading"
			/>
			<view class="input-footer">
				<text class="char-count">{{ demand.length }}/200</text>
				<view :class="['ask-btn', loading ? 'ask-loading' : demand ? 'ask-active' : '']" @click="recommend">
					<text>{{ loading ? 'AI 思考中...' : '✨ 推荐食材' }}</text>
				</view>
			</view>
		</view>

		<!-- AI 回复区 -->
		<view class="result-card" v-if="result || loading">
			<view class="result-header">
				<text class="result-avatar">🤖</text>
				<text class="result-title">AI 为您推荐</text>
			</view>
			<view v-if="loading" class="result-loading">
				<view class="loading-dots">
					<view class="dot" v-for="i in 3" :key="i"></view>
				</view>
				<text class="loading-text">正在分析您的需求，匹配最佳食材...</text>
			</view>
			<view v-else class="result-content">
				<text class="result-text">{{ result }}</text>
			</view>
		</view>

		<!-- 历史记录 -->
		<view class="history-section" v-if="history.length > 0">
			<view class="history-header">
				<text class="history-title">最近搜索</text>
				<text class="history-clear" @click="history = []">清空</text>
			</view>
			<view class="history-list">
				<view class="history-item" v-for="(h, i) in history.slice(0, 3)" :key="i" @click="selectHistory(h)">
					<text class="history-icon">🕐</text>
					<text class="history-text">{{ h.demand }}</text>
				</view>
			</view>
		</view>

		<!-- 底部提示 -->
		<view class="footer-tip">
			<text>推荐结果仅供参考，实际库存以商品页为准</text>
		</view>
	</view>
</template>

<script>
	import { post as apiPost } from '@/utils/api.js'
	export default {
		data() {
			return {
				demand: '',
				loading: false,
				result: '',
				history: [],
				examples: [
					'红烧肉',
					'清炒蔬菜',
					'鱼香肉丝',
					'麻婆豆腐',
					'番茄炒蛋',
					'蒜蓉炒虾',
					'凉拌黄瓜',
					'土豆炖鸡'
				]
			}
		},
		methods: {
			selectExample(text) {
				this.demand = text
				this.recommend()
			},
			selectHistory(h) {
				this.demand = h.demand
				this.result = h.result
			},
			async recommend() {
				const text = this.demand.trim()
				if (!text || this.loading) return
				this.loading = true
				this.result = ''
				try {
					const reply = await apiPost('/api/ai/menu-recommend', { demand: text })
					this.result = reply
					// 加入历史记录（去重）
					this.history = [
						{ demand: text, result: reply },
						...this.history.filter(h => h.demand !== text)
					].slice(0, 5)
				} catch (e) {
					this.result = '😥 AI 服务暂时不可用，请稍后再试'
				} finally {
					this.loading = false
				}
			}
		}
	}
</script>

<style scoped>
.ai-menu-page {
	background: #f4f6f9;
	min-height: 100vh;
	padding-bottom: 60rpx;
}

/* 顶部英雄卡 */
.hero-card {
	background: linear-gradient(135deg, #667eea, #764ba2);
	padding: 40rpx 32rpx 48rpx;
	display: flex;
	align-items: center;
	gap: 24rpx;
}
.hero-icon { font-size: 72rpx; }
.hero-text { display: flex; flex-direction: column; gap: 8rpx; }
.hero-title { font-size: 36rpx; font-weight: 800; color: #fff; }
.hero-sub { font-size: 24rpx; color: rgba(255,255,255,0.85); }

/* 示例标签 */
.tags-section {
	background: #fff;
	padding: 20rpx 24rpx 16rpx;
	margin-top: -16rpx;
	border-radius: 24rpx 24rpx 0 0;
}
.tags-label { font-size: 24rpx; color: #aaa; display: block; margin-bottom: 14rpx; }
.tags-scroll { width: 100%; }
.tags-row { display: flex; flex-direction: row; gap: 16rpx; white-space: nowrap; padding-bottom: 4rpx; }
.tag-item {
	display: inline-flex; align-items: center;
	background: #f0edff; color: #764ba2;
	padding: 10rpx 24rpx; border-radius: 30rpx;
	font-size: 26rpx; font-weight: 600;
	flex-shrink: 0;
}

/* 输入区 */
.input-card {
	background: #fff;
	margin: 20rpx 24rpx 0;
	border-radius: 20rpx;
	padding: 24rpx;
	box-shadow: 0 4rpx 16rpx rgba(0,0,0,0.05);
}
.demand-input {
	width: 100%;
	height: 180rpx;
	font-size: 28rpx;
	color: #222;
	line-height: 1.7;
	background: #f8f9fb;
	border-radius: 14rpx;
	padding: 20rpx 24rpx;
	box-sizing: border-box;
	border: 1rpx solid #ececec;
}
.input-footer {
	display: flex;
	align-items: center;
	justify-content: space-between;
	margin-top: 16rpx;
}
.char-count { font-size: 22rpx; color: #ccc; }
.ask-btn {
	padding: 16rpx 40rpx;
	border-radius: 40rpx;
	font-size: 28rpx;
	font-weight: 700;
	background: #e0e0e0;
	color: #bbb;
}
.ask-active {
	background: linear-gradient(135deg, #667eea, #764ba2);
	color: #fff;
	box-shadow: 0 6rpx 20rpx rgba(102,126,234,0.4);
}
.ask-loading {
	background: #b0a8e0;
	color: #fff;
}

/* 结果区 */
.result-card {
	background: #fff;
	margin: 20rpx 24rpx 0;
	border-radius: 20rpx;
	padding: 28rpx;
	box-shadow: 0 4rpx 16rpx rgba(0,0,0,0.05);
}
.result-header {
	display: flex;
	align-items: center;
	gap: 14rpx;
	margin-bottom: 20rpx;
	padding-bottom: 16rpx;
	border-bottom: 1rpx solid #f5f5f5;
}
.result-avatar { font-size: 40rpx; }
.result-title { font-size: 28rpx; font-weight: 700; color: #764ba2; }

/* 加载动画 */
.result-loading { display: flex; flex-direction: column; align-items: center; gap: 20rpx; padding: 24rpx 0; }
.loading-dots { display: flex; gap: 12rpx; }
.dot {
	width: 16rpx; height: 16rpx; border-radius: 50%;
	background: #764ba2; opacity: 0.3;
	animation: dotFade 1.2s ease-in-out infinite;
}
.dot:nth-child(2) { animation-delay: 0.2s; }
.dot:nth-child(3) { animation-delay: 0.4s; }
@keyframes dotFade {
	0%, 80%, 100% { opacity: 0.3; transform: scale(0.8); }
	40% { opacity: 1; transform: scale(1.2); }
}
.loading-text { font-size: 24rpx; color: #aaa; }

.result-text {
	font-size: 28rpx;
	color: #333;
	line-height: 1.8;
	white-space: pre-wrap;
}

/* 历史记录 */
.history-section {
	background: #fff;
	margin: 20rpx 24rpx 0;
	border-radius: 20rpx;
	padding: 24rpx;
}
.history-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16rpx; }
.history-title { font-size: 26rpx; font-weight: 700; color: #333; }
.history-clear { font-size: 24rpx; color: #aaa; }
.history-list { display: flex; flex-direction: column; gap: 16rpx; }
.history-item { display: flex; align-items: center; gap: 14rpx; padding: 16rpx 0; border-bottom: 1rpx solid #f5f5f5; }
.history-icon { font-size: 28rpx; }
.history-text { font-size: 26rpx; color: #555; flex: 1; }

/* 底部提示 */
.footer-tip {
	text-align: center;
	padding: 30rpx;
	font-size: 22rpx;
	color: #ccc;
}
</style>

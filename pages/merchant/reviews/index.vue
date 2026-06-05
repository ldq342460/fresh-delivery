<template>
	<view class="review-manage">
		<!-- 筛选栏 -->
		<view class="filter-bar">
			<view
				v-for="(tab, i) in tabs" :key="i"
				:class="['filter-tab', currentTab === i ? 'active' : '']"
				@click="switchTab(i)"
			>
				<text>{{ tab.label }}</text>
			</view>
		</view>

		<scroll-view scroll-y class="review-list" @scrolltolower="loadMore">
			<view v-if="loading && reviews.length === 0" class="loading-box">
				<text>加载中…</text>
			</view>
			<view v-else-if="reviews.length === 0" class="empty-box">
				<text class="empty-icon">📝</text>
				<text class="empty-text">暂无评价</text>
			</view>

			<view v-for="item in reviews" :key="item.id" class="review-card">
				<!-- 头部：用户 + 时间 + 星级 -->
				<view class="review-header">
					<view class="user-info">
						<view class="user-avatar">
							<text>{{ item.isAnonymous ? '匿' : '用' }}</text>
						</view>
						<view>
							<text class="user-name">{{ item.nickname || (item.isAnonymous ? '匿名用户' : ('用户' + item.userId)) }}</text>
							<text class="review-time">{{ formatTime(item.createdAt) }}</text>
						</view>
					</view>
					<view class="stars-row">
						<text v-for="n in [1,2,3,4,5]" :key="n" class="star" :class="n <= item.rating ? 'filled' : ''">★</text>
					</view>
				</view>

				<!-- 评价内容 -->
				<text class="review-content" v-if="item.content">{{ item.content }}</text>
				<text class="review-content empty-content" v-else>（未填写评价内容）</text>

				<!-- 评价图片 -->
				<view class="review-imgs" v-if="item.images && parseImages(item.images).length > 0">
					<image
						v-for="(img, idx) in parseImages(item.images)" :key="idx"
						class="review-img" :src="getImgUrl(img)" mode="aspectFill"
						@click="previewImg(parseImages(item.images), idx)"
					/>
				</view>

				<!-- 标签 -->
				<view class="tag-list" v-if="item.tags">
					<text v-for="tag in item.tags.split(',')" :key="tag" class="review-tag">{{ tag }}</text>
				</view>

				<!-- 追评 -->
				<view class="append-block" v-if="item.appendContent || parseImages(item.appendImages).length > 0">
					<text class="append-label">买家追评</text>
					<text class="append-text" v-if="item.appendContent">{{ item.appendContent }}</text>
					<view class="append-imgs" v-if="parseImages(item.appendImages).length > 0">
						<image
							v-for="(img, idx) in parseImages(item.appendImages)" :key="idx"
							class="append-img-thumb" :src="getImgUrl(img)" mode="aspectFill"
							@click="previewImg(parseImages(item.appendImages), idx)"
						/>
					</view>
					<text class="append-time">{{ formatTime(item.appendAt) }}</text>
				</view>

				<!-- 商家回复 -->
				<view class="reply-block" v-if="item.reply">
					<text class="reply-label">商家回复</text>
					<text class="reply-text">{{ item.reply }}</text>
				</view>
				<view class="reply-action" v-else>
					<view class="reply-btn" @click="openReply(item)">
						<text>💬 回复</text>
					</view>
				</view>
			</view>
		</scroll-view>

	<!-- 回复弹窗 -->
	<view class="reply-mask" v-if="replyVisible" @click.self="replyVisible = false">
		<view class="reply-panel">
			<text class="panel-title">回复评价</text>
			<!-- 原评价预览 -->
			<view class="origin-preview" v-if="currentReview">
				<text class="origin-stars">{{ '★'.repeat(currentReview.rating || 1) }}{{ '☆'.repeat(5 - (currentReview.rating || 1)) }}</text>
				<text class="origin-text">{{ currentReview.content || '（未填写评价内容）' }}</text>
			</view>
			<!-- AI 建议按钮 -->
			<view :class="['ai-suggest-btn', aiSuggestLoading ? 'ai-loading' : '']" @click="aiGetSuggestion">
				<text>{{ aiSuggestLoading ? '🤖 生成中...' : '🤖 AI差评回复建议' }}</text>
			</view>
			<textarea
				class="reply-input"
				v-model="replyText"
				placeholder="输入回复内容…"
				maxlength="200"
				auto-focus
			/>
			<text class="char-count">{{ replyText.length }}/200</text>
			<view class="panel-btns">
				<view class="panel-btn cancel" @click="replyVisible = false"><text>取消</text></view>
				<view class="panel-btn confirm" @click="submitReply"><text>发布回复</text></view>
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
				tabs: [
					{ label: '全部', rating: 0 },
					{ label: '好评 5★', rating: 5 },
					{ label: '中评 3-4★', rating: 3 },
					{ label: '差评 1-2★', rating: 1 }
				],
				currentTab: 0,
				reviews: [],
				loading: false,
				page: 1,
				hasMore: true,
				replyVisible: false,
				replyText: '',
				currentReview: null,
				aiSuggestLoading: false
			}
		},
		onLoad() {
			this.loadReviews()
		},
		methods: {
			async loadReviews(reset = true) {
				if (reset) { this.page = 1; this.reviews = []; this.hasMore = true }
				if (!this.hasMore) return
				this.loading = true
				try {
					const res = await this.$api.reviewAPI.merchantList({
						page: this.page,
						size: 15,
						rating: this.tabs[this.currentTab].rating
					})
					const records = (res && res.records) ? res.records : (Array.isArray(res) ? res : [])
					if (records.length < 15) this.hasMore = false
					this.reviews = reset ? records : [...this.reviews, ...records]
					this.page++
				} catch (e) {
					console.error('加载评价失败', e)
				} finally {
					this.loading = false
				}
			},
			switchTab(i) {
				this.currentTab = i
				this.loadReviews()
			},
			loadMore() {
				if (!this.loading && this.hasMore) this.loadReviews(false)
			},
			openReply(item) {
				this.currentReview = item
				this.replyText = ''
				this.replyVisible = true
			},
			async aiGetSuggestion() {
			if (this.aiSuggestLoading || !this.currentReview) return
			this.aiSuggestLoading = true
			try {
				const suggestion = await apiPost('/api/ai/reply-suggestion', {
					content: this.currentReview.content || '',
					rating: this.currentReview.rating || 1
				})
				this.replyText = suggestion.trim()
				uni.showToast({ title: 'AI建议已填入', icon: 'success' })
			} catch (e) {
				uni.showToast({ title: 'AI生成失败，请稍后重试', icon: 'none' })
			} finally {
				this.aiSuggestLoading = false
			}
		},
		async submitReply() {
				if (!this.replyText.trim()) return uni.showToast({ title: '请输入回复内容', icon: 'none' })
				try {
					await this.$api.reviewAPI.reply(this.currentReview.id, { reply: this.replyText.trim() })
					this.currentReview.reply = this.replyText.trim()
					uni.showToast({ title: '回复成功', icon: 'success' })
					this.replyVisible = false
				} catch (e) {
					uni.showToast({ title: '回复失败', icon: 'none' })
				}
			},
			parseImages(str) {
				if (!str) return []
				try { return JSON.parse(str) } catch { return str.split(',').filter(Boolean) }
			},
			getImgUrl(path) { return this.$api.getImageUrl(path) },
			previewImg(urls, current) {
				uni.previewImage({ urls: urls.map(u => this.getImgUrl(u)), current: this.getImgUrl(urls[current]) })
			},
			formatTime(t) {
				if (!t) return ''
				return String(t).substring(0, 16).replace('T', ' ')
			}
		}
	}
</script>

<style lang="scss" scoped>
.review-manage { min-height: 100vh; background: #f4f6f9; }

.filter-bar {
	display: flex; overflow-x: auto; background: #fff;
	border-bottom: 1rpx solid #f0f0f0; padding: 0 16rpx;
}
.filter-tab {
	padding: 24rpx 20rpx; font-size: 26rpx; color: #888;
	white-space: nowrap; border-bottom: 4rpx solid transparent;
	&.active { color: #4CAF50; border-bottom-color: #4CAF50; font-weight: 600; }
}

.review-list { height: calc(100vh - 100rpx); }

.loading-box, .empty-box {
	display: flex; flex-direction: column; align-items: center;
	justify-content: center; padding-top: 200rpx; gap: 20rpx;
}
.empty-icon { font-size: 80rpx; }
.empty-text { font-size: 28rpx; color: #bbb; }

.review-card {
	background: #fff; margin: 20rpx 24rpx; border-radius: 20rpx;
	padding: 28rpx; box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.05);
}
.review-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16rpx; }
.user-info { display: flex; align-items: center; gap: 16rpx; }
.user-avatar {
	width: 72rpx; height: 72rpx; border-radius: 36rpx;
	background: linear-gradient(135deg, #4CAF50, #43A047);
	display: flex; align-items: center; justify-content: center;
	text { font-size: 28rpx; color: #fff; font-weight: 700; }
}
.user-name { font-size: 28rpx; font-weight: 600; color: #222; display: block; }
.review-time { font-size: 22rpx; color: #bbb; display: block; margin-top: 4rpx; }

.stars-row { display: flex; gap: 4rpx; }
.star { font-size: 28rpx; color: #ddd; &.filled { color: #FFB300; } }

.review-content { font-size: 28rpx; color: #333; line-height: 1.6; display: block; margin-bottom: 16rpx; }
.empty-content { color: #bbb; font-style: italic; }

.review-imgs { display: flex; gap: 12rpx; flex-wrap: wrap; margin-bottom: 16rpx; }
.review-img { width: 160rpx; height: 160rpx; border-radius: 12rpx; }

.tag-list { display: flex; flex-wrap: wrap; gap: 12rpx; margin-bottom: 16rpx; }
.review-tag {
	font-size: 22rpx; color: #4CAF50; background: #e8f5e9;
	padding: 6rpx 16rpx; border-radius: 20rpx;
}

.append-block {
	background: #f9f9f9; border-radius: 12rpx; padding: 16rpx 20rpx;
	margin-bottom: 16rpx;
}
.append-label { font-size: 22rpx; color: #999; display: block; margin-bottom: 6rpx; }
.append-text { font-size: 26rpx; color: #555; display: block; }
.append-imgs { display: flex; flex-wrap: wrap; gap: 10rpx; margin: 10rpx 0; }
.append-img-thumb { width: 140rpx; height: 140rpx; border-radius: 10rpx; }
.append-time { font-size: 20rpx; color: #bbb; display: block; margin-top: 6rpx; }

.reply-block {
	background: #f0f4ff; border-radius: 12rpx; padding: 16rpx 20rpx;
	border-left: 6rpx solid #4CAF50;
}
.reply-label { font-size: 22rpx; color: #4CAF50; font-weight: 600; display: block; margin-bottom: 6rpx; }
.reply-text { font-size: 26rpx; color: #444; display: block; }

.reply-action { margin-top: 16rpx; }
.reply-btn {
	display: inline-flex; padding: 12rpx 28rpx;
	border: 1rpx solid #4CAF50; border-radius: 30rpx;
	text { font-size: 26rpx; color: #4CAF50; }
}

/* ── 回复弹窗 ── */
.reply-mask {
	position: fixed; inset: 0; background: rgba(0,0,0,0.5);
	display: flex; align-items: flex-end; z-index: 100;
}
.reply-panel {
	width: 100%; background: #fff;
	border-radius: 32rpx 32rpx 0 0;
	padding: 36rpx 30rpx;
	padding-bottom: calc(36rpx + env(safe-area-inset-bottom));
}
.panel-title { font-size: 32rpx; font-weight: 700; color: #1a1a1a; display: block; margin-bottom: 16rpx; }
.origin-preview {
	background: #f7f8fa; border-radius: 12rpx; padding: 16rpx 20rpx; margin-bottom: 16rpx;
}
.origin-stars { font-size: 22rpx; color: #FF9800; display: block; margin-bottom: 6rpx; }
.origin-text { font-size: 24rpx; color: #666; display: block; line-height: 1.5; }
.ai-suggest-btn {
	background: linear-gradient(135deg, #667eea, #764ba2);
	color: #fff; font-size: 24rpx; font-weight: 600;
	padding: 16rpx 0; border-radius: 40rpx;
	display: flex; align-items: center; justify-content: center;
	margin-bottom: 16rpx;
	text { color: #fff; }
}
.ai-suggest-btn.ai-loading { background: #b0a8e0; }
.reply-input {
	width: 100%; height: 180rpx; background: #f7f8fa;
	border-radius: 16rpx; padding: 20rpx; font-size: 28rpx;
	color: #333; box-sizing: border-box;
}
.char-count { font-size: 22rpx; color: #bbb; text-align: right; display: block; margin: 8rpx 0 20rpx; }
.panel-btns { display: flex; gap: 20rpx; }
.panel-btn {
	flex: 1; height: 88rpx; border-radius: 44rpx;
	display: flex; align-items: center; justify-content: center;
	&.cancel { background: #f5f5f5; text { color: #aaa; font-size: 28rpx; font-weight: 600; } }
	&.confirm { background: linear-gradient(135deg, #4CAF50, #43A047); text { color: #fff; font-size: 28rpx; font-weight: 600; } }
}
</style>

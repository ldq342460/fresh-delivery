<template>
	<view class="reviews-page">
		<!-- 评分概览 -->
		<view class="rating-card" v-if="reviews.length > 0">
			<view class="rating-left">
				<text class="big-score">{{ avgRating }}</text>
				<view class="star-row">
					<text v-for="i in 5" :key="i" :class="['star', i <= Math.round(Number(avgRating)) ? 'filled' : '']">★</text>
				</view>
				<text class="score-label">综合评分</text>
			</view>
			<view class="rating-right">
				<view class="bar-row" v-for="n in [5,4,3,2,1]" :key="n">
					<text class="bar-label">{{ n }}星</text>
					<view class="bar-bg">
						<view class="bar-fill" :style="'width:' + getStarPercent(n) + '%'"></view>
					</view>
					<text class="bar-count">{{ starCount[n] || 0 }}</text>
				</view>
			</view>
		</view>

		<!-- 筛选标签 -->
		<view class="filter-bar" v-if="reviews.length > 0">
			<view
				v-for="(f, idx) in filters" :key="idx"
				:class="['filter-tag', currentFilter === f.val ? 'active' : '']"
				@click="currentFilter = f.val"
			>
				<text>{{ f.label }}</text>
			</view>
		</view>

		<!-- 评价列表 -->
		<view class="list" v-if="filteredReviews.length > 0">
			<view class="review-item" v-for="(r, i) in filteredReviews" :key="r.id || i">
				<!-- 用户信息行 -->
				<view class="user-row">
				<view class="avatar">
					<image v-if="r.avatar" :src="getImgUrl(r.avatar)" class="avatar-img" mode="aspectFill" />
					<text v-else>{{ (r.nickname || '用').charAt(0) }}</text>
				</view>
					<view class="user-meta">
						<text class="user-name">{{ r.nickname || '匿名用户' }}</text>
						<view class="stars">
							<text v-for="s in 5" :key="s" :class="['s', s <= r.rating ? 'f' : '']">★</text>
						</view>
					</view>
					<text class="date">{{ formatDate(r.createdAt) }}</text>
				</view>

				<!-- 评价内容 -->
				<text class="content" v-if="r.content">{{ r.content }}</text>

				<!-- 评价图片 -->
				<view class="img-list" v-if="r._imgs && r._imgs.length > 0">
					<image
						v-for="(img, ii) in r._imgs" :key="ii"
						:src="img" class="review-img" mode="aspectFill"
					/>
				</view>

				<!-- 标签 -->
				<view class="tag-row" v-if="r.tags">
					<text class="rtag" v-for="(tag, ti) in r.tags.split(',')" :key="ti">{{ tag }}</text>
				</view>

				<!-- 商家回复 -->
				<view class="reply-box" v-if="r.reply">
					<text class="reply-label">商家回复：</text>
					<text class="reply-content">{{ r.reply }}</text>
				</view>

				<!-- 追评 -->
				<view class="append-box" v-if="r.appendContent || (r._appendImgs && r._appendImgs.length > 0)">
					<view class="append-hd">
						<text class="append-label">用户追评</text>
						<text class="append-date">{{ formatDate(r.appendAt) }}</text>
					</view>
					<text class="append-content" v-if="r.appendContent">{{ r.appendContent }}</text>
					<view class="img-list" v-if="r._appendImgs && r._appendImgs.length > 0">
						<image
							v-for="(img, ai) in r._appendImgs" :key="ai"
							:src="img" class="review-img" mode="aspectFill"
						/>
					</view>
				</view>
			</view>
		</view>

		<!-- 空状态 -->
		<view class="empty" v-else-if="!loading">
			<text class="empty-icon">📝</text>
			<text class="empty-txt">{{ reviews.length === 0 ? '暂无评价' : '该筛选下无评价' }}</text>
		</view>

		<view class="loading-box" v-if="loading">
			<text>加载中...</text>
		</view>
	</view>
</template>

<script>
import { reviewAPI, getImageUrl } from '@/utils/api.js'

// 直接内联下载逻辑，不依赖外部 loader 模块
var _imgCache = {}

function toFullUrl(path) {
	return getImageUrl(path)
}

function downloadImg(url) {
	return new Promise(function(resolve) {
		if (!url) return resolve('')
		// 已是本地路径
		if (url.indexOf('://tmp') >= 0 || url.startsWith('/tmp/') || url.startsWith('wxfile://')) {
			return resolve(url)
		}
		// 内存缓存
		if (_imgCache[url]) return resolve(_imgCache[url])

		var done = false
		function finish(v) {
			if (done) return
			done = true
			if (v) _imgCache[url] = v
			resolve(v)
		}
		var t = setTimeout(function() { finish('') }, 8000)
		uni.downloadFile({
			url: url,
			success: function(res) {
				clearTimeout(t)
				if (res.statusCode === 200 && res.tempFilePath) {
					finish(res.tempFilePath)
				} else {
					finish('')
				}
			},
			fail: function(e) {
				clearTimeout(t)
				console.log('[reviews] downloadFile fail', url, e && e.errMsg)
				finish('')
			}
		})
	})
}

export default {
	data() {
		return {
			productId: 0,
			reviews: [],
			loading: true,
			avgRating: '5.0',
			starCount: {},
			currentFilter: 0,
			filters: [
				{ label: '全部', val: 0 },
				{ label: '好评 4-5★', val: 5 },
				{ label: '中评 3★', val: 3 },
				{ label: '差评 1-2★', val: 1 }
			]
		}
	},
	computed: {
		filteredReviews: function() {
			if (this.currentFilter === 0) return this.reviews
			if (this.currentFilter === 5) return this.reviews.filter(function(r) { return r.rating >= 4 })
			if (this.currentFilter === 3) return this.reviews.filter(function(r) { return r.rating === 3 })
			if (this.currentFilter === 1) return this.reviews.filter(function(r) { return r.rating <= 2 })
			return this.reviews
		}
	},
	onLoad: function(options) {
		this.productId = Number(options.id || 0)
		var name = options.name ? decodeURIComponent(options.name) : '商品'
		uni.setNavigationBarTitle({ title: name + ' · 全部评价' })
		this.loadReviews()
	},
	methods: {
		getImgUrl: function(path) { return getImageUrl(path) },
		loadReviews: function() {
			var self = this
			self.loading = true
			reviewAPI.product(self.productId).then(function(res) {
				var list = Array.isArray(res) ? res : (res && res.records ? res.records : [])
				// 初始化图片字段
				self.reviews = list.map(function(r) {
					return Object.assign({}, r, { _imgs: [], _appendImgs: [] })
				})
				// 统计评分
				if (list.length > 0) {
					var sum = 0
					list.forEach(function(r) { sum += (r.rating || 5) })
					self.avgRating = (sum / list.length).toFixed(1)
					var cnt = {}
					list.forEach(function(r) { cnt[r.rating] = (cnt[r.rating] || 0) + 1 })
					self.starCount = cnt
				}
				self.loading = false
				// 预加载所有图片（绕过微信 HTTP 限制）
				self.preloadImages()
			}).catch(function(e) {
				console.error('加载评价失败', e)
				self.loading = false
			})
		},
		preloadImages: function() {
			var self = this

			// 图片字段存储为 JSON 数组字符串，如 '["/uploads/abc.jpg"]'
			// 也兼容旧的逗号分隔格式
			function parseImgField(str) {
				if (!str) return []
				try {
					var arr = JSON.parse(str)
					if (Array.isArray(arr)) return arr.filter(Boolean)
				} catch (e) {}
				return str.split(',').filter(Boolean)
			}

			self.reviews.forEach(function(r, idx) {
				// 主评价图片
				var imgPaths = parseImgField(r.images)
				imgPaths.forEach(function(imgPath, ii) {
					var url = toFullUrl(imgPath.trim())
					downloadImg(url).then(function(local) {
						if (local) {
							var imgs = (self.reviews[idx]._imgs || []).slice()
							imgs[ii] = local
							self.$set(self.reviews[idx], '_imgs', imgs)
						}
					})
				})
				// 追评图片
				var appendPaths = parseImgField(r.appendImages)
				appendPaths.forEach(function(imgPath, ii) {
					var url = toFullUrl(imgPath.trim())
					downloadImg(url).then(function(local) {
						if (local) {
							var imgs = (self.reviews[idx]._appendImgs || []).slice()
							imgs[ii] = local
							self.$set(self.reviews[idx], '_appendImgs', imgs)
						}
					})
				})
			})
		},
		getStarPercent: function(n) {
			if (!this.reviews.length) return 0
			return Math.round(((this.starCount[n] || 0) / this.reviews.length) * 100)
		},
		formatDate: function(dateStr) {
			if (!dateStr) return ''
			var d = new Date(dateStr)
			return (d.getMonth() + 1) + '月' + d.getDate() + '日'
		}
	}
}
</script>

<style lang="scss" scoped>
.reviews-page {
	min-height: 100vh;
	background: #f4f6f9;
	padding-bottom: 40rpx;
}

/* 评分卡片 */
.rating-card {
	background: #fff;
	margin: 20rpx;
	border-radius: 20rpx;
	padding: 30rpx;
	display: flex;
	gap: 30rpx;
	box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.04);
}
.rating-left {
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	min-width: 130rpx;
}
.big-score { font-size: 72rpx; font-weight: 900; color: #FF9800; line-height: 1; }
.star-row { display: flex; gap: 4rpx; margin: 8rpx 0; }
.star { font-size: 28rpx; color: #ddd; }
.star.filled { color: #FF9800; }
.score-label { font-size: 22rpx; color: #aaa; }

.rating-right { flex: 1; display: flex; flex-direction: column; gap: 10rpx; justify-content: center; }
.bar-row { display: flex; align-items: center; gap: 12rpx; }
.bar-label { font-size: 22rpx; color: #999; width: 50rpx; flex-shrink: 0; }
.bar-bg { flex: 1; height: 12rpx; background: #f0f0f0; border-radius: 6rpx; overflow: hidden; }
.bar-fill { height: 100%; background: linear-gradient(90deg, #FFD54F, #FF9800); border-radius: 6rpx; }
.bar-count { font-size: 20rpx; color: #bbb; width: 36rpx; text-align: right; flex-shrink: 0; }

/* 筛选标签 */
.filter-bar {
	display: flex; gap: 12rpx; flex-wrap: wrap;
	padding: 16rpx 20rpx;
	background: #fff; margin: 0 20rpx 16rpx;
	border-radius: 16rpx;
	box-shadow: 0 2rpx 8rpx rgba(0,0,0,0.04);
}
.filter-tag {
	padding: 10rpx 24rpx; border-radius: 40rpx;
	font-size: 24rpx; color: #666; background: #f5f5f5;
}
.filter-tag.active {
	background: linear-gradient(135deg, #4CAF50, #43A047);
	color: #fff; font-weight: 600;
}

/* 评价列表 */
.list { display: flex; flex-direction: column; gap: 0; }
.review-item {
	background: #fff;
	margin: 0 20rpx 16rpx;
	border-radius: 20rpx;
	padding: 28rpx;
	box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.04);
}
.user-row { display: flex; align-items: center; gap: 16rpx; margin-bottom: 16rpx; }
.avatar {
	width: 68rpx; height: 68rpx; border-radius: 34rpx;
	background: linear-gradient(135deg, #4CAF50, #FF9800);
	display: flex; align-items: center; justify-content: center;
	font-size: 30rpx; color: #fff; font-weight: 700; flex-shrink: 0;
	overflow: hidden;
}
.avatar-img { width: 68rpx; height: 68rpx; border-radius: 34rpx; display: block; }
.user-meta { flex: 1; display: flex; flex-direction: column; gap: 4rpx; }
.user-name { font-size: 28rpx; font-weight: 600; color: #333; }
.stars { display: flex; gap: 2rpx; }
.s { font-size: 24rpx; color: #ddd; }
.s.f { color: #FF9800; }
.date { font-size: 22rpx; color: #bbb; flex-shrink: 0; }

.content { font-size: 28rpx; color: #444; line-height: 1.7; display: block; margin-bottom: 14rpx; }

/* 图片网格 */
.img-list { display: flex; flex-wrap: wrap; gap: 12rpx; margin-bottom: 14rpx; }
.review-img {
	width: 180rpx; height: 180rpx;
	border-radius: 12rpx; object-fit: cover;
}

.tag-row { display: flex; flex-wrap: wrap; gap: 10rpx; margin-bottom: 12rpx; }
.rtag {
	font-size: 20rpx; color: #4CAF50; background: #edfaf0;
	padding: 4rpx 16rpx; border-radius: 20rpx;
}

/* 商家回复 */
.reply-box {
	background: #fafafa; border-radius: 12rpx;
	padding: 16rpx 20rpx; margin-top: 12rpx;
	border-left: 4rpx solid #4CAF50;
}
.reply-label { font-size: 22rpx; color: #4CAF50; font-weight: 700; display: block; margin-bottom: 6rpx; }
.reply-content { font-size: 26rpx; color: #555; line-height: 1.6; }

/* 追评 */
.append-box {
	background: #fffde7; border-radius: 12rpx;
	padding: 16rpx 20rpx; margin-top: 14rpx;
	border-left: 4rpx solid #FF9800;
}
.append-hd { display: flex; justify-content: space-between; align-items: center; margin-bottom: 10rpx; }
.append-label { font-size: 22rpx; color: #FF9800; font-weight: 700; }
.append-date { font-size: 20rpx; color: #bbb; }
.append-content { font-size: 26rpx; color: #555; line-height: 1.6; display: block; margin-bottom: 10rpx; }

/* 空状态 */
.empty {
	display: flex; flex-direction: column; align-items: center;
	padding: 100rpx 0; gap: 16rpx;
}
.empty-icon { font-size: 80rpx; }
.empty-txt { font-size: 28rpx; color: #bbb; }
.loading-box { text-align: center; padding: 60rpx; font-size: 28rpx; color: #bbb; }
</style>

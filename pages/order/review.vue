<template>
	<view class="review-page">

		<!-- ===== 已有评价（含商家回复 + 追评入口，合并为一个循环）===== -->
		<block v-if="existingReviews.length > 0">
			<view class="review-done-banner">
				<text class="review-done-icon">✅</text>
				<text class="review-done-text">您已评价此订单</text>
			</view>
			<view class="existing-review" v-for="(r, i) in existingReviews" :key="i">
				<!-- 评价头部：综合星级 -->
				<view class="review-header">
					<text class="review-product">{{ r.productName || '商品' }}</text>
					<view class="star-row">
						<text v-for="n in [1,2,3,4,5]" :key="n" class="rev-star" :class="n <= (r.rating || 0) ? 'filled' : ''">★</text>
					</view>
				</view>
				<!-- 分项评分（如有） -->
				<view class="sub-ratings" v-if="r.qualityRating || r.speedRating || r.serviceRating">
					<text class="sub-item">质量 <text v-for="n in [1,2,3,4,5]" :key="'q'+n" class="sub-star" :class="n <= (r.qualityRating||0) ? 'filled' : ''">★</text></text>
					<text class="sub-item">速度 <text v-for="n in [1,2,3,4,5]" :key="'s'+n" class="sub-star" :class="n <= (r.speedRating||0) ? 'filled' : ''">★</text></text>
					<text class="sub-item">服务 <text v-for="n in [1,2,3,4,5]" :key="'v'+n" class="sub-star" :class="n <= (r.serviceRating||0) ? 'filled' : ''">★</text></text>
				</view>
				<text class="review-content" v-if="r.content">{{ r.content }}</text>
				<!-- 商家回复高亮 -->
				<view class="merchant-reply-highlight" v-if="r.reply">
					<text class="reply-badge-text">💬 商家回复：</text>
					<text class="reply-content-hl">{{ r.reply }}</text>
				</view>
				<view class="no-reply-hint" v-else>
					<text class="no-reply-text">💬 商家暂未回复</text>
				</view>
				<!-- 已追评展示 -->
				<view class="appended-block" v-if="r.appendContent || parseImgList(r.appendImages).length > 0">
					<text class="append-label">追评：</text>
					<text class="append-text">{{ r.appendContent }}</text>
					<!-- 追评图片 -->
					<view class="appended-imgs" v-if="r.appendImages && parseImgList(r.appendImages).length > 0">
						<image
							v-for="(img, idx) in parseImgList(r.appendImages)" :key="idx"
							class="appended-img-thumb" :src="getImgUrl(img)" mode="aspectFill"
						/>
					</view>
					<text class="append-time">{{ formatDate(r.appendAt) }}</text>
				</view>
				<!-- 追评入口（含图片上传）-->
				<view class="append-area" v-else>
					<view v-if="appendingId !== r.id" class="btn-append" @click="startAppend(r)">+ 追评</view>
					<view v-else class="append-form">
						<textarea class="append-textarea" v-model="appendContent" placeholder="写下追评内容（使用一段时间后的感受）" maxlength="200" />
						<text class="char-count-s">{{ appendContent.length }}/200</text>
						<!-- 追评图片 -->
						<view class="append-img-list">
							<view class="append-img-item" v-for="(img, idx) in appendImages" :key="idx">
								<image class="append-img-preview" :src="img.preview" mode="aspectFill" />
								<view class="append-img-uploading" v-if="!img.url"><text class="uploading-text">上传中</text></view>
								<view class="append-img-del" @click="removeAppendImg(idx)"><text>✕</text></view>
							</view>
							<view class="append-img-add" v-if="appendImages.length < 3" @click="chooseAppendImage">
								<text class="append-img-add-icon">📷</text>
							</view>
						</view>
						<view class="append-btns">
							<view class="btn-cancel-s" @click="cancelAppend">取消</view>
							<view class="btn-submit-append" @click="doSubmitAppend(r)">提交追评</view>
						</view>
					</view>
				</view>
			</view>
			<view class="divider-bar"><text>— 还可以追评或重新提交 —</text></view>
		</block>

		<!-- 商品信息 -->
		<view class="product-section">
			<view class="product-item" v-for="(product, index) in products" :key="index">
				<view class="product-img-wrap">
					<image v-if="product.image" class="product-real-img" :src="product.image" mode="aspectFill" />
					<view v-else class="product-emoji-box" :style="'background:' + product.bgColor">
						<text class="product-emoji">🛒</text>
					</view>
				</view>
				<view class="product-info">
					<text class="product-name">{{ product.name }}</text>
					<text class="product-spec">{{ product.spec }}</text>
				</view>
			</view>
		</view>

		<!-- 评分 -->
		<view class="rating-section">
			<view class="rating-item">
				<text class="rating-label">商品质量</text>
				<view class="stars">
					<text 
						class="star" 
						v-for="n in [1,2,3,4,5]" 
						:key="'quality-' + n"
						:class="{active: n <= rating.quality}"
						:data-type="'quality'"
						:data-value="n"
						@click="onStarClick"
					>{{ n <= rating.quality ? '⭐' : '☆' }}</text>
				</view>
			</view>
			<view class="rating-item">
				<text class="rating-label">配送速度</text>
				<view class="stars">
					<text 
						class="star" 
						v-for="n in [1,2,3,4,5]" 
						:key="'speed-' + n"
						:class="{active: n <= rating.speed}"
						:data-type="'speed'"
						:data-value="n"
						@click="onStarClick"
					>{{ n <= rating.speed ? '⭐' : '☆' }}</text>
				</view>
			</view>
			<view class="rating-item">
				<text class="rating-label">服务态度</text>
				<view class="stars">
					<text 
						class="star" 
						v-for="n in [1,2,3,4,5]" 
						:key="'service-' + n"
						:class="{active: n <= rating.service}"
						:data-type="'service'"
						:data-value="n"
						@click="onStarClick"
					>{{ n <= rating.service ? '⭐' : '☆' }}</text>
				</view>
			</view>
		</view>

		<!-- 评价内容 -->
		<view class="content-section">
			<textarea 
				class="review-textarea" 
				v-model="content"
				placeholder="说说你的购买体验吧（选填）"
				maxlength="200"
			/>
			<text class="char-count">{{ content.length }}/200</text>
		</view>

		<!-- 图片上传 -->
		<view class="images-section">
			<text class="section-title">上传图片（选填）</text>
			<view class="image-list">
			<view class="image-item" v-for="(img, index) in images" :key="index">
					<image class="preview-img" :src="img.preview" mode="aspectFill" />
					<view class="uploading-mask" v-if="!img.url">
						<text class="uploading-text">上传中</text>
					</view>
					<view class="delete-btn" @click="deleteImage(index)">
						<text>✕</text>
					</view>
				</view>
				<view class="upload-btn" v-if="images.length < 3" @click="chooseImage">
					<text class="upload-icon">📷</text>
					<text class="upload-text">上传图片</text>
				</view>
			</view>
			<text class="upload-tip">最多上传3张图片</text>
		</view>

		<!-- 标签选择 -->
		<view class="tags-section">
		<text class="section-title">选择标签（选填）</text>
			<view class="tag-list">
				<view 
					class="tag-item" 
					v-for="(tag, index) in allTags" 
					:key="index"
					:class="{active: selectedTags.includes(tag)}"
					@click="toggleTag(tag)"
				>
					<text>{{ tag }}</text>
				</view>
			</view>
		</view>

		<!-- 匿名评价 -->
		<view class="anonymous-section">
			<text class="anonymous-label">匿名评价</text>
			<switch :checked="anonymous" @change="anonymousChange" color="#4CAF50" />
		</view>

		<!-- 底部按钮 -->
		<view class="bottom-bar">
			<view class="submit-btn" @click="submitReview">
				<text>提交评价</text>
			</view>
		</view>

	</view>
</template>

<script>
	export default {
		data() {
			return {
				orderId: 0,
				products: [],
				rating: {
					quality: 5,
					speed: 5,
					service: 5
				},
				content: '',
				images: [],
				selectedTags: [],
				allTags: ['新鲜', '包装好', '配送快', '价格实惠', '品质好', '会回购'],
				anonymous: false,
				// 追评相关
				existingReviews: [],
				appendingId: null,
				appendContent: '',
				appendImages: []
			}
		},
		onLoad(options) {
			if (options.orderId) {
				this.orderId = options.orderId
				this.loadOrderInfo()
				this.loadExistingReviews()
			}
		},
		onShow() {
			if (this.orderId) this.loadExistingReviews()
		},
		methods: {
			getImgUrl(path) {
				if (!path) return ''
				if (path.startsWith('http') || path.startsWith('blob:') || path.startsWith('wxfile:')) return path
				return this.$api.getImageUrl(path)
			},
			// 加载订单信息（从后端获取）
			async loadOrderInfo() {
				try {
					const res = await this.$api.orderAPI.detail(this.orderId)
					const items = res.items || []
				this.products = items.map(p => ({
					id: p.id,
					productId: p.productId,
					name: p.productName,
					spec: p.spec || '',
					image: this.$api.getImageUrl(p.productImage || ''),
					bgColor: '#F5F5F5'
				}))
				} catch (e) {}
			},
			// 星星点击事件
			onStarClick(e) {
				const type = e.currentTarget.dataset.type
				const value = e.currentTarget.dataset.value
				this.setRating(type, value)
			},
			// 设置评分（强制转为数字，避免 dataset 返回字符串导致计算出错）
			setRating(type, value) {
				const v = parseInt(value, 10)
				this.rating[type] = isNaN(v) || v < 1 ? 1 : v
			},
			// 选择图片并上传到服务器
			chooseImage() {
				uni.chooseImage({
					count: 3 - this.images.length,
					sizeType: ['compressed'],
					sourceType: ['album', 'camera'],
					success: async (res) => {
						// 立刻用临时路径展示预览，不等上传
						const tempPaths = res.tempFilePaths
						const insertIndexStart = this.images.length
						tempPaths.forEach(p => this.images.push({ preview: p, url: '' }))
						// 后台逐一上传，完成后替换 url
						for (let i = 0; i < tempPaths.length; i++) {
							try {
								const serverUrl = await this.$api.uploadImage(tempPaths[i])
								this.$set(this.images, insertIndexStart + i, {
									preview: tempPaths[i],
									url: serverUrl
								})
							} catch (e) {
								uni.showToast({ title: '第' + (i + 1) + '张上传失败', icon: 'none' })
								// 上传失败则移除该占位
								this.images.splice(insertIndexStart + i, 1)
							}
						}
					}
				})
			},
			// 删除图片
			deleteImage(index) {
				this.images.splice(index, 1)
			},
			// 切换标签
			toggleTag(tag) {
				const index = this.selectedTags.indexOf(tag)
				if (index > -1) {
					this.selectedTags.splice(index, 1)
				} else {
					this.selectedTags.push(tag)
				}
			},
			// 匿名切换
			anonymousChange(e) {
				this.anonymous = e.detail.value
			},
			// 提交评价
			async submitReview() {
				if (this.rating.quality < 1 || this.rating.speed < 1 || this.rating.service < 1) {
					return uni.showToast({ title: '请完成所有评价', icon: 'none' })
				}
				uni.showLoading({ title: '提交中..' })
				try {
				await this.$api.reviewAPI.submit({
					orderId: this.orderId,
					productId: this.products.length > 0 ? this.products[0].productId : null,
			rating: Math.round((this.rating.quality + this.rating.speed + this.rating.service) / 3),
				qualityRating: this.rating.quality,
					speedRating: this.rating.speed,
					serviceRating: this.rating.service,
					content: this.content,
					images: JSON.stringify(this.images.filter(i => i.url).map(i => i.url)),
					tags: this.selectedTags.join(','),
					isAnonymous: this.anonymous ? 1 : 0
				})
					uni.hideLoading()
					uni.showToast({ title: '评价成功', icon: 'success', duration: 1500 })
					setTimeout(() => uni.navigateBack(), 1500)
				} catch (e) {
					uni.hideLoading()
				}
			},

			// ===== 追评相关 =====
			async loadExistingReviews() {
				try {
					const list = await this.$api.reviewAPI.order(this.orderId)
					this.existingReviews = list || []
				} catch (e) {}
			},
			cancelAppend() {
				this.appendingId = null
				this.appendContent = ''
				this.appendImages = []
			},
			startAppend(review) {
				this.appendingId = review.id
				this.appendContent = ''
				this.appendImages = []
			},
			chooseAppendImage() {
				const remain = 3 - this.appendImages.length
				if (remain <= 0) return
				uni.chooseImage({
					count: remain,
					sizeType: ['compressed'],
					sourceType: ['album', 'camera'],
					success: async (res) => {
						const tempPaths = res.tempFilePaths
						const startIdx = this.appendImages.length
						tempPaths.forEach(p => this.appendImages.push({ preview: p, url: '' }))
						for (let i = 0; i < tempPaths.length; i++) {
							try {
								const serverUrl = await this.$api.uploadImage(tempPaths[i])
								this.$set(this.appendImages, startIdx + i, { preview: tempPaths[i], url: serverUrl })
							} catch (e) {}
						}
					}
				})
			},
			removeAppendImg(idx) {
				this.appendImages.splice(idx, 1)
			},
			async doSubmitAppend(review) {
				if (!this.appendContent.trim() && this.appendImages.length === 0) {
					return uni.showToast({ title: '请输入追评内容或上传图片', icon: 'none' })
				}
				const pendingUpload = this.appendImages.some(i => !i.url)
				if (pendingUpload) return uni.showToast({ title: '图片上传中，请稍候', icon: 'none' })
				uni.showLoading({ title: '提交中..' })
				try {
					const imgUrls = JSON.stringify(this.appendImages.map(i => i.url))
					await this.$api.reviewAPI.append(review.id, {
						content: this.appendContent,
						images: imgUrls
					})
					review.appendContent = this.appendContent
					review.appendImages = imgUrls
					review.appendAt = new Date().toISOString()
					this.appendingId = null
					this.appendContent = ''
					this.appendImages = []
					uni.hideLoading()
					uni.showToast({ title: '追评成功', icon: 'success' })
				} catch (e) {
					uni.hideLoading()
				}
			},
			parseImgList(str) {
				if (!str) return []
				try { return JSON.parse(str) } catch { return str.split(',').filter(Boolean) }
			},
			formatDate(dt) {
				return dt ? String(dt).slice(0, 10) : ''
			}
		}
	}
</script>

<style lang="scss" scoped>
	.review-page {
		min-height: 100vh;
		background: #F5F5F5;
		padding-bottom: 120rpx;
	}

	/* 商品信息 */
	.product-section {
		background: #fff;
		padding: 30rpx;
		margin-bottom: 20rpx;
	}

	.product-item {
		display: flex;
		align-items: center;
		gap: 20rpx;
		margin-bottom: 20rpx;

		&:last-child {
			margin-bottom: 0;
		}
	}

	.product-img-wrap {
		width: 120rpx; height: 120rpx; flex-shrink: 0;
	}
	.product-real-img {
		width: 120rpx; height: 120rpx; border-radius: 12rpx;
	}
	.product-emoji-box {
		width: 120rpx; height: 120rpx; border-radius: 12rpx;
		display: flex; align-items: center; justify-content: center;
	}
	.product-emoji { font-size: 48rpx; }

	.product-info {
		flex: 1;
		display: flex;
		flex-direction: column;
	}

	.product-name {
		font-size: 28rpx;
		color: #333;
		margin-bottom: 10rpx;
	}

	.product-spec {
		font-size: 24rpx;
		color: #999;
	}

	/* 评分 */
	.rating-section {
		background: #fff;
		padding: 30rpx;
		margin-bottom: 20rpx;
	}

	.rating-item {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 30rpx;

		&:last-child {
			margin-bottom: 0;
		}
	}

	.rating-label {
		font-size: 28rpx;
		color: #333;
	}

	.stars {
		display: flex;
		gap: 10rpx;
	}

	.star {
		font-size: 40rpx;
		opacity: 0.3;

		&.active {
			opacity: 1;
		}
	}

	/* 评价内容 */
	.content-section {
		background: #fff;
		padding: 30rpx;
		margin-bottom: 20rpx;
		position: relative;
	}

	.review-textarea {
		width: 100%;
		min-height: 200rpx;
		font-size: 28rpx;
		color: #333;
		line-height: 1.6;
	}

	.char-count {
		position: absolute;
		bottom: 20rpx;
		right: 30rpx;
		font-size: 24rpx;
		color: #999;
	}

	/* 图片上传 */
	.images-section {
		background: #fff;
		padding: 30rpx;
		margin-bottom: 20rpx;
	}

	.section-title {
		font-size: 28rpx;
		color: #333;
		font-weight: 600;
		margin-bottom: 20rpx;
		display: block;
	}

	.image-list {
		display: grid;
		grid-template-columns: repeat(3, 1fr);
		gap: 20rpx;
		margin-bottom: 15rpx;
	}

	.image-item {
		position: relative;
		padding-bottom: 100%;
	}

	.preview-img {
		position: absolute;
		top: 0;
		left: 0;
		width: 100%;
		height: 100%;
		border-radius: 12rpx;
	}

	.uploading-mask {
		position: absolute; top: 0; left: 0; right: 0; bottom: 0;
		background: rgba(0,0,0,0.45); border-radius: 12rpx;
		display: flex; align-items: center; justify-content: center;
	}
	.uploading-text { font-size: 22rpx; color: #fff; }

	.delete-btn {
		position: absolute;
		top: -10rpx;
		right: -10rpx;
		width: 40rpx;
		height: 40rpx;
		background: rgba(0, 0, 0, 0.6);
		border-radius: 50%;
		display: flex;
		align-items: center;
		justify-content: center;
		color: #fff;
		font-size: 24rpx;
	}

	.upload-btn {
		padding-bottom: 100%;
		position: relative;
		background: #F5F5F5;
		border-radius: 12rpx;
		border: 2rpx dashed #ddd;
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
	}

	.upload-btn::after {
		content: '';
		position: absolute;
		top: 0;
		left: 0;
		right: 0;
		bottom: 0;
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
	}

	.upload-icon {
		font-size: 48rpx;
		position: absolute;
		top: 50%;
		left: 50%;
		transform: translate(-50%, -70%);
	}

	.upload-text {
		font-size: 22rpx;
		color: #999;
		position: absolute;
		top: 50%;
		left: 50%;
		transform: translate(-50%, 40%);
	}

	.upload-tip {
		font-size: 22rpx;
		color: #999;
	}

	/* 标签 */
	.tags-section {
		background: #fff;
		padding: 30rpx;
		margin-bottom: 20rpx;
	}

	.tag-list {
		display: flex;
		flex-wrap: wrap;
		gap: 20rpx;
	}

	.tag-item {
		padding: 12rpx 30rpx;
		border: 2rpx solid #E0E0E0;
		border-radius: 30rpx;
		font-size: 24rpx;
		color: #666;

		&.active {
			border-color: #4CAF50;
			color: #4CAF50;
			background: #F1F8F4;
		}
	}

	/* 匿名 */
	.anonymous-section {
		background: #fff;
		padding: 30rpx;
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 20rpx;
	}

	.anonymous-label {
		font-size: 28rpx;
		color: #333;
	}

	/* 底部按钮 */
	.bottom-bar {
		position: fixed;
		bottom: 0;
		left: 0;
		right: 0;
		background: #fff;
		padding: 20rpx 30rpx;
		box-shadow: 0 -4rpx 20rpx rgba(0, 0, 0, 0.08);
	}

	.submit-btn {
		background: #4CAF50;
		color: #fff;
		text-align: center;
		padding: 24rpx;
		border-radius: 50rpx;
		font-size: 28rpx;
		font-weight: 600;
	}

	/* 追评区域 */
	.append-title-bar {
		background: #F5F5F5;
		padding: 20rpx 30rpx;
	}
	.append-title { font-size: 26rpx; color: #888; font-weight: 600; }

	.existing-review {
		background: #fff;
		padding: 28rpx 30rpx;
		margin-bottom: 2rpx;
	}
	.review-header { display: flex; justify-content: space-between; margin-bottom: 12rpx; }
	.review-product { font-size: 26rpx; color: #333; font-weight: 500; }
	.review-star { font-size: 24rpx; }
	.review-content { font-size: 26rpx; color: #555; line-height: 1.6; display: block; margin-bottom: 12rpx; }

	.merchant-reply {
		background: #F9F9F9;
		border-left: 6rpx solid #4CAF50;
		padding: 12rpx 16rpx;
		border-radius: 0 8rpx 8rpx 0;
		margin-bottom: 12rpx;
	}
	.reply-label { font-size: 22rpx; color: #4CAF50; font-weight: 600; }
	.reply-content { font-size: 24rpx; color: #555; }

	.append-record {
		background: #FFFBF0;
		border: 1rpx solid #FFE082;
		border-radius: 8rpx;
		padding: 12rpx 16rpx;
		margin-top: 12rpx;
	}
	.append-label { font-size: 22rpx; color: #F9A825; font-weight: 600; display: block; margin-bottom: 4rpx; }
	.append-text { font-size: 26rpx; color: #555; display: block; }
	.appended-imgs { display: flex; flex-wrap: wrap; gap: 10rpx; margin: 10rpx 0; }
	.appended-img-thumb { width: 140rpx; height: 140rpx; border-radius: 10rpx; }
	.append-time { font-size: 20rpx; color: #aaa; margin-top: 4rpx; display: block; }

	/* 已有评价：星级 */
	.star-row { display: flex; gap: 2rpx; }
	.rev-star { font-size: 28rpx; color: #ddd; }
	.rev-star.filled { color: #FFB300; }

	/* 分项评分 */
	.sub-ratings { display: flex; gap: 20rpx; margin: 8rpx 0 4rpx; flex-wrap: wrap; }
	.sub-item { font-size: 22rpx; color: #888; }
	.sub-star { font-size: 20rpx; color: #ddd; }
	.sub-star.filled { color: #FFB300; }

	/* 追评图片 */
	.append-img-list { display: flex; flex-wrap: wrap; gap: 12rpx; margin: 12rpx 0; }
	.append-img-item { position: relative; width: 160rpx; height: 160rpx; }
	.append-img-preview { width: 160rpx; height: 160rpx; border-radius: 12rpx; }
	.append-img-uploading {
		position: absolute; top: 0; left: 0; width: 100%; height: 100%;
		background: rgba(0,0,0,0.4); border-radius: 12rpx;
		display: flex; align-items: center; justify-content: center;
	}
	.append-img-del {
		position: absolute; top: -10rpx; right: -10rpx;
		width: 40rpx; height: 40rpx; border-radius: 50%;
		background: rgba(0,0,0,0.5); display: flex; align-items: center; justify-content: center;
	}
	.append-img-del text { font-size: 24rpx; color: #fff; }
	.append-img-add {
		width: 160rpx; height: 160rpx; border-radius: 12rpx;
		background: #F5F5F5; border: 2rpx dashed #ddd;
		display: flex; align-items: center; justify-content: center;
	}
	.append-img-add-icon { font-size: 48rpx; color: #bbb; }

	/* 顶部已评价样式 */
	.review-done-banner {
		display: flex; align-items: center; gap: 12rpx;
		background: #E8F5E9; padding: 20rpx 30rpx; margin-bottom: 16rpx;
		border-radius: 12rpx; margin: 16rpx;
	}
	.review-done-icon { font-size: 36rpx; }
	.review-done-text { font-size: 28rpx; color: #2E7D32; font-weight: 600; }

	.merchant-reply-highlight {
		background: #E3F2FD;
		border-left: 6rpx solid #1976D2;
		padding: 16rpx 20rpx;
		border-radius: 0 10rpx 10rpx 0;
		margin-top: 12rpx;
	}
	.reply-badge-text { font-size: 24rpx; color: #1565C0; font-weight: bold; display: block; margin-bottom: 6rpx; }
	.reply-content-hl { font-size: 26rpx; color: #333; line-height: 1.5; }

	.no-reply-hint {
		margin-top: 10rpx; padding: 10rpx 0;
	}
	.no-reply-text { font-size: 24rpx; color: #bbb; }

	.divider-bar {
		text-align: center; padding: 20rpx 0;
		font-size: 24rpx; color: #bbb; margin: 8rpx 0;
	}

	.append-area { margin-top: 16rpx; }
	.appended-block {
		background: #FFFBF0; border: 1rpx solid #FFE082; border-radius: 8rpx;
		padding: 12rpx 16rpx; margin-top: 12rpx;
	}

	.append-action { margin-top: 12rpx; }
	.btn-append {
		display: inline-flex; align-items: center; justify-content: center;
		height: 64rpx; padding: 0 32rpx;
		background: #FFF8E1; color: #F57F17;
		border: 1rpx solid #FFE082; border-radius: 32rpx;
		font-size: 26rpx;
	}
	.append-form { margin-top: 8rpx; }
	.append-textarea {
		width: 100%; min-height: 160rpx;
		background: #F9F9F9; border-radius: 12rpx;
		padding: 16rpx; font-size: 26rpx; color: #333;
		box-sizing: border-box;
	}
	.char-count-s { font-size: 22rpx; color: #bbb; text-align: right; display: block; margin: 4rpx 0 12rpx; }
	.append-btns { display: flex; gap: 16rpx; }
	.btn-cancel-s {
		flex: 1; height: 72rpx; background: #F5F5F5; border-radius: 12rpx;
		display: flex; align-items: center; justify-content: center;
		font-size: 26rpx; color: #666;
	}
	.btn-submit-append {
		flex: 2; height: 72rpx; background: #4CAF50; border-radius: 12rpx;
		display: flex; align-items: center; justify-content: center;
		font-size: 26rpx; color: #fff;
	}
</style>


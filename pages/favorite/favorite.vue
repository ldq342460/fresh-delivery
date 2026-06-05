<template>
	<view class="favorite-page">
		<!-- 加载中...-->
		<view class="loading-box" v-if="loading">
			<text>加载中.....</text>
		</view>

		<!-- 商品收藏列表 -->
		<view class="favorite-list" v-else-if="favoriteList.length > 0">
			<view class="product-item" v-for="(product, index) in favoriteList" :key="product.id">
				<!-- 多选框 -->
				<view class="checkbox" :class="{checked: product.checked}" @click="toggleCheck(index)">
					<text v-if="product.checked">✓</text>
				</view>

				<!-- 商品内容 -->
				<view class="product-content" @click="goDetail(product)">
					<view class="product-img" :style="'background:' + product.bgColor">
					<image v-if="product.localImg" :src="product.localImg" mode="aspectFit" style="width:160rpx;height:160rpx;border-radius:12rpx;display:block;" />
					<text v-else class="product-emoji">{{ product.emoji }}</text>
				</view>
					<view class="product-info">
						<text class="product-name">{{ product.name }}</text>
						<text class="product-desc">{{ product.desc }}</text>
						<view class="product-footer">
							<text class="product-price">¥{{ product.price }}</text>
							<view class="add-cart-btn" @click.stop="addToCart(product)">
								<text>加购物车</text>
							</view>
						</view>
					</view>
				</view>
			</view>
		</view>

		<!-- 空状态-->
		<view class="empty-favorite" v-else>
			<text class="empty-icon">❤️</text>
			<text class="empty-text">暂无收藏商品</text>
			<text class="empty-tip">快去收藏喜欢的商品吧</text>
			<view class="go-shopping-btn" @click="goShopping">
				<text>去逛逛</text>
			</view>
		</view>

		<!-- 底部操作栏 -->
		<view class="bottom-bar" v-if="favoriteList.length > 0">
			<view class="bar-left">
				<view class="checkbox" :class="{checked: allChecked}" @click="toggleAllCheck">
					<text v-if="allChecked">✓</text>
				</view>
				<text class="all-text">全选</text>
			</view>
			<view class="bar-right">
				<view class="delete-btn" @click="deleteSelected">
					<text>删除({{ checkedCount }})</text>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	import { loadImage } from '@/utils/imageLoader.js'
	export default {
		data() {
			return {
				currentTab: 0,
				tabs: ['商品收藏'],
				favoriteList: [],
				loading: false
			}
		},
		computed: {
			allChecked() {
				return this.favoriteList.length > 0 && this.favoriteList.every(item => item.checked)
			},
			checkedCount() {
				return this.favoriteList.filter(item => item.checked).length
			}
		},
		onShow() {
			const token = uni.getStorageSync('token')
			if (!token) {
				uni.showModal({
					title: '提示', content: '请先登录',
					success: (res) => { if (res.confirm) uni.navigateTo({ url: '/pages/login/login' }) }
				})
				return
			}
			this.loadFavoriteList()
		},
		methods: {
			getImgUrl(path) { return this.$api.getImageUrl(path) },
		_preloadImages(list) {
			;(list || []).forEach(product => {
				const url = this.$api.getImageUrl(product.image)
				if (!url) return
				loadImage(url).then(localPath => {
					if (localPath) this.$set(product, 'localImg', localPath)
				}).catch(() => {})
			})
		},
			async loadFavoriteList() {
				this.loading = true
				try {
					const list = await this.$api.favoriteAPI.list()
					const bgColors = ['#C8E6C9','#FFCDD2','#FFE0B2','#B3E5FC','#FFF9C4','#E1BEE7']
					this.favoriteList = (list || []).map((item, i) => {
						const p = item.product || {}
					return {
						id: p.id,
						favId: item.favId,
						name: p.name || '',
						desc: p.spec || p.description || '',
						price: p.price || '0',
						image: p.image || '',
						localImg: '',
						emoji: '🛒',
						bgColor: bgColors[i % bgColors.length],
						checked: false
					}
				})
				this._preloadImages(this.favoriteList)
			} catch (e) {
					uni.showToast({ title: '加载失败', icon: 'none' })
				} finally {
					this.loading = false
				}
			},
			toggleCheck(index) {
				this.favoriteList[index].checked = !this.favoriteList[index].checked
			},
			toggleAllCheck() {
				const checked = !this.allChecked
				this.favoriteList.forEach(item => { item.checked = checked })
			},
			async deleteSelected() {
				if (this.checkedCount === 0) {
					uni.showToast({ title: '请选择要删除的商品', icon: 'none' })
					return
				}
				uni.showModal({
					title: '提示',
					content: `确认取消收藏选中的${this.checkedCount} 件商品？`,
					success: async (res) => {
						if (res.confirm) {
							const toDelete = this.favoriteList.filter(item => item.checked)
							try {
								await Promise.all(toDelete.map(item => this.$api.favoriteAPI.toggle(item.id)))
								await this.loadFavoriteList()
								uni.showToast({ title: '已取消收藏', icon: 'success' })
							} catch (e) {
								uni.showToast({ title: '操作失败', icon: 'none' })
							}
						}
					}
				})
			},
			goDetail(product) {
				uni.navigateTo({ url: '/pages/product/detail?id=' + product.id })
			},
			async addToCart(product) {
				try {
					await this.$api.cartAPI.add({ productId: product.id, quantity: 1 })
					uni.showToast({ title: '已加入购物车', icon: 'success' })
				} catch (e) {
					uni.showToast({ title: '加入失败', icon: 'none' })
				}
			},
			goShopping() {
				uni.reLaunch({ url: '/pages/index/index' })
			}
		}
	}
</script>

<style lang="scss" scoped>
	.favorite-page {
		min-height: 100vh;
		background: #F5F5F5;
		padding-bottom: 120rpx;
	}

/* 标签页 */
	.tabs {
		background: #fff;
		display: flex;
		padding: 0 20rpx;
		position: sticky;
		top: 0;
		z-index: 10;
	}

	.tab-item {
		flex: 1;
		text-align: center;
		padding: 30rpx 0;
		font-size: 28rpx;
		color: #666;
		position: relative;

		&.active {
			color: #4CAF50;
			font-weight: 600;

			&::after {
				content: '';
				position: absolute;
				bottom: 0;
				left: 50%;
				transform: translateX(-50%);
				width: 60rpx;
				height: 6rpx;
				background: #4CAF50;
				border-radius: 3rpx;
			}
		}
	}

	/* 收藏列表 */
	.favorite-list {
		padding: 20rpx;
	}

	.product-item {
		background: #fff;
		border-radius: 16rpx;
		padding: 24rpx;
		margin-bottom: 20rpx;
		display: flex;
		align-items: center;
		gap: 20rpx;
	}

	/* 多选框 */
	.checkbox {
		width: 40rpx;
		height: 40rpx;
		border: 4rpx solid #ddd;
		border-radius: 8rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		flex-shrink: 0;

		&.checked {
			background: #4CAF50;
			border-color: #4CAF50;
			color: #fff;
		}
	}

	/* 商品内容 */
	.product-content {
		flex: 1;
		display: flex;
		gap: 20rpx;
	}

	.product-img {
		width: 160rpx;
		height: 160rpx;
		border-radius: 12rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		flex-shrink: 0;
	}

	.product-emoji {
		font-size: 64rpx;
	}

	.product-real-img {
		width: 160rpx;
		height: 160rpx;
		border-radius: 12rpx;
	}

	.loading-box {
		display: flex;
		justify-content: center;
		padding: 100rpx 0;
		color: #999;
		font-size: 28rpx;
	}

	.product-info {
		flex: 1;
		display: flex;
		flex-direction: column;
		justify-content: space-between;
	}

	.product-name {
		font-size: 30rpx;
		font-weight: 600;
		color: #333;
		margin-bottom: 10rpx;
	}

	.product-desc {
		font-size: 24rpx;
		color: #999;
		margin-bottom: 15rpx;
	}

	.product-footer {
		display: flex;
		justify-content: space-between;
		align-items: center;
	}

	.product-price {
		color: #FF4444;
		font-size: 32rpx;
		font-weight: 600;
	}

	.add-cart-btn {
		background: #4CAF50;
		color: #fff;
		padding: 10rpx 24rpx;
		border-radius: 30rpx;
		font-size: 24rpx;
	}

	/* 空状态*/
	.empty-favorite {
		padding: 200rpx 0;
		display: flex;
		flex-direction: column;
		align-items: center;
	}

	.empty-icon {
		font-size: 120rpx;
		margin-bottom: 30rpx;
		opacity: 0.5;
	}

	.empty-text {
		font-size: 28rpx;
		color: #999;
		margin-bottom: 10rpx;
	}

	.empty-tip {
		font-size: 24rpx;
		color: #ccc;
		margin-bottom: 50rpx;
	}

	.go-shopping-btn {
		background: #4CAF50;
		color: #fff;
		padding: 20rpx 60rpx;
		border-radius: 50rpx;
		font-size: 28rpx;
	}

/* 底部操作栏 */
	.bottom-bar {
		position: fixed;
		bottom: 0;
		left: 0;
		right: 0;
		background: #fff;
		padding: 20rpx 30rpx;
		box-shadow: 0 -4rpx 20rpx rgba(0, 0, 0, 0.08);
		display: flex;
		justify-content: space-between;
		align-items: center;
	}

	.bar-left {
		display: flex;
		align-items: center;
		gap: 15rpx;
	}

	.all-text {
		font-size: 28rpx;
		color: #333;
	}

	.bar-right {
		display: flex;
		gap: 20rpx;
	}

	.delete-btn {
		background: #FF4444;
		color: #fff;
		padding: 16rpx 40rpx;
		border-radius: 30rpx;
		font-size: 26rpx;
	}
</style>


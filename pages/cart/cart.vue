<template>
	<view class="cart-page">
		<!-- 顶部工具栏 -->
		<view class="toolbar" v-if="cartList.length > 0">
			<text class="toolbar-title">购物车（{{ cartList.length }}）</text>
			<view class="toolbar-actions">
				<text class="action-text" @click="showManage = !showManage">
					{{ showManage ? '完成' : '管理' }}
				</text>
			</view>
		</view>

		<!-- 购物车列表-->
		<view class="cart-list" v-if="cartList.length > 0">
			<view class="cart-item" v-for="(item, index) in cartList" :key="index">
				<!-- 多选框 -->
				<view class="checkbox" :class="{checked: item.checked}" @click="toggleCheck(index)">
					<text v-if="item.checked">✓</text>
				</view>

			<!-- 商品图片 -->
			<view class="product-img" :style="'background:' + item.bgColor">
				<image v-if="item.localImg" :src="item.localImg" mode="aspectFit" style="width:152rpx;height:152rpx;border-radius:16rpx;display:block;" />
				<text v-else class="product-emoji">🛒</text>
			</view>

				<!-- 商品信息 -->
				<view class="product-info">
					<text class="product-name">{{ item.name }}</text>
					<text class="product-desc">{{ item.desc }}</text>
					<view class="product-bottom">
						<text class="product-price">¥{{ item.price }}</text>
						<!-- 数量控制 -->
						<view class="quantity-control">
							<view class="qty-btn" @click="decreaseQty(index)">-</view>
							<text class="qty-num">{{ item.quantity }}</text>
							<view class="qty-btn" @click="increaseQty(index)">+</view>
						</view>
					</view>
				</view>
			</view>
		</view>

		<!-- 空购物车 -->
		<view class="empty-cart" v-else>
			<text class="empty-icon">🛒</text>
			<text class="empty-text">购物车是空的</text>
			<view class="go-shopping-btn" @click="goShopping">
				<text>去逛逛</text>
			</view>
		</view>

		<!-- 底部结算栏 -->
		<view class="cart-footer" v-if="cartList.length > 0">
			<view class="footer-left">
				<view class="checkbox" :class="{checked: allChecked}" @click="toggleAllCheck">
					<text v-if="allChecked">✓</text>
				</view>
				<text class="all-text">全选</text>
			</view>
			<view class="footer-right" v-if="!showManage">
				<view class="total-info">
					<text class="total-label">合计：</text>
					<text class="total-price">¥{{ totalPrice }}</text>
				</view>
				<view class="checkout-btn" @click="checkout">
					<text>结算({{ checkedCount }})</text>
				</view>
			</view>
			<view class="footer-right" v-else>
				<view class="delete-btn" @click="deleteSelected">
					<text>删除选中({{ checkedCount }})</text>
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
				showManage: false,
				cartList: []
			}
		},
		computed: {
			allChecked() {
				return this.cartList.length > 0 && this.cartList.every(item => item.checked)
			},
			checkedCount() {
				return this.cartList.filter(item => item.checked).length
			},
			totalPrice() {
				return this.cartList
					.filter(item => item.checked)
					.reduce((total, item) => total + parseFloat(item.price) * item.quantity, 0)
					.toFixed(2)
			}
		},
		onShow() {
			this.loadCart()
		},
		methods: {
			getImgUrl(path) { return this.$api.getImageUrl(path) },
		_preloadImages(list) {
			;(list || []).forEach(item => {
				const url = this.$api.getImageUrl(item.image)
				if (!url) return
				loadImage(url).then(localPath => {
					if (localPath) this.$set(item, 'localImg', localPath)
				}).catch(() => {})
			})
		},
			async loadCart() {
				try {
					const res = await this.$api.cartAPI.list()
					// 后端返回 {list: [...], total: ..., count: ...}
					const list = Array.isArray(res) ? res : (res?.list || [])
				this.cartList = list.map(item => ({
					id: item.id,
					productId: item.productId,
					merchantId: item.merchantId || item.merchant_id || 0,
					name: item.name || '商品',
					desc: item.spec || '',
					price: item.price || 0,
					image: item.image || '',
					localImg: '',
					quantity: item.quantity,
					stock: item.stock || 99,
					emoji: '🛒',
					bgColor: '#F5F5F5',
					checked: item.selected === 1 || item.selected === true
				}))
				this._preloadImages(this.cartList)
				} catch (e) {
					console.error('加载加载购物车失败', e)
				}
			},
			toggleCheck(index) {
				this.cartList[index].checked = !this.cartList[index].checked
			},
			toggleAllCheck() {
				const checked = !this.allChecked
				this.cartList.forEach(item => { item.checked = checked })
			},
			async decreaseQty(index) {
				const item = this.cartList[index]
				if (item.quantity > 1) {
					try {
						await this.$api.cartAPI.update(item.id, { quantity: item.quantity - 1 })
						item.quantity--
					} catch(e) {}
				} else {
					uni.showModal({ title: '提示', content: '是否删除该商品？',
						success: async (res) => {
							if (res.confirm) {
								try {
									await this.$api.cartAPI.remove(item.id)
									this.cartList.splice(index, 1)
								} catch(e) {}
							}
						}
					})
				}
			},
			async increaseQty(index) {
				const item = this.cartList[index]
				try {
					await this.$api.cartAPI.update(item.id, { quantity: item.quantity + 1 })
					item.quantity++
				} catch(e) {}
			},
			deleteSelected() {
				if (this.checkedCount === 0) return uni.showToast({ title: '请选择要删除的商品', icon: 'none' })
				uni.showModal({ title: '确认删除', content: `确定删除选中的${this.checkedCount}件商品吗？`,
					success: async (res) => {
						if (res.confirm) {
							const ids = this.cartList.filter(i => i.checked).map(i => i.id)
							try {
								await Promise.all(ids.map(id => this.$api.cartAPI.remove(id)))
								this.cartList = this.cartList.filter(i => !i.checked)
								this.showManage = false
								uni.showToast({ title: '删除成功', icon: 'success' })
							} catch(e) {}
						}
					}
				})
			},
			checkout() {
				if (this.checkedCount === 0) return uni.showToast({ title: '请选择商品', icon: 'none' })
				const checkedItems = this.cartList.filter(i => i.checked)
				// 整理 confirm 页所需格式
				const orderItems = checkedItems.map(item => ({
					productId:    item.productId,
					merchantId:   item.merchantId || 0,
					productName:  item.name,
					productImage: item.image || '',
					spec:         item.desc || '',
					price:        item.price,
					quantity:     item.quantity,
					subtotal:     (parseFloat(item.price) * item.quantity).toFixed(2)
				}))
				// 存购物车行ID供后端删除
				const cartIds = checkedItems.map(i => i.id)
				uni.setStorageSync('checkoutItems', orderItems)
				uni.setStorageSync('checkoutCartIds', cartIds)
				uni.navigateTo({ url: '/pages/order/confirm?from=cart' })
			},
			goShopping() {
				uni.switchTab({ url: '/pages/index/index' })
			}
		}
	}
</script>

<style lang="scss" scoped>
	.cart-page {
		min-height: 100vh;
		background: #f4f6f9;
		padding-bottom: 140rpx;
	}

/* 顶部工具栏 */
	.toolbar {
		background: #fff;
		padding: 28rpx 32rpx;
		display: flex;
		justify-content: space-between;
		align-items: center;
		border-bottom: 1rpx solid #f0f0f0;
	}

	.toolbar-title {
		font-size: 34rpx;
		font-weight: 700;
		color: #1a1a1a;
	}

	.action-text {
		font-size: 28rpx;
		color: #4CAF50;
		font-weight: 500;
		background: #f0faf0;
		padding: 8rpx 24rpx;
		border-radius: 20rpx;
	}

	/* 购物车列表*/
	.cart-list {
		padding: 20rpx 24rpx;
	}

	.cart-item {
		background: #fff;
		border-radius: 20rpx;
		padding: 24rpx;
		margin-bottom: 16rpx;
		display: flex;
		align-items: center;
		box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.05);
	}

	/* 多选框 */
	.checkbox {
		width: 44rpx;
		height: 44rpx;
		border: 2rpx solid #ddd;
		border-radius: 22rpx;
		margin-right: 20rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		flex-shrink: 0;
		font-size: 24rpx;
		color: #fff;

		&.checked {
			background: linear-gradient(135deg, #4CAF50, #66BB6A);
			border-color: #4CAF50;
		}
	}

	/* 商品图片 */
	.product-img {
		width: 152rpx;
		height: 152rpx;
		border-radius: 16rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		flex-shrink: 0;
		margin-right: 24rpx;
		overflow: hidden;
	}

	.cart-product-img {
		width: 100%;
		height: 100%;
		border-radius: 16rpx;
	}

	.product-emoji {
		font-size: 64rpx;
	}

	/* 商品信息 */
	.product-info {
		flex: 1;
		display: flex;
		flex-direction: column;
		justify-content: space-between;
		min-height: 152rpx;
	}

	.product-name {
		font-size: 30rpx;
		font-weight: 600;
		color: #1a1a1a;
		margin-bottom: 8rpx;
		line-height: 1.3;
	}

	.product-desc {
		font-size: 22rpx;
		color: #aaa;
		margin-bottom: 12rpx;
		background: #f7f8fa;
		display: inline-block;
		padding: 4rpx 12rpx;
		border-radius: 6rpx;
	}

	.product-bottom {
		display: flex;
		justify-content: space-between;
		align-items: center;
	}

	.product-price {
		color: #f5433d;
		font-size: 34rpx;
		font-weight: 700;
	}

	/* 数量控制 */
	.quantity-control {
		display: flex;
		align-items: center;
		gap: 0;
		background: #f7f8fa;
		border-radius: 28rpx;
		overflow: hidden;
	}

	.qty-btn {
		width: 52rpx;
		height: 52rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		color: #555;
		font-size: 32rpx;
		font-weight: 500;
	}

	.qty-num {
		min-width: 48rpx;
		text-align: center;
		font-size: 28rpx;
		font-weight: 600;
		color: #1a1a1a;
	}

	/* 空购物车 */
	.empty-cart {
		padding-top: 200rpx;
		display: flex;
		flex-direction: column;
		align-items: center;
	}

	.empty-icon {
		font-size: 120rpx;
		margin-bottom: 30rpx;
		opacity: 0.4;
	}

	.empty-text {
		font-size: 30rpx;
		color: #bbb;
		margin-bottom: 20rpx;
	}

	.go-shopping-btn {
		background: linear-gradient(135deg, #4CAF50, #66BB6A);
		color: #fff;
		padding: 22rpx 70rpx;
		border-radius: 50rpx;
		font-size: 30rpx;
		font-weight: 600;
		margin-top: 20rpx;
		box-shadow: 0 6rpx 20rpx rgba(76,175,80,0.3);
	}

/* 底部结算栏 */
	.cart-footer {
		position: fixed;
		bottom: 0;
		left: 0;
		right: 0;
		background: #fff;
		padding: 20rpx 32rpx;
		box-shadow: 0 -2rpx 20rpx rgba(0, 0, 0, 0.08);
		display: flex;
		justify-content: space-between;
		align-items: center;
		z-index: 100;
	}

	.footer-left {
		display: flex;
		align-items: center;
	}

	.all-text {
		font-size: 28rpx;
		color: #555;
		margin-left: 12rpx;
		font-weight: 500;
	}

	.footer-right {
		display: flex;
		align-items: center;
		gap: 24rpx;
	}

	.total-info {
		display: flex;
		flex-direction: column;
		align-items: flex-end;
	}

	.total-label {
		font-size: 22rpx;
		color: #999;
	}

	.total-price {
		color: #f5433d;
		font-size: 38rpx;
		font-weight: 800;
		line-height: 1.1;
	}

	.checkout-btn {
		background: linear-gradient(135deg, #4CAF50, #43A047);
		color: #fff;
		padding: 22rpx 44rpx;
		border-radius: 50rpx;
		font-size: 30rpx;
		font-weight: 700;
		box-shadow: 0 6rpx 16rpx rgba(76,175,80,0.35);
		min-width: 180rpx;
		text-align: center;
	}

	.delete-btn {
		background: linear-gradient(135deg, #f5433d, #e53935);
		color: #fff;
		padding: 22rpx 44rpx;
		border-radius: 50rpx;
		font-size: 30rpx;
		font-weight: 700;
		box-shadow: 0 6rpx 16rpx rgba(245,67,61,0.3);
		min-width: 180rpx;
		text-align: center;
	}
</style>


<template>
	<view class="address-page">
		<!-- 地址列表 -->
		<view class="address-list" v-if="addressList.length > 0">
			<view class="address-item" v-for="(address, index) in addressList" :key="address.id">
				<view class="address-content" @click="selectAddress(address)">
					<!-- 地址信息 -->
					<view class="address-info">
						<view class="address-top">
							<text class="address-name">{{ address.name }}</text>
							<text class="address-phone">{{ address.phone }}</text>
							<view class="default-tag" v-if="address.isDefault">默认</view>
						</view>
						<text class="address-detail">{{ address.fullAddress }}</text>
					</view>

					<!-- 选中图标 -->
					<view class="select-icon" v-if="selectMode && selectedId === address.id">
						<text>✓</text>
					</view>
				</view>

				<!-- 操作按钮 -->
				<view class="address-actions">
					<view class="action-btn set-default" @click="setDefault(address)" v-if="!address.isDefault">
						<text>设为默认</text>
					</view>
					<view class="action-btn edit-btn" @click="editAddress(address)">
						<text>✏️ 编辑</text>
					</view>
					<view class="action-btn delete-btn" @click="deleteAddress(address)">
						<text>🗑️ 删除</text>
					</view>
				</view>
			</view>
		</view>

		<!-- 空状态-->
		<view class="empty-address" v-else>
			<text class="empty-icon">📍</text>
			<text class="empty-text">暂无收货地址</text>
			<text class="empty-tip">添加收货地址，方便快速下单</text>
		</view>

		<!-- 底部按钮 -->
		<view class="bottom-bar">
			<view class="add-btn" @click="addAddress">
				<text>+ 新增收货地址</text>
			</view>
		</view>
	</view>
</template>

<script>
	import { addressAPI } from '@/utils/api.js'

	export default {
		data() {
			return {
				selectMode: false,
				selectedId: 0,
				addressList: [],
				loading: false
			}
		},
		onLoad(options) {
			if (options.select) {
				this.selectMode = true
				this.selectedId = parseInt(options.current) || 0
			}
			this.loadAddressList()
		},
		onShow() {
			this.loadAddressList()
		},
		methods: {
			// 从后端加载地址列表
			async loadAddressList() {
				this.loading = true
				try {
					const list = await addressAPI.list()
					this.addressList = (list || []).map(addr => ({
						...addr,
						fullAddress: [addr.province, addr.city, addr.district, addr.detail].filter(Boolean).join(' ')
					}))
				} catch (e) {
					uni.showToast({ title: '地址加载失败', icon: 'none' })
				} finally {
					this.loading = false
				}
			},

			// 选择地址（选择模式下回传给上一页碉級
			selectAddress(address) {
				if (this.selectMode) {
					const pages = getCurrentPages()
					const prevPage = pages[pages.length - 2]
					if (prevPage) {
						prevPage.$vm.currentAddress = address
					}
					uni.navigateBack()
				}
			},

			addAddress() {
				uni.navigateTo({ url: '/pages/address/edit' })
			},

			editAddress(address) {
				uni.navigateTo({ url: '/pages/address/edit?id=' + address.id })
			},

			// 删除地址
			deleteAddress(address) {
				uni.showModal({
					title: '提示',
					content: '确认删除该地址？',
					success: async (res) => {
						if (res.confirm) {
							try {
								await addressAPI.remove(address.id)
								await this.loadAddressList()
								uni.showToast({ title: '已删除', icon: 'success' })
							} catch (e) {}
						}
					}
				})
			},

			// 设为默认
			async setDefault(address) {
				try {
					await addressAPI.setDefault(address.id)
					await this.loadAddressList()
					uni.showToast({ title: '已设为默认', icon: 'success' })
				} catch (e) {}
			}
		}
	}
</script>

<style lang="scss" scoped>
	.address-page {
		min-height: 100vh;
		background: #F5F5F5;
		padding-bottom: 120rpx;
	}

	/* 地址列表 */
	.address-list {
		padding: 20rpx;
	}

	.address-item {
		background: #fff;
		border-radius: 16rpx;
		margin-bottom: 20rpx;
		overflow: hidden;
	}

	.address-content {
		padding: 30rpx;
		display: flex;
		align-items: center;
		gap: 20rpx;
	}

	.address-info {
		flex: 1;
	}

	.address-top {
		display: flex;
		align-items: center;
		margin-bottom: 15rpx;
		gap: 20rpx;
	}

	.address-name {
		font-size: 32rpx;
		font-weight: 600;
		color: #333;
	}

	.address-phone {
		font-size: 28rpx;
		color: #666;
	}

	.default-tag {
		background: #4CAF50;
		color: #fff;
		font-size: 20rpx;
		padding: 4rpx 12rpx;
		border-radius: 6rpx;
	}

	.address-detail {
		font-size: 26rpx;
		color: #666;
		line-height: 1.6;
	}

	.select-icon {
		width: 48rpx;
		height: 48rpx;
		background: #4CAF50;
		border-radius: 50%;
		display: flex;
		align-items: center;
		justify-content: center;
		color: #fff;
		font-size: 28rpx;
		flex-shrink: 0;
	}

	/* 操作按钮 */
	.address-actions {
		padding: 20rpx 30rpx;
		border-top: 1rpx solid #F5F5F5;
		display: flex;
		gap: 20rpx;
	}

	.action-btn {
		flex: 1;
		text-align: center;
		padding: 16rpx 0;
		border-radius: 8rpx;
		font-size: 26rpx;
		border: 1rpx solid #E0E0E0;
		color: #666;
	}

	.set-default {
		border-color: #4CAF50;
		color: #4CAF50;
	}

	.edit-btn {
		border-color: #2196F3;
		color: #2196F3;
	}

	.delete-btn {
		border-color: #FF4444;
		color: #FF4444;
	}

	/* 空状态*/
	.empty-address {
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

	.add-btn {
		background: #4CAF50;
		color: #fff;
		text-align: center;
		padding: 24rpx;
		border-radius: 50rpx;
		font-size: 28rpx;
		font-weight: 600;
	}
</style>


<template>
	<view class="skeleton">
		<!-- 商品列表骨架屏 -->
		<view class="skeleton-product" v-if="type === 'product'">
			<view class="skeleton-item" v-for="n in count" :key="n">
				<view class="skeleton-img skeleton-animated"></view>
				<view class="skeleton-content">
					<view class="skeleton-title skeleton-animated"></view>
					<view class="skeleton-desc skeleton-animated"></view>
					<view class="skeleton-footer">
						<view class="skeleton-price skeleton-animated"></view>
						<view class="skeleton-btn skeleton-animated"></view>
					</view>
				</view>
			</view>
		</view>

		<!-- 订单列表骨架屏 -->
		<view class="skeleton-order" v-else-if="type === 'order'">
			<view class="skeleton-item" v-for="n in count" :key="n">
				<view class="skeleton-header">
					<view class="skeleton-text skeleton-animated" style="width: 200rpx;"></view>
					<view class="skeleton-text skeleton-animated" style="width: 100rpx;"></view>
				</view>
				<view class="skeleton-body">
					<view class="skeleton-img skeleton-animated"></view>
					<view class="skeleton-info">
						<view class="skeleton-text skeleton-animated"></view>
						<view class="skeleton-text skeleton-animated" style="width: 60%;"></view>
					</view>
				</view>
				<view class="skeleton-footer">
					<view class="skeleton-text skeleton-animated" style="width: 120rpx;"></view>
					<view class="skeleton-text skeleton-animated" style="width: 100rpx;"></view>
				</view>
			</view>
		</view>

		<!-- 骑手任务骨架屏 -->
		<view class="skeleton-rider" v-else-if="type === 'rider'">
			<view class="skeleton-item sk-rider-item" v-for="n in count" :key="n">
				<view class="sk-top">
					<view class="skeleton-text skeleton-animated" style="width:200rpx;height:28rpx"></view>
					<view class="skeleton-text skeleton-animated" style="width:90rpx;height:28rpx;border-radius:14rpx"></view>
				</view>
				<view class="sk-addr-row" v-for="a in 2" :key="a">
					<view class="sk-dot skeleton-animated"></view>
					<view class="skeleton-text skeleton-animated" style="flex:1;height:26rpx"></view>
				</view>
				<view class="sk-row">
					<view class="skeleton-text skeleton-animated" style="width:180rpx;height:24rpx"></view>
					<view class="skeleton-text skeleton-animated" style="width:120rpx;height:60rpx;border-radius:30rpx"></view>
				</view>
			</view>
		</view>

		<!-- 看板骨架屏 -->
		<view class="skeleton-dashboard" v-else-if="type === 'dashboard'">
			<view class="sk-banner skeleton-animated"></view>
			<view class="sk-stats-row">
				<view class="sk-stat skeleton-animated" v-for="n in 4" :key="n"></view>
			</view>
			<view class="sk-chart skeleton-animated"></view>
		</view>

		<!-- 通用列表骨架屏 -->
		<view class="skeleton-list" v-else>
			<view class="skeleton-item" v-for="n in count" :key="n">
				<view class="skeleton-line skeleton-animated"></view>
				<view class="skeleton-line skeleton-animated" style="width: 80%;"></view>
				<view class="skeleton-line skeleton-animated" style="width: 60%;"></view>
			</view>
		</view>
	</view>
</template>

<script>
	export default {
		name: 'Skeleton',
		props: {
			// 骨架屏类型：product-商品 order-订单 list-列表
			type: {
				type: String,
				default: 'list'
			},
			// 显示数量
			count: {
				type: Number,
				default: 3
			}
		}
	}
</script>

<style lang="scss" scoped>
	.skeleton {
		padding: 20rpx;
	}

	/* 商品骨架屏 */
	.skeleton-product .skeleton-item {
		background: #fff;
		border-radius: 16rpx;
		padding: 24rpx;
		margin-bottom: 20rpx;
		display: flex;
		gap: 20rpx;
	}

	.skeleton-img {
		width: 200rpx;
		height: 200rpx;
		border-radius: 12rpx;
		background: #f0f0f0;
		flex-shrink: 0;
	}

	.skeleton-content {
		flex: 1;
		display: flex;
		flex-direction: column;
		justify-content: space-between;
	}

	.skeleton-title {
		width: 100%;
		height: 32rpx;
		border-radius: 4rpx;
		background: #f0f0f0;
	}

	.skeleton-desc {
		width: 80%;
		height: 24rpx;
		border-radius: 4rpx;
		background: #f0f0f0;
	}

	.skeleton-footer {
		display: flex;
		justify-content: space-between;
		align-items: center;
	}

	.skeleton-price {
		width: 100rpx;
		height: 36rpx;
		border-radius: 4rpx;
		background: #f0f0f0;
	}

	.skeleton-btn {
		width: 60rpx;
		height: 60rpx;
		border-radius: 50%;
		background: #f0f0f0;
	}

	/* 订单骨架屏 */
	.skeleton-order .skeleton-item {
		background: #fff;
		border-radius: 16rpx;
		padding: 24rpx;
		margin-bottom: 20rpx;
	}

	.skeleton-header {
		display: flex;
		justify-content: space-between;
		margin-bottom: 20rpx;
		padding-bottom: 20rpx;
		border-bottom: 1rpx solid #f0f0f0;
	}

	.skeleton-body {
		display: flex;
		gap: 20rpx;
		margin-bottom: 20rpx;
	}

	.skeleton-body .skeleton-img {
		width: 120rpx;
		height: 120rpx;
	}

	.skeleton-info {
		flex: 1;
		display: flex;
		flex-direction: column;
		gap: 15rpx;
	}

	.skeleton-text {
		height: 28rpx;
		border-radius: 4rpx;
		background: #f0f0f0;
	}

	/* 通用列表骨架屏 */
	.skeleton-list .skeleton-item {
		background: #fff;
		border-radius: 16rpx;
		padding: 30rpx;
		margin-bottom: 20rpx;
	}

	.skeleton-line {
		height: 28rpx;
		border-radius: 4rpx;
		background: #f0f0f0;
		margin-bottom: 15rpx;

		&:last-child {
			margin-bottom: 0;
		}
	}

	/* 骑手任务骨架 */
	.sk-rider-item { background: #fff; border-radius: 20rpx; padding: 24rpx 28rpx; margin-bottom: 20rpx; display: flex; flex-direction: column; gap: 18rpx; }
	.sk-top { display: flex; justify-content: space-between; align-items: center; }
	.sk-addr-row { display: flex; align-items: center; gap: 16rpx; }
	.sk-dot { width: 18rpx; height: 18rpx; border-radius: 50%; flex-shrink: 0; background: #f0f0f0; }
	.sk-row { display: flex; justify-content: space-between; align-items: center; }

	/* 看板骨架 */
	.sk-banner { height: 180rpx; border-radius: 20rpx; margin-bottom: 20rpx; }
	.sk-stats-row { display: flex; gap: 16rpx; margin-bottom: 20rpx; }
	.sk-stat { flex: 1; height: 120rpx; border-radius: 16rpx; }
	.sk-chart { height: 300rpx; border-radius: 20rpx; }

	/* 动画效果 */
	.skeleton-animated {
		animation: skeleton-loading 1.5s ease-in-out infinite;
		background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
		background-size: 200% 100%;
	}

	@keyframes skeleton-loading {
		0% {
			background-position: 200% 0;
		}
		100% {
			background-position: -200% 0;
		}
	}
</style>


<template>
	<view class="empty-state">
		<text class="es-icon">{{ icon }}</text>
		<text class="es-title">{{ title }}</text>
		<text class="es-sub" v-if="sub">{{ sub }}</text>
		<view class="es-btn" v-if="btnText" @click="$emit('action')">{{ btnText }}</view>
	</view>
</template>

<script>
export default {
	name: 'empty-state',
	props: {
		/** 显示的 emoji 图标 */
		icon: { type: String, default: '📭' },
		/** 主标题 */
		title: { type: String, default: '暂无数据' },
		/** 副标题/提示文字 */
		sub: { type: String, default: '' },
		/** 操作按钮文字（不传则不显示按钮） */
		btnText: { type: String, default: '' }
	},
	emits: ['action']
}
</script>

<style scoped>
.empty-state {
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	padding: 120rpx 60rpx;
	gap: 18rpx;
}
.es-icon {
	font-size: 110rpx;
	opacity: 0.45;
	line-height: 1;
}
.es-title {
	font-size: 30rpx;
	color: #bbb;
	font-weight: 600;
	text-align: center;
}
.es-sub {
	font-size: 24rpx;
	color: #ccc;
	text-align: center;
	line-height: 1.6;
}
.es-btn {
	margin-top: 12rpx;
	background: #4CAF50;
	color: #fff;
	font-size: 26rpx;
	padding: 16rpx 48rpx;
	border-radius: 50rpx;
	font-weight: 600;
}
</style>

<template>
	<view class="page">
		<view class="group-tabs">
			<view v-for="(g, i) in groups" :key="i"
				:class="['group-tab', currentGroup === g.value ? 'active' : '']"
				@click="currentGroup = g.value; loadConfigs()">
				{{ g.label }}
			</view>
		</view>

		<view class="config-list">
			<view class="config-item" v-for="(c, i) in list" :key="i">
				<view class="config-meta">
					<text class="config-name">{{ c.configName }}</text>
					<text class="config-key">[{{ c.configKey }}]</text>
					<text class="config-remark" v-if="c.remark">{{ c.remark }}</text>
				</view>
				<view class="config-value-row">
					<input
						class="config-input"
						v-model="c.configValue"
						:placeholder="'请输入' + c.configName"
					/>
					<view class="save-btn" @click="saveConfig(c)">保存</view>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
export default {
	data() {
		return {
			list: [],
			currentGroup: 'basic',
			groups: [
				{ label: '基础设置', value: 'basic' },
				{ label: '订单设置', value: 'order' },
				{ label: '库存设置', value: 'stock' },
				{ label: '联系方式', value: 'contact' },
				{ label: '关于平台', value: 'about' },
			]
		}
	},
	onLoad() { this.loadConfigs() },
	methods: {
		async loadConfigs() {
			try {
				this.list = await this.$api.adminAPI.configs(this.currentGroup)
			} catch (e) {}
		},
		async saveConfig(c) {
			await this.$api.adminAPI.updateConfig(c.configKey, { configValue: c.configValue })
			uni.showToast({ title: '保存成功', icon: 'success' })
		}
	}
}
</script>

<style lang="scss" scoped>
.page { min-height: 100vh; background: #F0F4FF; }
.group-tabs {
	display: flex; background: #fff; overflow-x: scroll; padding: 0 16rpx;
	border-bottom: 1rpx solid #eee;
	&::-webkit-scrollbar { display: none; }
}
.group-tab {
	flex-shrink: 0; height: 88rpx; padding: 0 24rpx;
	display: flex; align-items: center;
	font-size: 26rpx; color: #666; border-bottom: 4rpx solid transparent;
	&.active { color: #1976D2; border-bottom-color: #1976D2; font-weight: 600; }
}

.config-list { padding: 24rpx; display: flex; flex-direction: column; gap: 16rpx; }
.config-item {
	background: #fff; border-radius: 16rpx; padding: 24rpx;
	box-shadow: 0 2rpx 8rpx rgba(0,0,0,0.05);
}
.config-meta { margin-bottom: 16rpx; }
.config-name { font-size: 28rpx; font-weight: 600; color: #222; display: block; margin-bottom: 4rpx; }
.config-key { font-size: 22rpx; color: #999; display: block; margin-bottom: 4rpx; }
.config-remark { font-size: 22rpx; color: #aaa; display: block; }
.config-value-row { display: flex; gap: 16rpx; align-items: center; }
.config-input {
	flex: 1; height: 80rpx; background: #F5F7FA; border-radius: 10rpx;
	padding: 0 20rpx; font-size: 26rpx;
}
.save-btn {
	height: 80rpx; padding: 0 28rpx; background: #1976D2; color: #fff;
	border-radius: 10rpx; display: flex; align-items: center;
	font-size: 26rpx; flex-shrink: 0;
}
</style>

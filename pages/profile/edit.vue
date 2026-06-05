<template>
	<view class="edit-page">
		<!-- 头像 -->
		<view class="section-card">
			<view class="row-item" @click="chooseAvatar">
				<text class="row-label">头像</text>
				<view class="row-right">
					<view class="avatar-wrap">
						<image v-if="form.avatar" :src="avatarUrl" class="avatar-img" mode="aspectFill" />
						<view v-else class="avatar-placeholder"><text>👤</text></view>
					</view>
					<text class="row-arrow">›</text>
				</view>
			</view>
		</view>

		<!-- 基本信息 -->
		<view class="section-card">
			<view class="row-item">
				<text class="row-label">昵称</text>
				<input class="row-input" v-model="form.nickname" placeholder="请输入昵称" maxlength="20" />
			</view>
			<view class="row-item">
				<text class="row-label">手机号</text>
				<text class="row-value disabled">{{ maskedPhone }}</text>
			</view>
		</view>

		<!-- 修改密码 -->
		<view class="section-card">
			<view class="section-title">修改密码（选填）</view>
			<view class="row-item">
				<text class="row-label">旧密码</text>
				<input class="row-input" v-model="pwd.old" password placeholder="请输入旧密码" />
			</view>
			<view class="row-item">
				<text class="row-label">新密码</text>
				<input class="row-input" v-model="pwd.newPwd" password placeholder="至少6位" />
			</view>
			<view class="row-item">
				<text class="row-label">确认密码</text>
				<input class="row-input" v-model="pwd.confirm" password placeholder="再次输入新密码" />
			</view>
		</view>

		<!-- 保存按钮 -->
		<view class="save-btn" :class="{ loading: saving }" @click="save">
			<text>{{ saving ? '保存中...' : '保存修改' }}</text>
		</view>
	</view>
</template>

<script>
	import { authAPI } from '@/utils/api.js'
	import { uploadImage, getImageUrl } from '@/utils/api.js'

	export default {
		data() {
			return {
				saving: false,
				phone: '',
				form: { nickname: '', avatar: '' },
				pwd: { old: '', newPwd: '', confirm: '' }
			}
		},
	computed: {
		maskedPhone() {
			return this.phone ? this.phone.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2') : '未绑定'
		},
		avatarUrl() {
			const av = this.form.avatar
			if (!av) return ''
			return getImageUrl(av) || av
		}
	},
		onLoad() {
			this.loadInfo()
		},
		methods: {
			async loadInfo() {
				try {
					const res = await authAPI.getInfo()
					this.form.nickname = res.nickname || ''
					this.form.avatar   = res.avatar   || ''
					this.phone = res.phone || ''
				} catch (e) {}
			},
			chooseAvatar() {
				uni.chooseImage({
					count: 1,
					sizeType: ['compressed'],
					sourceType: ['album', 'camera'],
					success: async (res) => {
						const path = res.tempFilePaths[0]
						uni.showLoading({ title: '上传中...' })
						try {
							const url = await uploadImage(path)
							this.form.avatar = url
						} catch (e) {
							uni.showToast({ title: '上传失败', icon: 'none' })
						} finally {
							uni.hideLoading()
						}
					}
				})
			},
			async save() {
				if (!this.form.nickname.trim()) {
					uni.showToast({ title: '昵称不能为空', icon: 'none' })
					return
				}
				// 如果填写了密码相关字段，进行校验
				const hasPwd = this.pwd.old || this.pwd.newPwd || this.pwd.confirm
				if (hasPwd) {
					if (!this.pwd.old) { uni.showToast({ title: '请输入旧密码', icon: 'none' }); return }
					if (this.pwd.newPwd.length < 6) { uni.showToast({ title: '新密码至少6位', icon: 'none' }); return }
					if (this.pwd.newPwd !== this.pwd.confirm) { uni.showToast({ title: '两次密码不一致', icon: 'none' }); return }
				}
				this.saving = true
				try {
						// 更新昵称/头像
					await this.$api.authAPI.updateProfile({
						nickname: this.form.nickname,
						avatar: this.form.avatar
					})
					// 如果有密码变更
					if (hasPwd) {
						await authAPI.changePassword({ oldPassword: this.pwd.old, newPassword: this.pwd.newPwd })
					}
					uni.showToast({ title: '保存成功', icon: 'success' })
					setTimeout(() => uni.navigateBack(), 800)
				} catch (e) {
					// 错误已由 api.js 统一提示
				} finally {
					this.saving = false
				}
			}
		}
	}
</script>

<style lang="scss" scoped>
.edit-page {
	min-height: 100vh;
	background: #F5F5F5;
	padding-bottom: 40rpx;
}

.section-card {
	background: #fff;
	margin: 20rpx;
	border-radius: 16rpx;
	padding: 0 30rpx;
}

.section-title {
	font-size: 26rpx;
	color: #999;
	padding: 24rpx 0 8rpx;
}

.row-item {
	display: flex;
	align-items: center;
	justify-content: space-between;
	padding: 28rpx 0;
	border-bottom: 1rpx solid #f5f5f5;
	&:last-child { border-bottom: none; }
}

.row-label {
	font-size: 28rpx;
	color: #333;
	flex-shrink: 0;
	width: 140rpx;
}

.row-input {
	flex: 1;
	font-size: 28rpx;
	color: #333;
	text-align: right;
}

.row-value {
	flex: 1;
	font-size: 28rpx;
	color: #333;
	text-align: right;
	&.disabled { color: #999; }
}

.row-right {
	display: flex;
	align-items: center;
	gap: 16rpx;
}

.row-arrow {
	font-size: 36rpx;
	color: #ccc;
}

/* 头像 */
.avatar-wrap {
	width: 100rpx;
	height: 100rpx;
	border-radius: 50%;
	overflow: hidden;
}
.avatar-img {
	width: 100%;
	height: 100%;
}
.avatar-placeholder {
	width: 100%;
	height: 100%;
	background: #e8f5e9;
	display: flex;
	align-items: center;
	justify-content: center;
	font-size: 48rpx;
}

/* 保存按钮 */
.save-btn {
	margin: 40rpx 30rpx 20rpx;
	background: #4CAF50;
	border-radius: 50rpx;
	padding: 28rpx;
	text-align: center;
	font-size: 32rpx;
	color: #fff;
	font-weight: 600;
	&.loading { background: #aaa; }
}
</style>

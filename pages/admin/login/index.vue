<template>
	<view class="login-page">
		<view class="logo-area">
			<text class="logo-icon">🏛️</text>
			<text class="logo-title">平台管理后台</text>
			<text class="logo-sub">社区生鲜配送管理系统</text>
		</view>

		<view class="form-card">
			<view class="form-item">
				<text class="label">管理员账号</text>
				<input class="input" v-model="form.account" placeholder="请输入管理员账号" />
			</view>
			<view class="form-item">
				<text class="label">登录密码</text>
				<input class="input" v-model="form.password" password placeholder="请输入密码" />
			</view>
			<view class="login-btn" @click="login">
				<text>{{ loading ? '登录中...' : '登录' }}</text>
			</view>
		</view>

	</view>
</template>

<script>
export default {
	data() {
		return {
			form: { account: 'admin', password: '123456' },
			loading: false
		}
	},
	methods: {
		async login() {
			if (!this.form.account || !this.form.password) {
				return uni.showToast({ title: '请填写账号密码', icon: 'none' })
			}
			this.loading = true
			try {
				const res = await this.$api.authAPI.login({
					account: this.form.account,
					password: this.form.password,
					role: 'admin'
				})
				uni.setStorageSync('adminToken', res.token)
				uni.setStorageSync('adminName', res.name)
				uni.setStorageSync('userRole', 'admin')
				uni.reLaunch({ url: '/pages/admin/home/index' })
			} catch (e) {
				uni.showToast({ title: e.message || '登录失败', icon: 'none' })
			} finally {
				this.loading = false
			}
		}
	}
}
</script>

<style lang="scss" scoped>
.login-page {
	min-height: 100vh;
	background: linear-gradient(135deg, #1565C0, #1976D2, #42A5F5);
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	padding: 60rpx 40rpx;
}

.logo-area {
	display: flex;
	flex-direction: column;
	align-items: center;
	margin-bottom: 80rpx;
}
.logo-icon { font-size: 120rpx; margin-bottom: 20rpx; }
.logo-title { font-size: 48rpx; font-weight: 700; color: #fff; margin-bottom: 8rpx; }
.logo-sub { font-size: 24rpx; color: rgba(255,255,255,0.7); }

.form-card {
	width: 100%;
	background: #fff;
	border-radius: 24rpx;
	padding: 48rpx 40rpx;
	box-shadow: 0 20rpx 60rpx rgba(0,0,0,0.2);
}

.form-item {
	margin-bottom: 32rpx;
}
.label { font-size: 26rpx; color: #666; margin-bottom: 12rpx; display: block; }
.input {
	width: 100%;
	height: 88rpx;
	background: #F5F7FA;
	border-radius: 12rpx;
	padding: 0 24rpx;
	font-size: 28rpx;
	color: #333;
	box-sizing: border-box;
}

.login-btn {
	width: 100%;
	height: 96rpx;
	background: linear-gradient(90deg, #1565C0, #42A5F5);
	border-radius: 48rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	margin-top: 16rpx;
	text { font-size: 32rpx; color: #fff; font-weight: 600; letter-spacing: 4rpx; }
}

.hint { font-size: 24rpx; color: rgba(255,255,255,0.7); margin-top: 40rpx; }
</style>

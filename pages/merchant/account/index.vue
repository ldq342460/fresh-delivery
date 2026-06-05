<template>
	<view class="account-page">
		<!-- 账号信息卡片 -->
		<view class="info-card">
			<view class="avatar-row">
			<view class="avatar-wrap">
				<image v-if="info.logo" :src="getImgUrl(info.logo)" class="avatar-img" mode="aspectFill" />
				<view v-else class="avatar-default"><text>🏪</text></view>
			</view>
				<view class="name-block">
					<text class="shop-name">{{ info.name || '我的店铺' }}</text>
					<text class="shop-phone">账号：{{ info.phone || info.username || '-' }}</text>
					<view :class="['status-tag', info.isOpen ? 'open' : 'closed']">
						<text>{{ info.isOpen ? '营业中' : '已打烊' }}</text>
					</view>
				</view>
			</view>
		</view>

		<!-- 账号信息列表 -->
		<view class="section-card">
			<view class="list-item">
				<text class="item-label">店铺名称</text>
				<text class="item-value">{{ info.name || '-' }}</text>
			</view>
			<view class="list-item">
				<text class="item-label">联系电话</text>
				<text class="item-value">{{ info.phone || '-' }}</text>
			</view>
			<view class="list-item">
				<text class="item-label">店铺描述</text>
				<text class="item-value">{{ info.description || '未填写' }}</text>
			</view>
			<view class="list-item">
				<text class="item-label">店铺公告</text>
				<text class="item-value">{{ info.notice || '未填写' }}</text>
			</view>
			<view class="list-item">
				<text class="item-label">注册时间</text>
				<text class="item-value">{{ fmtTime(info.createdAt) }}</text>
			</view>
		</view>

		<!-- 安全设置 -->
		<view class="section-card">
			<text class="card-title">安全设置</text>
			<view class="list-item arrow-item" @click="showPwdDialog = true">
				<text class="item-label">修改密码</text>
				<text class="item-arrow">›</text>
			</view>
		</view>

		<!-- 修改密码弹窗 -->
		<view class="dialog-mask" v-if="showPwdDialog" @click="closePwdDialog">
			<view class="dialog-box">
				<text class="dialog-title">修改密码</text>

				<view class="form-item">
					<text class="form-label">原密码</text>
					<input class="form-input" v-model="pwdForm.old" type="safe-password" placeholder="请输入原密码" />
				</view>
				<view class="form-item">
					<text class="form-label">新密码</text>
					<input class="form-input" v-model="pwdForm.new1" type="safe-password" placeholder="请输入新密码（6位以上）" />
				</view>
				<view class="form-item">
					<text class="form-label">确认新密码</text>
					<input class="form-input" v-model="pwdForm.new2" type="safe-password" placeholder="再次输入新密码" />
				</view>

				<view class="dialog-btns">
					<view class="dialog-btn cancel" @click="closePwdDialog">取消</view>
					<view class="dialog-btn confirm" @click="submitChangePwd">确认修改</view>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	import { getImageUrl } from '@/utils/api.js'
	export default {
		data() {
			return {
				info: {},
				showPwdDialog: false,
				pwdForm: { old: '', new1: '', new2: '' }
			}
		},
		onShow() {
			this.loadInfo()
		},
		methods: {
		async loadInfo() {
			try {
				const res = await this.$api.merchantAPI.info()
				this.info = res || {}
			} catch (e) {
				console.error('加载账号信息失败', e)
			}
		},
		getImgUrl(path) {
			return getImageUrl(path)
		},
		fmtTime(t) {
				if (!t) return '-'
				return String(t).replace('T', ' ').slice(0, 10)
			},
			closePwdDialog() {
				this.showPwdDialog = false
				this.pwdForm = { old: '', new1: '', new2: '' }
			},
			async submitChangePwd() {
				const { old, new1, new2 } = this.pwdForm
				if (!old) return uni.showToast({ title: '请输入原密码', icon: 'none' })
				if (!new1 || new1.length < 6) return uni.showToast({ title: '新密码不能少于6位', icon: 'none' })
				if (new1 !== new2) return uni.showToast({ title: '两次输入的密码不一致', icon: 'none' })
				try {
					await this.$api.merchantAPI.changePassword({ oldPassword: old, newPassword: new1 })
					uni.showToast({ title: '密码修改成功', icon: 'success' })
					this.closePwdDialog()
					// 修改成功后重新登录
					setTimeout(() => {
						uni.showModal({
							title: '提示',
							content: '密码已更新，请重新登录',
							showCancel: false,
							success: () => {
								uni.removeStorageSync('merchantToken')
								uni.reLaunch({ url: '/pages/login/login' })
							}
						})
					}, 800)
				} catch (e) {
					uni.showToast({ title: e?.message || '修改失败，请检查原密码', icon: 'none' })
				}
			}
		}
	}
</script>

<style scoped>
.account-page {
	min-height: 100vh;
	background: #F5F5F5;
	padding-bottom: 60rpx;
}

.info-card {
	background: linear-gradient(135deg, #FF6B35, #FF8C5A);
	padding: 48rpx 30rpx 40rpx;
}
.avatar-row {
	display: flex;
	align-items: center;
	gap: 28rpx;
}
.avatar-wrap {
	width: 110rpx;
	height: 110rpx;
	border-radius: 50%;
	overflow: hidden;
	border: 4rpx solid rgba(255,255,255,0.5);
	flex-shrink: 0;
}
.avatar-img { width: 100%; height: 100%; }
.avatar-default {
	width: 100%; height: 100%;
	background: rgba(255,255,255,0.2);
	display: flex; align-items: center; justify-content: center;
	font-size: 56rpx;
}
.name-block {
	display: flex;
	flex-direction: column;
	gap: 8rpx;
}
.shop-name { font-size: 36rpx; font-weight: 700; color: #fff; }
.shop-phone { font-size: 24rpx; color: rgba(255,255,255,0.85); }
.status-tag {
	display: inline-block;
	padding: 4rpx 20rpx;
	border-radius: 20rpx;
	font-size: 22rpx;
	font-weight: 600;
	width: fit-content;
}
.status-tag.open { background: rgba(255,255,255,0.25); color: #fff; }
.status-tag.closed { background: rgba(0,0,0,0.15); color: rgba(255,255,255,0.7); }

.section-card {
	background: #fff;
	margin: 20rpx;
	border-radius: 20rpx;
	padding: 0 30rpx;
}
.card-title {
	display: block;
	font-size: 26rpx;
	font-weight: 600;
	color: #999;
	padding: 24rpx 0 8rpx;
	letter-spacing: 1rpx;
}
.list-item {
	display: flex;
	justify-content: space-between;
	align-items: center;
	padding: 28rpx 0;
	border-bottom: 1rpx solid #f5f5f5;
}
.list-item:last-child { border-bottom: none; }
.item-label { font-size: 28rpx; color: #333; font-weight: 500; }
.item-value {
	font-size: 26rpx;
	color: #888;
	flex: 1;
	text-align: right;
	margin-left: 20rpx;
}
.arrow-item { cursor: pointer; }
.item-arrow { font-size: 36rpx; color: #ccc; }

/* 弹窗 */
.dialog-mask {
	position: fixed; inset: 0;
	background: rgba(0,0,0,0.5);
	z-index: 999;
	display: flex; align-items: center; justify-content: center;
}
.dialog-box {
	width: 650rpx;
	background: #fff;
	border-radius: 24rpx;
	padding: 40rpx 36rpx;
}
.dialog-title {
	font-size: 34rpx;
	font-weight: 700;
	color: #333;
	text-align: center;
	display: block;
	margin-bottom: 36rpx;
}
.form-item { margin-bottom: 24rpx; }
.form-label { font-size: 26rpx; color: #666; display: block; margin-bottom: 10rpx; }
.form-input {
	width: 100%;
	height: 80rpx;
	background: #f8f8f8;
	border-radius: 12rpx;
	padding: 0 24rpx;
	font-size: 28rpx;
	color: #333;
	box-sizing: border-box;
}
.dialog-btns {
	display: flex;
	gap: 20rpx;
	margin-top: 32rpx;
}
.dialog-btn {
	flex: 1;
	height: 88rpx;
	border-radius: 44rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	font-size: 30rpx;
	font-weight: 600;
}
.dialog-btn.cancel { background: #f5f5f5; color: #666; }
.dialog-btn.confirm { background: #FF6B35; color: #fff; }
</style>

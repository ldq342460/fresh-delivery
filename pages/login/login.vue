<template>
	<view class="page">

		<!-- ===================== PAGE 1：身份选择 ===================== -->
		<view v-if="step === 'select'" class="sp">
			<image class="sp-bg-img" src="/static/images/login-bg.jpg" mode="aspectFill" />
			<view class="sp-overlay"></view>

			<view class="sp-brand">
				<view class="sp-logo-box"><text class="sp-logo-ico">🥬</text></view>
				<text class="sp-brand-name">社区生鲜配送</text>
				<text class="sp-brand-sub">新鲜直达 · 品质生活</text>
			</view>

			<view class="sp-btns">
				<view class="sp-btn" @click="selectRole('user')"><text class="sp-btn-txt">用 户 登 陆</text></view>
				<view class="sp-btn" @click="selectRole('merchant')"><text class="sp-btn-txt">商 户 登 陆</text></view>
				<view class="sp-btn" @click="selectRole('rider')"><text class="sp-btn-txt">骑 手 登 陆</text></view>
				<view class="sp-btn sp-btn-ghost" @click="selectRole('admin')"><text class="sp-btn-txt sp-btn-ghost-txt">管 理 员 登 陆</text></view>
			</view>

			<view class="sp-footer">
				<text class="sp-ft-text">登录即代表同意 </text>
				<text class="sp-ft-link">《服务协议》</text>
				<text class="sp-ft-text"> 与 </text>
				<text class="sp-ft-link">《隐私政策》</text>
			</view>
		</view>

	<!-- ===================== PAGE 2：登录 / 注册 ===================== -->
	<view v-else class="lp">

		<!-- 背景图 -->
		<image class="lp-bg-img" src="/static/images/login-bg.jpg" mode="aspectFill" />
		<view class="lp-overlay"></view>

		<scroll-view class="lp-scroll" scroll-y>

			<!-- 返回按钮 -->
			<view class="lp-nav">
				<view class="lp-back" @click="step = 'select'">
					<text class="lp-back-ico">‹</text>
				</view>
			</view>

			<!-- 图片展示占位 -->
			<view class="lp-top-space"></view>

			<!-- 白色卡片 -->
			<view class="lp-card">
				<text class="lp-card-title">{{ activeTab==='login' ? '欢迎登录' : '注册账号' }}</text>
				<text class="lp-card-sub">{{ currentRole.appName }}</text>

			<!-- ──── 登录表单 ──── -->
			<view v-if="activeTab==='login'" class="lp-form">
				<view class="lp-row">
					<text class="lp-lbl">{{ role==='admin'?'账　　号':'手机号码' }}</text>
					<input class="lp-inp" :type="role==='admin'?'text':'number'" v-model="loginForm.account"
						:placeholder="role==='admin'?'请输入管理员账号':'请输入手机号码'" :maxlength="role==='admin'?50:11"
						@focus="focusField='acc';showAccountList=true" @blur="focusField='';onAccountBlur()"
						placeholder-style="color:#C8CDD6;" />
				</view>
				<view class="hist-box" v-if="showAccountList && savedAccounts.length>0">
					<view class="hist-hd"><text class="hist-hd-l">最近登录</text><text class="hist-hd-r" @click.stop="clearSavedAccounts">清除</text></view>
					<view class="hist-row" v-for="(a,i) in savedAccounts" :key="i" @click.stop="fillAccount(a)">
						<view class="hist-av" :style="'background:'+currentRole.color"><text>{{ (a.name||a.account).charAt(0) }}</text></view>
						<view style="flex:1"><text class="hist-nm">{{ a.name||a.account }}</text><text class="hist-ph">{{ a.account }}</text></view>
						<text class="hist-arr">›</text>
					</view>
				</view>
				<view class="lp-sep"></view>
				<view class="lp-row">
					<text class="lp-lbl">登录密码</text>
					<input v-if="!showPwd" class="lp-inp" type="password" v-model="loginForm.password" placeholder="请输入登录密码"
						@focus="focusField='pwd'" @blur="focusField=''" placeholder-style="color:#C8CDD6;" />
					<input v-else class="lp-inp" type="text" v-model="loginForm.password" placeholder="请输入登录密码"
						@focus="focusField='pwd'" @blur="focusField=''" placeholder-style="color:#C8CDD6;" />
					<view class="lp-eye" @click="showPwd=!showPwd"><text class="lp-eye-ico">{{ showPwd?'👁':'🙈' }}</text></view>
				</view>
				<view class="lp-sep"></view>
				<view class="lp-opt-row">
					<view class="lp-remember" @click="rememberAccount=!rememberAccount">
						<view :class="['lp-ck',rememberAccount?'lp-ck-on':'']" :style="rememberAccount?'background:'+currentRole.color+';border-color:'+currentRole.color:''">
							<text v-if="rememberAccount" class="lp-ck-ico">✓</text>
						</view>
						<text class="lp-ck-txt">记住账号</text>
					</view>
					<text class="lp-forgot-txt" @click="role==='admin' ? showAdminForgot() : (showResetPwd=true)">忘记密码</text>
				</view>
				<button class="lp-btn" :loading="loading" @click="handleLogin"
					:style="'background:linear-gradient(120deg,'+currentRole.color+','+shadowColor+')'">登　录</button>
				<view class="lp-reg-hint" v-if="role!=='admin'">
					<text class="lp-reg-t">还不是我们的会员？</text>
					<text class="lp-reg-l" :style="'color:'+currentRole.color" @click="activeTab='register'">去注册</text>
				</view>
			</view>

			<!-- ──── 注册：用户 ──── -->
			<view v-if="activeTab==='register'&&role==='user'" class="lp-form">
				<view class="lp-back-login" @click="activeTab='login'">
					<text class="lp-back-login-ico">‹</text>
					<text class="lp-back-login-txt">返回登录</text>
				</view>
				<view class="lp-row">
					<text class="lp-lbl">手机号码</text>
					<input class="lp-inp" type="number" v-model="regForm.phone" placeholder="请输入手机号码" maxlength="11" @focus="focusField='r1'" @blur="focusField=''" placeholder-style="color:#C8CDD6;" />
				</view>
				<view class="lp-sep"></view>
				<view class="lp-row">
					<text class="lp-lbl">昵　　称</text>
					<input class="lp-inp" v-model="regForm.nickname" placeholder="请输入昵称" @focus="focusField='r2'" @blur="focusField=''" placeholder-style="color:#C8CDD6;" />
				</view>
				<view class="lp-sep"></view>
				<view class="lp-row">
					<text class="lp-lbl">设置密码</text>
					<input v-if="!showRegPwd" class="lp-inp" type="password" v-model="regForm.password" placeholder="至少6位" @focus="focusField='r3'" @blur="focusField=''" placeholder-style="color:#C8CDD6;" />
					<input v-else class="lp-inp" type="text" v-model="regForm.password" placeholder="至少6位" @focus="focusField='r3'" @blur="focusField=''" placeholder-style="color:#C8CDD6;" />
					<view class="lp-eye" @click="showRegPwd=!showRegPwd"><text class="lp-eye-ico">{{ showRegPwd?'👁':'🙈' }}</text></view>
				</view>
				<view class="lp-sep"></view>
				<view class="lp-row">
					<text class="lp-lbl">确认密码</text>
					<input class="lp-inp" type="password" v-model="regForm.confirmPassword" placeholder="再次输入密码" @focus="focusField='r4'" @blur="focusField=''" placeholder-style="color:#C8CDD6;" />
				</view>
				<view class="lp-sep"></view>
				<button class="lp-btn" :loading="loading" @click="handleRegister" :style="'background:linear-gradient(120deg,'+currentRole.color+','+shadowColor+')'">注　册</button>
				<view class="lp-reg-hint">
					<text class="lp-reg-t">已有账号？</text>
					<text class="lp-reg-l" :style="'color:'+currentRole.color" @click="activeTab='login'">去登录</text>
				</view>
			</view>

			<!-- ──── 注册：商户 ──── -->
			<view v-if="activeTab==='register'&&role==='merchant'" class="lp-form">
				<view class="lp-back-login" @click="activeTab='login'">
					<text class="lp-back-login-ico">‹</text>
					<text class="lp-back-login-txt">返回登录</text>
				</view>
				<view class="lp-notice"><text class="lp-notice-ico">📋</text><text class="lp-notice-txt">提交后由管理员审核，通过后方可登录</text></view>
				<view class="lp-row">
					<text class="lp-lbl">手机号码</text>
					<input class="lp-inp" type="number" v-model="regForm.phone" placeholder="请输入手机号码" maxlength="11" @focus="focusField='m1'" @blur="focusField=''" placeholder-style="color:#C8CDD6;" />
				</view>
				<view class="lp-sep"></view>
				<view class="lp-row">
					<text class="lp-lbl">店铺名称</text>
					<input class="lp-inp" v-model="regForm.name" placeholder="请输入店铺名称" @focus="focusField='m2'" @blur="focusField=''" placeholder-style="color:#C8CDD6;" />
				</view>
				<view class="lp-sep"></view>
				<view class="lp-row">
					<text class="lp-lbl">设置密码</text>
					<input v-if="!showRegPwd" class="lp-inp" type="password" v-model="regForm.password" placeholder="至少6位" @focus="focusField='m3'" @blur="focusField=''" placeholder-style="color:#C8CDD6;" />
					<input v-else class="lp-inp" type="text" v-model="regForm.password" placeholder="至少6位" @focus="focusField='m3'" @blur="focusField=''" placeholder-style="color:#C8CDD6;" />
					<view class="lp-eye" @click="showRegPwd=!showRegPwd"><text class="lp-eye-ico">{{ showRegPwd?'👁':'🙈' }}</text></view>
				</view>
				<view class="lp-sep"></view>
				<view class="lp-row">
					<text class="lp-lbl">确认密码</text>
					<input class="lp-inp" type="password" v-model="regForm.confirmPassword" placeholder="再次输入密码" @focus="focusField='m4'" @blur="focusField=''" placeholder-style="color:#C8CDD6;" />
				</view>
				<view class="lp-sep"></view>
				<button class="lp-btn" :loading="loading" @click="handleMerchantRegister" :style="'background:linear-gradient(120deg,'+currentRole.color+','+shadowColor+')'">提交申请</button>
				<view class="lp-reg-hint">
					<text class="lp-reg-t">已有账号？</text>
					<text class="lp-reg-l" :style="'color:'+currentRole.color" @click="activeTab='login'">去登录</text>
				</view>
			</view>

			<!-- ──── 注册：骑手 ──── -->
			<view v-if="activeTab==='register'&&role==='rider'" class="lp-form">
				<view class="lp-back-login" @click="activeTab='login'">
					<text class="lp-back-login-ico">‹</text>
					<text class="lp-back-login-txt">返回登录</text>
				</view>
				<view class="lp-row">
					<text class="lp-lbl">手机号码</text>
					<input class="lp-inp" type="number" v-model="regForm.phone" placeholder="请输入手机号码" maxlength="11" @focus="focusField='ri1'" @blur="focusField=''" placeholder-style="color:#C8CDD6;" />
				</view>
				<view class="lp-sep"></view>
				<view class="lp-row">
					<text class="lp-lbl">真实姓名</text>
					<input class="lp-inp" v-model="regForm.name" placeholder="请输入真实姓名" @focus="focusField='ri2'" @blur="focusField=''" placeholder-style="color:#C8CDD6;" />
				</view>
				<view class="lp-sep"></view>
				<view class="lp-row">
					<text class="lp-lbl">设置密码</text>
					<input v-if="!showRegPwd" class="lp-inp" type="password" v-model="regForm.password" placeholder="至少6位" @focus="focusField='ri3'" @blur="focusField=''" placeholder-style="color:#C8CDD6;" />
					<input v-else class="lp-inp" type="text" v-model="regForm.password" placeholder="至少6位" @focus="focusField='ri3'" @blur="focusField=''" placeholder-style="color:#C8CDD6;" />
					<view class="lp-eye" @click="showRegPwd=!showRegPwd"><text class="lp-eye-ico">{{ showRegPwd?'👁':'🙈' }}</text></view>
				</view>
				<view class="lp-sep"></view>
				<view class="lp-row">
					<text class="lp-lbl">确认密码</text>
					<input class="lp-inp" type="password" v-model="regForm.confirmPassword" placeholder="再次输入密码" @focus="focusField='ri4'" @blur="focusField=''" placeholder-style="color:#C8CDD6;" />
				</view>
				<view class="lp-sep"></view>
				<button class="lp-btn" :loading="loading" @click="handleRiderRegister" :style="'background:linear-gradient(120deg,'+currentRole.color+','+shadowColor+')'">注　册</button>
				<view class="lp-reg-hint">
					<text class="lp-reg-t">已有账号？</text>
					<text class="lp-reg-l" :style="'color:'+currentRole.color" @click="activeTab='login'">去登录</text>
				</view>
			</view>

			</view><!-- /lp-card -->

			<!-- 微信登录 -->
			<view v-if="role!=='admin'&&activeTab==='login'" class="lp-social">
				<view class="lp-social-sep">
					<view class="lp-sep-line2"></view>
					<text class="lp-sep-txt2">其他登录</text>
					<view class="lp-sep-line2"></view>
				</view>
			<view class="lp-icons-row">
				<view class="lp-icon-item" @click="showWxLogin=true">
				<view class="lp-icon-circle" style="background:#07C160;">
					<view class="css-wx-icon">
						<view class="css-wx-bubble css-wx-b1">
							<view class="css-wx-dot css-wx-d1"></view>
							<view class="css-wx-dot css-wx-d2"></view>
						</view>
						<view class="css-wx-bubble css-wx-b2">
							<view class="css-wx-dot css-wx-d3"></view>
							<view class="css-wx-dot css-wx-d4"></view>
						</view>
					</view>
				</view>
					<text class="lp-icon-label">微信登录</text>
				</view>
			</view>
			</view>

			<!-- 底部协议 -->
			<view class="lp-agree">
				<text class="lp-agree-t">登录/注册即代表同意</text>
				<text class="lp-agree-l" :style="'color:'+currentRole.color">《服务协议》</text>
				<text class="lp-agree-t">与</text>
				<text class="lp-agree-l" :style="'color:'+currentRole.color">《隐私政策》</text>
			</view>

		</scroll-view>
	</view><!-- /lp -->

		<!-- ===================== 微信登录弹窗 ===================== -->
		<view class="wx-mask" v-if="showWxLogin && role !== 'admin'" @click.self="showWxLogin = false">
			<view class="wx-sheet" @click.stop>
				<view class="wx-drag"></view>
			<view class="wx-sheet-top">
				<view class="wx-logo-circle" style="background:#07C160;">
					<view class="css-wx-icon css-wx-sm">
						<view class="css-wx-bubble css-wx-b1">
							<view class="css-wx-dot css-wx-d1"></view>
							<view class="css-wx-dot css-wx-d2"></view>
						</view>
						<view class="css-wx-bubble css-wx-b2">
							<view class="css-wx-dot css-wx-d3"></view>
							<view class="css-wx-dot css-wx-d4"></view>
						</view>
					</view>
				</view>
				<view>
					<text class="wx-sheet-title">微信快速登录</text>
					<text class="wx-sheet-sub">{{ wxRoleHint }}</text>
				</view>
			</view>
			<view class="wx-av-row">
				<button class="wx-av-btn" open-type="chooseAvatar" @chooseavatar="onChooseAvatar">
					<image v-if="wxForm.avatarUrl" :src="wxForm.avatarUrl" class="wx-av-img" mode="aspectFill" />
					<view v-else class="wx-av-empty">
					<view class="wx-av-placeholder">
						<view class="css-wx-icon css-wx-xs">
							<view class="css-wx-bubble css-wx-b1">
								<view class="css-wx-dot css-wx-d1"></view>
								<view class="css-wx-dot css-wx-d2"></view>
							</view>
							<view class="css-wx-bubble css-wx-b2">
								<view class="css-wx-dot css-wx-d3"></view>
								<view class="css-wx-dot css-wx-d4"></view>
							</view>
						</view>
					</view>
						<text class="wx-av-empty-tip">点击选择头像</text>
					</view>
				</button>
			</view>
				<view class="wx-nick-field">
					<text class="wx-nick-label">{{ role==='merchant'?'店铺名称':role==='rider'?'真实姓名':'微信昵称' }}</text>
					<input class="wx-nick-input" type="nickname" v-model="wxForm.nickname"
						:placeholder="role==='merchant'?'请填写店铺名称':role==='rider'?'请填写真实姓名':'点击自动填入微信昵称'"
						placeholder-style="color:#C8CDD6;" />
				</view>
				<button class="wx-confirm-btn" :style="'background:linear-gradient(120deg,'+currentRole.color+','+shadowColor+')'" :loading="wxLoading" @click="handleWxLogin">立　即　登　录</button>
				<text class="wx-cancel-txt" @click="showWxLogin=false">暂不登录</text>
			</view>
		</view>

	<!-- 重置密码弹窗 -->
	<view class="reset-mask" v-if="showResetPwd" @click.self="showResetPwd=false">
		<view class="reset-sheet" @click.stop>
			<view class="reset-drag"></view>
			<text class="reset-title">重置密码</text>
			<text class="reset-sub">请输入注册时使用的手机号，验证后设置新密码</text>
			<view class="reset-field">
				<text class="reset-label">手机号</text>
				<input class="reset-input" type="number" v-model="resetForm.phone" placeholder="请输入注册手机号" maxlength="11" placeholder-style="color:#C8CDD6;" />
			</view>
			<view class="reset-field">
				<text class="reset-label">新密码</text>
				<input class="reset-input" :type="showResetPwdVal ? 'text' : 'password'" v-model="resetForm.newPassword" placeholder="请输入新密码（不少于6位）" placeholder-style="color:#C8CDD6;" />
				<text class="reset-eye" @click="showResetPwdVal=!showResetPwdVal">{{ showResetPwdVal ? '👁' : '🙈' }}</text>
			</view>
			<view class="reset-field">
				<text class="reset-label">确认密码</text>
				<input class="reset-input" :type="showResetPwdVal ? 'text' : 'password'" v-model="resetForm.confirmPassword" placeholder="再次输入新密码" placeholder-style="color:#C8CDD6;" />
			</view>
			<button class="reset-confirm-btn" :loading="resetLoading" @click="handleResetPwd">确认重置</button>
			<text class="reset-cancel" @click="showResetPwd=false">取消</text>
		</view>
	</view>

	</view>
</template>

<script>
	export default {
		data() {
			return {
				step: 'select', activeTab: 'login',
				showPwd: false, showRegPwd: false, loading: false,
				role: 'user', rememberAccount: true,
				showAccountList: false, savedAccounts: [], focusField: '',
				roles: [
					{ key: 'user',     name: '用户',   icon: '用', color: '#27AE60' },
					{ key: 'merchant', name: '商户',   icon: '商', color: '#E67E22' },
					{ key: 'rider',    name: '骑手',   icon: '骑', color: '#2980B9' },
					{ key: 'admin',    name: '管理员', icon: '管', color: '#8E44AD' }
				],
				roleDescs: { user:'购物下单 · 社区配送', merchant:'店铺管理 · 订单处理', rider:'接单配送 · 快速送达', admin:'平台管理 · 系统配置' },
				loginForm: { account: '', password: '' },
				regForm: { phone: '', nickname: '', name: '', password: '', confirmPassword: '' },
				showWxLogin: false, wxLoading: false, wxForm: { nickname: '', avatarUrl: '' },
			showResetPwd: false, resetLoading: false, showResetPwdVal: false,
			resetForm: { phone: '', newPassword: '', confirmPassword: '' }
			}
		},
		computed: {
			currentRole() {
				const m = {
					user:     { icon: '用', appName: '用户端',       color: '#27AE60' },
					merchant: { icon: '商', appName: '商户管理端',   color: '#E67E22' },
					rider:    { icon: '骑', appName: '骑手配送端',   color: '#2980B9' },
					admin:    { icon: '管', appName: '平台管理后台', color: '#8E44AD' }
				}
				return m[this.role]
			},
			shadowColor() {
				const m = { user: '#1A6B3E', merchant: '#A04000', rider: '#1A5276', admin: '#5B2C6F' }
				return m[this.role] || '#1A6B3E'
			},
			wxRoleHint() {
				const h = { user:'授权后自动登录，首次需填写昵称', merchant:'首次将创建商户账号，请填写店铺名', rider:'首次将创建骑手账号，请填写真实姓名' }
				return h[this.role] || '授权后自动登录'
			}
		},
		onLoad(options) {
			this.loadSavedAccounts()
			this.autoFillLastAccount()
			// 支持从「我的」页面带 role 参数直接进入登录表单
			if (options && options.role && ['user','merchant','rider','admin'].includes(options.role)) {
				this.selectRole(options.role)
			}
		},
		methods: {
			storageKey(role) { return 'savedAccounts_' + (role || this.role) },
			loadSavedAccounts() {
				try { const s = uni.getStorageSync(this.storageKey()); this.savedAccounts = s ? JSON.parse(s) : [] }
				catch { this.savedAccounts = [] }
			},
			autoFillLastAccount() {
				if (this.savedAccounts.length > 0) { const l = this.savedAccounts[0]; this.loginForm.account = l.account; if (l.rememberPwd) this.loginForm.password = l.password }
			},
			saveAccount(account, password, name) {
				const list = this.savedAccounts.filter(a => a.account !== account)
				list.unshift({ account, password: this.rememberAccount ? password : '', name, rememberPwd: this.rememberAccount })
				const trimmed = list.slice(0, 5); this.savedAccounts = trimmed
				uni.setStorageSync(this.storageKey(), JSON.stringify(trimmed))
			},
			fillAccount(a) { this.loginForm.account = a.account; this.loginForm.password = a.password || ''; this.showAccountList = false },
			clearSavedAccounts() { this.savedAccounts = []; uni.removeStorageSync(this.storageKey()); this.showAccountList = false },
			onAccountBlur() { setTimeout(() => { this.showAccountList = false }, 200) },
			selectRole(key) {
				this.role = key; this.step = 'login'; this.activeTab = 'login'
				this.showPwd = false; this.loginForm = { account: '', password: '' }; this.showAccountList = false
				this.loadSavedAccounts(); this.autoFillLastAccount()
			},
			validPhone(p) { return /^1[3-9]\d{9}$/.test(p) },
			async handleLogin() {
				const { account, password } = this.loginForm
				if (!account) return uni.showToast({ title: '请输入账号', icon: 'none' })
				if (this.role !== 'admin' && !this.validPhone(account)) return uni.showToast({ title: '手机号格式不正确', icon: 'none' })
				if (!password) return uni.showToast({ title: '请输入密码', icon: 'none' })
				this.loading = true
				try {
					const res = await this.$api.authAPI.login({ account, password, role: this.role })
					const rk = this.role
					uni.setStorageSync(rk === 'user' ? 'token' : rk + 'Token', res.token)
					uni.setStorageSync('userRole', rk); this.saveAccount(account, password, res.name || '')
					if (rk === 'user') { uni.setStorageSync('userInfo', JSON.stringify({ id: res.id, nickname: res.name, avatar: res.avatar })); uni.showToast({ title: '登录成功', icon: 'success' }); setTimeout(() => uni.switchTab({ url: '/pages/index/index' }), 800) }
					else if (rk === 'merchant') { uni.setStorageSync('merchantInfo', JSON.stringify({ id: res.id, name: res.name, avatar: res.avatar || '' })); uni.showToast({ title: '登录成功', icon: 'success' }); setTimeout(() => uni.reLaunch({ url: '/pages/merchant/home/index' }), 800) }
					else if (rk === 'rider') { uni.setStorageSync('riderInfo', JSON.stringify({ id: res.id, name: res.name, avatar: res.avatar || '' })); uni.showToast({ title: '登录成功', icon: 'success' }); setTimeout(() => uni.reLaunch({ url: '/pages/rider/home/index' }), 800) }
					else if (rk === 'admin') { uni.setStorageSync('adminToken', res.token); uni.setStorageSync('adminName', res.name); uni.showToast({ title: '登录成功', icon: 'success' }); setTimeout(() => uni.reLaunch({ url: '/pages/admin/home/index' }), 800) }
				} catch (e) {} finally { this.loading = false }
			},
			async handleRegister() {
				const { phone, nickname, password, confirmPassword } = this.regForm
				if (!phone) return uni.showToast({ title: '请输入手机号', icon: 'none' })
				if (!this.validPhone(phone)) return uni.showToast({ title: '手机号格式不正确', icon: 'none' })
				if (!nickname) return uni.showToast({ title: '请输入昵称', icon: 'none' })
				if (!password || password.length < 6) return uni.showToast({ title: '密码至少6位', icon: 'none' })
				if (password !== confirmPassword) return uni.showToast({ title: '两次密码不一致', icon: 'none' })
				this.loading = true
				try { await this.$api.authAPI.register({ phone, nickname, password }); uni.showToast({ title: '注册成功，请登录', icon: 'success' }); setTimeout(() => { this.activeTab = 'login'; this.loginForm.account = phone }, 800) }
				catch (e) {} finally { this.loading = false }
			},
			async handleMerchantRegister() {
				const { phone, name, password, confirmPassword } = this.regForm
				if (!phone) return uni.showToast({ title: '请输入手机号', icon: 'none' })
				if (!this.validPhone(phone)) return uni.showToast({ title: '手机号格式不正确', icon: 'none' })
				if (!name) return uni.showToast({ title: '请输入店铺名称', icon: 'none' })
				if (!password || password.length < 6) return uni.showToast({ title: '密码至少6位', icon: 'none' })
				if (password !== confirmPassword) return uni.showToast({ title: '两次密码不一致', icon: 'none' })
				this.loading = true
				try { await this.$api.authAPI.merchantRegister({ phone, name, password }); uni.showModal({ title: '申请已提交', content: '管理员审核后即可登录。账号：' + phone, showCancel: false, confirmText: '知道了', success: () => { this.regForm = { phone:'',nickname:'',name:'',password:'',confirmPassword:'' }; this.activeTab='login'; this.loginForm.account=phone } }) }
				catch (e) {} finally { this.loading = false }
			},
			async handleRiderRegister() {
				const { phone, name, password, confirmPassword } = this.regForm
				if (!phone) return uni.showToast({ title: '请输入手机号', icon: 'none' })
				if (!this.validPhone(phone)) return uni.showToast({ title: '手机号格式不正确', icon: 'none' })
				if (!name) return uni.showToast({ title: '请输入真实姓名', icon: 'none' })
				if (!password || password.length < 6) return uni.showToast({ title: '密码至少6位', icon: 'none' })
				if (password !== confirmPassword) return uni.showToast({ title: '两次密码不一致', icon: 'none' })
				this.loading = true
				try {
					const res = await this.$api.authAPI.riderRegister({ phone, name, password })
					uni.setStorageSync('riderToken', res.token); uni.setStorageSync('userRole', 'rider')
					uni.setStorageSync('riderInfo', JSON.stringify({ id: res.id, name: res.name, avatar: res.avatar || '' }))
					this.saveAccount(phone, password, name); uni.showToast({ title: '注册成功', icon: 'success' })
					setTimeout(() => uni.reLaunch({ url: '/pages/rider/home/index' }), 800)
				} catch (e) {} finally { this.loading = false }
			},
			showAdminForgot() {
			uni.showModal({ title: '忘记密码', content: '管理员密码请联系系统负责人重置', confirmText: '知道了', showCancel: false })
		},
		async handleResetPwd() {
			const { phone, newPassword, confirmPassword } = this.resetForm
			if (!phone || phone.length !== 11) return uni.showToast({ title: '请输入正确的手机号', icon: 'none' })
			if (!newPassword || newPassword.length < 6) return uni.showToast({ title: '新密码不能少于6位', icon: 'none' })
			if (newPassword !== confirmPassword) return uni.showToast({ title: '两次密码输入不一致', icon: 'none' })
			this.resetLoading = true
			try {
				await this.$api.post('/api/auth/reset-password', { phone, newPassword, role: this.role })
				uni.showToast({ title: '密码重置成功', icon: 'success' })
				this.showResetPwd = false
				this.resetForm = { phone: '', newPassword: '', confirmPassword: '' }
				this.loginForm.account = phone
			} catch (e) {
				uni.showToast({ title: (e && e.message) || '重置失败，请检查手机号', icon: 'none' })
			} finally {
				this.resetLoading = false
			}
		},
		onChooseAvatar(e) { this.wxForm.avatarUrl = e.detail.avatarUrl },
			handleWxLogin() {
				if (!this.wxForm.nickname) return uni.showToast({ title: '请填写昵称', icon: 'none' })
				const routes = { user: '/pages/index/index', merchant: '/pages/merchant/home/index', rider: '/pages/rider/home/index' }
				const cr = this.role; this.wxLoading = true
				uni.login({
					provider: 'weixin',
					success: (r) => {
						if (!r.code) { this.wxLoading = false; return uni.showToast({ title: '微信登录失败', icon: 'none' }) }
						this.$api.authAPI.wxLogin({ code: r.code, role: cr, nickname: this.wxForm.nickname, avatar: this.wxForm.avatarUrl || '' })
							.then(res => { uni.setStorageSync('token', res.token); uni.setStorageSync('userRole', res.role || cr); uni.setStorageSync('userInfo', JSON.stringify({ id: res.id, nickname: res.name, avatar: res.avatar })); this.showWxLogin = false; this.wxLoading = false; uni.showToast({ title: '登录成功', icon: 'success' }); setTimeout(() => uni.reLaunch({ url: routes[res.role || cr] || '/pages/index/index' }), 800) })
							.catch(e => { this.wxLoading = false; uni.showToast({ title: (e && e.message) || '登录失败', icon: 'none' }) })
					},
					fail: () => { this.wxLoading = false; uni.showToast({ title: '获取微信登录凭证失败', icon: 'none' }) }
				})
			}
		}
	}
</script>

<style scoped>
.page { min-height: 100vh; background: #0B3D2A; }

/* ================================================================
   PAGE 1 — 身份选择
================================================================ */
.sp { min-height: 100vh; background: linear-gradient(180deg,#1B8A45 0%,#0F5C2E 100%); display: flex; flex-direction: column; position: relative; overflow: hidden; }
.sp-bg-img { position: absolute; top: 0; left: 0; width: 100%; height: 100%; z-index: 0; }
.sp-overlay { position: absolute; inset: 0; z-index: 1; background: linear-gradient(180deg,rgba(10,55,25,0.72) 0%,rgba(5,40,18,0.60) 50%,rgba(0,25,10,0.75) 100%); }
.sp-brand { position: relative; z-index: 5; display: flex; flex-direction: column; align-items: center; padding: 110rpx 40rpx 56rpx; }
.sp-logo-box { width: 120rpx; height: 120rpx; border-radius: 32rpx; background: rgba(255,255,255,0.18); border: 2rpx solid rgba(255,255,255,0.28); display: flex; align-items: center; justify-content: center; margin-bottom: 24rpx; box-shadow: 0 8rpx 32rpx rgba(0,0,0,0.20); }
.sp-logo-ico { font-size: 62rpx; }
.sp-brand-name { font-size: 48rpx; font-weight: 800; color: #fff; letter-spacing: 4rpx; margin-bottom: 12rpx; text-shadow: 0 2rpx 16rpx rgba(0,0,0,0.30); }
.sp-brand-sub { font-size: 26rpx; color: rgba(255,255,255,0.68); letter-spacing: 3rpx; }
.sp-btns { position: relative; z-index: 5; display: flex; flex-direction: column; align-items: center; padding: 0 52rpx; flex: 1; }
.sp-btn { width: 100%; background: rgba(255,255,255,0.15); border: 2rpx solid rgba(255,255,255,0.45); border-radius: 50rpx; height: 96rpx; display: flex; align-items: center; justify-content: center; margin-bottom: 24rpx; transition: transform 0.14s ease, opacity 0.14s; }
.sp-btn:active { transform: scale(0.97); opacity: 0.80; }
.sp-btn-txt { font-size: 32rpx; font-weight: 700; color: rgba(255,255,255,0.92); letter-spacing: 4rpx; }
.sp-btn-ghost { background: rgba(255,255,255,0.08); border-color: rgba(255,255,255,0.28); }
.sp-btn-ghost-txt { color: rgba(255,255,255,0.65); }
.sp-footer { position: relative; z-index: 5; padding: 24rpx 0 52rpx; display: flex; flex-wrap: wrap; justify-content: center; }
.sp-ft-text { font-size: 22rpx; color: rgba(255,255,255,0.42); }
.sp-ft-link { font-size: 22rpx; color: rgba(255,255,255,0.72); font-weight: 500; }

/* ================================================================
   PAGE 2 — 登录（插画背景 + 浮动头像 + 底部白卡）
================================================================ */
/* ================================================================
   PAGE 2：登录 / 注册  背景图 + 浮动头像 + 白卡片
================================================================ */
.lp { min-height: 100vh; position: relative; background: #1a3a2a; }
.lp-bg-img { position: fixed; top: 0; left: 0; width: 100%; height: 100%; z-index: 0; }
.lp-overlay { position: fixed; inset: 0; z-index: 1; background: linear-gradient(180deg, rgba(0,0,0,0) 0%, rgba(0,0,0,0.05) 40%, rgba(0,0,0,0.32) 65%, rgba(0,0,0,0.52) 100%); }
.lp-scroll { position: relative; z-index: 5; height: 100vh; }

/* 返回按钮 */
.lp-nav { padding: 76rpx 36rpx 0; }
.lp-back { width: 68rpx; height: 68rpx; border-radius: 50%; background: rgba(255,255,255,0.22); backdrop-filter: blur(8px); display: flex; align-items: center; justify-content: center; }
.lp-back-ico { font-size: 50rpx; color: #fff; line-height: 1; margin-top: -4rpx; }

/* 图片占位 */
.lp-top-space { height: 200rpx; }

/* 浮动头像 */
.lp-avatar-wrap { display: flex; justify-content: center; margin-bottom: -58rpx; position: relative; z-index: 20; }
.lp-avatar { width: 116rpx; height: 116rpx; border-radius: 50%; display: flex; align-items: center; justify-content: center; border: 6rpx solid #fff; box-shadow: 0 8rpx 32rpx rgba(0,0,0,0.28); }
.lp-avatar-ico { font-size: 52rpx; color: #fff; font-weight: 800; letter-spacing: 0; }

/* 白色卡片（全宽，顶部圆角） */
.lp-card { background: #fff; border-radius: 44rpx 44rpx 0 0; padding: 44rpx 48rpx 36rpx; box-shadow: 0 -8rpx 40rpx rgba(0,0,0,0.14); }
.lp-card-title { display: block; text-align: center; font-size: 40rpx; font-weight: 800; color: #1C2630; margin-bottom: 8rpx; letter-spacing: 2rpx; }
.lp-card-sub { display: block; text-align: center; font-size: 24rpx; color: #9AA5B4; margin-bottom: 20rpx; }

/* 返回登录行 */
.lp-back-login { display: flex; align-items: center; gap: 6rpx; margin-bottom: 20rpx; }
.lp-back-login-ico { font-size: 36rpx; color: #9AA5B4; line-height: 1; margin-top: -2rpx; }
.lp-back-login-txt { font-size: 24rpx; color: #9AA5B4; }

/* 表单区 */
.lp-form { padding-top: 8rpx; }

/* 字段行：左标签 + 右输入 */
.lp-row { display: flex; align-items: center; padding: 30rpx 0; }
.lp-lbl { font-size: 28rpx; color: #333; font-weight: 500; width: 136rpx; flex-shrink: 0; letter-spacing: 2rpx; }
.lp-inp { flex: 1; font-size: 28rpx; color: #1C2630; height: 56rpx; min-width: 0; }
.lp-eye { width: 60rpx; height: 56rpx; display: flex; align-items: center; justify-content: center; flex-shrink: 0; }
.lp-eye-ico { font-size: 28rpx; opacity: 0.45; }

/* 分隔线 */
.lp-sep { height: 1rpx; background: #F4F5F7; margin: 0; }

/* 历史账号 */
.hist-box { background: #fff; border-radius: 18rpx; box-shadow: 0 10rpx 36rpx rgba(0,0,0,0.10); border: 1rpx solid #EFF1F5; overflow: hidden; margin-bottom: 8rpx; }
.hist-hd { display: flex; justify-content: space-between; padding: 16rpx 24rpx; background: #F8F9FA; }
.hist-hd-l { font-size: 22rpx; color: #B0B8C4; }
.hist-hd-r { font-size: 22rpx; color: #E74C3C; }
.hist-row { display: flex; align-items: center; gap: 16rpx; padding: 16rpx 24rpx; border-top: 1rpx solid #F5F6F8; }
.hist-av { width: 52rpx; height: 52rpx; border-radius: 50%; display: flex; align-items: center; justify-content: center; font-size: 22rpx; color: #fff; font-weight: 700; flex-shrink: 0; }
.hist-nm { display: block; font-size: 26rpx; color: #333; font-weight: 600; }
.hist-ph { display: block; font-size: 21rpx; color: #B0B8C4; }
.hist-arr { font-size: 32rpx; color: #DCE0E8; }

/* 记住账号 + 忘记密码 */
.lp-opt-row { display: flex; align-items: center; justify-content: space-between; padding: 20rpx 0 28rpx; }
.lp-remember { display: flex; align-items: center; gap: 12rpx; }
.lp-ck { width: 36rpx; height: 36rpx; border-radius: 8rpx; border: 2rpx solid #DCE0E8; display: flex; align-items: center; justify-content: center; transition: all 0.18s; }
.lp-ck-ico { font-size: 18rpx; color: #fff; font-weight: 800; }
.lp-ck-txt { font-size: 24rpx; color: #A0AAB4; }
.lp-forgot-txt { font-size: 24rpx; color: #9AA5B4; }

/* 提交按钮 */
.lp-btn { width: 100%; height: 96rpx; color: #fff; border-radius: 48rpx; font-size: 32rpx; font-weight: 800; border: none; margin-top: 12rpx; margin-bottom: 28rpx; box-shadow: 0 12rpx 32rpx rgba(0,0,0,0.16); letter-spacing: 8rpx; }
.lp-btn:active { opacity: 0.88; }

/* 去注册 / 去登录 提示行 */
.lp-reg-hint { display: flex; justify-content: center; align-items: center; padding-bottom: 8rpx; }
.lp-reg-t { font-size: 26rpx; color: #ABABAB; }
.lp-reg-l { font-size: 26rpx; font-weight: 600; }

/* 审核提示 */
.lp-notice { display: flex; align-items: flex-start; gap: 12rpx; background: #FFFBEA; border: 1rpx solid #FFE580; border-radius: 16rpx; padding: 18rpx 20rpx; margin-bottom: 12rpx; }
.lp-notice-ico { font-size: 26rpx; flex-shrink: 0; }
.lp-notice-txt { font-size: 22rpx; color: #7A6200; line-height: 1.6; }

/* 社交登录 */
.lp-social { margin: 32rpx 48rpx 0; }
.lp-social-sep { display: flex; align-items: center; gap: 16rpx; margin-bottom: 28rpx; }
.lp-sep-line2 { flex: 1; height: 1rpx; background: rgba(255,255,255,0.35); }
.lp-sep-txt2 { font-size: 22rpx; color: rgba(255,255,255,0.70); white-space: nowrap; }
.lp-icons-row { display: flex; justify-content: center; gap: 48rpx; }
.lp-icon-item { display: flex; flex-direction: column; align-items: center; gap: 10rpx; }
.lp-icon-circle { width: 96rpx; height: 96rpx; border-radius: 50%; display: flex; align-items: center; justify-content: center; box-shadow: 0 8rpx 24rpx rgba(7,193,96,0.30); border: 3rpx solid rgba(255,255,255,0.45); }
.lp-wx-logo { width: 56rpx; height: 56rpx; }
.wx-logo-img { width: 48rpx; height: 48rpx; }
.lp-icon-txt { font-size: 34rpx; color: #fff; font-weight: 900; }
.lp-icon-label { font-size: 22rpx; color: rgba(255,255,255,0.80); }

/* 底部协议 */
.lp-agree { display: flex; flex-wrap: wrap; justify-content: center; padding: 24rpx 0 56rpx; }
.lp-agree-t { font-size: 22rpx; color: rgba(255,255,255,0.45); }
.lp-agree-l { font-size: 22rpx; font-weight: 500; }

/* ================================================================
   微信登录弹窗
================================================================ */
.wx-mask { position: fixed; inset: 0; background: rgba(8,18,30,0.55); z-index: 999; display: flex; align-items: flex-end; animation: wFade 0.22s ease; }
@keyframes wFade { from { opacity: 0 } to { opacity: 1 } }
.wx-sheet { width: 100%; background: #fff; border-radius: 48rpx 48rpx 0 0; padding: 0 44rpx 60rpx; box-sizing: border-box; animation: wUp 0.28s cubic-bezier(0.22,1,0.36,1); }
@keyframes wUp { from { transform: translateY(100%) } to { transform: translateY(0) } }
.wx-drag { width: 64rpx; height: 8rpx; border-radius: 4rpx; background: #E4E8EF; margin: 18rpx auto 0; }
.wx-sheet-top { display: flex; align-items: center; gap: 24rpx; padding: 28rpx 0 24rpx; border-bottom: 1rpx solid #F4F6F8; margin-bottom: 28rpx; }
.wx-logo-circle { width: 80rpx; height: 80rpx; border-radius: 50%; flex-shrink: 0; display: flex; align-items: center; justify-content: center; box-shadow: 0 6rpx 20rpx rgba(0,0,0,0.14); }
.wx-logo-ico { font-size: 40rpx; }
.wx-sheet-title { display: block; font-size: 30rpx; font-weight: 700; color: #1C2630; margin-bottom: 6rpx; }
.wx-sheet-sub { display: block; font-size: 22rpx; color: #9AA5B4; line-height: 1.5; }
.wx-av-row { display: flex; justify-content: center; margin-bottom: 24rpx; }
.wx-av-btn { width: 140rpx; height: 140rpx; border-radius: 50%; padding: 0; background: transparent; border: none; overflow: hidden; display: flex; align-items: center; justify-content: center; }
.wx-av-btn::after { border: none; }
.wx-av-img { width: 140rpx; height: 140rpx; border-radius: 50%; }
.wx-av-empty { width: 140rpx; display: flex; flex-direction: column; align-items: center; justify-content: center; gap: 10rpx; }
.wx-av-placeholder { width: 140rpx; height: 140rpx; border-radius: 50%; background: #E8F8EF; border: 3rpx dashed #07C160; display: flex; align-items: center; justify-content: center; }
.wx-av-default-img { width: 72rpx; height: 72rpx; opacity: 0.5; }
.wx-av-empty-tip { font-size: 20rpx; color: #07C160; font-weight: 500; }
.wx-nick-field { display: flex; align-items: center; padding: 20rpx 0; border-bottom: 2rpx solid #E8ECF0; margin-bottom: 28rpx; }
.wx-nick-label { font-size: 28rpx; font-weight: 600; color: #3D4A54; width: 160rpx; flex-shrink: 0; }
.wx-nick-input { flex: 1; font-size: 28rpx; color: #1C2630; height: 56rpx; }
.wx-confirm-btn { width: 100%; height: 92rpx; color: #fff; border-radius: 46rpx; font-size: 30rpx; font-weight: 800; border: none; margin-bottom: 16rpx; box-shadow: 0 12rpx 30rpx rgba(0,0,0,0.16); letter-spacing: 8rpx; }
.wx-cancel-txt { display: block; text-align: center; font-size: 28rpx; color: #A0AAB4; padding: 12rpx 0; }

/* 重置密码弹窗 */
.reset-mask { position: fixed; inset: 0; background: rgba(8,18,30,0.55); z-index: 999; display: flex; align-items: flex-end; }
.reset-sheet { width: 100%; background: #fff; border-radius: 48rpx 48rpx 0 0; padding: 0 44rpx 60rpx; box-sizing: border-box; }
.reset-drag { width: 64rpx; height: 8rpx; border-radius: 4rpx; background: #E4E8EF; margin: 18rpx auto 24rpx; }
.reset-title { display: block; font-size: 34rpx; font-weight: 700; color: #1C2630; margin-bottom: 8rpx; }
.reset-sub { display: block; font-size: 24rpx; color: #9AA5B4; margin-bottom: 32rpx; line-height: 1.5; }
.reset-field { display: flex; align-items: center; border-bottom: 2rpx solid #E8ECF0; padding: 20rpx 0; margin-bottom: 8rpx; }
.reset-label { font-size: 28rpx; font-weight: 600; color: #3D4A54; width: 160rpx; flex-shrink: 0; }
.reset-input { flex: 1; font-size: 28rpx; color: #1C2630; height: 56rpx; }
.reset-eye { font-size: 32rpx; padding-left: 16rpx; }
.reset-confirm-btn { width: 100%; height: 92rpx; background: linear-gradient(120deg, #43A047, #66BB6A); color: #fff; border-radius: 46rpx; font-size: 30rpx; font-weight: 700; border: none; margin-top: 36rpx; margin-bottom: 16rpx; }
.reset-cancel { display: block; text-align: center; font-size: 28rpx; color: #A0AAB4; padding: 12rpx 0; }

/* ── CSS 微信图标 ── */
.css-wx-icon { position: relative; width: 52rpx; height: 44rpx; }
.css-wx-icon.css-wx-sm { width: 46rpx; height: 38rpx; }
.css-wx-icon.css-wx-xs { width: 40rpx; height: 34rpx; }
.css-wx-bubble {
	position: absolute;
	background: #fff;
	border-radius: 50% 50% 50% 4rpx;
	display: flex; align-items: center; justify-content: center; gap: 5rpx;
}
/* 大气泡（左上）*/
.css-wx-b1 { width: 36rpx; height: 28rpx; top: 0; left: 0; border-radius: 14rpx 14rpx 14rpx 3rpx; }
/* 小气泡（右下）*/
.css-wx-b2 { width: 28rpx; height: 22rpx; bottom: 0; right: 0; border-radius: 11rpx 11rpx 11rpx 3rpx; }
.css-wx-dot { background: #07C160; border-radius: 50%; }
/* 大气泡的眼睛 */
.css-wx-d1, .css-wx-d2 { width: 6rpx; height: 6rpx; }
/* 小气泡的眼睛 */
.css-wx-d3, .css-wx-d4 { width: 5rpx; height: 5rpx; }

/* sm 尺寸缩小 */
.css-wx-sm .css-wx-b1 { width: 32rpx; height: 25rpx; }
.css-wx-sm .css-wx-b2 { width: 25rpx; height: 19rpx; }
.css-wx-sm .css-wx-d1, .css-wx-sm .css-wx-d2 { width: 5rpx; height: 5rpx; }
.css-wx-sm .css-wx-d3, .css-wx-sm .css-wx-d4 { width: 4rpx; height: 4rpx; }

/* xs 尺寸 */
.css-wx-xs .css-wx-b1 { width: 28rpx; height: 22rpx; }
.css-wx-xs .css-wx-b2 { width: 22rpx; height: 17rpx; }
.css-wx-xs .css-wx-d1, .css-wx-xs .css-wx-d2 { width: 4rpx; height: 4rpx; }
.css-wx-xs .css-wx-d3, .css-wx-xs .css-wx-d4 { width: 3rpx; height: 3rpx; }
</style>

<template>
  <div class="login-page">
    <div class="login-bg">
      <div class="bg-circle c1"></div>
      <div class="bg-circle c2"></div>
      <div class="bg-circle c3"></div>
    </div>
    <div class="login-card">
      <div class="login-logo">
        <span class="login-logo-icon">🥬</span>
      </div>
      <h1 class="login-title">社区生鲜配送</h1>
      <p class="login-sub">管理后台</p>
      <el-form :model="form" :rules="rules" ref="formRef" class="login-form" @keyup.enter="handleLogin">
        <el-form-item prop="account">
          <el-input v-model="form.account" placeholder="请输入管理员账号" size="large" :prefix-icon="User" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" size="large" :prefix-icon="Lock" show-password />
        </el-form-item>
        <el-button type="primary" size="large" class="login-btn" :loading="loading" @click="handleLogin">
          登 录
        </el-button>
      </el-form>
      <p class="login-hint">本系统仅供平台管理员使用</p>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const auth = useAuthStore()
const formRef = ref()
const loading = ref(false)

const form = reactive({ account: '', password: '' })
const rules = {
  account: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function handleLogin() {
  await formRef.value.validate()
  loading.value = true
  try {
    await auth.login(form.account, form.password)
    ElMessage.success('登录成功')
    router.push('/')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex; align-items: center; justify-content: center;
  background: linear-gradient(145deg, #0B3D2A 0%, #1A6B40 50%, #27AE60 100%);
  position: relative; overflow: hidden;
}
.login-bg { position: absolute; inset: 0; pointer-events: none; }
.bg-circle { position: absolute; border-radius: 50%; background: rgba(255,255,255,0.06); }
.c1 { width: 600px; height: 600px; top: -200px; right: -150px; }
.c2 { width: 400px; height: 400px; bottom: -150px; left: -100px; }
.c3 { width: 200px; height: 200px; top: 40%; left: 65%; }

.login-card {
  position: relative; z-index: 10;
  background: #fff; border-radius: 20px;
  padding: 48px 44px 40px;
  width: 420px;
  box-shadow: 0 24px 80px rgba(0,0,0,0.22);
  display: flex; flex-direction: column; align-items: center;
}
.login-logo {
  width: 72px; height: 72px; border-radius: 18px;
  background: linear-gradient(135deg, #27AE60, #1A6B40);
  display: flex; align-items: center; justify-content: center;
  margin-bottom: 16px;
  box-shadow: 0 8px 24px rgba(39,174,96,0.30);
}
.login-logo-icon { font-size: 38px; }
.login-title { font-size: 26px; font-weight: 800; color: #1C2630; margin-bottom: 4px; }
.login-sub { font-size: 14px; color: #9AA5B4; margin-bottom: 32px; }
.login-form { width: 100%; }
.login-form .el-form-item { margin-bottom: 16px; }
.login-btn { width: 100%; height: 48px; font-size: 16px; font-weight: 700; letter-spacing: 8px; border-radius: 24px; background: linear-gradient(120deg, #27AE60, #1A6B40); border: none; margin-top: 8px; }
.login-hint { font-size: 12px; color: #C0C8D2; margin-top: 20px; }
</style>

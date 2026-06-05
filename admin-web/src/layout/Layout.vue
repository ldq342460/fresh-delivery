<template>
  <el-container class="layout">
    <!-- 侧边栏 -->
    <el-aside :width="collapsed ? '64px' : '220px'" class="sidebar">
      <div class="sidebar-logo" @click="router.push('/dashboard')">
        <img v-if="siteLogo" :src="siteLogo" class="sidebar-logo-img" />
        <span v-else class="sidebar-logo-icon">🥬</span>
        <span class="sidebar-logo-text" v-if="!collapsed">{{ siteName || '生鲜管理后台' }}</span>
      </div>
      <el-menu
        :default-active="route.path"
        router
        :collapse="collapsed"
        background-color="#1b5e20"
        text-color="rgba(255,255,255,0.85)"
        active-text-color="#A5D6A7"
        class="sidebar-menu"
      >
        <el-menu-item v-for="item in menuItems" :key="item.path" :index="item.path">
          <el-icon><component :is="item.icon" /></el-icon>
          <template #title>{{ item.title }}</template>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <!-- 顶栏 -->
      <el-header class="topbar">
        <div class="topbar-left">
          <el-button :icon="collapsed ? Expand : Fold" circle @click="collapsed = !collapsed" />
          <el-breadcrumb separator="/" class="breadcrumb">
            <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item>{{ route.meta.title }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="topbar-right">
          <el-tag type="success" size="small" class="online-tag">● 后端在线</el-tag>
          <el-dropdown @command="handleCommand">
            <div class="admin-info">
              <el-avatar :size="32" style="background:#27AE60;">{{ adminName.charAt(0) }}</el-avatar>
              <span class="admin-name">{{ adminName }}</span>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="logout" :icon="SwitchButton">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <!-- 内容区 -->
      <el-main class="main-content">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { Expand, Fold, ArrowDown, SwitchButton } from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'
import { systemAPI } from '@/api/index.js'

const router = useRouter()
const route = useRoute()
const auth = useAuthStore()
const collapsed = ref(false)
const adminName = computed(() => auth.adminName || localStorage.getItem('adminName') || '管理员')
const siteLogo = ref('')
const siteName = ref('')

onMounted(async () => {
  try {
    const configs = await systemAPI.configs()
    const list = configs?.data || configs || []
    const logo = list.find(c => c.configKey === 'site_logo')
    const name = list.find(c => c.configKey === 'site_name')
    if (logo?.configValue) siteLogo.value = logo.configValue
    if (name?.configValue) siteName.value = name.configValue + ' 管理后台'
  } catch (e) { /* 加载失败不影响布局 */ }
})

const menuItems = [
  { path: '/dashboard', title: '仪表盘',   icon: 'Odometer' },
  { path: '/users',     title: '用户管理', icon: 'User' },
  { path: '/merchants', title: '商户管理', icon: 'Shop' },
  { path: '/riders',    title: '骑手管理', icon: 'Bicycle' },
  { path: '/orders',    title: '订单管理', icon: 'List' },
  { path: '/products',   title: '商品管理',    icon: 'Goods' },
  { path: '/categories', title: '分类/轮播图', icon: 'Grid' },
  { path: '/system',     title: '系统设置',    icon: 'Setting' },
]

function handleCommand(cmd) {
  if (cmd === 'logout') {
    ElMessageBox.confirm('确认退出登录？', '提示', { type: 'warning' }).then(() => {
      auth.logout()
      router.push('/login')
    })
  }
}
</script>

<style scoped>
.layout { height: 100vh; }

.sidebar {
  background: linear-gradient(180deg, #1b5e20 0%, #2e7d32 60%, #388e3c 100%);
  transition: width 0.25s;
  overflow: hidden;
  display: flex; flex-direction: column;
}
.sidebar-logo {
  height: 64px; padding: 0 20px;
  display: flex; align-items: center; gap: 12px;
  cursor: pointer;
  border-bottom: 1px solid rgba(255,255,255,0.08);
  flex-shrink: 0;
}
.sidebar-logo-icon { font-size: 26px; }
.sidebar-logo-img { width: 32px; height: 32px; border-radius: 6px; object-fit: cover; flex-shrink: 0; }
.sidebar-logo-text { font-size: 15px; font-weight: 700; color: #fff; white-space: nowrap; }
.sidebar-menu { border-right: none; flex: 1; overflow-y: auto; }
.sidebar-menu:not(.el-menu--collapse) { width: 220px; }
.sidebar-menu .el-menu-item,
.sidebar-menu .el-sub-menu__title { background-color: transparent !important; }
.sidebar-menu .el-menu-item:hover,
.sidebar-menu .el-sub-menu__title:hover { background-color: rgba(255,255,255,0.12) !important; }
.sidebar-menu .el-menu-item.is-active { background-color: rgba(255,255,255,0.18) !important; }

.topbar {
  height: 64px !important;
  background: #fff;
  border-bottom: 1px solid #f0f0f0;
  display: flex; align-items: center; justify-content: space-between;
  padding: 0 20px;
  box-shadow: 0 1px 4px rgba(0,21,41,0.08);
}
.topbar-left { display: flex; align-items: center; gap: 16px; }
.breadcrumb { font-size: 14px; }
.topbar-right { display: flex; align-items: center; gap: 16px; }
.online-tag { cursor: default; }
.admin-info { display: flex; align-items: center; gap: 8px; cursor: pointer; padding: 4px 8px; border-radius: 6px; }
.admin-info:hover { background: #f5f5f5; }
.admin-name { font-size: 14px; color: #333; }

.main-content { background: #f0f2f5; padding: 20px; overflow-y: auto; }

.fade-enter-active, .fade-leave-active { transition: opacity 0.18s; }
.fade-enter-from, .fade-leave-to { opacity: 0; }
</style>

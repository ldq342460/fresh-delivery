<template>
  <div class="page">
    <div class="page-title">
      <h2>仪表盘</h2>
      <span class="page-date">{{ today }}</span>
    </div>

    <!-- 数据卡片 -->
    <el-row :gutter="16" class="stat-row">
      <el-col :span="6" v-for="card in statCards" :key="card.key">
        <div class="stat-card" :style="'--color:' + card.color">
          <div class="stat-card-icon"><el-icon><component :is="card.icon" /></el-icon></div>
          <div class="stat-card-body">
            <div class="stat-card-val">{{ stats[card.key] ?? '-' }}</div>
            <div class="stat-card-label">{{ card.label }}</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 快捷操作 + 待审核 -->
    <el-row :gutter="16" style="margin-top:16px">
      <el-col :span="12">
        <el-card shadow="never" class="panel">
          <template #header><span class="panel-title">🔔 待处理事项</span></template>
          <el-empty v-if="!pendingMerchants.length && !pendingRiders.length" description="暂无待处理" :image-size="60" />
          <div v-if="pendingMerchants.length" class="pending-section">
            <div class="pending-label">待审核商户 ({{ pendingMerchants.length }})</div>
            <div class="pending-item" v-for="m in pendingMerchants.slice(0,3)" :key="m.id">
              <el-avatar :size="30" style="background:#E67E22">{{ m.name?.charAt(0) }}</el-avatar>
              <span class="pending-name">{{ m.name }}</span>
              <span class="pending-phone">{{ m.phone }}</span>
              <div class="pending-actions">
                <el-button size="small" type="success" @click="approveMerchant(m.id)">通过</el-button>
                <el-button size="small" type="danger" @click="rejectMerchant(m.id)">拒绝</el-button>
              </div>
            </div>
            <el-button text type="primary" size="small" @click="$router.push('/merchants')" v-if="pendingMerchants.length > 3">
              查看全部 {{ pendingMerchants.length }} 个 →
            </el-button>
          </div>
          <div v-if="pendingRiders.length" class="pending-section">
            <div class="pending-label">待审核骑手 ({{ pendingRiders.length }})</div>
            <div class="pending-item" v-for="r in pendingRiders.slice(0,3)" :key="r.id">
              <el-avatar :size="30" style="background:#2980B9">{{ r.name?.charAt(0) }}</el-avatar>
              <span class="pending-name">{{ r.name }}</span>
              <span class="pending-phone">{{ r.phone }}</span>
              <div class="pending-actions">
                <el-button size="small" type="success" @click="approveRider(r.id)">通过</el-button>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="never" class="panel">
          <template #header><span class="panel-title">📦 最新订单</span></template>
          <el-table :data="recentOrders" size="small" stripe>
            <el-table-column prop="orderNo" label="订单号" width="140" show-overflow-tooltip />
            <el-table-column prop="totalAmount" label="金额" width="80">
              <template #default="{row}">¥{{ row.totalAmount }}</template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="80">
              <template #default="{row}">
                <el-tag :type="orderTagType(row.status)" size="small">{{ orderStatusText(row.status) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createdAt" label="时间" show-overflow-tooltip>
              <template #default="{row}">{{ row.createdAt?.slice(0,16) }}</template>
            </el-table-column>
          </el-table>
          <div class="panel-more"><el-button text type="primary" size="small" @click="$router.push('/orders')">查看全部订单 →</el-button></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { dashboardAPI, merchantAPI, riderAPI, orderAPI } from '@/api'

const today = new Date().toLocaleDateString('zh-CN', { year:'numeric', month:'long', day:'numeric', weekday:'long' })
const stats = ref({})
const pendingMerchants = ref([])
const pendingRiders = ref([])
const recentOrders = ref([])

const statCards = [
  { key: 'userCount',    label: '注册用户',  icon: 'User',     color: '#27AE60' },
  { key: 'merchantCount',label: '入驻商户',  icon: 'Shop',     color: '#E67E22' },
  { key: 'riderCount',   label: '注册骑手',  icon: 'Bicycle',  color: '#2980B9' },
  { key: 'todayOrderCount', label: '今日订单', icon: 'List',    color: '#8E44AD' },
]

const orderStatusMap = { 0:'待付款', 1:'待接单', 2:'已接单', 3:'配送中', 4:'已完成', 5:'已取消' }
const orderTagMap   = { 0:'warning', 1:'', 2:'', 3:'primary', 4:'success', 5:'info' }
const orderStatusText = s => orderStatusMap[s] ?? '未知'
const orderTagType    = s => orderTagMap[s] ?? ''

async function load() {
  try {
    const [s, ml, rl, ol] = await Promise.allSettled([
      dashboardAPI.stats(),
      merchantAPI.list({ status: 0, size: 5 }),
      riderAPI.list({ status: 0, size: 5 }),
      orderAPI.list({ page: 1, size: 5 }),
    ])
    if (s.status === 'fulfilled') stats.value = s.value?.data || s.value || {}
    if (ml.status === 'fulfilled') pendingMerchants.value = ml.value?.records || ml.value?.data?.records || []
    if (rl.status === 'fulfilled') pendingRiders.value = rl.value?.records || rl.value?.data?.records || []
    if (ol.status === 'fulfilled') recentOrders.value = ol.value?.records || ol.value?.data?.records || []
  } catch {}
}

async function approveMerchant(id) {
  await merchantAPI.approve(id)
  ElMessage.success('审核通过')
  load()
}
async function rejectMerchant(id) {
  await merchantAPI.reject(id)
  ElMessage.success('已拒绝')
  load()
}
async function approveRider(id) {
  await riderAPI.approve(id)
  ElMessage.success('审核通过')
  load()
}

onMounted(load)
</script>

<style scoped>
.page { }
.page-title { display: flex; align-items: center; justify-content: space-between; margin-bottom: 16px; }
.page-title h2 { font-size: 20px; font-weight: 700; color: #1C2630; }
.page-date { font-size: 13px; color: #9AA5B4; }
.stat-row { }
.stat-card {
  background: #fff; border-radius: 12px; padding: 20px;
  display: flex; align-items: center; gap: 16px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
  border-left: 4px solid var(--color);
}
.stat-card-icon { width: 48px; height: 48px; border-radius: 10px; background: color-mix(in srgb, var(--color) 15%, #fff); display: flex; align-items: center; justify-content: center; }
.stat-card-icon .el-icon { font-size: 22px; color: var(--color); }
.stat-card-val { font-size: 28px; font-weight: 800; color: #1C2630; line-height: 1; margin-bottom: 4px; }
.stat-card-label { font-size: 13px; color: #9AA5B4; }
.panel { border-radius: 12px; }
.panel-title { font-size: 15px; font-weight: 600; color: #1C2630; }
.pending-section { margin-bottom: 12px; }
.pending-label { font-size: 13px; color: #9AA5B4; margin-bottom: 8px; font-weight: 600; }
.pending-item { display: flex; align-items: center; gap: 10px; padding: 8px 0; border-bottom: 1px solid #f5f5f5; }
.pending-name { flex: 1; font-size: 14px; font-weight: 600; color: #333; }
.pending-phone { font-size: 13px; color: #999; }
.pending-actions { display: flex; gap: 6px; }
.panel-more { text-align: right; margin-top: 8px; }
</style>

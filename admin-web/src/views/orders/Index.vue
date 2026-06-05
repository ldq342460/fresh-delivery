<template>
  <div class="page">
    <div class="page-header">
      <h2>订单管理</h2>
      <div class="header-actions">
        <el-select v-model="statusFilter" placeholder="全部状态" clearable style="width:130px;margin-right:8px" @change="loadData(1)">
          <el-option v-for="(text,val) in statusMap" :key="val" :label="text" :value="Number(val)" />
        </el-select>
        <el-input v-model="search" placeholder="搜索订单号" clearable style="width:220px" @change="loadData(1)" :prefix-icon="Search" />
      </div>
    </div>
    <el-card shadow="never" class="table-card">
      <el-table :data="list" v-loading="loading" stripe @row-click="showDetail">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="orderNo" label="订单号" width="170" show-overflow-tooltip />
        <el-table-column prop="totalAmount" label="总金额" width="90">
          <template #default="{row}">¥{{ row.totalAmount }}</template>
        </el-table-column>
        <el-table-column prop="discountAmount" label="优惠" width="80">
          <template #default="{row}">¥{{ row.discountAmount || '0.00' }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{row}">
            <el-tag :type="tagType(row.status)" size="small">{{ statusMap[row.status] ?? '未知' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间">
          <template #default="{row}">{{ row.createdAt?.slice(0,16) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="{row}">
            <el-button v-if="[0,1,2].includes(row.status)" size="small" type="danger" text @click.stop="cancelOrder(row)">取消</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination">
        <el-pagination background layout="total, prev, pager, next" :total="total" :page-size="pageSize" v-model:current-page="page" @current-change="loadData" />
      </div>
    </el-card>

    <!-- 订单详情抽屉 -->
    <el-drawer v-model="drawerVisible" title="订单详情" size="480px">
      <div v-if="current" class="detail">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="订单号">{{ current.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="tagType(current.status)" size="small">{{ statusMap[current.status] }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="商品金额">¥{{ current.totalAmount }}</el-descriptions-item>
          <el-descriptions-item label="优惠金额">¥{{ current.discountAmount || '0.00' }}</el-descriptions-item>
          <el-descriptions-item label="运费">¥{{ current.deliveryFee || '0.00' }}</el-descriptions-item>
          <el-descriptions-item label="实付金额">¥{{ current.payAmount || current.totalAmount }}</el-descriptions-item>
          <el-descriptions-item label="收货地址">{{ current.addressInfo }}</el-descriptions-item>
          <el-descriptions-item label="备注">{{ current.remark || '无' }}</el-descriptions-item>
          <el-descriptions-item label="下单时间">{{ current.createdAt?.slice(0,16) }}</el-descriptions-item>
          <el-descriptions-item v-if="current.cancelReason" label="取消原因">{{ current.cancelReason }}</el-descriptions-item>
        </el-descriptions>
        <div class="detail-items" v-if="current.items?.length">
          <div class="detail-items-title">商品明细</div>
          <div class="detail-item" v-for="item in current.items" :key="item.id">
            <span class="item-name">{{ item.productName }}</span>
            <span class="item-qty">× {{ item.quantity }}</span>
            <span class="item-price">¥{{ item.subtotal }}</span>
          </div>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { orderAPI } from '@/api'

const list = ref([])
const loading = ref(false)
const search = ref('')
const statusFilter = ref(null)
const page = ref(1)
const pageSize = 10
const total = ref(0)
const drawerVisible = ref(false)
const current = ref(null)

const statusMap = { 0:'待付款', 1:'待接单', 2:'已接单', 3:'配送中', 4:'已完成', 5:'已取消' }
const tagTypeMap = { 0:'warning', 1:'', 2:'', 3:'primary', 4:'success', 5:'info' }
const tagType = s => tagTypeMap[s] ?? ''

async function loadData(p = page.value) {
  loading.value = true
  try {
    const params = { page: p, size: pageSize, keyword: search.value }
    if (statusFilter.value !== null && statusFilter.value !== '') params.status = statusFilter.value
    const res = await orderAPI.list(params)
    const data = res?.data || res
    list.value = data?.records || data || []
    total.value = data?.total || 0
    page.value = p
  } finally { loading.value = false }
}

async function showDetail(row) {
  const res = await orderAPI.detail(row.id)
  current.value = res?.data || res
  drawerVisible.value = true
}

async function cancelOrder(row) {
  const { value: reason } = await ElMessageBox.prompt('请输入取消原因', '取消订单', {
    confirmButtonText: '确认', cancelButtonText: '取消',
    inputPlaceholder: '请输入原因'
  })
  await orderAPI.cancel(row.id, reason)
  ElMessage.success('订单已取消')
  loadData()
}

onMounted(() => loadData())
</script>

<style scoped>
.page {}
.page-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 16px; }
.page-header h2 { font-size: 20px; font-weight: 700; }
.header-actions { display: flex; align-items: center; }
.table-card { border-radius: 12px; }
.table-card :deep(.el-table__row) { cursor: pointer; }
.pagination { display: flex; justify-content: flex-end; margin-top: 16px; }
.detail { padding: 0 8px; }
.detail-items { margin-top: 20px; }
.detail-items-title { font-weight: 700; color: #333; margin-bottom: 10px; font-size: 14px; }
.detail-item { display: flex; align-items: center; gap: 12px; padding: 8px 0; border-bottom: 1px solid #f5f5f5; }
.item-name { flex: 1; font-size: 14px; }
.item-qty { color: #999; font-size: 13px; }
.item-price { font-weight: 600; color: #27AE60; font-size: 14px; }
</style>

<template>
  <div class="page">
    <div class="page-header">
      <h2>商品管理</h2>
      <div class="header-actions">
        <el-input v-model="search" placeholder="搜索商品名" clearable style="width:220px;margin-right:10px"
          @change="loadData(1)" :prefix-icon="Search" />
        <el-button type="success" @click="downloadExcel" :loading="exporting">
          <el-icon><Download /></el-icon> 导出 Excel
        </el-button>
        <el-upload ref="uploadRef" :auto-upload="false" :show-file-list="false"
          accept=".xlsx,.xls" :on-change="handleExcelImport" style="display:inline-block;margin-left:8px">
          <el-button type="primary" :loading="importing">
            <el-icon><Upload /></el-icon> 导入 Excel
          </el-button>
        </el-upload>
      </div>
    </div>

    <el-card shadow="never" class="table-card">
      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="70" sortable />
        <el-table-column label="图片" width="70">
          <template #default="{row}">
            <el-image :src="imgUrl(row.image)" style="width:44px;height:44px;border-radius:6px;object-fit:cover" fit="cover" />
          </template>
        </el-table-column>
        <el-table-column prop="name" label="商品名" />
        <el-table-column prop="price" label="价格" width="90">
          <template #default="{row}">¥{{ row.price }}</template>
        </el-table-column>
        <el-table-column prop="stock" label="库存" width="80" />
        <el-table-column prop="sales" label="销量" width="80" />
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{row}">
            <el-tag :type="row.status===1?'success':'info'" size="small">{{ row.status===1?'上架':'下架' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220">
          <template #default="{row}">
            <el-button size="small" type="info" text @click="viewInventoryLogs(row)">变动记录</el-button>
            <el-button size="small" :type="row.status===1?'warning':'success'" text @click="toggleStatus(row)">
              {{ row.status===1?'下架':'上架' }}
            </el-button>
            <el-popconfirm title="确认删除该商品？" @confirm="del(row.id)">
              <template #reference>
                <el-button size="small" type="danger" text>删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination">
        <el-pagination background layout="total, prev, pager, next" :total="total"
          :page-size="pageSize" v-model:current-page="page" @current-change="loadData" />
      </div>
    </el-card>

    <!-- 库存变动记录弹窗 -->
    <el-dialog v-model="showLogsDialog" :title="'库存变动记录 - ' + logsProductName" width="680px" destroy-on-close>
      <el-table :data="inventoryLogs" v-loading="logsLoading" stripe size="small" max-height="420">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column label="变动数量" width="100">
          <template #default="{row}">
            <el-tag :type="row.change > 0 ? 'success' : 'danger'" size="small">
              {{ row.change > 0 ? '+' : '' }}{{ row.change }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="beforeQty" label="变动前" width="80" />
        <el-table-column prop="afterQty" label="变动后" width="80" />
        <el-table-column label="类型" width="100">
          <template #default="{row}">
            <el-tag size="small" :type="typeTagMap[row.type] || ''">{{ typeNameMap[row.type] || row.type }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" show-overflow-tooltip />
        <el-table-column prop="operator" label="操作人" width="90" />
        <el-table-column prop="createdAt" label="时间" width="160" />
      </el-table>
      <div v-if="inventoryLogs.length === 0 && !logsLoading" style="text-align:center;color:#aaa;padding:30px 0">暂无变动记录</div>
      <template #footer>
        <el-button @click="showLogsDialog=false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 导入结果弹窗 -->
    <el-dialog v-model="showImportResult" title="导入结果" width="420px">
      <el-descriptions :column="2" border size="small">
        <el-descriptions-item label="成功"><el-tag type="success">{{ importResult.success }} 条</el-tag></el-descriptions-item>
        <el-descriptions-item label="失败"><el-tag type="danger">{{ importResult.failed }} 条</el-tag></el-descriptions-item>
      </el-descriptions>
      <div v-if="importResult.errors?.length" style="margin-top:12px">
        <div style="font-size:13px;color:#e6a23c;font-weight:600;margin-bottom:6px">错误详情：</div>
        <el-scrollbar max-height="180px">
          <div v-for="(e,i) in importResult.errors" :key="i" style="font-size:12px;color:#f56c6c;line-height:1.8">{{ e }}</div>
        </el-scrollbar>
      </div>
      <template #footer>
        <el-button type="primary" @click="showImportResult=false">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Download, Upload } from '@element-plus/icons-vue'
import { productAPI } from '@/api'
import { imgUrl } from '@/utils/imgUrl'
import axios from 'axios'

const list = ref([])
const loading = ref(false)
const search = ref('')
const page = ref(1)
const pageSize = 10
const total = ref(0)
const exporting = ref(false)
const importing = ref(false)
const showImportResult = ref(false)
const importResult = ref({ success: 0, failed: 0, errors: [] })

const showLogsDialog = ref(false)
const logsLoading = ref(false)
const logsProductName = ref('')
const inventoryLogs = ref([])
const typeNameMap = { ORDER: '订单扣减', MANUAL: '手动调整', REFUND: '退款回滚', IMPORT: '导入初始化' }
const typeTagMap = { ORDER: 'warning', MANUAL: '', REFUND: 'success', IMPORT: 'info' }

async function loadData(p = page.value) {
  loading.value = true
  try {
    const res = await productAPI.list({ page: p, size: pageSize, keyword: search.value })
    const data = res?.data || res
    list.value = data?.records || data || []
    total.value = data?.total || 0
    page.value = p
  } finally { loading.value = false }
}

async function toggleStatus(row) {
  const newStatus = row.status === 1 ? 0 : 1
  await productAPI.toggleStatus(row.id, newStatus)
  ElMessage.success(newStatus === 1 ? '已上架' : '已下架')
  loadData()
}

async function del(id) {
  await productAPI.delete(id)
  ElMessage.success('已删除')
  loadData()
}

async function viewInventoryLogs(row) {
  logsProductName.value = row.name
  inventoryLogs.value = []
  showLogsDialog.value = true
  logsLoading.value = true
  try {
    const res = await productAPI.inventoryLogs(row.id)
    inventoryLogs.value = res?.data || res || []
  } catch (e) {
    ElMessage.error('加载失败：' + (e.message || '未知错误'))
  } finally { logsLoading.value = false }
}

// ── 导出 Excel ──────────────────────────────────────────────────
function downloadExcel() {
  exporting.value = true
  const token = localStorage.getItem('token') || ''
  // 用 a 标签 + fetch blob 方式下载，支持带 Authorization header
  fetch('/api/merchant/products/export-excel', {
    headers: { Authorization: 'Bearer ' + token }
  }).then(res => {
    if (!res.ok) throw new Error('导出失败')
    return res.blob()
  }).then(blob => {
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = '商品列表.xlsx'
    a.click()
    URL.revokeObjectURL(url)
    ElMessage.success('Excel 已下载')
  }).catch(e => {
    ElMessage.error('导出失败：' + e.message)
  }).finally(() => { exporting.value = false })
}

// ── 导入 Excel ──────────────────────────────────────────────────
async function handleExcelImport(file) {
  const raw = file.raw
  if (!raw) return
  const ext = raw.name.split('.').pop().toLowerCase()
  if (!['xlsx', 'xls'].includes(ext)) {
    ElMessage.warning('请选择 .xlsx 或 .xls 文件')
    return
  }
  importing.value = true
  try {
    const token = localStorage.getItem('token') || ''
    const form = new FormData()
    form.append('file', raw)
    const res = await axios.post('/api/merchant/products/import-excel', form, {
      headers: { Authorization: 'Bearer ' + token, 'Content-Type': 'multipart/form-data' }
    })
    const r = res.data?.data || res.data
    importResult.value = { success: r.success || 0, failed: r.failed || 0, errors: r.errors || [] }
    showImportResult.value = true
    if (r.success > 0) loadData(1)
  } catch (e) {
    ElMessage.error('导入失败：' + (e.response?.data?.msg || e.message))
  } finally { importing.value = false }
}

onMounted(() => loadData())
</script>

<style scoped>
.page {}
.page-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 16px; flex-wrap: wrap; gap: 10px; }
.page-header h2 { font-size: 20px; font-weight: 700; }
.header-actions { display: flex; align-items: center; flex-wrap: wrap; gap: 6px; }
.table-card { border-radius: 12px; }
.pagination { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>

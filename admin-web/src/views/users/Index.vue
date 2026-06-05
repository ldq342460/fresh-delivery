<template>
  <div class="page">
    <div class="page-header">
      <h2>用户管理</h2>
      <div class="header-actions">
        <el-select v-model="statusFilter" placeholder="全部状态" clearable style="width:120px;margin-right:8px" @change="loadData(1)">
          <el-option label="正常" :value="1" />
          <el-option label="已禁用" :value="0" />
        </el-select>
        <el-input v-model="search" placeholder="搜索昵称/手机号" clearable style="width:220px" @change="loadData(1)" :prefix-icon="Search" />
      </div>
    </div>
    <el-card shadow="never" class="table-card">
      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column label="头像" width="60">
          <template #default="{row}">
            <el-avatar :src="imgUrl(row.avatar)" :size="32" style="background:#27AE60">{{ row.nickname?.charAt(0) }}</el-avatar>
          </template>
        </el-table-column>
        <el-table-column prop="nickname" label="昵称" />
        <el-table-column prop="phone" label="手机号" />
        <el-table-column prop="createdAt" label="注册时间">
          <template #default="{row}">{{ row.createdAt?.slice(0,16) }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{row}">
            <el-tag :type="row.status===1?'success':'danger'" size="small">{{ row.status===1?'正常':'已禁用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160">
          <template #default="{row}">
            <el-button v-if="row.status===1" size="small" type="warning" text @click="toggleUser(row)">禁用</el-button>
            <el-button v-else size="small" type="success" text @click="toggleUser(row)">解除禁用</el-button>
            <el-popconfirm title="确认删除该用户？" @confirm="delUser(row.id)">
              <template #reference>
                <el-button size="small" type="danger" text>删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination">
        <el-pagination background layout="total, prev, pager, next" :total="total" :page-size="pageSize" v-model:current-page="page" @current-change="loadData" />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { userAPI } from '@/api'
import { imgUrl } from '@/utils/imgUrl'

const list = ref([])
const loading = ref(false)
const search = ref('')
const statusFilter = ref(null)
const page = ref(1)
const pageSize = 10
const total = ref(0)

async function loadData(p = page.value) {
  loading.value = true
  try {
    const params = { page: p, size: pageSize, keyword: search.value }
    if (statusFilter.value !== null && statusFilter.value !== '') params.status = statusFilter.value
    const res = await userAPI.list(params)
    const data = res?.data || res
    list.value = data?.records || data || []
    total.value = data?.total || 0
    page.value = p
  } finally { loading.value = false }
}

async function toggleUser(row) {
  if (row.status === 1) {
    await userAPI.disable(row.id)
    ElMessage.success('已禁用')
  } else {
    await userAPI.enable(row.id)
    ElMessage.success('已解除禁用')
  }
  loadData()
}

async function delUser(id) {
  await userAPI.delete(id)
  ElMessage.success('已删除')
  loadData()
}

onMounted(() => loadData())
</script>

<style scoped>
.page { }
.page-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 16px; }
.page-header h2 { font-size: 20px; font-weight: 700; }
.header-actions { display: flex; align-items: center; }
.table-card { border-radius: 12px; }
.pagination { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>

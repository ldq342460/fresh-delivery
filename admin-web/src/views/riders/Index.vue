<template>
  <div class="page">
    <div class="page-header">
      <h2>骑手管理</h2>
      <div class="header-actions">
        <el-select v-model="statusFilter" placeholder="全部状态" clearable style="width:120px;margin-right:8px" @change="loadData(1)">
          <el-option label="待审核" :value="0" />
          <el-option label="正常" :value="1" />
        </el-select>
        <el-input v-model="search" placeholder="搜索骑手名/手机号" clearable style="width:200px;margin-right:8px" @change="loadData(1)" :prefix-icon="Search" />
        <el-button type="primary" :icon="Plus" @click="openAddDialog">新增骑手</el-button>
      </div>
    </div>

    <el-card shadow="never" class="table-card">
      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column label="头像" width="60">
          <template #default="{row}">
            <el-avatar :src="imgUrl(row.avatar)" :size="32" style="background:#2980B9">{{ row.name?.charAt(0) }}</el-avatar>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="姓名" />
        <el-table-column prop="phone" label="手机号" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{row}">
            <el-tag :type="riderTagType(row.status)" size="small">{{ riderStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="注册时间" width="160">
          <template #default="{row}">{{ row.createdAt?.slice(0,16) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="210">
          <template #default="{row}">
            <el-button v-if="row.status===0" size="small" type="success" @click="approve(row.id)">审核通过</el-button>
            <el-button v-if="row.status===1" size="small" type="warning" text @click="disable(row.id)">禁用账号</el-button>
            <el-button v-if="row.status===0 && row.id" size="small" type="success" text @click="enable(row.id)">恢复账号</el-button>
            <el-popconfirm title="确认删除该骑手？" @confirm="del(row.id)">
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

    <!-- 新增骑手弹窗 -->
    <el-dialog v-model="addDialogVisible" title="新增骑手" width="420px">
      <el-form :model="addForm" :rules="addRules" ref="addFormRef" label-width="80px">
        <el-form-item label="姓名" prop="name">
          <el-input v-model="addForm.name" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="addForm.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="登录密码" prop="password">
          <el-input v-model="addForm.password" type="password" placeholder="请设置登录密码" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addDialogVisible=false">取消</el-button>
        <el-button type="primary" :loading="adding" @click="submitAdd">确认新增</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Plus } from '@element-plus/icons-vue'
import { riderAPI } from '@/api'
import { imgUrl } from '@/utils/imgUrl'

const list = ref([])
const loading = ref(false)
const search = ref('')
const statusFilter = ref(null)
const page = ref(1)
const pageSize = 10
const total = ref(0)

const riderStatusText = s => ({ 0:'待审核/禁用', 1:'正常' }[s] ?? '未知')
const riderTagType    = s => ({ 0:'warning', 1:'success' }[s] ?? '')

async function loadData(p = page.value) {
  loading.value = true
  try {
    const params = { page: p, size: pageSize, keyword: search.value }
    if (statusFilter.value !== null && statusFilter.value !== '') params.status = statusFilter.value
    const res = await riderAPI.list(params)
    const data = res?.data || res
    list.value = data?.records || data || []
    total.value = data?.total || 0
    page.value = p
  } finally { loading.value = false }
}

async function approve(id) { await riderAPI.approve(id); ElMessage.success('审核通过'); loadData() }
async function disable(id) { await riderAPI.disable(id); ElMessage.success('已禁用账号'); loadData() }
async function enable(id)  { await riderAPI.enable(id);  ElMessage.success('已恢复账号'); loadData() }
async function del(id)     { await riderAPI.delete(id);  ElMessage.success('已删除');     loadData() }

// 新增骑手
const addDialogVisible = ref(false)
const adding = ref(false)
const addFormRef = ref()
const addForm = reactive({ name: '', phone: '', password: '' })
const addRules = {
  name: [{ required: true, message: '请输入姓名' }],
  phone: [{ required: true, message: '请输入手机号' }],
  password: [{ required: true, message: '请设置密码', min: 6 }],
}

function openAddDialog() {
  Object.assign(addForm, { name: '', phone: '', password: '' })
  addDialogVisible.value = true
}

async function submitAdd() {
  await addFormRef.value.validate()
  adding.value = true
  try {
    await riderAPI.add({ ...addForm, status: 1 })
    ElMessage.success('新增成功')
    addDialogVisible.value = false
    loadData()
  } finally { adding.value = false }
}

onMounted(() => loadData())
</script>

<style scoped>
.page {}
.page-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 16px; }
.page-header h2 { font-size: 20px; font-weight: 700; }
.header-actions { display: flex; align-items: center; }
.table-card { border-radius: 12px; }
.pagination { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>

<template>
  <div class="page">
    <div class="page-header">
      <h2>商户管理</h2>
      <div class="header-actions">
        <el-select v-model="statusFilter" placeholder="全部状态" clearable style="width:120px;margin-right:8px" @change="loadData(1)">
          <el-option label="待审核" :value="0" />
          <el-option label="营业中" :value="1" />
          <el-option label="已拒绝" :value="2" />
          <el-option label="已禁用" :value="3" />
        </el-select>
        <el-input v-model="search" placeholder="搜索商户名" clearable style="width:200px;margin-right:8px" @change="loadData(1)" :prefix-icon="Search" />
        <el-button type="primary" :icon="Plus" @click="openAddDialog">新增商户</el-button>
      </div>
    </div>

    <el-card shadow="never" class="table-card">
      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column label="头像" width="60">
          <template #default="{row}">
            <el-avatar :src="imgUrl(row.logo)" :size="32" style="background:#E67E22">{{ row.name?.charAt(0) }}</el-avatar>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="店铺名称" />
        <el-table-column prop="phone" label="手机号" />
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{row}">
            <el-tag :type="statusTagType(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="注册时间" width="160">
          <template #default="{row}">{{ row.createdAt?.slice(0,16) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="210">
          <template #default="{row}">
            <!-- 待审核 -->
            <template v-if="row.status === 0">
              <el-button size="small" type="success" @click="approve(row.id)">通过</el-button>
              <el-button size="small" type="danger" @click="reject(row.id)">拒绝</el-button>
            </template>
            <!-- 已通过营业中 -->
            <template v-else-if="row.status === 1">
              <el-button size="small" type="warning" text @click="disable(row.id)">禁用</el-button>
              <el-popconfirm title="确认删除？" @confirm="del(row.id)">
                <template #reference><el-button size="small" type="danger" text>删除</el-button></template>
              </el-popconfirm>
            </template>
            <!-- 已拒绝 -->
            <template v-else-if="row.status === 2">
              <el-button size="small" type="success" text @click="approve(row.id)">重新通过</el-button>
              <el-popconfirm title="确认删除？" @confirm="del(row.id)">
                <template #reference><el-button size="small" type="danger" text>删除</el-button></template>
              </el-popconfirm>
            </template>
            <!-- 已禁用 -->
            <template v-else-if="row.status === 3">
              <el-button size="small" type="success" text @click="enable(row.id)">解除禁用</el-button>
              <el-popconfirm title="确认删除？" @confirm="del(row.id)">
                <template #reference><el-button size="small" type="danger" text>删除</el-button></template>
              </el-popconfirm>
            </template>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination">
        <el-pagination background layout="total, prev, pager, next" :total="total" :page-size="pageSize" v-model:current-page="page" @current-change="loadData" />
      </div>
    </el-card>

    <!-- 新增商户弹窗 -->
    <el-dialog v-model="addDialogVisible" title="新增商户" width="440px">
      <el-form :model="addForm" :rules="addRules" ref="addFormRef" label-width="90px">
        <el-form-item label="店铺名称" prop="name">
          <el-input v-model="addForm.name" placeholder="请输入店铺名称（同时作为商户名）" />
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
import { merchantAPI } from '@/api'
import { imgUrl } from '@/utils/imgUrl'

const list = ref([])
const loading = ref(false)
const search = ref('')
const statusFilter = ref(null)
const page = ref(1)
const pageSize = 10
const total = ref(0)

const statusText    = s => ({ 0:'待审核', 1:'营业中', 2:'已拒绝', 3:'已禁用' }[s] ?? '未知')
const statusTagType = s => ({ 0:'warning', 1:'success', 2:'danger',  3:'info'  }[s] ?? '')

async function loadData(p = page.value) {
  loading.value = true
  try {
    const params = { page: p, size: pageSize, keyword: search.value }
    if (statusFilter.value !== null && statusFilter.value !== '') params.status = statusFilter.value
    const res = await merchantAPI.list(params)
    const data = res?.data || res
    list.value = data?.records || data || []
    total.value = data?.total || 0
    page.value = p
  } finally { loading.value = false }
}

async function approve(id) { await merchantAPI.approve(id); ElMessage.success('审核通过'); loadData() }
async function reject(id)  { await merchantAPI.reject(id);  ElMessage.success('已拒绝');   loadData() }
async function disable(id) { await merchantAPI.disable(id); ElMessage.success('已禁用');   loadData() }
async function enable(id)  { await merchantAPI.enable(id);  ElMessage.success('已解除禁用'); loadData() }
async function del(id)     { await merchantAPI.delete(id);  ElMessage.success('已删除');   loadData() }

// 新增商户
const addDialogVisible = ref(false)
const adding = ref(false)
const addFormRef = ref()
const addForm = reactive({ name: '', phone: '', password: '' })
const addRules = {
  name: [{ required: true, message: '请输入店铺名称' }],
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
    await merchantAPI.add({ ...addForm, shopName: addForm.name, status: 1, isOpen: 0 })
    ElMessage.success('新增成功')
    addDialogVisible.value = false
    loadData()
  } finally { adding.value = false }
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

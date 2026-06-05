<template>
  <div class="page">
    <div class="page-header">
      <h2>内容管理</h2>
    </div>
    <el-tabs v-model="activeTab" type="card">
      <!-- 商品分类 -->
      <el-tab-pane label="商品分类" name="category">
        <el-card shadow="never" style="border-radius:12px">
          <template #header>
            <div style="display:flex;align-items:center;justify-content:space-between">
              <span style="font-size:15px;font-weight:600">商品分类</span>
              <el-button type="primary" :icon="Plus" @click="openCatDialog()">新增分类</el-button>
            </div>
          </template>
          <el-table :data="catList" v-loading="catLoading" stripe>
            <el-table-column prop="id" label="ID" width="70" />
            <el-table-column prop="icon" label="图标" width="70">
              <template #default="{row}">{{ row.icon || '📦' }}</template>
            </el-table-column>
            <el-table-column prop="name" label="分类名称" />
            <el-table-column prop="sortOrder" label="排序" width="80" />
            <el-table-column label="操作" width="150">
              <template #default="{row}">
                <el-button size="small" text @click="openCatDialog(row)">编辑</el-button>
                <el-popconfirm title="确认删除该分类？" @confirm="deleteCat(row.id)">
                  <template #reference>
                    <el-button size="small" type="danger" text>删除</el-button>
                  </template>
                </el-popconfirm>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-tab-pane>

      <!-- 轮播图 -->
      <el-tab-pane label="轮播图管理" name="banner">
        <el-card shadow="never" style="border-radius:12px">
          <template #header>
            <div style="display:flex;align-items:center;justify-content:space-between">
              <span style="font-size:15px;font-weight:600">轮播图</span>
              <el-button type="primary" :icon="Plus" @click="openBannerDialog()">新增轮播图</el-button>
            </div>
          </template>
          <el-table :data="bannerList" v-loading="bannerLoading" stripe>
            <el-table-column prop="id" label="ID" width="70" />
            <el-table-column label="图片" width="140">
              <template #default="{row}">
                <el-image :src="imgUrl(row.image)" style="width:120px;height:48px;border-radius:6px" fit="cover" />
              </template>
            </el-table-column>
            <el-table-column prop="title" label="标题" />
            <el-table-column prop="link" label="跳转链接" show-overflow-tooltip />
            <el-table-column prop="sortOrder" label="排序" width="80" />
            <el-table-column prop="status" label="状态" width="80">
              <template #default="{row}">
                <el-tag :type="row.status===1?'success':'info'" size="small">{{ row.status===1?'启用':'禁用' }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="150">
              <template #default="{row}">
                <el-button size="small" text @click="openBannerDialog(row)">编辑</el-button>
                <el-popconfirm title="确认删除该轮播图？" @confirm="deleteBanner(row.id)">
                  <template #reference>
                    <el-button size="small" type="danger" text>删除</el-button>
                  </template>
                </el-popconfirm>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-tab-pane>
    </el-tabs>

    <!-- 分类弹窗 -->
    <el-dialog v-model="catDialogVisible" :title="catForm.id ? '编辑分类' : '新增分类'" width="400px">
      <el-form :model="catForm" label-width="80px">
        <el-form-item label="图标">
          <el-input v-model="catForm.icon" placeholder="输入Emoji，如 🥦" />
        </el-form-item>
        <el-form-item label="分类名称" required>
          <el-input v-model="catForm.name" placeholder="请输入分类名称" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="catForm.sortOrder" :min="0" style="width:100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="catDialogVisible=false">取消</el-button>
        <el-button type="primary" :loading="catSaving" @click="saveCat">保存</el-button>
      </template>
    </el-dialog>

    <!-- 轮播图弹窗 -->
    <el-dialog v-model="bannerDialogVisible" :title="bannerForm.id ? '编辑轮播图' : '新增轮播图'" width="500px">
      <el-form :model="bannerForm" label-width="90px">
        <el-form-item label="图片" required>
          <ImageUpload v-model="bannerForm.image" />
          <div style="font-size:12px;color:#aaa;margin-top:6px">支持 JPG/PNG/GIF/WEBP，最大 10MB</div>
        </el-form-item>
        <el-form-item label="标题">
          <el-input v-model="bannerForm.title" placeholder="可选" />
        </el-form-item>
        <el-form-item label="跳转链接">
          <el-input v-model="bannerForm.link" placeholder="可选" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="bannerForm.sortOrder" :min="0" style="width:100%" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="bannerForm.status" :active-value="1" :inactive-value="0" active-text="启用" inactive-text="禁用" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="bannerDialogVisible=false">取消</el-button>
        <el-button type="primary" :loading="bannerSaving" @click="saveBanner">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import request from '@/api/request'
import { imgUrl } from '@/utils/imgUrl'
import ImageUpload from '@/components/ImageUpload.vue'

const activeTab = ref('category')

// ---- 分类 ----
const catList = ref([])
const catLoading = ref(false)
const catDialogVisible = ref(false)
const catSaving = ref(false)
const catForm = ref({ id: null, icon: '', name: '', sortOrder: 0 })

async function loadCategories() {
  catLoading.value = true
  try {
    const res = await request.get('/categories')
    catList.value = res?.data || res || []
  } finally { catLoading.value = false }
}

function openCatDialog(row = null) {
  catForm.value = row ? { ...row } : { id: null, icon: '', name: '', sortOrder: 0 }
  catDialogVisible.value = true
}

async function saveCat() {
  if (!catForm.value.name) { ElMessage.warning('请输入分类名称'); return }
  catSaving.value = true
  try {
    if (catForm.value.id) {
      await request.put(`/admin/categories/${catForm.value.id}`, catForm.value)
    } else {
      await request.post('/admin/categories', catForm.value)
    }
    ElMessage.success('保存成功')
    catDialogVisible.value = false
    loadCategories()
  } finally { catSaving.value = false }
}

async function deleteCat(id) {
  await request.delete(`/admin/categories/${id}`)
  ElMessage.success('已删除')
  loadCategories()
}

// ---- 轮播图 ----
const bannerList = ref([])
const bannerLoading = ref(false)
const bannerDialogVisible = ref(false)
const bannerSaving = ref(false)
const bannerForm = ref({ id: null, image: '', title: '', link: '', sortOrder: 0, status: 1 })

async function loadBanners() {
  bannerLoading.value = true
  try {
    const res = await request.get('/admin/banners')
    bannerList.value = res?.data || res || []
  } finally { bannerLoading.value = false }
}

function openBannerDialog(row = null) {
  bannerForm.value = row ? { ...row } : { id: null, image: '', title: '', link: '', sortOrder: 0, status: 1 }
  bannerDialogVisible.value = true
}

async function saveBanner() {
  if (!bannerForm.value.image) { ElMessage.warning('请输入图片URL'); return }
  bannerSaving.value = true
  try {
    if (bannerForm.value.id) {
      await request.put(`/admin/banners/${bannerForm.value.id}`, bannerForm.value)
    } else {
      await request.post('/admin/banners', bannerForm.value)
    }
    ElMessage.success('保存成功')
    bannerDialogVisible.value = false
    loadBanners()
  } finally { bannerSaving.value = false }
}

async function deleteBanner(id) {
  await request.delete(`/admin/banners/${id}`)
  ElMessage.success('已删除')
  loadBanners()
}

onMounted(() => {
  loadCategories()
  loadBanners()
})
</script>

<style scoped>
.page {}
.page-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 16px; }
.page-header h2 { font-size: 20px; font-weight: 700; }
</style>

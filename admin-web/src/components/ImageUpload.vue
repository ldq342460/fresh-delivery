<template>
  <div class="img-upload-wrap">
    <!-- 已有图片：预览 + 操作按钮 -->
    <div v-if="modelValue" class="img-preview">
      <el-image :src="imgUrl(modelValue)" class="preview-img" fit="cover" />
      <div class="preview-actions">
        <el-button size="small" type="primary" :icon="Edit" @click="triggerPick">更换</el-button>
        <el-button size="small" type="danger" :icon="Delete" @click="$emit('update:modelValue', '')">删除</el-button>
      </div>
    </div>

    <!-- 无图片：上传区 -->
    <div v-else class="upload-area" @click="triggerPick">
      <el-icon v-if="!uploading" class="upload-icon"><Plus /></el-icon>
      <el-icon v-else class="upload-icon is-loading"><Loading /></el-icon>
      <span class="upload-text">{{ uploading ? '上传中...' : '点击上传图片' }}</span>
    </div>

    <!-- 隐藏 file input -->
    <input
      ref="fileInput"
      type="file"
      accept="image/jpeg,image/png,image/gif,image/webp"
      style="display:none"
      @change="handleFileChange"
    />
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, Loading, Edit, Delete } from '@element-plus/icons-vue'
import request from '@/api/request'
import { imgUrl } from '@/utils/imgUrl'

const props = defineProps({
  modelValue: { type: String, default: '' }
})
const emit = defineEmits(['update:modelValue'])

const fileInput = ref(null)
const uploading = ref(false)

function triggerPick() {
  fileInput.value?.click()
}

async function handleFileChange(e) {
  const file = e.target.files?.[0]
  if (!file) return
  if (file.size > 10 * 1024 * 1024) {
    ElMessage.error('图片大小不能超过 10MB')
    return
  }
  const formData = new FormData()
  formData.append('file', file)
  uploading.value = true
  try {
    const res = await request.post('/upload/image', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
    const url = res?.data?.url || res?.url
    if (!url) throw new Error('上传返回路径为空')
    emit('update:modelValue', url)
    ElMessage.success('上传成功')
  } catch (err) {
    ElMessage.error('上传失败：' + (err.message || '未知错误'))
  } finally {
    uploading.value = false
    e.target.value = ''
  }
}
</script>

<style scoped>
.img-upload-wrap { display: inline-block; }

.upload-area {
  width: 120px; height: 120px;
  border: 2px dashed #ddd; border-radius: 8px;
  display: flex; flex-direction: column; align-items: center; justify-content: center;
  cursor: pointer; gap: 6px; color: #aaa;
  transition: border-color 0.2s;
}
.upload-area:hover { border-color: #27AE60; color: #27AE60; }
.upload-icon { font-size: 28px; }
.upload-icon.is-loading { animation: spin 1s linear infinite; }
@keyframes spin { to { transform: rotate(360deg); } }
.upload-text { font-size: 12px; }

.img-preview { position: relative; display: inline-block; }
.preview-img { width: 120px; height: 120px; border-radius: 8px; display: block; }
.preview-actions {
  position: absolute; bottom: 0; left: 0; right: 0;
  background: rgba(0,0,0,0.5); border-radius: 0 0 8px 8px;
  display: flex; justify-content: center; gap: 4px;
  padding: 4px; opacity: 0; transition: opacity 0.2s;
}
.img-preview:hover .preview-actions { opacity: 1; }
</style>

<template>
  <div class="page">
    <div class="page-header">
      <h2>系统设置</h2>
    </div>
    <el-row :gutter="16">
      <!-- 系统参数 -->
      <el-col :span="14">
        <el-card shadow="never" class="panel" style="margin-bottom:16px">
          <template #header>
            <div class="panel-header">
              <span class="panel-title">⚙️ 系统参数配置</span>
              <el-button type="primary" size="small" :loading="savingConfig" @click="saveAllConfigs">保存配置</el-button>
            </div>
          </template>
          <div v-loading="loadingConfig">
            <div class="config-item" v-for="cfg in configs" :key="cfg.configKey">
              <div class="config-info">
                <div class="config-name">{{ cfg.configName || cfg.configKey }}</div>
                <div class="config-remark">{{ cfg.remark }}</div>
              </div>
              <el-input v-model="cfg.configValue" style="width:160px" size="small" />
            </div>
            <el-empty v-if="!configs.length && !loadingConfig" description="暂无配置" :image-size="60" />
          </div>
        </el-card>

        <!-- 操作日志 -->
        <el-card shadow="never" class="panel">
          <template #header>
            <div class="panel-header">
              <span class="panel-title">📋 操作日志</span>
              <div style="display:flex;gap:6px;align-items:center">
                <el-select v-model="logModule" placeholder="全部模块" clearable size="small" style="width:110px" @change="loadLogs(1)">
                  <el-option label="用户管理" value="用户管理" />
                  <el-option label="商户管理" value="商户管理" />
                  <el-option label="骑手管理" value="骑手管理" />
                  <el-option label="订单管理" value="订单管理" />
                  <el-option label="商品管理" value="商品管理" />
                </el-select>
                <el-select v-model="logAction" placeholder="全部操作" clearable size="small" style="width:110px" @change="loadLogs(1)">
                  <el-option label="CREATE" value="CREATE" />
                  <el-option label="UPDATE" value="UPDATE" />
                  <el-option label="DELETE" value="DELETE" />
                  <el-option label="AUDIT"  value="AUDIT" />
                  <el-option label="CANCEL" value="CANCEL" />
                </el-select>
                <el-input v-model="logSearch" placeholder="搜索操作描述" clearable style="width:150px" size="small" @change="loadLogs(1)" />
              </div>
            </div>
          </template>
          <el-table :data="logs" v-loading="loadingLogs" size="small" stripe>
            <el-table-column prop="module" label="模块" width="90">
              <template #default="{row}">
                <el-tag size="small" :type="moduleTagType(row.module)" effect="light">{{ row.module || '-' }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="action" label="操作" width="80">
              <template #default="{row}">
                <el-tag size="small" :type="actionTagType(row.action)" effect="plain">{{ row.action }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="result" label="结果" width="65">
              <template #default="{row}">
                <el-tag size="small" :type="row.result==='SUCCESS'?'success':'danger'" effect="light">{{ row.result==='SUCCESS'?'成功':'失败' }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="描述" min-width="140">
              <template #default="{row}">
                <div style="font-size:13px">{{ row.description || '-' }}</div>
                <div style="font-size:12px;color:#999">操作人：{{ row.operatorName || row.operator || '-' }}（{{ row.operatorRole || row.role || 'admin' }}）</div>
              </template>
            </el-table-column>
            <el-table-column prop="createdAt" label="时间" width="145">
              <template #default="{row}">{{ row.createdAt?.slice(0,16).replace('T',' ') }}</template>
            </el-table-column>
          </el-table>
          <div class="pagination">
            <el-pagination background layout="total, prev, pager, next" :total="logTotal" :page-size="10" v-model:current-page="logPage" @current-change="loadLogs" small />
          </div>
        </el-card>
      </el-col>

      <!-- 右列 -->
      <el-col :span="10">
        <!-- 数据库备份 -->
        <el-card shadow="never" class="panel" style="margin-bottom:16px">
          <template #header>
            <div class="panel-header">
              <span class="panel-title">💾 数据库备份</span>
              <el-button type="primary" size="small" :loading="backing" @click="doBackup">立即备份</el-button>
            </div>
          </template>
          <div v-loading="loadingBackup">
            <el-empty v-if="!backupList.length && !loadingBackup" description="暂无备份记录" :image-size="60" />
            <div class="backup-item" v-for="item in pagedBackupList" :key="item.filename">
              <div class="backup-info">
                <div class="backup-name">{{ item.filename }}</div>
                <div class="backup-time">{{ item.createdAt || item.time }}</div>
              </div>
              <div class="backup-actions">
                <el-button size="small" type="warning" @click="doRestore(item.filename)" :loading="restoring === item.filename">恢复</el-button>
              </div>
            </div>
            <div v-if="backupList.length > backupPageSize" class="pagination" style="margin-top:8px">
              <el-pagination background layout="total, prev, pager, next" :total="backupList.length"
                :page-size="backupPageSize" v-model:current-page="backupPage" small />
            </div>
          </div>
        </el-card>

        <!-- 接口监控 -->
        <el-card shadow="never" class="panel">
          <template #header>
            <div class="panel-header">
              <span class="panel-title">📡 API 接口监控</span>
              <el-button size="small" :loading="checkingApi" @click="refreshMonitor">刷新</el-button>
            </div>
          </template>
          <div v-loading="checkingApi">
            <!-- 4项统计 -->
            <div class="api-stat-row">
              <div class="api-stat-card">
                <div class="api-stat-num" style="color:#67C23A">{{ monitorStats.successCount ?? 0 }}</div>
                <div class="api-stat-label">今日成功</div>
              </div>
              <div class="api-stat-card">
                <div class="api-stat-num" style="color:#F56C6C">{{ monitorStats.failCount ?? 0 }}</div>
                <div class="api-stat-label">今日失败</div>
              </div>
              <div class="api-stat-card">
                <div class="api-stat-num" style="color:#409EFF">{{ monitorStats.successRate ?? 100 }}%</div>
                <div class="api-stat-label">成功率</div>
              </div>
              <div class="api-stat-card">
                <div class="api-stat-num" style="color:#9B59B6">{{ monitorStats.totalCount ?? 0 }}</div>
                <div class="api-stat-label">累计操作</div>
              </div>
            </div>
            <!-- 近7天趋势 -->
            <div v-if="monitorStats.trend?.length" class="trend-section">
              <div class="trend-title">近7天操作趋势</div>
              <div class="trend-row">
                <el-tooltip
                  v-for="(d, i) in monitorStats.trend" :key="i"
                  :content="`${d.date}：${d.count} 次操作`"
                  placement="top"
                  :hide-after="1500"
                >
                  <div class="trend-bar-wrap">
                    <div class="trend-bar" :style="{ height: trendBarH(d.count) + 'px' }"></div>
                    <div class="trend-label">{{ d.date }}</div>
                  </div>
                </el-tooltip>
              </div>
            </div>
            <!-- 模块分布 -->
            <div v-if="monitorStats.modules?.length" class="module-section">
              <div class="trend-title">今日模块分布</div>
              <div class="module-row" v-for="(m, i) in monitorStats.modules" :key="i">
                <span class="module-name">{{ m.module }}</span>
                <div class="module-bar-bg">
                  <div class="module-bar-fill" :style="{ width: moduleBarW(m.count) + '%' }"></div>
                </div>
                <span class="module-count">{{ m.count }}</span>
              </div>
            </div>
            <!-- 接口健康检查 -->
            <div class="trend-title" style="margin-top:12px">接口健康检查</div>
            <div class="api-item" v-for="api in apiList" :key="api.name">
              <div class="api-item-left">
                <el-tag size="small" type="info" effect="plain" style="width:48px;text-align:center">{{ api.method }}</el-tag>
                <span class="api-name">{{ api.name }}</span>
                <span class="api-path">{{ api.path }}</span>
              </div>
              <div class="api-item-right">
                <span class="api-time" v-if="api.time !== null">{{ api.time }}ms</span>
                <el-tag size="small" :type="api.status==='正常'?'success':api.status==='检测中...'?'info':'danger'" effect="light">{{ api.status }}</el-tag>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { systemAPI } from '@/api'
import request from '@/api/request'

const configs = ref([])
const loadingConfig = ref(false)
const savingConfig = ref(false)

const logs = ref([])
const loadingLogs = ref(false)
const logSearch = ref('')
const logModule = ref('')
const logAction = ref('')
const logPage = ref(1)
const logTotal = ref(0)

const backupList = ref([])
const loadingBackup = ref(false)
const backing = ref(false)
const restoring = ref('')
const backupPage = ref(1)
const backupPageSize = 5
const pagedBackupList = computed(() => {
  const start = (backupPage.value - 1) * backupPageSize
  return backupList.value.slice(start, start + backupPageSize)
})

// 接口监控
const checkingApi = ref(false)
const monitorStats = ref({})
const apiList = ref([
  { name: '数据总览',   path: '/admin/dashboard',  method: 'GET', status: '待检测', time: null },
  { name: '用户列表',   path: '/admin/users',       method: 'GET', status: '待检测', time: null },
  { name: '商户列表',   path: '/admin/merchants',   method: 'GET', status: '待检测', time: null },
  { name: '骑手列表',   path: '/admin/riders',      method: 'GET', status: '待检测', time: null },
  { name: '订单列表',   path: '/admin/orders',      method: 'GET', status: '待检测', time: null },
  { name: '商品列表',   path: '/admin/products',    method: 'GET', status: '待检测', time: null },
  { name: '系统配置',   path: '/admin/config',      method: 'GET', status: '待检测', time: null },
  { name: '操作日志',   path: '/admin/logs',        method: 'GET', status: '待检测', time: null },
  { name: '备份列表',   path: '/admin/backup/list', method: 'GET', status: '待检测', time: null },
])
const trendMax = computed(() => Math.max(1, ...(monitorStats.value.trend || []).map(d => d.count)))
const moduleMax = computed(() => Math.max(1, ...(monitorStats.value.modules || []).map(m => m.count)))
function trendBarH(count) { return Math.max(4, Math.round((count / trendMax.value) * 60)) }
function moduleBarW(count) { return Math.round((count / moduleMax.value) * 100) }

async function loadConfigs() {
  loadingConfig.value = true
  try {
    const res = await systemAPI.configs()
    configs.value = res?.data || res || []
  } finally { loadingConfig.value = false }
}

async function saveAllConfigs() {
  savingConfig.value = true
  try {
    await Promise.all(configs.value.map(c => systemAPI.updateConfig(c.configKey, c.configValue)))
    ElMessage.success('配置已保存')
  } finally { savingConfig.value = false }
}

function moduleTagType(m) {
  const map = { '用户管理':'','商户管理':'warning','骑手管理':'success','订单管理':'danger','商品管理':'info' }
  return map[m] || ''
}
function actionTagType(a) {
  const map = { CREATE:'success', UPDATE:'warning', DELETE:'danger', AUDIT:'', CANCEL:'danger', LOGIN:'info' }
  return map[a] || ''
}

async function loadLogs(p = logPage.value) {
  loadingLogs.value = true
  try {
    const res = await systemAPI.logs({ page: p, size: 10, keyword: logSearch.value, module: logModule.value, action: logAction.value })
    const data = res?.data || res
    logs.value = data?.records || data || []
    logTotal.value = data?.total || 0
    logPage.value = p
  } catch {
    logs.value = []
  } finally { loadingLogs.value = false }
}

async function loadBackups() {
  loadingBackup.value = true
  try {
    const res = await systemAPI.backupList()
    backupList.value = res?.data || res || []
  } catch {
    backupList.value = []
  } finally { loadingBackup.value = false }
}

async function doBackup() {
  backing.value = true
  try {
    await systemAPI.backup()
    ElMessage.success('备份成功')
    loadBackups()
  } finally { backing.value = false }
}

async function doRestore(filename) {
  await ElMessageBox.confirm(`确认从 ${filename} 恢复数据库？此操作不可撤销！`, '警告', { type: 'warning' })
  restoring.value = filename
  try {
    await systemAPI.restore(filename)
    ElMessage.success('恢复成功')
  } finally { restoring.value = '' }
}

async function refreshMonitor() {
  checkingApi.value = true
  // 获取统计+趋势+模块分布
  try {
    const res = await systemAPI.apiStats()
    monitorStats.value = res?.data || res || {}
  } catch {}
  // 逐个健康检测
  for (const api of apiList.value) {
    api.status = '检测中...'
    api.time = null
    const t0 = Date.now()
    try {
      await request.get(api.path, { params: { page: 1, size: 1 } })
      api.time = Date.now() - t0
      api.status = '正常'
    } catch (e) {
      api.time = Date.now() - t0
      api.status = e?.response?.status === 404 ? '404' : '异常'
    }
  }
  checkingApi.value = false
}

onMounted(() => {
  loadConfigs()
  loadLogs()
  loadBackups()
  refreshMonitor()
})
</script>

<style scoped>
.page {}
.page-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 16px; }
.page-header h2 { font-size: 20px; font-weight: 700; }
.panel { border-radius: 12px; }
.panel-header { display: flex; align-items: center; justify-content: space-between; }
.panel-title { font-size: 15px; font-weight: 600; color: #1C2630; }
.config-item { display: flex; align-items: center; gap: 16px; padding: 12px 0; border-bottom: 1px solid #f5f5f5; }
.config-info { flex: 1; }
.config-name { font-size: 14px; font-weight: 600; color: #333; }
.config-remark { font-size: 12px; color: #999; margin-top: 2px; }
.backup-item { display: flex; align-items: center; gap: 12px; padding: 10px 0; border-bottom: 1px solid #f5f5f5; }
.backup-info { flex: 1; }
.backup-name { font-size: 13px; font-weight: 600; color: #333; word-break: break-all; }
.backup-time { font-size: 12px; color: #999; margin-top: 2px; }
.backup-actions { flex-shrink: 0; }
.pagination { display: flex; justify-content: flex-end; margin-top: 12px; }

/* 接口监控 */
.api-stat-row { display: flex; gap: 8px; margin-bottom: 14px; }
.api-stat-card { flex: 1; background: #f7f9fc; border-radius: 8px; padding: 10px 6px; text-align: center; }
.api-stat-num { font-size: 20px; font-weight: 700; }
.api-stat-label { font-size: 11px; color: #999; margin-top: 3px; }
.trend-section, .module-section { margin-bottom: 14px; }
.trend-title { font-size: 12px; color: #999; margin-bottom: 8px; font-weight: 600; }
.trend-row { display: flex; align-items: flex-end; gap: 4px; height: 68px; }
.trend-bar-wrap { flex: 1; display: flex; flex-direction: column; align-items: center; justify-content: flex-end; gap: 3px; }
.trend-bar { width: 100%; background: linear-gradient(to top, #2e7d32, #66BB6A); border-radius: 3px 3px 0 0; min-height: 4px; transition: height 0.3s; cursor: pointer; }
.trend-bar:hover { background: linear-gradient(to top, #1b5e20, #81C784); }
.trend-label { font-size: 10px; color: #bbb; white-space: nowrap; }
.module-row { display: flex; align-items: center; gap: 8px; margin-bottom: 6px; }
.module-name { font-size: 12px; color: #555; width: 70px; flex-shrink: 0; }
.module-bar-bg { flex: 1; height: 8px; background: #f0f4ff; border-radius: 4px; overflow: hidden; }
.module-bar-fill { height: 100%; background: linear-gradient(90deg, #409EFF, #1565C0); border-radius: 4px; }
.module-count { font-size: 12px; color: #333; width: 24px; text-align: right; flex-shrink: 0; }
.api-item { display: flex; align-items: center; justify-content: space-between; padding: 7px 0; border-bottom: 1px solid #f5f5f5; }
.api-item-left { display: flex; align-items: center; gap: 8px; flex: 1; min-width: 0; }
.api-name { font-size: 13px; font-weight: 600; color: #333; white-space: nowrap; }
.api-path { font-size: 11px; color: #aaa; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.api-item-right { display: flex; align-items: center; gap: 8px; flex-shrink: 0; }
.api-time { font-size: 12px; color: #67C23A; font-weight: 600; min-width: 46px; text-align: right; }
</style>

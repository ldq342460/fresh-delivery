<template>
	<view class="product-manage">
	<!-- 顶部操作栏 -->
	<view class="top-bar">
		<view class="search-box">
			<text class="search-icon">🔍</text>
			<input v-model="keyword" class="search-input" placeholder="搜索商品名称" @input="filterProducts" />
		</view>
		<view class="toolbar-btns">
			<view class="tool-btn" @click="openImport">📥</view>
			<view class="tool-btn" @click="exportProducts">📤</view>
			<view class="add-btn" @click="showAddDialog"><text>+ 新增</text></view>
		</view>
	</view>

		<!-- 状态筛选 -->
		<view class="filter-bar">
			<view :class="['filter-item', filterStatus === -1 ? 'active' : '']" @click="filterStatus = -1">全部</view>
			<view :class="['filter-item', filterStatus === 1 ? 'active' : '']" @click="filterStatus = 1">已上架</view>
			<view :class="['filter-item', filterStatus === 0 ? 'active' : '']" @click="filterStatus = 0">已下架</view>
			<view :class="['filter-item', filterStatus === 2 ? 'active' : '']" @click="filterStatus = 2">库存预警</view>
			<view :class="['filter-item filter-item-expire', filterStatus === 3 ? 'active' : '']" @click="filterStatus = 3">临期预警</view>
		</view>

		<!-- 商品列表 -->
		<scroll-view scroll-y style="flex:1;height:0;"  enable-flex>
			<empty-state v-if="displayList.length === 0"
				icon="📦" title="暂无商品" sub="点击右下角「+」新增商品"
				btn-text="新增商品" @action="showAddDialog" />

			<view class="product-card" v-for="(item, i) in displayList" :key="i">
				<view class="product-img-box" :style="'background:' + (item.bgColor || '#f5f5f5')">
				<smart-image
					v-if="getImgUrl(item.image) && !item._imgError"
					:src="getImgUrl(item.image)"
					mode="aspectFill"
					:customStyle="'width:136rpx;height:136rpx;display:block;'"
					@error="onImgError(item)"
				/>
					<text v-else class="product-emoji">{{ item.emoji || '🛒' }}</text>
				</view>
			<view class="product-info">
			<view class="info-top">
					<text class="product-name">{{ item.name }}</text>
					<view :class="['status-tag', item.status === 1 ? 'on-sale' : 'off-sale']">
						<text>{{ item.status === 1 ? '已上架' : '已下架' }}</text>
					</view>
				</view>
				<!-- 临期预警标签 -->
				<view class="expire-bar" v-if="getRemainDays(item) !== null">
					<view :class="['expire-badge', getRemainDays(item) <= 0 ? 'expire-over' : getRemainDays(item) <= 3 ? 'expire-warn' : getRemainDays(item) <= 7 ? 'expire-near' : 'expire-ok']">
						<text v-if="getRemainDays(item) > 0">距到期 {{ getRemainDays(item) }} 天</text>
						<text v-else>已超过保质期</text>
					</view>
				</view>
				<view class="cat-badge" v-if="getCategoryName(item.categoryId)">
					<text class="cat-badge-text">{{ getCategoryName(item.categoryId) }}</text>
				</view>
					<text class="product-spec">{{ item.spec }}</text>
					<view class="info-bottom">
						<view class="price-box">
							<text class="price">¥{{ item.price }}</text>
							<text class="original-price" v-if="item.originalPrice">¥{{ item.originalPrice }}</text>
						</view>
						<view class="stock-box" :class="{warning: item.stock <= item.lowStock}">
							<text>库存: {{ item.stock }}{{ item.unit }}</text>
						</view>
					</view>
					<text class="sales-text">总销售额 {{ item.sales }}{{ item.unit }}</text>
				</view>

			<!-- 操作按钮 -->
			<view class="product-actions">
				<view class="action-icon" @click="editStock(item)">
					<text>📊</text>
					<text class="action-text">调库存</text>
				</view>
				<view class="action-icon" @click="viewInventoryLogs(item)">
					<text>📋</text>
					<text class="action-text">变动记录</text>
				</view>
			<view class="action-icon" v-if="getRemainDays(item) !== null && getRemainDays(item) <= 7" @click="quickDiscount(item)">
				<text>🏷️</text>
				<text class="action-text expire-action">打折促销</text>
			</view>
			<view class="action-icon" @click="toggleStatus(item)">
				<text>{{ item.status === 1 ? '🔽' : '🔼' }}</text>
				<text :class="['action-text', getRemainDays(item) !== null && getRemainDays(item) <= 3 && item.status === 1 ? 'expire-action' : '']">
					{{ item.status === 1 ? '下架' : '上架' }}
				</text>
			</view>
				<view class="action-icon" @click="editProduct(item)">
					<text>✏️</text>
					<text class="action-text">编辑</text>
				</view>
			</view>
			</view>
		</scroll-view>

		<!-- 新增/编辑弹窗 -->
	<view class="dialog-mask" v-if="showDialog" @click="showDialog = false">
		<view class="dialog" @click.stop>
				<text class="dialog-title">{{ editMode ? '编辑商品' : '新增商品' }}</text>

				<!-- 商品图片上传 -->
				<view class="form-item">
					<text class="form-label">商品图片</text>
			<view class="img-upload-area" @click="chooseImage">
				<image v-if="form.localImg" :src="form.localImg" mode="aspectFit" style="width:100%;height:200rpx;border-radius:12rpx;display:block;" />
					<view v-else class="upload-placeholder">
						<text class="upload-icon">📷</text>
							<text class="upload-tip">点击上传图片</text>
						</view>
					</view>
				</view>
			<!-- 分类选择 -->
			<view class="form-item">
				<text class="form-label">商品分类 <text class="form-required">*</text></text>
				<scroll-view scroll-x class="cat-scroll">
				<view class="cat-chips">
					<view
						:class="['cat-chip', !form.categoryId ? 'cat-chip-active' : '']"
						@click="selectCategory(null)"
					><text>未分类</text></view>
					<view
						v-for="c in categories" :key="c.id"
						:class="['cat-chip', form.categoryId === c.id ? 'cat-chip-active' : '']"
						@click="selectCategory(c.id)"
					><text>{{ c.icon || '' }}{{ c.name }}</text></view>
				</view>
				</scroll-view>
			</view>

			<view class="form-item">
				<text class="form-label">商品名称</text>
				<input class="form-input" v-model="form.name" placeholder="请输入商品名称" />
			</view>
			<view class="form-item">
				<text class="form-label">商品描述</text>
				<input class="form-input" v-model="form.spec" placeholder="简单描述，如：500g/份，新鲜直达" />
			</view>
			<view class="form-item">
				<view class="ai-label-row">
					<text class="ai-label-text">商品详情</text>
					<view :class="['ai-gen-btn', aiDescLoading ? 'ai-gen-loading' : '']" @click="aiGenerateDesc">
						<text>{{ aiDescLoading ? '生成中...' : '✨ AI生成' }}</text>
					</view>
				</view>
				<textarea class="form-textarea" v-model="form.detail" placeholder="详细介绍商品特点、产地、食用方法等（选填）" maxlength="500" />
			</view>
			<view class="form-item">
				<text class="form-label">规格</text>
				<input class="form-input" v-model="form.spec" placeholder="如：500g/份" />
				</view>
				<view class="form-row">
					<view class="form-item half">
						<text class="form-label">售价(元)</text>
						<input class="form-input" type="digit" v-model="form.price" placeholder="0.00" />
					</view>
					<view class="form-item half">
						<text class="form-label">库存</text>
						<input class="form-input" type="number" v-model="form.stock" placeholder="0" />
					</view>
				</view>
			<view class="form-row">
				<view class="form-item half">
					<text class="form-label">单位</text>
					<input class="form-input" v-model="form.unit" placeholder="如：斤、份、袋" />
				</view>
				<view class="form-item half">
					<text class="form-label">预警库存</text>
					<input class="form-input" type="number" v-model="form.lowStock" placeholder="10" />
				</view>
			</view>
		<view class="form-row">
			<view class="form-item half">
				<text class="form-label">保质期（天）</text>
				<input class="form-input" type="number" v-model="form.shelfLife" placeholder="如：3、7、14" />
			</view>
			<view class="form-item half">
				<text class="form-label">入库日期</text>
				<input class="form-input" v-model="form.stockDate" placeholder="如：2026-05-30" />
			</view>
		</view>
		<!-- 上架时段 -->
		<view class="form-item">
			<text class="form-label">每日上架时段 <text class="form-hint-inline">（不填则全天上架）</text></text>
			<view class="time-range-row">
				<input class="form-input time-input" v-model="form.saleStartTime" placeholder="如 08:00" />
				<text class="time-sep">至</text>
				<input class="form-input time-input" v-model="form.saleEndTime" placeholder="如 20:00" />
			</view>
			<text class="form-hint">设置后，商品仅在该时段对用户可见可购买</text>
		</view>

		<view class="dialog-btns">
					<view class="dialog-btn cancel" @click="showDialog = false">取消</view>
					<view class="dialog-btn confirm" @click="saveProduct">保存</view>
				</view>
			</view>
		</view>

	<!-- 调库存弹窗 -->
	<view class="dialog-mask" v-if="showStockDialog" @click="showStockDialog = false">
		<view class="dialog" @click.stop>
			<text class="dialog-title">调整库存 - {{ stockItem.name }}</text>
			<text class="current-stock">当前库存：{{ stockItem.stock }} {{ stockItem.unit }}</text>
			<view class="form-item">
				<text class="form-label">新库存数量</text>
				<input class="form-input" type="number" v-model="newStock" placeholder="请输入新库存数量" />
			</view>
			<view class="form-item">
				<text class="form-label">备注原因</text>
				<input class="form-input" v-model="stockRemark" placeholder="如：盘点调整" />
			</view>
			<view class="form-item">
				<text class="form-label">入库日期</text>
				<text class="form-hint">增加库存时建议更新入库日期，系统将重新计算新鲜度</text>
				<input class="form-input" v-model="newStockDate" placeholder="如：2026-05-30（留空则不更新）" />
			</view>
			<view class="dialog-btns">
				<view class="dialog-btn cancel" @click="showStockDialog = false">取消</view>
				<view class="dialog-btn confirm" @click="confirmStock">确认调整</view>
			</view>
		</view>
	</view>
	<!-- 导入弹窗 -->
	<view class="dialog-mask" v-if="showImportDialog" @click.self="showImportDialog = false">
		<view class="dialog import-dialog" @click.stop>
			<text class="dialog-title">📥 批量导入商品</text>
			<!-- 格式切换 Tab -->
			<view class="import-tabs">
				<view :class="['import-tab', importMode==='excel'?'active':'']" @click="importMode='excel'">Excel（推荐）</view>
				<view :class="['import-tab', importMode==='csv'?'active':'']" @click="importMode='csv'">CSV</view>
				<view :class="['import-tab', importMode==='json'?'active':'']" @click="importMode='json'">JSON</view>
			</view>

			<!-- Excel 模式 -->
			<view v-if="importMode==='excel'" class="excel-import-area">
				<text class="import-tip">支持 .xlsx / .xls 文件，列名须包含：商品名称、售价</text>
				<view class="excel-tpl-row">
					<text class="import-tip-sub">列顺序：商品名称、分类ID、售价、原价、库存、单位、规格、热销(0/1)、新品(0/1)、低库存预警</text>
				</view>
				<view class="excel-choose-btn" @click="chooseExcelFile">
					<text class="excel-choose-ico">📂</text>
					<text class="excel-choose-txt">{{ excelFileName || '点击选择 Excel 文件' }}</text>
				</view>
				<text v-if="excelFileName" class="excel-chosen-name">已选：{{ excelFileName }}</text>
			</view>

			<!-- CSV 模式 -->
			<view v-if="importMode==='csv'">
				<text class="import-tip">每行一个商品，字段用英文逗号分隔：</text>
				<scroll-view scroll-y class="tpl-box">
					<text class="tpl-code">{{ csvTemplate }}</text>
				</scroll-view>
				<textarea class="import-textarea" v-model="importJson" placeholder="在此粘贴 CSV 数据（含或不含表头均可）..." :auto-height="false" />
			</view>
			<!-- JSON 模式 -->
			<view v-if="importMode==='json'">
				<text class="import-tip">粘贴 JSON 数组，格式参考：</text>
				<scroll-view scroll-y class="tpl-box">
					<text class="tpl-code">{{ importTemplate }}</text>
				</scroll-view>
				<textarea class="import-textarea" v-model="importJson" placeholder="在此粘贴商品 JSON 数据..." :auto-height="false" />
			</view>
			<view class="dialog-row">
				<view class="dialog-btn cancel" @click="showImportDialog = false">取消</view>
				<view class="dialog-btn confirm" @click="doImport">{{ importLoading ? '导入中...' : '开始导入' }}</view>
			</view>
		</view>
	</view>

	<!-- 导出弹窗 -->
	<view class="dialog-mask" v-if="showExportDialog" @click.self="showExportDialog = false">
		<view class="dialog import-dialog" @click.stop>
			<text class="dialog-title">📤 导出商品数据</text>
			<!-- 导出方式选择 -->
			<view class="export-btns-row">
				<view class="export-opt-btn export-excel-btn" @click="downloadExcel">
					<text>📊 下载 Excel</text>
				</view>
				<view class="export-opt-btn export-csv-btn" @click="exportCsvMode = true">
					<text>📋 查看 CSV</text>
				</view>
			</view>
			<view v-if="exportCsvMode">
				<text class="import-tip" style="margin-top:12rpx">CSV 数据（可复制保存）：</text>
				<scroll-view scroll-y class="export-box">
					<text class="tpl-code">{{ exportCsvText }}</text>
				</scroll-view>
			</view>
			<view class="dialog-row">
				<view class="dialog-btn cancel" @click="showExportDialog=false;exportCsvMode=false">关闭</view>
				<view class="dialog-btn confirm" v-if="exportCsvMode" @click="copyCsv">复制 CSV</view>
			</view>
		</view>
	</view>

	<!-- 库存变动记录弹窗 -->
	<view class="dialog-mask" v-if="showLogsDialog" @click.self="showLogsDialog = false">
		<view class="dialog logs-dialog" @click.stop>
			<text class="dialog-title">📋 库存变动记录</text>
			<text class="logs-product-name">{{ logsProductName }}</text>
			<view v-if="logsLoading" class="logs-loading"><text>加载中...</text></view>
			<scroll-view v-else scroll-y class="logs-scroll">
				<view v-if="logsList.length === 0" class="logs-empty"><text>暂无变动记录</text></view>
				<view v-for="(log, i) in logsList" :key="i" class="log-item">
					<view class="log-left">
						<view :class="['log-change', log.change > 0 ? 'log-increase' : 'log-decrease']">
							<text>{{ log.change > 0 ? '+' : '' }}{{ log.change }}</text>
						</view>
						<view class="log-qty">
							<text class="log-qty-text">{{ log.beforeQty }} → {{ log.afterQty }}</text>
						</view>
					</view>
					<view class="log-right">
						<view class="log-meta-row">
							<view :class="['log-type-tag', 'log-type-' + (log.type || '').toLowerCase()]">
								<text>{{ typeNameMap[log.type] || log.type }}</text>
							</view>
							<text class="log-operator" v-if="log.operator">{{ log.operator }}</text>
						</view>
						<text class="log-remark" v-if="log.remark">{{ log.remark }}</text>
						<text class="log-time">{{ log.createdAt }}</text>
					</view>
				</view>
			</scroll-view>
			<view class="dialog-btns">
				<view class="dialog-btn confirm" @click="showLogsDialog = false">关闭</view>
			</view>
		</view>
	</view>

	</view>
</template>

<script>
	import { loadImage } from '@/utils/imageLoader.js'
	import { BASE_URL, get as apiGet, post as apiPost } from '@/utils/api.js'
	export default {
		data() {
			return {
				listHeight: 0,
				keyword: '',
				filterStatus: -1,
				showDialog: false,
				showStockDialog: false,
			showImportDialog: false,
			showExportDialog: false,
			showLogsDialog: false,
			logsLoading: false,
			logsProductName: '',
			logsList: [],
			aiDescLoading: false,
			importJson: '',
			importMode: 'excel',
			importLoading: false,
			excelFileName: '',
			excelFilePath: '',
			exportCsvText: '',
			exportCsvMode: false,
			editMode: false,
			stockItem: {},
			newStock: '',
			stockRemark: '',
			newStockDate: '',
			loading: false,
		form: { name: '', spec: '', price: '', originalPrice: '', stock: '', unit: '份', lowStock: 10, image: '', categoryId: '', shelfLife: '', stockDate: '', saleStartTime: '', saleEndTime: '' },
		products: [],
		categories: [],
		typeNameMap: { ORDER: '订单扣减', MANUAL: '手动调整', REFUND: '退款回滚', IMPORT: '导入初始化' }
		}
		},
		computed: {
			displayList() {
				let list = this.products
				if (this.keyword) list = list.filter(p => p.name.includes(this.keyword))
				if (this.filterStatus === 0) list = list.filter(p => p.status === 0)
				else if (this.filterStatus === 1) list = list.filter(p => p.status === 1)
			else if (this.filterStatus === 2) list = list.filter(p => p.stock <= (p.lowStock || 10))
			else if (this.filterStatus === 3) list = list.filter(p => {
				const d = this.getRemainDays(p)
				return d !== null && d <= 3
			})
			return list
			},
		importTemplate() {
			return JSON.stringify([{
				name: '示例商品', spec: '500g', unit: '份',
				price: 9.9, originalPrice: 12.0, stock: 100, lowStock: 10,
				categoryId: 1, image: '', description: '商品描述'
			}], null, 2)
		},
		csvTemplate() {
			return '商品名称,规格,售价,库存,单位,预警库存\n新鲜蔬菜,500g/份,3.8,99,份,10\n有机西兰花,1个,8.9,80,个,5'
		}
	},
	onLoad() {
	},
		onShow() {
			this.loadProducts()
			this.loadCategories()
		},
		methods: {
		getImgUrl(path) {
			return this.$api.getImageUrl(path)
		},
	getCategoryName(catId) {
		if (!catId) return ''
		const cat = this.categories.find(c => c.id == catId)
		return cat ? (cat.icon || '') + cat.name : ''
	},
	selectCategory(id) {
		this.$set(this.form, 'categoryId', id || null)
	},
		onImgError(item) {
			this.$set(item, '_imgError', true)
		},
	openImport() {
			this.importJson = ''
			this.importMode = 'excel'
			this.excelFileName = ''
			this.excelFilePath = ''
			this.showImportDialog = true
		},
		// 选择 Excel 文件（微信小程序仅支持 chooseMessageFile）
		chooseExcelFile() {
			uni.chooseMessageFile({
				count: 1,
				type: 'file',
				extension: ['.xlsx', '.xls'],
				success: (res) => {
					const f = res.tempFiles[0]
					this.excelFileName = f.name
					this.excelFilePath = f.path
				},
				fail: (err) => {
					// 模拟器/H5 不支持 chooseMessageFile，提示用户
					uni.showModal({
						title: '提示',
						content: '请在手机端操作：将 Excel 文件发送到微信，再从聊天记录选取',
						showCancel: false
					})
				}
			})
		},
		// 导出 Excel（Base64 方式，走普通请求，无域名白名单限制）
		async downloadExcel() {
			uni.showLoading({ title: '生成中...' })
			try {
				const data = await apiGet('/api/merchant/products/export-excel-base64')
				if (!data?.base64) throw new Error('返回数据异常')

				// 将 base64 写入本地临时文件
				const fs = uni.getFileSystemManager()
				const filePath = `${wx.env.USER_DATA_PATH}/商品列表.xlsx`
				fs.writeFileSync(filePath, data.base64, 'base64')

				uni.hideLoading()
				uni.openDocument({
					filePath,
					showMenu: true,
					fileType: 'xlsx',
					success: () => uni.showToast({ title: '文件已打开', icon: 'success' }),
					fail: () => uni.showModal({
						title: '文件已保存',
						content: `文件路径：${filePath}\n可在微信文件助手查看`,
						showCancel: false
					})
				})
			} catch (e) {
				uni.hideLoading()
				uni.showToast({ title: '导出失败：' + (e.message || '未知错误'), icon: 'none' })
			}
		},
		async doImport() {
			// ── Excel 上传导入 ──────────────────────────────────────────
			if (this.importMode === 'excel') {
				if (!this.excelFilePath) return uni.showToast({ title: '请先选择 Excel 文件', icon: 'none' })
				this.importLoading = true
				const token = uni.getStorageSync('token')
				uni.uploadFile({
					url: BASE_URL + '/api/merchant/products/import-excel',
					filePath: this.excelFilePath,
					name: 'file',
					header: { Authorization: 'Bearer ' + token },
					success: (res) => {
						try {
							const data = JSON.parse(res.data)
							const r = data.data || data
							uni.showModal({
								title: '导入结果',
								content: `成功 ${r.success} 条，失败 ${r.failed} 条${r.errors?.length ? '\n' + r.errors.slice(0,3).join('\n') : ''}`,
								showCancel: false
							})
							if (r.success > 0) { this.showImportDialog = false; this.loadProducts() }
						} catch { uni.showToast({ title: '解析响应失败', icon: 'none' }) }
					},
					fail: () => uni.showToast({ title: '上传失败', icon: 'none' }),
					complete: () => { this.importLoading = false }
				})
				return
			}
			// ── CSV / JSON 导入 ─────────────────────────────────────────
			let rows
			const text = (this.importJson || '').trim()
			if (!text) return uni.showToast({ title: '请先粘贴数据', icon: 'none' })

			if (this.importMode === 'csv') {
				// 解析 CSV：每行一个商品，字段顺序：名称,规格,售价,库存,单位,预警库存
				const lines = text.split('\n').map(l => l.trim()).filter(l => l)
				rows = []
				for (const line of lines) {
					// 跳过表头行
					if (line.startsWith('商品名称') || line.startsWith('name')) continue
					const cols = line.split(',').map(c => c.trim())
					if (cols.length < 3) continue
					rows.push({
						name:        cols[0] || '',
						spec:        cols[1] || '',
						price:       parseFloat(cols[2]) || 0,
						stock:       parseInt(cols[3]) || 0,
						unit:        cols[4] || '份',
						lowStock:    parseInt(cols[5]) || 10
					})
				}
				if (rows.length === 0) return uni.showToast({ title: 'CSV 格式有误，至少需要：名称,规格,售价', icon: 'none' })
			} else {
				try {
					rows = JSON.parse(text)
					if (!Array.isArray(rows) || rows.length === 0) throw new Error()
				} catch (e) {
					return uni.showToast({ title: '请输入合法的 JSON 数组', icon: 'none' })
				}
			}

			this.importLoading = true
			try {
				const res = await this.$api.merchantAPI.importProducts(rows)
				uni.showToast({ title: `成功导入 ${res.count || rows.length} 件商品`, icon: 'success' })
				this.showImportDialog = false
				this.importJson = ''
				this.loadProducts()
			} catch (e) {
				uni.showToast({ title: '导入失败，请检查数据格式', icon: 'none' })
			} finally {
				this.importLoading = false
			}
		},
			async exportProducts() {
				try {
					uni.showLoading({ title: '导出中...' })
					const csv = await this.$api.merchantAPI.exportProducts()
					this.exportCsvText = typeof csv === 'string' ? csv : JSON.stringify(csv)
					this.showExportDialog = true
				} catch (e) {
					uni.showToast({ title: '导出失败', icon: 'none' })
				} finally {
					uni.hideLoading()
				}
			},
			copyCsv() {
				uni.setClipboardData({
					data: this.exportCsvText,
					success: () => uni.showToast({ title: '已复制到剪贴板', icon: 'success' })
				})
			},
		async loadCategories() {
			try {
				const res = await this.$api.categoryAPI.list()
				this.categories = Array.isArray(res) ? res : (res.records || res.list || [])
			} catch (e) {}
		},
		async loadProducts() {
			try {
				const res = await this.$api.merchantAPI.productList({ page: 1, size: 100 })
				this.products = (res.records || []).map(p => ({
					...p,
					price: p.price,
					originalPrice: p.originalPrice,
					lowStock: p.lowStock || 10,
					image: p.image || '',
					_imgError: false
				}))
				} catch (e) {
					console.error('加载商品失败', e)
				}
			},
			filterProducts() {},
			async toggleStatus(item) {
				const newStatus = item.status === 1 ? 0 : 1
				try {
					await this.$api.merchantAPI.toggleProduct(item.id, { status: newStatus })
					item.status = newStatus
					uni.showToast({ title: newStatus === 1 ? '已上架' : '已下架', icon: 'success' })
				} catch (e) {}
			},
		editProduct(item) {
		this.editMode = true
		this.form = {
			id: item.id,
			name: item.name,
			spec: item.spec || '',
			detail: item.detail || '',
			price: String(item.price),
			originalPrice: item.originalPrice ? String(item.originalPrice) : '',
			stock: String(item.stock),
			unit: item.unit || '份',
			lowStock: item.lowStock || 10,
			image: item.image || '',
			localImg: '',
			categoryId: item.categoryId || null,
		shelfLife: item.shelfLife ? String(item.shelfLife) : '',
		stockDate: item.stockDate || '',
		saleStartTime: item.saleStartTime || '',
		saleEndTime: item.saleEndTime || ''
	}
	this.showDialog = true
	// 预加载编辑时的封面图
		if (item.image) {
			const url = this.$api.getImageUrl(item.image)
			if (url) loadImage(url).then(p => { if (p) this.form.localImg = p }).catch(() => {})
		}
	},
	showAddDialog() {
		this.editMode = false
		const today = new Date().toISOString().slice(0, 10)
		this.form = { name: '', spec: '', detail: '', price: '', originalPrice: '', stock: '', unit: '份', lowStock: 10, image: '', localImg: '', categoryId: null, shelfLife: '', stockDate: today, saleStartTime: '', saleEndTime: '' }
		this.showDialog = true
	},
			chooseImage() {
				uni.chooseImage({
					count: 1, sizeType: ['compressed'], sourceType: ['album', 'camera'],
					success: async (res) => {
						uni.showLoading({ title: '上传中...' })
						try {
					const url = await this.$api.uploadImage(res.tempFilePaths[0])
					this.form.image = url
					// 上传后直接用本地临时路径显示，无需再下载
					this.form.localImg = res.tempFilePaths[0]
					uni.showToast({ title: '上传成功', icon: 'success' })
					} catch (e) {
						console.error('[chooseImage] upload error:', e)
						uni.showToast({ title: e.message || '上传失败', icon: 'none', duration: 3000 })
						} finally { uni.hideLoading() }
					}
				})
			},
			async aiGenerateDesc() {
			if (!this.form.name) return uni.showToast({ title: '请先填写商品名称', icon: 'none' })
			if (this.aiDescLoading) return
			this.aiDescLoading = true
			try {
				const desc = await apiPost('/api/ai/generate-description', {
					name: this.form.name,
					spec: this.form.spec || '',
					unit: this.form.unit || ''
				})
				this.form.detail = desc
				uni.showToast({ title: '生成成功', icon: 'success' })
			} catch (e) {
				uni.showToast({ title: 'AI生成失败，请稍后重试', icon: 'none' })
			} finally {
				this.aiDescLoading = false
			}
		},
		async saveProduct() {
				if (!this.form.name) return uni.showToast({ title: '请输入商品名称', icon: 'none' })
				if (!this.form.price) return uni.showToast({ title: '请输入售价', icon: 'none' })
				if (!this.form.stock) return uni.showToast({ title: '请输入库存', icon: 'none' })
				this.loading = true
				try {
				const data = {
				name: this.form.name,
				spec: this.form.spec,
				detail: this.form.detail || '',
				price: parseFloat(this.form.price),
				originalPrice: this.form.originalPrice ? parseFloat(this.form.originalPrice) : null,
				stock: parseInt(this.form.stock),
				unit: this.form.unit,
				lowStock: parseInt(this.form.lowStock) || 10,
				image: this.form.image,
				categoryId: this.form.categoryId || null,
			shelfLife: this.form.shelfLife ? parseInt(this.form.shelfLife) : null,
			stockDate: this.form.stockDate || null,
			saleStartTime: this._normalizeTime(this.form.saleStartTime),
			saleEndTime: this._normalizeTime(this.form.saleEndTime),
			status: 1
			}
					if (this.editMode) {
						await this.$api.merchantAPI.updateProduct(this.form.id, data)
						uni.showToast({ title: '保存成功', icon: 'success' })
					} else {
						await this.$api.merchantAPI.addProduct(data)
						uni.showToast({ title: '添加成功', icon: 'success' })
					}
					this.showDialog = false
					this.loadProducts()
				} catch (e) {} finally { this.loading = false }
			},
		async viewInventoryLogs(item) {
			this.logsProductName = item.name
			this.logsList = []
			this.logsLoading = true
			this.showLogsDialog = true
			try {
				const res = await apiGet('/api/merchant/products/' + item.id + '/inventory-logs')
				this.logsList = Array.isArray(res) ? res : (res.records || res.list || res.data || [])
			} catch (e) {
				uni.showToast({ title: '加载失败', icon: 'none' })
			} finally {
				this.logsLoading = false
			}
		},
	editStock(item) {
		this.stockItem = item
		this.newStock = String(item.stock)
		this.stockRemark = ''
		this.newStockDate = ''
		this.showStockDialog = true
	},
	async confirmStock() {
		const val = parseInt(this.newStock)
		if (isNaN(val) || val < 0) return uni.showToast({ title: '请输入有效库存', icon: 'none' })
		const isIncreasing = val > this.stockItem.stock
		// 增加库存时自动更新入库日期为今天（若未手动填写）
		let stockDate = this.newStockDate || null
		if (isIncreasing && !stockDate) {
			stockDate = new Date().toISOString().slice(0, 10)
		}
		try {
			await this.$api.merchantAPI.adjustStock(this.stockItem.id, {
				stock: val,
				remark: this.stockRemark || '手动调整',
				stockDate: stockDate
			})
			this.stockItem.stock = val
			if (stockDate) this.stockItem.stockDate = stockDate
			this.showStockDialog = false
			uni.showToast({ title: '库存已更新', icon: 'success' })
		} catch (e) {}
	},
	// 规范化时间为 HH:mm:ss，兼容 8:00、8:00:00、08:00 等各种输入
	_normalizeTime(t) {
		if (!t || !t.trim()) return null
		const parts = t.trim().split(':')
		const h = String(parseInt(parts[0] || 0)).padStart(2, '0')
		const m = String(parseInt(parts[1] || 0)).padStart(2, '0')
		const s = String(parseInt(parts[2] || 0)).padStart(2, '0')
		return `${h}:${m}:${s}`
	},
	getRemainDays(item) {
		if (!item.shelfLife || !item.stockDate) return null
		const stock = new Date(item.stockDate.replace(/-/g, '/'))
		const expire = new Date(stock.getTime() + item.shelfLife * 24 * 60 * 60 * 1000)
		const now = new Date()
		return Math.ceil((expire - now) / (24 * 60 * 60 * 1000))
	},
	quickDiscount(item) {
		uni.showModal({
			title: '临期商品打折',
			content: `当前售价 ¥${item.price}，请输入新售价进行促销`,
			editable: true,
			placeholderText: '请输入新售价',
			success: async (res) => {
				if (!res.confirm) return
				const newPrice = parseFloat(res.content)
				if (isNaN(newPrice) || newPrice <= 0) return uni.showToast({ title: '价格无效', icon: 'none' })
				try {
					await this.$api.merchantAPI.updateProduct(item.id, { price: newPrice })
					item.price = newPrice
					uni.showToast({ title: '打折成功，新售价 ¥' + newPrice, icon: 'success' })
				} catch (e) {
					uni.showToast({ title: '操作失败', icon: 'none' })
				}
			}
		})
	}
	}
	}
</script>

<style scoped>
.product-manage { background: #f4f6f9; height: 100vh; display: flex; flex-direction: column; }

.top-bar {
	background: #fff;
	padding: 20rpx 24rpx;
	display: flex;
	gap: 16rpx;
	align-items: center;
	box-shadow: 0 1rpx 8rpx rgba(0,0,0,0.05);
}

.search-box {
	flex: 1;
	background: #f5f7fa;
	border-radius: 40rpx;
	padding: 16rpx 28rpx;
	display: flex;
	align-items: center;
	gap: 12rpx;
	border: 1rpx solid #ececec;
}

.search-icon { font-size: 28rpx; }

.search-input { flex: 1; font-size: 26rpx; background: transparent; color: #333; }

.toolbar-btns { display: flex; align-items: center; gap: 12rpx; flex-shrink: 0; }

.tool-btn {
	width: 68rpx; height: 68rpx; border-radius: 34rpx;
	background: #f5f7fa; border: 1rpx solid #ececec;
	display: flex; align-items: center; justify-content: center;
	font-size: 30rpx;
}

.add-btn {
	background: linear-gradient(135deg, #FF6B35, #e85a25);
	color: #fff;
	padding: 16rpx 32rpx;
	border-radius: 40rpx;
	font-size: 26rpx;
	font-weight: 700;
	box-shadow: 0 4rpx 14rpx rgba(255,107,53,0.35);
}

.import-dialog { max-height: 88vh; display: flex; flex-direction: column; overflow: hidden; }

.import-tabs { display: flex; border-radius: 16rpx; overflow: hidden; background: #f0f0f0; margin-bottom: 20rpx; }
.import-tab { flex: 1; text-align: center; padding: 14rpx 0; font-size: 24rpx; color: #888; }
.import-tab.active { background: #ff6b35; color: #fff; font-weight: 600; }

.import-tip { font-size: 24rpx; color: #888; display: block; margin-bottom: 8rpx; }
.import-tip-sub { font-size: 21rpx; color: #aaa; display: block; margin-bottom: 16rpx; line-height: 1.6; }

/* Excel 导入区 */
.excel-import-area { padding: 4rpx 0; }
.excel-tpl-row { background: #f8f9fb; border-radius: 12rpx; padding: 12rpx 16rpx; margin-bottom: 20rpx; }
.excel-choose-btn { display: flex; align-items: center; gap: 16rpx; border: 2rpx dashed #ff6b35; border-radius: 16rpx; padding: 28rpx 24rpx; justify-content: center; margin-bottom: 12rpx; }
.excel-choose-ico { font-size: 40rpx; }
.excel-choose-txt { font-size: 28rpx; color: #ff6b35; font-weight: 600; }
.excel-chosen-name { font-size: 22rpx; color: #27AE60; display: block; text-align: center; }

/* 导出选项按钮行 */
.export-btns-row { display: flex; gap: 16rpx; margin-bottom: 16rpx; }
.export-opt-btn { flex: 1; text-align: center; padding: 22rpx 0; border-radius: 16rpx; font-size: 28rpx; font-weight: 600; }
.export-excel-btn { background: linear-gradient(120deg, #27AE60, #1e8449); color: #fff; }
.export-csv-btn { background: #f0f4ff; color: #2980B9; }

.tpl-box {
	background: #f5f7fa; border-radius: 14rpx;
	padding: 16rpx 20rpx; max-height: 200rpx; margin-bottom: 20rpx;
}
.tpl-code { font-size: 20rpx; color: #666; line-height: 1.7; white-space: pre-wrap; font-family: monospace; }

.import-textarea {
	width: 100%; height: 200rpx; background: #f7f8fa;
	border-radius: 14rpx; padding: 16rpx 24rpx;
	font-size: 26rpx; color: #222; box-sizing: border-box;
	border: 1rpx solid #ececec; margin-bottom: 20rpx; line-height: 1.6;
}

.export-box {
	background: #f5f7fa; border-radius: 14rpx;
	padding: 16rpx 20rpx; height: 400rpx; margin-bottom: 24rpx;
}

.dialog-row { display: flex; gap: 20rpx; margin-top: 8rpx; }

.filter-bar {
	background: #fff;
	display: flex;
	padding: 0 20rpx;
	margin-top: 1rpx;
	border-bottom: 1rpx solid #f0f0f0;
}

.filter-item {
	padding: 22rpx 20rpx;
	font-size: 26rpx;
	color: #aaa;
	position: relative;
}

.filter-item.active {
	color: #FF6B35; font-weight: 700;
}
.filter-item.active::after {
	content: ''; position: absolute; bottom: 0; left: 50%; transform: translateX(-50%);
	width: 36rpx; height: 5rpx; background: #FF6B35; border-radius: 3rpx;
}

.empty-box { display: flex; flex-direction: column; align-items: center; padding-top: 200rpx; gap: 16rpx; }
.empty-icon { font-size: 100rpx; opacity: 0.3; }
.empty-text { font-size: 28rpx; color: #ccc; }

.product-card {
	background: #fff;
	margin: 20rpx 24rpx 0;
	border-radius: 20rpx;
	padding: 24rpx;
	display: flex;
	gap: 20rpx;
	box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.04);
}

.product-img-box {
	width: 136rpx;
	height: 136rpx;
	border-radius: 16rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	flex-shrink: 0;
	overflow: hidden;
}

.product-emoji { font-size: 68rpx; }
.product-img { width: 136rpx; height: 136rpx; border-radius: 16rpx; }

.product-info { flex: 1; display: flex; flex-direction: column; gap: 8rpx; }

.info-top { display: flex; justify-content: space-between; align-items: flex-start; }
.product-name { font-size: 30rpx; font-weight: 700; color: #1a1a1a; flex: 1; }

.status-tag { font-size: 20rpx; padding: 5rpx 16rpx; border-radius: 20rpx; font-weight: 600; }
.on-sale { color: #4CAF50; background: #edfaf0; }
.off-sale { color: #aaa; background: #f5f5f5; }

.product-spec { font-size: 24rpx; color: #bbb; }

.info-bottom { display: flex; justify-content: space-between; align-items: center; }

.price-box { display: flex; align-items: baseline; gap: 8rpx; }
.price { font-size: 32rpx; font-weight: 800; color: #f5433d; }
.original-price { font-size: 22rpx; color: #ccc; text-decoration: line-through; }

.stock-box { font-size: 22rpx; color: #888; padding: 5rpx 14rpx; background: #f5f7fa; border-radius: 8rpx; }
.stock-box.warning { color: #f5433d; background: #fff0ee; }

.sales-text { font-size: 22rpx; color: #ccc; }

.product-actions { display: flex; flex-direction: column; gap: 18rpx; justify-content: center; padding-left: 4rpx; }

.action-icon { display: flex; flex-direction: column; align-items: center; gap: 4rpx; }
.action-icon text:first-child { font-size: 34rpx; }
.action-text { font-size: 20rpx; color: #999; }

.dialog-mask {
	position: fixed; top: 0; left: 0; right: 0; bottom: 0;
	background: rgba(0,0,0,0.45); z-index: 100;
	display: flex; align-items: flex-end;
}

.dialog {
	background: #fff;
	border-radius: 32rpx 32rpx 0 0;
	padding: 40rpx 40rpx 60rpx;
	width: 100%;
	box-sizing: border-box;
	max-height: 90vh;
	overflow-y: auto;
	box-shadow: 0 -8rpx 40rpx rgba(0,0,0,0.1);
}

.dialog-title { font-size: 34rpx; font-weight: 700; color: #1a1a1a; display: block; margin-bottom: 32rpx; }

.current-stock { font-size: 26rpx; color: #888; display: block; margin-bottom: 20rpx; }

.form-item { margin-bottom: 24rpx; }
.form-item.half { flex: 1; }
.form-label { font-size: 24rpx; color: #999; display: block; margin-bottom: 10rpx; font-weight: 500; }
.ai-label-row { display: flex; align-items: center; margin-bottom: 10rpx; overflow: hidden; }
.ai-label-text { flex: 1; min-width: 0; font-size: 24rpx; color: #999; font-weight: 500; }
.ai-gen-btn { flex-shrink: 0; background: linear-gradient(135deg, #667eea, #764ba2); color: #fff; font-size: 20rpx; padding: 5rpx 18rpx; border-radius: 20rpx; font-weight: 600; margin-left: 16rpx; }
.ai-gen-loading { background: #b0a8e0; }
.form-input {
	width: 100%; height: 84rpx; background: #f7f8fa;
	border-radius: 14rpx; padding: 0 24rpx;
	font-size: 28rpx; color: #222; box-sizing: border-box;
	border: 1rpx solid #ececec;
}

.form-textarea {
	width: 100%; height: 160rpx; background: #f7f8fa;
	border-radius: 14rpx; padding: 16rpx 24rpx;
	font-size: 28rpx; color: #222; box-sizing: border-box;
	line-height: 1.6; border: 1rpx solid #ececec;
}

.img-upload-area {
	width: 200rpx; height: 200rpx;
	border-radius: 16rpx;
	border: 2rpx dashed #ddd;
	overflow: hidden;
	display: flex; align-items: center; justify-content: center;
	background: #fafafa;
}

.preview-img { width: 100%; height: 100%; }

.upload-placeholder {
	display: flex; flex-direction: column;
	align-items: center; justify-content: center; gap: 10rpx;
}

.upload-icon { font-size: 48rpx; }
.upload-tip { font-size: 22rpx; color: #bbb; }

.form-row { display: flex; gap: 20rpx; }

.dialog-btns { display: flex; gap: 20rpx; margin-top: 30rpx; }
.dialog-btn { flex: 1; height: 92rpx; border-radius: 46rpx; display: flex; align-items: center; justify-content: center; font-size: 30rpx; font-weight: 700; }
.cancel { background: #f5f5f5; color: #aaa; }
.confirm { background: linear-gradient(135deg, #FF6B35, #e85a25); color: #fff; box-shadow: 0 6rpx 18rpx rgba(255,107,53,0.3); }

/* 分类选择 */
.form-required { color: #E53935; margin-left: 4rpx; }
.cat-scroll { width: 100%; }
.cat-chips { display: flex; flex-direction: row; gap: 14rpx; padding: 8rpx 2rpx; white-space: nowrap; }
.cat-chip {
  display: inline-flex; align-items: center;
  padding: 10rpx 24rpx; border-radius: 30rpx;
  font-size: 24rpx; color: #666;
  background: #f5f5f5; border: 2rpx solid transparent;
  flex-shrink: 0; white-space: nowrap;
}
.cat-chip-active {
  background: #fff0eb; color: #FF6B35;
  border-color: #FF6B35; font-weight: 600;
}

/* 列表分类标签 */
.cat-badge {
  display: inline-flex; align-items: center;
  background: #fff0eb; border-radius: 8rpx;
  padding: 2rpx 12rpx; margin-bottom: 6rpx;
}
.cat-badge-text { font-size: 20rpx; color: #FF6B35; }

/* 库存变动记录弹窗 */
.logs-dialog { max-height: 85vh; display: flex; flex-direction: column; overflow: hidden; padding-bottom: 32rpx; }
.logs-product-name { font-size: 24rpx; color: #888; display: block; margin-top: -20rpx; margin-bottom: 20rpx; }
.logs-loading { text-align: center; padding: 40rpx 0; font-size: 26rpx; color: #bbb; }
.logs-empty { text-align: center; padding: 60rpx 0; font-size: 26rpx; color: #ccc; }
.logs-scroll { flex: 1; max-height: 520rpx; margin-bottom: 20rpx; }
.log-item {
  display: flex; align-items: flex-start; gap: 20rpx;
  padding: 20rpx 0; border-bottom: 1rpx solid #f5f5f5;
}
.log-left { display: flex; flex-direction: column; align-items: center; gap: 8rpx; min-width: 96rpx; }
.log-change { font-size: 32rpx; font-weight: 800; padding: 4rpx 16rpx; border-radius: 8rpx; }
.log-increase { color: #27AE60; background: #edfaf0; }
.log-decrease { color: #E53935; background: #fff0ee; }
.log-qty { display: flex; align-items: center; }
.log-qty-text { font-size: 20rpx; color: #aaa; }
.log-right { flex: 1; display: flex; flex-direction: column; gap: 8rpx; }
.log-meta-row { display: flex; align-items: center; gap: 12rpx; }
.log-type-tag { font-size: 20rpx; padding: 3rpx 14rpx; border-radius: 20rpx; background: #f0f0f0; color: #666; }
.log-type-order { background: #fff3e0; color: #e6820a; }
.log-type-manual { background: #e8f4fd; color: #2980B9; }
.log-type-refund { background: #edfaf0; color: #27AE60; }
.log-type-import { background: #f3e8ff; color: #8e44ad; }
.log-operator { font-size: 22rpx; color: #999; }
.log-remark { font-size: 24rpx; color: #555; }
.log-time { font-size: 20rpx; color: #bbb; }

/* 临期预警 */
.filter-item-expire { color: #f44336; }
.expire-bar { margin: 6rpx 0; }
.expire-badge {
	display: inline-block;
	font-size: 20rpx;
	font-weight: 600;
	padding: 4rpx 16rpx;
	border-radius: 20rpx;
}
.expire-ok   { background: #edfaf0; color: #4CAF50; }
.expire-near { background: #fff8e1; color: #FF9800; }
.expire-warn { background: #fff0ee; color: #f44336; }
.expire-over { background: #f5f5f5; color: #bbb; }
.expire-action { color: #f44336 !important; }
.form-hint { font-size: 20rpx; color: #bbb; display: block; margin: 4rpx 0 8rpx; }
.form-hint-inline { font-size: 20rpx; color: #bbb; }
.time-range-row { display: flex; align-items: center; gap: 16rpx; }
.time-input { flex: 1; }
.time-sep { font-size: 26rpx; color: #888; flex-shrink: 0; }
</style>

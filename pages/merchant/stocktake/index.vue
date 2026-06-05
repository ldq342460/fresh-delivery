<template>
	<view class="stocktake-page">
		<!-- 顶部汇总信息 -->
		<view class="summary-bar">
			<view class="sum-item">
				<text class="sum-val">{{ totalProducts }}</text>
				<text class="sum-label">商品总数</text>
			</view>
			<view class="sum-divider"></view>
			<view class="sum-item">
				<text class="sum-val warning">{{ lowStockCount }}</text>
				<text class="sum-label">库存预警</text>
			</view>
			<view class="sum-divider"></view>
			<view class="sum-item">
				<text class="sum-val ok">{{ normalCount }}</text>
				<text class="sum-label">库存正常</text>
			</view>
		</view>

		<!-- 筛选与操作栏 -->
		<view class="action-bar">
			<view class="filter-tabs">
				<view :class="['ftab', filter === 'all' ? 'active' : '']" @click="filter = 'all'">全部</view>
				<view :class="['ftab', filter === 'warning' ? 'active' : '']" @click="filter = 'warning'">预警</view>
				<view :class="['ftab', filter === 'zero' ? 'active' : '']" @click="filter = 'zero'">售罄</view>
			</view>
			<view class="start-btn" @click="startEdit">{{ editing ? '完成盘点' : '开始盘点' }}</view>
		</view>

		<!-- 商品盘点列表 -->
		<scroll-view scroll-y class="list-scroll">
			<view v-if="loading" class="loading-tip">加载中...</view>
			<empty-state v-else-if="displayList.length === 0"
				icon="📦" title="暂无商品" />

			<view class="take-card" v-for="(item, idx) in displayList" :key="item.id">
				<view class="card-left">
					<text class="item-name">{{ item.name }}</text>
					<text class="item-spec">{{ item.spec }}  · {{ item.unit }}</text>
					<view :class="['stock-badge', item.stock <= 0 ? 'zero' : item.stock <= (item.lowStock || 10) ? 'warn' : 'ok']">
						<text>{{ item.stock <= 0 ? '售罄' : item.stock <= (item.lowStock || 10) ? '预警' : '正常' }}</text>
					</view>
				</view>

				<view class="card-right">
					<text class="stock-label">当前库存</text>
					<text class="stock-num" :class="{ 'stock-warn': item.stock <= (item.lowStock || 10) }">
						{{ item.stock }}
					</text>

					<!-- 编辑模式：显示调整输入 -->
					<block v-if="editing">
						<text class="adj-label">实盘数量</text>
						<view class="adj-row">
							<view class="adj-btn" @click="decreAdj(item)">-</view>
							<input class="adj-input" type="number" v-model="adjustMap[item.id]"
								@input="onAdjInput(item)" />
							<view class="adj-btn" @click="increAdj(item)">+</view>
						</view>
						<text class="diff-tip" v-if="getDiff(item) !== 0">
							{{ getDiff(item) > 0 ? '+' + getDiff(item) : getDiff(item) }} 差异
						</text>
					</block>
				</view>
			</view>
		</scroll-view>

		<!-- 提交确认弹窗 -->
		<view class="submit-bar" v-if="editing && hasAdjustments">
			<text class="adj-count">已调整 {{ adjustedCount }} 件商品</text>
			<view class="submit-btn" @click="confirmSubmit">提交盘点结果</view>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				loading: false,
				editing: false,
				filter: 'all',
				products: [],
				adjustMap: {}
			}
		},
		computed: {
			totalProducts() { return this.products.length },
			lowStockCount() { return this.products.filter(p => p.stock > 0 && p.stock <= (p.lowStock || 10)).length },
			normalCount() { return this.products.filter(p => p.stock > (p.lowStock || 10)).length },
			displayList() {
				if (this.filter === 'warning') return this.products.filter(p => p.stock > 0 && p.stock <= (p.lowStock || 10))
				if (this.filter === 'zero') return this.products.filter(p => p.stock <= 0)
				return this.products
			},
			adjustedCount() {
				return Object.keys(this.adjustMap).filter(id => {
					const p = this.products.find(x => String(x.id) === String(id))
					if (!p) return false
					return parseInt(this.adjustMap[id]) !== p.stock
				}).length
			},
			hasAdjustments() { return this.adjustedCount > 0 }
		},
		onShow() {
			this.loadProducts()
		},
		methods: {
			async loadProducts() {
				this.loading = true
				try {
					const res = await this.$api.merchantAPI.productList({ page: 1, size: 200 })
					this.products = (res.records || [])
					// 初始化 adjustMap
					const map = {}
					this.products.forEach(p => { map[p.id] = String(p.stock) })
					this.adjustMap = map
				} catch (e) {
					uni.showToast({ title: '加载失败', icon: 'none' })
				} finally {
					this.loading = false
				}
			},
			startEdit() {
				if (this.editing) {
					// 完成盘点——重置 adjustMap
					this.editing = false
					this.products.forEach(p => { this.adjustMap[p.id] = String(p.stock) })
				} else {
					this.editing = true
					uni.showToast({ title: '已进入盘点模式', icon: 'none', duration: 1500 })
				}
			},
			getDiff(item) {
				const val = parseInt(this.adjustMap[item.id])
				if (isNaN(val)) return 0
				return val - item.stock
			},
			onAdjInput(item) {
				const v = parseInt(this.adjustMap[item.id])
				if (isNaN(v) || v < 0) this.$set(this.adjustMap, item.id, '0')
			},
			increAdj(item) {
				const v = parseInt(this.adjustMap[item.id] || 0)
				this.$set(this.adjustMap, item.id, String(v + 1))
			},
			decreAdj(item) {
				const v = parseInt(this.adjustMap[item.id] || 0)
				if (v > 0) this.$set(this.adjustMap, item.id, String(v - 1))
			},
			confirmSubmit() {
				const changed = this.products.filter(p => {
					const v = parseInt(this.adjustMap[p.id])
					return !isNaN(v) && v !== p.stock
				})
				if (changed.length === 0) return uni.showToast({ title: '没有库存变动', icon: 'none' })

				uni.showModal({
					title: '确认提交盘点',
					content: `将调整 ${changed.length} 件商品的库存，是否确认？`,
					success: async (res) => {
						if (!res.confirm) return
						uni.showLoading({ title: '提交中...' })
						let ok = 0, fail = 0
						for (const p of changed) {
							const newStock = parseInt(this.adjustMap[p.id])
							try {
								await this.$api.merchantAPI.adjustStock(p.id, { stock: newStock, remark: '库存盘点调整' })
								ok++
							} catch (e) { fail++ }
						}
						uni.hideLoading()
						uni.showToast({ title: `成功 ${ok} 件${fail ? '，失败 ' + fail + ' 件' : ''}`, icon: ok > 0 ? 'success' : 'none' })
						this.editing = false
						await this.loadProducts()
					}
				})
			}
		}
	}
</script>

<style scoped>
.stocktake-page { background: #f5f7fa; min-height: 100vh; display: flex; flex-direction: column; }

.summary-bar {
	background: #fff;
	display: flex; align-items: center; justify-content: space-around;
	padding: 32rpx 24rpx;
	box-shadow: 0 1rpx 8rpx rgba(0,0,0,0.05);
}
.sum-item { display: flex; flex-direction: column; align-items: center; gap: 8rpx; }
.sum-val { font-size: 48rpx; font-weight: 800; color: #1a1a1a; }
.sum-val.warning { color: #f5433d; }
.sum-val.ok { color: #4CAF50; }
.sum-label { font-size: 24rpx; color: #999; }
.sum-divider { width: 1rpx; height: 60rpx; background: #ececec; }

.action-bar {
	background: #fff;
	display: flex; align-items: center; justify-content: space-between;
	padding: 16rpx 24rpx; margin-top: 2rpx;
}
.filter-tabs { display: flex; gap: 0; background: #f5f7fa; border-radius: 30rpx; padding: 4rpx; }
.ftab {
	padding: 12rpx 28rpx; border-radius: 26rpx;
	font-size: 26rpx; color: #888;
	transition: all 0.2s;
}
.ftab.active { background: #FF6B35; color: #fff; font-weight: 700; }

.start-btn {
	background: linear-gradient(135deg, #FF6B35, #e85a25);
	color: #fff; padding: 14rpx 36rpx; border-radius: 36rpx;
	font-size: 26rpx; font-weight: 700;
	box-shadow: 0 4rpx 14rpx rgba(255,107,53,0.3);
}

.list-scroll { flex: 1; }

.loading-tip { text-align: center; padding: 80rpx; color: #aaa; font-size: 28rpx; }

.take-card {
	background: #fff; margin: 16rpx 24rpx 0;
	border-radius: 20rpx; padding: 28rpx 24rpx;
	display: flex; justify-content: space-between; align-items: flex-start;
	box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.04);
}

.card-left { flex: 1; display: flex; flex-direction: column; gap: 8rpx; }
.item-name { font-size: 30rpx; font-weight: 700; color: #1a1a1a; }
.item-spec { font-size: 24rpx; color: #bbb; }

.stock-badge {
	display: inline-flex; align-items: center;
	padding: 4rpx 18rpx; border-radius: 20rpx;
	font-size: 22rpx; font-weight: 600; align-self: flex-start; margin-top: 6rpx;
}
.stock-badge.zero { background: #ffeef0; color: #f5433d; }
.stock-badge.warn { background: #fff8e6; color: #f5a623; }
.stock-badge.ok { background: #edfaf0; color: #4CAF50; }

.card-right {
	display: flex; flex-direction: column; align-items: center;
	gap: 6rpx; min-width: 180rpx;
}
.stock-label { font-size: 22rpx; color: #bbb; }
.stock-num { font-size: 52rpx; font-weight: 800; color: #1a1a1a; line-height: 1.1; }
.stock-num.stock-warn { color: #f5433d; }

.adj-label { font-size: 22rpx; color: #888; margin-top: 12rpx; }
.adj-row { display: flex; align-items: center; gap: 12rpx; }
.adj-btn {
	width: 56rpx; height: 56rpx; border-radius: 28rpx;
	background: #f5f7fa; border: 1rpx solid #ececec;
	display: flex; align-items: center; justify-content: center;
	font-size: 32rpx; font-weight: 700; color: #555;
}
.adj-input {
	width: 100rpx; height: 56rpx; text-align: center;
	border: 1rpx solid #ececec; border-radius: 14rpx;
	font-size: 30rpx; color: #222; background: #fafafa;
}

.diff-tip { font-size: 22rpx; color: #f5a623; font-weight: 600; }

.submit-bar {
	position: fixed; left: 0; right: 0; bottom: 0;
	background: #fff;
	padding: 24rpx 32rpx;
	padding-bottom: calc(24rpx + env(safe-area-inset-bottom));
	display: flex; justify-content: space-between; align-items: center;
	box-shadow: 0 -4rpx 20rpx rgba(0,0,0,0.08);
}
.adj-count { font-size: 28rpx; color: #888; }
.submit-btn {
	background: linear-gradient(135deg, #4CAF50, #388E3C);
	color: #fff; padding: 18rpx 56rpx; border-radius: 48rpx;
	font-size: 28rpx; font-weight: 700;
	box-shadow: 0 4rpx 16rpx rgba(76,175,80,0.3);
}
</style>

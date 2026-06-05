<template>
	<view class="page">
		<!-- Tab切换 -->
		<view class="tabs">
			<view :class="['tab', tab === 0 ? 'active' : '']" @click="tab = 0; loadCategories()">商品分类</view>
			<view :class="['tab', tab === 1 ? 'active' : '']" @click="tab = 1; loadBanners()">轮播图管理</view>
		</view>

		<!-- 商品分类 -->
		<view v-if="tab === 0">
			<view class="add-bar">
				<view class="add-btn" @click="showCatDialog()">+ 新增分类</view>
			</view>
			<view v-if="catList.length === 0" class="empty-tip">暂无分类数据</view>
			<view class="card-list">
				<view class="cat-card" v-for="(c, i) in catList" :key="c.id">
					<view class="cat-info">
						<text class="cat-icon">{{ c.icon || '📦' }}</text>
						<view class="cat-detail">
							<text class="cat-name">{{ c.name }}</text>
							<text class="cat-sort">排序：{{ c.sortOrder || 0 }}</text>
						</view>
					</view>
					<view class="cat-actions">
						<view class="btn-edit" @click="showCatDialog(c)">编辑</view>
						<view class="btn-del" @click="deleteCat(c)">删除</view>
					</view>
				</view>
			</view>
		</view>

		<!-- 轮播图管理 -->
		<view v-if="tab === 1">
			<view class="add-bar">
				<view class="add-btn" @click="showBannerDialog()">+ 新增轮播图</view>
			</view>
			<view v-if="bannerList.length === 0" class="empty-tip">暂无轮播图数据</view>
			<view class="card-list">
				<view class="banner-card" v-for="(b, i) in bannerList" :key="b.id">
					<image class="banner-img" :src="getImgUrl(b.imageUrl)" mode="aspectFill" v-if="b.imageUrl" />
					<view class="banner-info">
						<text class="banner-title">{{ b.title || '未命名' }}</text>
						<text class="banner-sort">排序：{{ b.sortOrder || 0 }}</text>
						<text :class="['banner-status', b.isActive ? 'status-on' : 'status-off']">
							{{ b.isActive ? '显示中' : '已隐藏' }}
						</text>
					</view>
					<view class="cat-actions">
						<view class="btn-edit" @click="showBannerDialog(b)">编辑</view>
						<view class="btn-del" @click="deleteBanner(b)">删除</view>
					</view>
				</view>
			</view>
		</view>

		<!-- 分类弹窗 -->
		<view class="dialog-mask" v-if="catDialogVisible" @click.self="catDialogVisible = false">
			<view class="dialog">
				<text class="dialog-title">{{ catForm.id ? '编辑分类' : '新增分类' }}</text>
				<view class="form-item">
					<text class="form-label">分类名称</text>
					<view class="input-wrap"><input class="form-input" v-model="catForm.name" placeholder="请输入分类名称" /></view>
				</view>
				<view class="form-item">
					<text class="form-label">图标 Emoji</text>
					<view class="input-wrap"><input class="form-input" v-model="catForm.icon" placeholder="如 🍎" /></view>
				</view>
				<view class="form-item">
					<text class="form-label">颜色</text>
					<view class="input-wrap"><input class="form-input" v-model="catForm.color" placeholder="如 #4CAF50" /></view>
				</view>
				<view class="form-item">
					<text class="form-label">排序</text>
					<view class="input-wrap"><input class="form-input" type="number" v-model="catForm.sortOrder" placeholder="数字越小越靠前" /></view>
				</view>
				<view class="dialog-btns">
					<view class="btn-cancel" @click="catDialogVisible = false">取消</view>
					<view class="btn-ok" @click="saveCat">确定</view>
				</view>
			</view>
		</view>

		<!-- 轮播图弹窗 -->
		<view class="dialog-mask" v-if="bannerDialogVisible" @click.self="bannerDialogVisible = false">
			<view class="dialog">
				<text class="dialog-title">{{ bannerForm.id ? '编辑轮播图' : '新增轮播图' }}</text>

				<!-- 图片上传 -->
				<view class="form-item">
					<text class="form-label">轮播图片</text>
					<view class="img-uploader" @click="chooseBannerImage">
						<image v-if="bannerForm.imageUrl" :src="getImgUrl(bannerForm.imageUrl)" class="img-preview" mode="aspectFill" />
						<view v-else class="img-placeholder">
							<text class="img-plus">+</text>
							<text class="img-tip">点击上传图片</text>
						</view>
						<view v-if="bannerImgUploading" class="img-loading">上传中…</view>
					</view>
				</view>

				<view class="form-item">
					<text class="form-label">标题（选填）</text>
					<view class="input-wrap"><input class="form-input" v-model="bannerForm.title" placeholder="请输入标题" /></view>
				</view>
				<view class="form-item">
					<text class="form-label">跳转链接（选填）</text>
					<view class="input-wrap"><input class="form-input" v-model="bannerForm.linkUrl" placeholder="如 /pages/index/index" /></view>
				</view>
				<view class="form-item">
					<text class="form-label">排序</text>
					<view class="input-wrap"><input class="form-input" type="number" v-model="bannerForm.sortOrder" placeholder="数字越小越靠前" /></view>
				</view>
				<view class="dialog-btns">
					<view class="btn-cancel" @click="bannerDialogVisible = false">取消</view>
					<view class="btn-ok" @click="saveBanner">确定</view>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	import { getImageUrl } from '@/utils/api.js'
	export default {
		data() {
			return {
				tab: 0,
				catList: [],
				bannerList: [],
				catDialogVisible: false,
				bannerDialogVisible: false,
			catForm: { id: null, name: '', icon: '', color: '', sortOrder: 0 },
			bannerForm: { id: null, title: '', imageUrl: '', linkUrl: '', sortOrder: 0 },
			bannerImgUploading: false
			}
		},
		onLoad() {
			this.loadCategories()
		},
	methods: {
		getImgUrl(path) {
			return getImageUrl(path)
		},
		async loadCategories() {
				try {
					const res = await this.$api.categoryAPI.list()
					this.catList = Array.isArray(res) ? res : (res.records || res.list || [])
				} catch (e) {
					this.catList = []
					uni.showToast({ title: '加载失败', icon: 'none' })
				}
			},
		async loadBanners() {
			try {
				const res = await this.$api.adminAPI.banners()
				const raw = Array.isArray(res) ? res : (res.records || res.list || [])
				// 后端字段 image/link → 前端 imageUrl/linkUrl
				this.bannerList = raw.map(b => ({ ...b, imageUrl: b.image || '', linkUrl: b.link || '' }))
			} catch (e) {
				this.bannerList = []
				uni.showToast({ title: '加载失败', icon: 'none' })
			}
		},
			showCatDialog(c) {
				if (c) {
					this.catForm = { id: c.id, name: c.name, icon: c.icon || '', color: c.color || '', sortOrder: c.sortOrder || 0 }
				} else {
					this.catForm = { id: null, name: '', icon: '', color: '', sortOrder: 0 }
				}
				this.catDialogVisible = true
			},
			async saveCat() {
				if (!this.catForm.name.trim()) {
					uni.showToast({ title: '请输入分类名称', icon: 'none' })
					return
				}
				try {
					if (this.catForm.id) {
						await this.$api.adminAPI.updateCategory(this.catForm.id, this.catForm)
					} else {
						await this.$api.adminAPI.addCategory(this.catForm)
					}
					this.catDialogVisible = false
					uni.showToast({ title: '保存成功', icon: 'success' })
					this.loadCategories()
				} catch (e) {}
			},
			async deleteCat(c) {
				uni.showModal({
					title: '确认删除',
					content: `确认删除分类"${c.name}"？`,
					success: async (res) => {
						if (res.confirm) {
							try {
								await this.$api.adminAPI.deleteCategory(c.id)
								uni.showToast({ title: '已删除', icon: 'success' })
								this.loadCategories()
							} catch (e) {}
						}
					}
				})
			},
		showBannerDialog(b) {
			if (b) {
				this.bannerForm = { id: b.id, title: b.title || '', imageUrl: b.imageUrl || '', linkUrl: b.linkUrl || '', sortOrder: b.sortOrder || 0 }
			} else {
				this.bannerForm = { id: null, title: '', imageUrl: '', linkUrl: '', sortOrder: 0 }
			}
			this.bannerImgUploading = false
			this.bannerDialogVisible = true
		},
		chooseBannerImage() {
			uni.chooseImage({
				count: 1,
				sizeType: ['compressed'],
				sourceType: ['album', 'camera'],
				success: async (res) => {
					const tmpPath = res.tempFilePaths[0]
					this.bannerImgUploading = true
					try {
						const url = await this.$api.uploadImage(tmpPath)
						this.bannerForm.imageUrl = url
					} catch (e) {
						uni.showToast({ title: '图片上传失败', icon: 'none' })
					} finally {
						this.bannerImgUploading = false
					}
				}
			})
		},
		async saveBanner() {
			if (!this.bannerForm.imageUrl) {
				uni.showToast({ title: '请上传图片', icon: 'none' })
				return
			}
			// 前端 imageUrl/linkUrl → 后端实体 image/link
			const payload = {
				title:     this.bannerForm.title,
				image:     this.bannerForm.imageUrl,
				link:      this.bannerForm.linkUrl,
				sortOrder: this.bannerForm.sortOrder
			}
			try {
				if (this.bannerForm.id) {
					await this.$api.adminAPI.updateBanner(this.bannerForm.id, payload)
				} else {
					await this.$api.adminAPI.addBanner(payload)
				}
				this.bannerDialogVisible = false
				uni.showToast({ title: '保存成功', icon: 'success' })
				this.loadBanners()
			} catch (e) {}
		},
			async deleteBanner(b) {
				uni.showModal({
					title: '确认删除',
					content: '确认删除该轮播图？',
					success: async (res) => {
						if (res.confirm) {
							try {
								await this.$api.adminAPI.deleteBanner(b.id)
								uni.showToast({ title: '已删除', icon: 'success' })
								this.loadBanners()
							} catch (e) {}
						}
					}
				})
			}
		}
	}
</script>

<style lang="scss" scoped>
.page { background: #F5F5F5; min-height: 100vh; }

.tabs {
	display: flex;
	background: #fff;
	border-bottom: 1rpx solid #eee;
}
.tab {
	flex: 1;
	text-align: center;
	padding: 28rpx 0;
	font-size: 28rpx;
	color: #666;
	&.active { color: #1976D2; border-bottom: 4rpx solid #1976D2; font-weight: 600; }
}

.add-bar {
	padding: 24rpx 30rpx;
	display: flex;
	justify-content: flex-end;
}
.add-btn {
	background: #1976D2;
	color: #fff;
	padding: 16rpx 32rpx;
	border-radius: 40rpx;
	font-size: 26rpx;
}

.empty-tip { text-align: center; color: #999; padding: 80rpx 0; font-size: 28rpx; }

.card-list { padding: 0 24rpx 24rpx; }

.cat-card, .banner-card {
	background: #fff;
	border-radius: 16rpx;
	padding: 24rpx;
	margin-bottom: 16rpx;
	display: flex;
	align-items: center;
	justify-content: space-between;
}

.cat-info { display: flex; align-items: center; gap: 20rpx; flex: 1; }
.cat-icon { font-size: 40rpx; }
.cat-name { font-size: 28rpx; color: #333; font-weight: 600; display: block; }
.cat-sort { font-size: 24rpx; color: #999; display: block; }

.banner-img { width: 120rpx; height: 80rpx; border-radius: 8rpx; object-fit: cover; }
.banner-info { flex: 1; margin: 0 20rpx; }
.banner-title { font-size: 28rpx; color: #333; display: block; }
.banner-sort { font-size: 24rpx; color: #999; display: block; }
.banner-status { font-size: 22rpx; display: block; margin-top: 4rpx; }
.status-on { color: #4CAF50; }
.status-off { color: #999; }

.cat-actions { display: flex; gap: 16rpx; }
.btn-edit { padding: 12rpx 24rpx; background: #E3F2FD; color: #1976D2; border-radius: 8rpx; font-size: 24rpx; }
.btn-del  { padding: 12rpx 24rpx; background: #FFEBEE; color: #F44336; border-radius: 8rpx; font-size: 24rpx; }

.dialog-mask {
	position: fixed; top: 0; left: 0; right: 0; bottom: 0;
	background: rgba(0,0,0,0.5);
	display: flex; align-items: center; justify-content: center;
	z-index: 999;
}
.dialog {
	background: #fff;
	border-radius: 24rpx;
	padding: 40rpx 36rpx 32rpx;
	width: 680rpx;
	box-sizing: border-box;
	overflow: hidden;
}
.dialog-title {
	font-size: 32rpx; font-weight: 700; color: #222;
	margin-bottom: 28rpx; display: block; text-align: center;
}
.form-item {
	display: flex; flex-direction: column; gap: 8rpx;
	margin-bottom: 22rpx;
}
.form-label { font-size: 24rpx; color: #555; }
/* view包裹层：撑满对话框内容区，overflow:hidden裁掉input超出部分 */
.input-wrap {
	width: 100%;
	overflow: hidden;
	border: 1rpx solid #E0E0E0;
	border-radius: 10rpx;
	background: #F8F8F8;
}
.form-input {
	display: block;
	padding: 20rpx 18rpx;
	font-size: 26rpx;
	width: 100%;
	box-sizing: border-box;
	background: transparent;
}
.dialog-btns { display: flex; gap: 20rpx; margin-top: 16rpx; }
.btn-cancel { flex: 1; text-align: center; padding: 24rpx; background: #F0F0F0; border-radius: 12rpx; color: #666; font-size: 28rpx; }
.btn-ok     { flex: 1; text-align: center; padding: 24rpx; background: #1976D2; border-radius: 12rpx; color: #fff; font-size: 28rpx; }

/* 图片上传区域 */
.img-uploader {
	width: 100%; height: 200rpx;
	border: 2rpx dashed #C0C0C0;
	border-radius: 12rpx;
	overflow: hidden;
	position: relative;
	background: #F5F5F5;
}
.img-preview { width: 100%; height: 100%; }
.img-placeholder {
	width: 100%; height: 100%;
	display: flex; flex-direction: column;
	align-items: center; justify-content: center; gap: 8rpx;
}
.img-plus  { font-size: 60rpx; color: #C0C0C0; line-height: 1; }
.img-tip   { font-size: 22rpx; color: #999; }
.img-loading {
	position: absolute; top: 0; left: 0; right: 0; bottom: 0;
	background: rgba(255,255,255,0.8);
	display: flex; align-items: center; justify-content: center;
	font-size: 26rpx; color: #666;
}
</style>

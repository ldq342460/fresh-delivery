<script>
	import { BASE_URL } from '@/utils/api.js'
	export default {
		globalData: {
			baseUrl: ''
		},
		onLaunch: function() {
			this.globalData.baseUrl = BASE_URL
			console.log('App Launch')
			// 清理微信临时文件，防止模拟器文件存储溢出
			this._cleanTempFiles()
		},
		onShow: function() {
			console.log('App Show')
		},
		onHide: function() {
			console.log('App Hide')
		},
		methods: {
			_cleanTempFiles: function() {
				try {
					var fs = wx.getFileSystemManager()
					// 清理 /tmp 目录下的临时文件
					fs.readdir({
						dirPath: wx.env.USER_DATA_PATH + '/tmp',
						success: function(res) {
							var files = res.files || []
							files.forEach(function(f) {
								fs.unlink({ filePath: wx.env.USER_DATA_PATH + '/tmp/' + f, fail: function() {} })
							})
						},
						fail: function() {}
					})
				} catch(e) {}
			}
		}
	}
</script>

<style lang="scss">
	/* 每个页面公共css */
	page {
		background-color: #f4f6f9;
		font-size: 28rpx;
		color: #333;
		font-family: -apple-system, BlinkMacSystemFont, "PingFang SC", "Helvetica Neue", sans-serif;
	}
	
	/* 主题色变量 */
	$primary-color: #4CAF50;
	$price-color: #f5433d;
	$warning-color: #FF9800;
	
	/* 通用样式 */
	.container {
		padding: 20rpx;
	}
	
	.card {
		background: #fff;
		border-radius: 20rpx;
		box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.05);
		margin-bottom: 16rpx;
	}
	
	.btn-primary {
		background: linear-gradient(135deg, #4CAF50, #43A047);
		color: #fff;
		border-radius: 50rpx;
		padding: 22rpx 44rpx;
		text-align: center;
		font-size: 30rpx;
		font-weight: 700;
		box-shadow: 0 6rpx 18rpx rgba(76,175,80,0.3);
	}
	
	.price {
		color: #f5433d;
		font-weight: 700;
	}
	
	.ellipsis {
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
	}
	
	.ellipsis-2 {
		display: -webkit-box;
		-webkit-box-orient: vertical;
		-webkit-line-clamp: 2;
		line-clamp: 2;
		overflow: hidden;
		text-overflow: ellipsis;
	}

	/* smart-image 全局图片样式（scoped CSS 无法穿透子组件，统一在此定义） */
	.product-real-img { width: 100%; height: 100%; border-radius: 12rpx; }
	.banner-image { width: 100%; height: 100%; }
	.prod-img { width: 100%; height: 100%; }
	.cart-product-img { width: 100%; height: 100%; border-radius: 16rpx; }
	.cmp-img { width: 100%; height: 100%; }
	.product-img { width: 136rpx; height: 136rpx; border-radius: 16rpx; }
	.preview-img { width: 100%; height: 220rpx; border-radius: 12rpx; object-fit: cover; }
</style>

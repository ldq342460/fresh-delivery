# TabBar 图标说明

## 需要的图标文件

请在本目录下放置以下图标文件（推荐尺寸：81x81px）：

### 首页图标
- `home.png` - 未选中状态（灰色）
- `home-active.png` - 选中状态（绿色）

### 分类图标
- `category.png` - 未选中状态（灰色）
- `category-active.png` - 选中状态（绿色）

### 购物车图标
- `cart.png` - 未选中状态（灰色）
- `cart-active.png` - 选中状态（绿色）

### 个人中心图标
- `profile.png` - 未选中状态（灰色）
- `profile-active.png` - 选中状态（绿色）

## 临时解决方案

如果暂时没有图标文件，可以：

1. **使用 iconfont**：在 [iconfont.cn](https://www.iconfont.cn/) 下载图标
2. **使用 uni-icons**：使用 uni-app 的图标库
3. **暂时使用文字**：修改 pages.json 中的 tabBar 配置，使用 text 属性

## 修改为文字 TabBar

如果不想使用图标，可以修改 `pages.json` 中的 tabBar 配置：

```json
"tabBar": {
	"color": "#999999",
	"selectedColor": "#4CAF50",
	"borderStyle": "black",
	"backgroundColor": "#ffffff",
	"list": [
		{
			"pagePath": "pages/index/index",
			"text": "首页"
		},
		{
			"pagePath": "pages/category/category",
			"text": "分类"
		},
		{
			"pagePath": "pages/cart/cart",
			"text": "购物车"
		},
		{
			"pagePath": "pages/profile/profile",
			"text": "我的"
		}
	]
}
```

删除 `iconPath` 和 `selectedIconPath` 字段即可。


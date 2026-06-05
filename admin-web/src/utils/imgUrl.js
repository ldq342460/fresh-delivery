/**
 * 统一处理图片 URL：
 *  - 已是完整 URL → 原样返回
 *  - /uploads/... 开头 → 原样返回（Vite proxy 代理到后端）
 *  - 纯文件名（如 xxx.jpg）→ 补上 /uploads/ 前缀
 *  - 空/null → 返回空字符串
 */
export function imgUrl(src) {
  if (!src) return ''
  if (src.startsWith('http') || src.startsWith('//')) return src
  if (src.startsWith('/')) return src
  return '/uploads/' + src
}

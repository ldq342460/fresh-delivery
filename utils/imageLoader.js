/**
 * 图片加载工具
 * 真机/模拟器上 <image> 无法加载 HTTP 链接，通过 wx.downloadFile 下载到临时路径后展示
 * 优先返回 tempFilePath（下载成功即可用，不写永久存储，避免存储溢出）
 */
const cache = {}

function loadImage(url) {
  return new Promise(function(resolve) {
    if (!url) return resolve('')

    // 已是本地路径（wxfile/tmp/data:）直接返回
    if (
      url.startsWith('wxfile://') ||
      url.startsWith('/tmp/') ||
      url.startsWith('data:') ||
      url.startsWith('http://tmp') ||
      url.startsWith('https://tmp')
    ) {
      return resolve(url)
    }

    // 命中内存缓存
    if (cache[url]) return resolve(cache[url])

    var settled = false
    function finish(result) {
      if (settled) return
      settled = true
      if (result) cache[url] = result
      resolve(result)
    }

    // 10秒超时兜底
    var timer = setTimeout(function() { finish('') }, 10000)

    wx.downloadFile({
      url: url,
      success: function(res) {
        clearTimeout(timer)
        // 只要下载成功（拿到 tempFilePath）即可展示，不写永久存储
        if (res.statusCode === 200 && res.tempFilePath) {
          finish(res.tempFilePath)
        } else {
          finish('')
        }
      },
      fail: function(err) {
        clearTimeout(timer)
        console.log('[imageLoader] downloadFile fail:', url, err && err.errMsg)
        finish('')
      }
    })
  })
}

// 清空内存缓存（页面切换后可按需调用）
function clearCache() {
  var keys = Object.keys(cache)
  keys.forEach(function(k) { delete cache[k] })
}

export { loadImage, clearCache }

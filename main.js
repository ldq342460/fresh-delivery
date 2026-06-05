import App from './App'
import * as api from './utils/api.js'

// #ifndef VUE3
import Vue from 'vue'
import './uni.promisify.adaptor'

// 将所有API挂载到Vue原型，页面内用 this.$api.xxxAPI.method() 调用
Vue.prototype.$api = api

Vue.config.productionTip = false
App.mpType = 'app'
const app = new Vue({
  ...App
})
app.$mount()
// #endif

// #ifdef VUE3
import { createSSRApp } from 'vue'
export function createApp() {
  const app = createSSRApp(App)
  app.config.globalProperties.$api = api
  return {
    app
  }
}
// #endif

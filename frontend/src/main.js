import { createApp } from 'vue'
import ElementPlus from 'element-plus'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import 'element-plus/dist/index.css'
import App from './App.vue'
import router from './router'
import './style.css'

const app = createApp(App)

// 全站统一使用简体中文组件文案，包含表格空状态和分页器。
app.use(ElementPlus, { locale: zhCn })
app.use(router)
app.mount('#app')

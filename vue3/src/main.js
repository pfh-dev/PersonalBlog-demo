import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import 'element-plus/dist/index.css'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import { createPersistedState } from 'pinia-plugin-persistedstate'  //npm install pinia-plugin-persistedstate
import locale from 'element-plus/dist/locale/zh-cn.js'

const app = createApp(App)

const pinia = createPinia()
const persist = createPersistedState()
pinia.use(persist)
app.use(pinia)

app.use(router)

app.use(ElementPlus,{locale})

app.mount('#app')

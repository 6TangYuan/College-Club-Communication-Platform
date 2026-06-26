import { createApp } from 'vue'
import App from './App.vue'
import router from './router'

// 1. 引入 Element Plus 核心组件与 CSS 样式
import ElementPlus from 'element-plus'
import './styles/tailwind.css' // 👈 指向 styles 目录下的 index.css

// 2. 引入 Element Plus 图标库（保障页面里的修仙特效和 Loading 图标正常显示）
import * as ElementPlusIconsVue from '@element-plus/icons-vue'

// 3. 引入全局样式（内含 Tailwind CSS 样式配置）
// 💡 提示：这里的全局样式路径请根据您项目实际的文件名核对。
// 常见的默认文件名可能是 './assets/main.css' 或 './style.css' 或 './index.css'


const app = createApp(App)

// 4. 循环注册所有 Element Plus 图标，使其能在任意组件中直接使用
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
    app.component(key, component)
}

// 5. 挂载路由与组件库
app.use(router)
app.use(ElementPlus)

app.mount('#app')

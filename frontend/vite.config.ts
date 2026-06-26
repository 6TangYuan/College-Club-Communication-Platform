import { fileURLToPath, URL } from 'node:url'

import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// ==================== Vant UI 按需引入 ====================
import Components from 'unplugin-vue-components/vite'
import { VantResolver } from '@vant/auto-import-resolver'

/**
 * 修仙社团 · 乾坤鼎（Vite 编译配置）。
 *
 * ┌─────────────────────────────────────────────────┐
 * │  路径别名  │  @  →  src/                        │
 * │  按需引入  │  Vant UI 组件自动注册               │
 * │  开发代理  │  /api  →  http://localhost:8080     │
 * └─────────────────────────────────────────────────┘
 */
export default defineConfig({
  // ==================== 路径别名 ====================
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url)),
    },
  },

  // ==================== 插件 ====================
  plugins: [
    // Vue 3 SFC 编译
    vue(),

    // Vant UI 组件按需自动引入（无需手动 import）
    // 在模板中使用 <van-button> 即可，组件会自动注册
    Components({
      resolvers: [VantResolver()],
      // 仅对 src 下的 .vue/.ts 文件做自动引入
      dts: 'src/components.d.ts',
    }),
  ],

  // ==================== 开发服务器 ====================
  server: {
    port: 5173,
    host: '0.0.0.0', // 局域网可访问（手机调试用）

    // API 代理：前端 /api/* → 后端 http://localhost:8080/*
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        // 若后端无 /api 前缀，可在此 rewrite
        // rewrite: (path) => path.replace(/^\/api/, ''),
      },
    },
  },
})

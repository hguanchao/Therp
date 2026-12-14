import { fileURLToPath, URL } from 'node:url'
import vue from '@vitejs/plugin-vue'
import { defineConfig } from 'vitest/config'

const gateway = process.env.VITE_GATEWAY_URL ?? 'http://127.0.0.1:9100'

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url)),
    },
  },
  server: {
    port: 5173,
    proxy: {
      '/therp-auth': { target: gateway, changeOrigin: true },
      '/therp-system': { target: gateway, changeOrigin: true },
      '/therp-erp': { target: gateway, changeOrigin: true },
    },
  },
  test: {
    environment: 'node',
    include: ['tests/**/*.test.ts'],
  },
})

import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    strictPort: true,
    // /api で始まる通信は Spring Boot へ渡す
    proxy: { '/api': 'http://localhost:8080' },
  },
  // 同じWi-Fiのスマホから開く時（npm run phone）。/api の渡し先は server と同じ
  preview: { port: 4173, strictPort: true },
})

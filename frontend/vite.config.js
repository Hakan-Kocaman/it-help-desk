import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      // /api isteklerini Spring Boot'a (8080) yönlendirir
      '/api': 'http://localhost:8080',
    },
  },
})

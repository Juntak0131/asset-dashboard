import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// 학교 article-frontend와 동일한 프록시 방식.
// 프론트(5173)에서 /api 로 보낸 요청을 백엔드(8081)로 전달해 CORS 문제 없이 개발합니다.
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8081', // 스프링 부트 서버 주소
        changeOrigin: true,
        secure: false,
      }
    }
  }
})

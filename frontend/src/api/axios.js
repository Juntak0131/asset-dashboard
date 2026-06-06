import axios from 'axios';

// 공용 axios 인스턴스.
// 모든 API 요청에 baseURL을 붙이고, 저장된 JWT 토큰을 자동으로 헤더에 실어 보냅니다.
//   - 로컬 개발: VITE_API_URL이 없으므로 '/api' → vite.config.js의 proxy가 백엔드(8081)로 전달
//   - 배포(Vercel 등): 빌드 시 VITE_API_URL을 백엔드 공개주소(예: https://xxx.up.railway.app/api)로 설정
const api = axios.create({
  baseURL: import.meta.env.VITE_API_URL || '/api',
});

// === 요청 인터셉터(interceptor) ===
// 모든 요청이 서버로 나가기 "직전"에 가로채서, localStorage에 저장된 토큰이 있으면
// Authorization 헤더에 'Bearer <토큰>' 형태로 붙입니다.
// 백엔드의 JwtFilter가 바로 이 헤더를 읽어 인증을 처리합니다.
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// === 응답 인터셉터 ===
// 토큰이 만료/무효(401/403)면 저장된 인증 정보를 지우고 로그인 화면으로 보냅니다.
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response && (error.response.status === 401 || error.response.status === 403)) {
      localStorage.removeItem('token');
      localStorage.removeItem('role');
      localStorage.removeItem('nickname');
      // 이미 로그인 화면이 아니라면 이동
      if (window.location.pathname !== '/login') {
        window.location.href = '/login';
      }
    }
    return Promise.reject(error);
  }
);

export default api;

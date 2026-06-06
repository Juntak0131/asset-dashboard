# Asset Dashboard — Frontend (React)

자산/리소스 관리 대시보드의 프론트엔드입니다. 학교 article-frontend와 동일하게 Vite + React + axios + react-router-dom 구성입니다.

## 기술 스택
- React 19 / Vite 6
- axios (HTTP 통신 + JWT 토큰 자동 첨부)
- react-router-dom v7 (화면 라우팅 + 인증 가드)

## 실행
```bash
npm install
npm run dev
```
- 개발 서버: http://localhost:5173
- `/api` 요청은 vite.config.js의 proxy 설정으로 백엔드(http://localhost:8081)에 전달됩니다.
- 백엔드를 먼저 실행해 두어야 로그인/데이터 조회가 됩니다.

## 화면 구성 (src/pages)
| 파일 | 화면 | 설명 |
|---|---|---|
| Login.jsx | 로그인/회원가입 | JWT 발급받아 localStorage 저장 |
| Dashboard.jsx | 대시보드 | KPI + 실시간 차트(3초 폴링) + 도넛 |
| Assets.jsx | 자산 관리 | CRUD (모달 등록/수정, 검색, 삭제) |
| Assignments.jsx | 할당/대여 이력 | 이력 조회 + 할당/반납(관리자) |
| Users.jsx | 사용자/권한 | 권한 변경 (관리자 전용) |
| Logs.jsx | 로그 리포트 | AOP가 쌓은 감사 로그 조회 |

## 인증 흐름
1. 로그인 성공 → 응답의 token/role/nickname을 localStorage에 저장
2. src/api/axios.js의 인터셉터가 모든 요청에 `Authorization: Bearer <token>` 자동 첨부
3. 토큰 만료(401/403) 시 자동 로그아웃 → 로그인 화면 이동

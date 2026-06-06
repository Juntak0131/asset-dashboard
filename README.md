# Asset Dashboard — 컴퓨팅 자산/리소스 관리 대시보드

백엔드실무프로젝트 미니 프로젝트. 풀스택(React + Spring Boot + MySQL) 구성입니다.

```
asset-dashboard/
├── backend/                  Spring Boot 서버 (Java 17, JPA, Spring Security+JWT, AOP)
│   └── Dockerfile
├── frontend/                 React 클라이언트 (Vite, axios, react-router-dom)
│   ├── Dockerfile
│   └── nginx.conf
├── docker-compose.yml        백엔드+MySQL+프론트 한 번에 실행
├── DEPLOY.md                 배포 가이드 (Docker / 클라우드)
├── 문서_프로젝트설명서.md / .pdf   파일별 상세 설명 + 교수님 질문 대비
└── README.md
```

## 빠른 실행 (택1)

### 1) Docker로 한 번에 (가장 쉬움)
```bash
docker compose up --build
# 브라우저에서 http://localhost:3000 접속, admin / 1234 로그인
```

### 2) 직접 실행
1. MySQL: `CREATE DATABASE assetdb DEFAULT CHARACTER SET utf8mb4;`
2. backend: `cd backend && ./gradlew bootRun`  → http://localhost:8081
3. frontend: `cd frontend && npm install && npm run dev` → http://localhost:5173
4. http://localhost:5173 접속, `admin / 1234` 로그인

## 기본 계정
| 구분 | 아이디 | 비밀번호 | 권한 |
|---|---|---|---|
| 관리자 | admin | 1234 | ADMIN |
| 일반 | user | 1234 | USER |

## 핵심 기능
실시간 리소스 모니터링 차트 · 자산 CRUD · 할당/대여 이력 · 사용자/권한 관리 · 로그 리포트(AOP 감사 로그)

자세한 코드 설명과 배포 방법은 `문서_프로젝트설명서.pdf` 와 `DEPLOY.md` 를 참고하세요.

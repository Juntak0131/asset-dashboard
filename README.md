# 🖥️ Asset Dashboard — 컴퓨팅 자산 관리 대시보드

> 백엔드실무프로젝트 기말 미니 프로젝트 | 2026년 1학기 | 동양미래대학교

![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.5.8-6DB33F?style=flat&logo=springboot&logoColor=white)
![React](https://img.shields.io/badge/React-19-61DAFB?style=flat&logo=react&logoColor=black)
![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?style=flat&logo=mysql&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring_Security-JWT-6DB33F?style=flat&logo=springsecurity&logoColor=white)
![AOP](https://img.shields.io/badge/AOP-감사로그-brightgreen?style=flat)
![Deploy](https://img.shields.io/badge/배포-Railway_+_Vercel-black?style=flat)

<br>

## 🚀 라이브 데모

**👉 https://asset-dashboard-rho.vercel.app**

| 계정 | 아이디 | 비밀번호 | 권한 |
|---|---|---|---|
| 관리자 | `admin` | `1234` | ADMIN — 모든 기능 사용 가능 |
| 일반 | `user` | `1234` | USER — 조회 및 이력 확인 |

<br>

## 📋 프로젝트 소개

서버·노트북·모니터·네트워크 장비 등 **컴퓨팅 자산**과 **시스템 리소스**를 실시간으로 관리·모니터링하는 풀스택 웹 대시보드입니다.

**Genian NAC**(네트워크 보안 솔루션)의 대시보드를 벤치마킹하여, 실무에서 사용되는 대시보드·노드 리포트·로그 리포트 구조를 반영했습니다.

<br>

## ✨ 주요 기능

### 📊 실시간 리소스 모니터링
CPU·메모리·디스크 사용률을 **3초마다 자동 갱신**하는 실시간 막대 차트와 자산 상태 분포 도넛 차트를 제공합니다. 백엔드의 `@Scheduled`가 5초마다 측정값을 생성하고, 프론트엔드가 폴링하여 화면에 그립니다.

### 🖥️ 자산 CRUD
컴퓨팅 자산을 **등록·수정·삭제**할 수 있으며, 자산명 키워드 검색을 지원합니다. 자산 종류(SERVER / LAPTOP / MONITOR / NETWORK)와 상태(사용가능 / 사용중 / 수리중 / 폐기)를 관리합니다.

### 🔄 할당 / 대여 이력 관리
자산을 사용자에게 **할당**하고 **반납 처리**할 수 있으며, 누가 언제 빌리고 반납했는지 이력을 전부 추적합니다. 할당 시 자산 상태가 자동으로 `IN_USE`로 변경되고, 반납 시 `AVAILABLE`로 복구됩니다.

### 👤 사용자 / 권한 관리
Spring Security 기반의 **ADMIN / USER 권한 분리**를 적용했습니다. ADMIN만 사용자 목록과 권한 변경 화면에 접근할 수 있으며, 사이드바 메뉴도 권한에 따라 다르게 표시됩니다.

### 📋 로그 리포트 (AOP 기반)
**AOP(관점 지향 프로그래밍)** 가 서비스 계층의 쓰기 작업(등록·수정·삭제·할당·반납 등)을 자동으로 가로채, 누가·언제·무엇을 했는지 감사 로그를 DB에 기록합니다. 개발자가 각 메서드에 로그 코드를 넣지 않아도 되는 횡단 관심사 분리의 실제 적용 사례입니다.

<br>

## 🛠️ 기술 스택

### Backend
| 기술 | 버전 | 용도 |
|---|---|---|
| Java | 17 | 개발 언어 |
| Spring Boot | 3.5.8 | 백엔드 프레임워크 |
| Spring Data JPA | — | DB 연동 (쿼리 메서드) |
| Spring Security | 6.x | 인증(JWT) / 인가(Role) |
| Spring AOP | — | 감사 로그 자동 기록 |
| jjwt | 0.11.5 | JWT 토큰 생성·검증 |
| MySQL | 8.0 | 데이터베이스 |
| Lombok | — | 보일러플레이트 제거 |

### Frontend
| 기술 | 버전 | 용도 |
|---|---|---|
| React | 19 | UI 프레임워크 |
| Vite | 6 | 빌드 도구 |
| axios | 1.7 | HTTP 통신 + JWT 인터셉터 |
| react-router-dom | 7 | 클라이언트 라우팅 |

### Infra
| 서비스 | 용도 |
|---|---|
| Railway | 백엔드(Spring Boot) + MySQL 클라우드 배포 |
| Vercel | 프론트엔드(React) 정적 배포 |
| Docker / docker-compose | 로컬 통합 실행 환경 |

<br>

## 🏗️ 시스템 아키텍처

```
┌─────────────────────────────────────────────────────────┐
│                    클라이언트 (브라우저)                    │
└──────────────────────────┬──────────────────────────────┘
                           │ HTTPS
┌──────────────────────────▼──────────────────────────────┐
│               Vercel — 프론트엔드                          │
│            asset-dashboard-rho.vercel.app                │
│         React 19 + Vite (정적 빌드 서빙)                  │
│   axios 인터셉터: 모든 요청에 JWT 토큰 자동 첨부             │
└──────────────────────────┬──────────────────────────────┘
                           │ HTTPS (VITE_API_URL)
┌──────────────────────────▼──────────────────────────────┐
│               Railway — 백엔드                             │
│               Spring Boot 3.5.8                          │
│                                                          │
│  JwtFilter → SecurityContextHolder → Controller         │
│         ↕                    ↕                           │
│     Service (AOP 감사 로그)   JPA                        │
└──────────────────────────┬──────────────────────────────┘
                           │ 내부 네트워크
┌──────────────────────────▼──────────────────────────────┐
│               Railway — MySQL 8.0                        │
│                    assetdb                               │
└─────────────────────────────────────────────────────────┘
```

<br>

## 🔐 Spring Security 인증 구조

```
[로그인] POST /api/login
   ↓ ID + 비밀번호 입력
   ↓ BCryptPasswordEncoder.matches() 로 검증
   ↓ JWT 토큰 발급 (HS256, loginId + role 포함)
   ↓ 프론트는 토큰을 localStorage에 저장

[이후 모든 요청]
   ↓ axios 인터셉터가 Authorization: Bearer <토큰> 헤더 자동 부착
   ↓ JwtFilter(OncePerRequestFilter) 가 토큰 검증
   ↓ PrincipalDetailsService.loadUserByUsername() 로 사용자 조회
   ↓ SecurityContextHolder 에 인증 등록
   ↓ URL 권한 체크 → /api/users/** 는 ROLE_ADMIN 만 통과
```

<br>

## 🗂️ 패키지 구조

```
com.dongyang.assetmanager
├── entity/        JPA 엔티티 (Asset, User, Assignment, ResourceMetric, AuditLog)
├── dto/           화면 ↔ 서버 데이터 전달 객체
├── repository/    Spring Data JPA (쿼리 메서드)
├── service/       비즈니스 로직
├── controller/    REST API 엔드포인트
├── config/        Spring Security, JWT, CORS 설정
├── aspect/        AOP — LogAspect (감사 로그 자동 기록)
└── scheduler/     @Scheduled — 실시간 메트릭 주기 생성
```

<br>

## 📡 REST API

| 메서드 | 경로 | 설명 | 권한 |
|---|---|---|---|
| POST | `/api/login` | 로그인 → JWT 발급 | 공개 |
| POST | `/api/join` | 회원가입 | 공개 |
| GET | `/api/dashboard/summary` | KPI 집계 (자산 수·상태 분포) | 인증 |
| GET | `/api/dashboard/metrics` | 실시간 리소스 메트릭 | 인증 |
| GET·POST | `/api/assets` | 자산 목록 조회 / 등록 | 인증 |
| PATCH·DELETE | `/api/assets/{id}` | 자산 수정 / 삭제 | 인증 |
| GET·POST | `/api/assignments` | 이력 조회 / 신규 할당 | 인증 |
| PATCH | `/api/assignments/{id}/return` | 반납 처리 | 인증 |
| GET | `/api/users` | 사용자 목록 | **ADMIN** |
| PATCH | `/api/users/{id}/role` | 권한 변경 | **ADMIN** |
| GET | `/api/logs` | 감사 로그 조회 | 인증 |

<br>

---

<div align="center">

**동양미래대학교 · 백엔드실무프로젝트 · 2026년 1학기**

</div>

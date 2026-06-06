# Asset Dashboard — Backend (Spring Boot)

컴퓨팅 자산/리소스 관리 대시보드의 백엔드 서버입니다.

## 기술 스택
- Java 17 / Spring Boot 3.5.8 (학교 example2와 동일 버전)
- Spring Data JPA + MySQL
- Spring Security + JWT (jjwt 0.11.5)
- Spring AOP (감사 로그 자동 기록)
- Lombok

## 사전 준비 (MySQL)
MySQL에 데이터베이스를 하나 만들어 둡니다.
```sql
CREATE DATABASE assetdb DEFAULT CHARACTER SET utf8mb4;
```
접속 정보는 `src/main/resources/application.properties` 에서 수정하거나,
환경변수(`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`)로 덮어쓸 수 있습니다.
기본값은 `root / 1234 / localhost:3306/assetdb` 입니다.

## 실행
```bash
./gradlew bootRun       # (Windows: gradlew.bat bootRun)
```
서버는 `http://localhost:8081` 에서 동작합니다.

## 기본 계정 (앱 첫 실행 시 자동 생성)
| 구분 | 아이디 | 비밀번호 | 권한 |
|---|---|---|---|
| 관리자 | admin | 1234 | ADMIN |
| 일반 | user | 1234 | USER |

## API 목록
| 메서드 | 경로 | 설명 | 권한 |
|---|---|---|---|
| POST | /api/join | 회원가입 | 공개 |
| POST | /api/login | 로그인(JWT 발급) | 공개 |
| GET | /api/dashboard/summary | KPI 집계 | 인증 |
| GET | /api/dashboard/metrics | 실시간 리소스 메트릭 | 인증 |
| GET | /api/assets | 자산 목록/검색(?keyword=) | 인증 |
| GET | /api/assets/{id} | 자산 상세 | 인증 |
| POST | /api/assets | 자산 등록 | 인증 |
| PATCH | /api/assets/{id} | 자산 수정 | 인증 |
| DELETE | /api/assets/{id} | 자산 삭제 | 인증 |
| GET | /api/assignments | 할당/대여 이력 | 인증 |
| POST | /api/assignments | 신규 할당 | 인증 |
| PATCH | /api/assignments/{id}/return | 반납 처리 | 인증 |
| GET | /api/users | 사용자 목록 | ADMIN |
| PATCH | /api/users/{id}/role | 권한 변경 | ADMIN |
| GET | /api/logs | 감사 로그(로그 리포트) | 인증 |

## 인증 방법
로그인 후 받은 토큰을 모든 요청 헤더에 붙입니다.
```
Authorization: Bearer <token>
```

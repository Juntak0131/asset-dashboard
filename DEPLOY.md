# 배포 가이드 (DEPLOY.md)

Asset Dashboard를 배포하는 두 가지 방법을 안내합니다.

- **방법 A — Docker Compose** : 명령 한 줄로 백엔드+MySQL+프론트를 한꺼번에 실행. 가장 확실하고 시연하기 좋음.
- **방법 B — 클라우드 무료 배포** : 인터넷에 공개 URL로 띄우기 (백엔드+MySQL=Railway, 프론트=Vercel).

---

## 방법 A. Docker Compose (가장 추천 · 로컬/서버 공통)

### 사전 준비
- [Docker Desktop](https://www.docker.com/products/docker-desktop/) 설치 (Windows/Mac) 또는 Linux의 docker + docker compose

### 실행
프로젝트 최상위 폴더(`asset-dashboard/`, `docker-compose.yml`이 있는 곳)에서:
```bash
docker compose up --build
```
- 처음 실행 시 이미지 빌드로 몇 분 걸립니다.
- 빌드/실행이 끝나면 브라우저에서 **http://localhost:3000** 접속 → `admin / 1234` 로그인.

### 구성 설명
| 컨테이너 | 역할 | 포트 |
|---|---|---|
| `asset-mysql` | MySQL 8.0 (DB: assetdb) | 3306 |
| `asset-backend` | Spring Boot (jar 실행) | 8081 |
| `asset-frontend` | React 빌드 + nginx | 3000 → 80 |

- 프론트(nginx)가 `/api` 요청을 백엔드 컨테이너로 프록시하므로, 프론트와 API가 **같은 출처**가 되어 CORS 문제가 없습니다.
- MySQL 데이터는 `mysql-data` 볼륨에 저장되어 컨테이너를 지워도 유지됩니다.

### 종료
```bash
docker compose down          # 컨테이너 중지/삭제 (데이터는 유지)
docker compose down -v       # 데이터 볼륨까지 삭제 (완전 초기화)
```

### 자주 만나는 문제
- **포트 충돌**: 3306/8081/3000이 이미 사용 중이면 `docker-compose.yml`의 `ports` 왼쪽 숫자를 바꾸세요 (예: `"3307:3306"`).
- **백엔드가 MySQL보다 먼저 떠서 연결 실패**: compose에 healthcheck를 넣어 MySQL이 준비된 뒤 백엔드가 시작하도록 했습니다. 그래도 실패하면 `docker compose up`을 한 번 더 실행하세요.

---

## 방법 B. 클라우드 무료 배포 (공개 URL)

구조: **프론트(Vercel) → 백엔드(Railway) → MySQL(Railway)**

> 참고: 실제 배포는 본인 GitHub/Railway/Vercel 계정으로 진행해야 합니다. 아래 순서대로 클릭하면 됩니다.

### 0단계. GitHub에 코드 올리기
1. GitHub에서 새 저장소(repository) 생성
2. 로컬에서 `asset-dashboard` 폴더를 push
```bash
cd asset-dashboard
git init
git add .
git commit -m "asset dashboard"
git branch -M main
git remote add origin https://github.com/<본인아이디>/<저장소명>.git
git push -u origin main
```

### 1단계. Railway에 MySQL + 백엔드 배포
1. [railway.app](https://railway.app) 가입 (GitHub 계정 연동)
2. **New Project → Provision MySQL** : MySQL 데이터베이스 생성
3. 같은 프로젝트에서 **New → GitHub Repo** : 위에서 올린 저장소 선택
4. 백엔드 서비스 설정:
   - **Settings → Root Directory** 를 `backend` 로 지정 (Dockerfile이 그 안에 있음)
   - Railway가 `backend/Dockerfile`을 자동 인식해 빌드합니다.
5. 백엔드 서비스 **Variables(환경변수)** 에 다음을 추가 (MySQL 서비스의 값 참조):
   ```
   DB_URL       = jdbc:mysql://${{MySQL.MYSQLHOST}}:${{MySQL.MYSQLPORT}}/${{MySQL.MYSQLDATABASE}}?serverTimezone=Asia/Seoul&characterEncoding=UTF-8
   DB_USERNAME  = ${{MySQL.MYSQLUSER}}
   DB_PASSWORD  = ${{MySQL.MYSQLPASSWORD}}
   JWT_SECRET   = v3ry-s3cr3t-k3y-f0r-jwt-sign1ng-must-b3-l0ng3r-th4n-th1s
   ```
   > `${{MySQL.XXX}}` 는 Railway가 MySQL 서비스 변수를 자동으로 끼워주는 문법입니다. `PORT`는 Railway가 자동 주입하므로 따로 설정하지 않아도 됩니다 (백엔드가 `server.port=${PORT:8081}`로 받게 해 두었습니다).
6. 배포가 끝나면 백엔드 서비스 **Settings → Networking → Generate Domain** 으로 공개 주소를 만듭니다.
   예: `https://asset-backend-production.up.railway.app`

### 2단계. Vercel에 프론트엔드 배포
1. [vercel.com](https://vercel.com) 가입 (GitHub 연동)
2. **Add New → Project** → 같은 저장소 선택
3. 프로젝트 설정:
   - **Root Directory** : `frontend`
   - Framework Preset: **Vite** (자동 인식)
4. **Environment Variables** 에 백엔드 주소를 추가:
   ```
   VITE_API_URL = https://asset-backend-production.up.railway.app/api
   ```
   (1단계에서 만든 백엔드 도메인 + `/api`)
5. **Deploy** 클릭 → 끝나면 `https://<프로젝트>.vercel.app` 주소가 생깁니다.

### 3단계. 동작 확인
- Vercel 주소로 접속 → `admin / 1234` 로그인
- 프론트(vercel.app)가 백엔드(railway.app)로 요청을 보내며, 이는 서로 다른 출처(origin)이지만
  백엔드 `SecurityConfig`의 CORS 설정에서 `https://*.vercel.app` 을 허용해 두었으므로 정상 동작합니다.

### 클라우드 배포 시 핵심 포인트 (교수님 질문 대비)
- **포트**: 클라우드는 포트를 동적으로 주입하므로 `server.port=${PORT:8081}` 로 받도록 함.
- **DB 주소**: 코드에 하드코딩하지 않고 환경변수(`DB_URL` 등)로 분리 → 로컬/클라우드에서 같은 코드 사용.
- **CORS**: 프론트와 백엔드가 다른 도메인이므로, 백엔드에서 프론트 도메인을 허용(`*.vercel.app`).
- **비밀값**: `JWT_SECRET`, DB 비밀번호를 코드가 아닌 환경변수로 관리 → 보안.

---

## 배포 방식 비교

| | Docker Compose | 클라우드(Railway+Vercel) |
|---|---|---|
| 공개 URL | 없음 (로컬/사내망) | 있음 (인터넷 접속 가능) |
| 난이도 | 쉬움 (명령 한 줄) | 보통 (계정·설정 필요) |
| 비용 | 무료 | 무료 크레딧 범위 내 |
| 추천 용도 | 시연·발표·평가 | 실제 공개 배포 |

발표/평가 시에는 **Docker Compose로 즉시 시연**하고, 추가 점수용 **공개 URL은 클라우드 배포**로 준비하는 것을 권장합니다.

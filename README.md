# 🗝 spring-dotenv

Spring Boot / Spring Framework에서 `.env` 파일을 **자동으로** 로드하는 심플한 라이브러리입니다.

**✨ 특징:**
- 🚀 **제로 설정**: 의존성만 추가하면 바로 작동
- 🎯 **자동 감지**: 멀티 모듈 프로젝트에서도 모듈 루트 자동 인식
- ⚙️ **유연한 설정**: 환경 변수/시스템 프로퍼티로 간편하게 커스터마이징

---

## 📦 설치

### 1️⃣ 로컬 빌드 및 설치

```bash
# 프로젝트 클론
git clone https://github.com/muheun/spring-dotenv.git
cd spring-dotenv

# 로컬 Maven 저장소에 설치
./gradlew publishToMavenLocal
```

### 2️⃣ 의존성 추가

**Gradle:**
```gradle
implementation "me.muheun:spring-dotenv:1.0.0"
```

**Maven:**
```xml
<dependency>
  <groupId>me.muheun</groupId>
  <artifactId>spring-dotenv</artifactId>
  <version>1.0.0</version>
</dependency>
```

**요구사항:** Java 21+, Spring Boot 3.4.1+ (또는 Spring Framework 6.2.3+)

---

## 🚀 빠른 시작

### 1️⃣ `.env` 파일 생성

**단일 모듈 프로젝트:**
```
my-app/
├── .env                    # ← 여기에 생성!
├── src/
└── build.gradle
```

**멀티 모듈 프로젝트:**
```
project-root/
├── backend/
│   ├── .env                # ← backend 모듈 환경 변수
│   └── src/
└── frontend/
```

**.env 파일 내용:**
```properties
DATABASE_URL=jdbc:mysql://localhost:3306/myapp
DATABASE_USERNAME=root
DATABASE_PASSWORD=password123
API_KEY=my-secret-key
```

### 2️⃣ Spring 설정에서 사용

**application.yml:**
```yaml
spring:
  datasource:
    url: ${DATABASE_URL}
    username: ${DATABASE_USERNAME}
    password: ${DATABASE_PASSWORD}
```

**application.properties:**
```properties
spring.datasource.url=${DATABASE_URL}
spring.datasource.username=${DATABASE_USERNAME}
spring.datasource.password=${DATABASE_PASSWORD}
```

### 3️⃣ 실행

```bash
./gradlew bootRun
```

**끝!** 자동으로 `.env` 파일이 로드됩니다. ✅

---

## 📂 .env 파일 위치

라이브러리가 **자동으로 모듈 루트를 감지**합니다:

| 환경 | 클래스패스 | 모듈 루트 (자동 감지) | .env 파일 위치 |
|------|-----------|---------------------|---------------|
| **로컬 개발** | `backend/build/classes/java/main/` | `backend/` | `backend/.env` |
| **JAR 실행** | `app.jar!/BOOT-INF/classes/` | JAR 파일 위치 | `.env` (JAR 옆) |

**멀티 모듈에서도 자동 작동:**
```bash
# project-root에서 실행해도
./gradlew :backend:bootRun

# backend/.env 파일을 자동으로 찾습니다! ✅
```

---

## ⚙️ 고급 설정 (선택사항)

### 환경별 .env 파일 사용

**프로젝트 구조:**
```
my-app/
├── .env.dev
├── .env.prod
└── .env.staging
```

**환경 변수로 지정:**
```bash
# 개발
DOTENV_FILENAME=.env.dev ./gradlew bootRun

# 운영
DOTENV_FILENAME=.env.prod java -jar app.jar

# 스테이징
DOTENV_FILENAME=.env.staging java -jar app.jar
```

**시스템 프로퍼티로 지정 (우선순위 더 높음):**
```bash
java -Ddotenv.filename=.env.prod -jar app.jar
```

### 커스텀 디렉토리 사용

**프로젝트 구조:**
```
my-app/
├── config/
│   └── .env
└── build.gradle
```

**설정:**
```bash
# 환경 변수
export DOTENV_DIRECTORY=./config
./gradlew bootRun

# 시스템 프로퍼티 (우선순위 더 높음)
java -Ddotenv.directory=./config -jar app.jar
```

### 프로덕션 배포

**절대 경로 지정:**
```bash
# Docker/Kubernetes 환경
java -Ddotenv.directory=/app/config \
     -Ddotenv.filename=.env \
     -jar /app/myapp.jar
```

**환경 변수 사용 (권장):**
```bash
export DOTENV_DIRECTORY=/app/config
export DOTENV_FILENAME=.env
java -jar /app/myapp.jar
```

---

## 🔧 설정 우선순위

| 우선순위 | 설정 방법 | 예시 |
|---------|----------|------|
| **1️⃣ 최우선** | 시스템 프로퍼티 | `-Ddotenv.directory=...` `-Ddotenv.filename=...` |
| **2️⃣ 중간** | 환경 변수 | `DOTENV_DIRECTORY=...` `DOTENV_FILENAME=...` |
| **3️⃣ 기본** | 자동 감지 | 모듈 루트 자동 탐색, 파일명 `.env` |

---

## 📝 환경 변수 우선순위

동일한 환경 변수가 여러 곳에 있을 때:

1. **OS 환경 변수** (최우선)
2. **`.env` 파일**
3. **`application.properties` 기본값**

**예시:**
```bash
# OS에서 설정
export DATABASE_PASSWORD=prod-password

# .env 파일에는
DATABASE_PASSWORD=dev-password

# 결과: prod-password (OS 변수가 최우선) ✅
```

---

## ✅ 체크리스트

**새 프로젝트 시작:**
- [ ] 의존성 추가 (`implementation "me.muheun:spring-dotenv:1.0.0"`)
- [ ] `.env` 파일 생성 (모듈 루트에 배치)
- [ ] `.env.example` 파일 생성 (템플릿)
- [ ] `.gitignore`에 `.env` 추가
- [ ] `application.yml`에서 `${VARIABLE}` 사용
- [ ] 실행 확인 (`./gradlew bootRun`)

**`.gitignore` 설정:**
```gitignore
# .env 파일만 무시
.env
!.env.example
```

---

## 🛡️ 보안 체크리스트

- [ ] `.env` 파일은 `.gitignore`에 추가되었는가?
- [ ] 민감한 정보는 `.env`에만 있는가?
- [ ] `.env.example`에는 구조만 있고 실제 값은 없는가?
- [ ] 프로덕션에서는 OS 환경 변수/시스템 프로퍼티 사용하는가?

**프로덕션 배포 권장사항:**
- ✅ Docker 컨테이너 환경 변수 사용
- ✅ Kubernetes Secret으로 관리
- ✅ CI/CD 파이프라인의 보안 변수 사용
- ✅ 시스템 프로퍼티로 경로 지정

---

## 📚 프로덕션 배포 예시

### Docker

```dockerfile
FROM openjdk:21
COPY build/libs/app.jar /app/app.jar
WORKDIR /app

# 환경 변수로 설정 (권장)
ENV DOTENV_DIRECTORY=/app/config
ENV DOTENV_FILENAME=.env

CMD ["java", "-jar", "app.jar"]
```

```bash
# 실행 시 환경 변수 주입
docker run -e DATABASE_PASSWORD=secret \
           -e API_KEY=xyz \
           myapp:1.0
```

### Kubernetes

```yaml
apiVersion: v1
kind: Secret
metadata:
  name: app-secrets
type: Opaque
stringData:
  DATABASE_PASSWORD: secret
  API_KEY: xyz
---
apiVersion: apps/v1
kind: Deployment
metadata:
  name: myapp
spec:
  template:
    spec:
      containers:
      - name: myapp
        image: myapp:1.0
        env:
        - name: DATABASE_PASSWORD
          valueFrom:
            secretKeyRef:
              name: app-secrets
              key: DATABASE_PASSWORD
        - name: API_KEY
          valueFrom:
            secretKeyRef:
              name: app-secrets
              key: API_KEY
```

---

## 📄 라이선스

MIT License - 자유롭게 사용하세요!

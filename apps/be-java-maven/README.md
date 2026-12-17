# pm2025008-kcd-cdi-be-java-maven

## Database

로컬 DB 환경(Oracle 19c + PostgreSQL 17)은 Docker Compose로 자동 구성됩니다.

> 상세 가이드: [.docker/database/README.md](../../.docker/database/README.md)

```bash
# DB 구동 + 스키마 자동 초기화
docker compose -f .docker/database/docker-compose.databases.yml up -d
```

| DB | 호스트 포트 | 주요 사용자 |
|----|-----------|-----------|
| Oracle 19c (ORCL) | 11521 | ngnp / gis |
| PostgreSQL 17 | 15432 | ngnp / postgres |

## Build & Run

```bash
# 개발 서버 실행
./mvnw spring-boot:run -Dspring-boot.run.profiles=cmn,dev

# 패키징
./mvnw clean package -DskipTests

# Docker 이미지
docker build -t kcd-cdi-be .
```

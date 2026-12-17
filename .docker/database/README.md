# 로컬 데이터베이스 환경 가이드

로컬 개발 환경의 DB 구동, 초기화, 검증, 시드 데이터 투입을 위한 통합 가이드입니다.

---

## Quick Start

```bash
# 프로젝트 루트에서 실행

# 1) DB 구동 + 스키마 자동 초기화
docker compose -f .docker/database/docker-compose.databases.yml up -d

# 2) init 컨테이너 완료 대기 (로그에서 "초기화 완료!" 메시지 확인)
docker compose -f .docker/database/docker-compose.databases.yml logs -f oracle19c-kcd-init postgres17-kcd-init

# 3) 스키마 검증 (PASS/FAIL 출력, FAIL 시 exit code 1)
docker compose -f .docker/database/docker-compose.db-verify.yml up --abort-on-container-exit

# 4) 개발용 시드 데이터 투입
docker compose -f .docker/database/docker-compose.seed.yml up -d
```

> **참고**: Step 2에서 Ctrl+C로 로그 확인을 종료해도 컨테이너는 계속 실행됩니다.

---

## Compose 파일 구성

### 1. docker-compose.databases.yml — DB 구동 + 스키마 초기화

Oracle 19c와 PostgreSQL 17을 구동하고, 마이그레이션 스크립트를 자동 실행합니다.

#### 컨테이너 구성

```
oracle19c-dir-init          Alpine: oradata 디렉토리 권한 세팅 (UID 54321)
       ↓ (service_completed_successfully)
oracle19c-kcd               Oracle 19c 본체 (포트 11521:1521)
       ↓ (depends_on)
oracle19c-kcd-init          init-oracle.sh → db-migrations/oracle/ 자동 스캔

postgres17-kcd              PostgreSQL 17 본체 (포트 15432:5432)
       ↓ (service_healthy, pg_isready)
postgres17-kcd-init         init-postgres.sh → db-migrations/postgres/ 자동 스캔
```

#### Oracle 초기화 규칙 (init-oracle.sh)

1. Oracle 준비 대기 (최대 60회 x 15초 = 15분)
2. `db-migrations/oracle/` 하위 디렉토리를 알파벳 순으로 순회
   - 각 디렉토리명 = 스키마(유저)명 (소문자로 변환)
   - `CREATE-USER-*.sql` → SYSDBA로 실행 (유저 생성)
   - 나머지 `*.sql` → 해당 스키마 유저로 실행 (테이블/객체 생성)
   - 패스워드 규칙: `유저명#123` (예: `gis` → `gis#123`)
3. 멱등성: 모든 SQL에 `WHENEVER SQLERROR CONTINUE` 자동 주입

#### PostgreSQL 초기화 규칙 (init-postgres.sh)

1. PostgreSQL 준비 대기 (최대 30회 x 10초 = 5분)
2. initdb 스크립트 실행 (DB/Role 생성)
   - `postgres17/initdb/0-ngnp-initdb.sql` → ngnp role/DB 생성, PostGIS 활성화
   - `postgres17/initdb/1-kcmco_cds-initdb.sql` → kcmco_cds DB 생성, PostGIS 활성화
3. `db-migrations/postgres/` 하위 디렉토리를 알파벳 순으로 순회
   - 각 디렉토리 내 `.db` 파일 → 대상 DB명 결정
   - 해당 디렉토리의 모든 `*.sql` → 대상 DB에 psql로 실행
4. 멱등성: `CREATE TABLE IF NOT EXISTS`, `ON CONFLICT DO NOTHING` 등 SQL 자체가 멱등

#### db-migrations 디렉토리 구조

```
db-migrations/
├── oracle/
│   ├── GIS/
│   │   ├── CREATE-USER-GIS.sql          GIS 유저 생성 (SYSDBA 실행)
│   │   └── V_LP_PA_CBND_LX.sql         전국 지적도 테이블 (GIS 유저 실행)
│   └── NGNP/
│       ├── CREATE-USER-NGNP.sql         NGNP 유저 생성 (SYSDBA 실행)
│       ├── TB_RLA_LDGR_BAS.sql
│       ├── TB_RLB_CHN_DTCT_LST.sql
│       ├── TB_RLB_CHN_DTCT_TOT.sql
│       └── TB_RLJ_TTL_EXMN_TRGT_MST.sql
└── postgres/
    ├── dabeeo/
    │   ├── .db                          → kcmco_cds (대상 DB)
    │   └── dabeeo-total.sql             tb_map_sheet_*, tb_pnu + 시드 데이터
    └── innopam/
        ├── .db                          → ngnp (대상 DB)
        └── *.sql                        LRM_CODE, LRM_CONT_PARTITION, TB_CDI_* 등
```

> **설계 원칙**: `db-migrations/` 가 단일 소스. init/verify 스크립트가 이 디렉토리를 직접 스캔하므로 별도 통합 SQL 파일을 수동 관리하지 않습니다.

---

### 2. docker-compose.db-verify.yml — 스키마 검증

`databases.yml`로 초기화한 스키마가 정상 적용되었는지 확인합니다.

**사전 조건**: `docker-compose.databases.yml`이 실행 중이어야 합니다 (`innopam-network` 필요).

```bash
docker compose -f .docker/database/docker-compose.db-verify.yml up --abort-on-container-exit
```

#### 검증 방식

| 대상 | 스크립트 | 판단 기준 |
|------|----------|----------|
| Oracle | `check-oracle.sh` | SQL 내 `CREATE USER` → DBA_USERS 확인, `CREATE VIEW` → DBA_VIEWS 확인, 그 외 → DBA_TABLES 확인 |
| PostgreSQL | `check-postgres.sh` | SQL 내 `CREATE TABLE` → information_schema.tables 확인, `CREATE VIEW` → information_schema.views 확인 |

> 두 스크립트 모두 `db-migrations/`를 직접 스캔하며, 파일명이 아닌 **SQL 내용**을 파싱하여 객체 유형을 판단합니다.

#### 결과 형식

```
[ PASS ] GIS.V_LP_PA_CBND_LX  (TABLE)
[ FAIL ] NGNP.TB_RLB_CHN_DTCT_TOT  (TABLE)

FAIL 이 하나라도 있으면 exit code 1 로 종료
```

---

### 3. docker-compose.seed.yml — 개발용 시드 데이터

`databases.yml`이 실행 중인 상태에서 테스트/개발 데이터를 투입합니다.

```bash
docker compose -f .docker/database/docker-compose.seed.yml up -d
```

#### 시드 대상

| 컨테이너 | 대상 테이블 | 방식 | 데이터 소스 |
|----------|------------|------|------------|
| `oracle-seed-lrm` | `GIS.V_LP_PA_CBND_LX` | Python (fiona + oracledb), 커스텀 Dockerfile 빌드 | `.docker/seed/dev/lrm-seed/lrm.shp` (SHP, SRID 5186) |
| `oracle-seed-ldgr` | `NGNP.TB_RLA_LDGR_BAS` | sqlplus로 SQL 실행 | `.docker/seed/dev/ldgr-seed/seed-TB_RLA_LDGR_BAS.sql` |

> **멱등성**: 두 시드 모두 DELETE → INSERT 방식으로 재실행해도 안전합니다.

---

## 네트워크

`innopam-network`는 `docker-compose.databases.yml`에서 생성되며, `db-verify.yml`과 `seed.yml`에서 `external: true`로 참조합니다.

```yaml
# docker-compose.databases.yml
networks:
  innopam-network:
    name: innopam-network   # 프로젝트명 접두어 없이 고정
    driver: bridge
```

> `name:`을 명시하지 않으면 Docker Compose가 디렉토리명을 접두어로 붙여 (`database_innopam-network`) verify/seed 컨테이너에서 네트워크를 찾지 못합니다.

---

## 볼륨 구조

```
.docker/database/
├── oracle19c/
│   ├── oradata/           Oracle 데이터 파일 (UID 54321 소유 필요, dir-init이 세팅)
│   ├── init/              init-oracle.sh (read-only 마운트)
│   ├── check/             check-oracle.sh (read-only 마운트)
│   └── seed/              Dockerfile + seed-lrm.py (LRM SHP 적재)
├── postgres17/
│   ├── data/              PostgreSQL 데이터 파일
│   ├── initdb/            DB/Role 생성 SQL (0-ngnp-initdb.sql, 1-kcmco_cds-initdb.sql)
│   ├── init/              init-postgres.sh (read-only 마운트)
│   └── check/             check-postgres.sh (read-only 마운트)

.docker/seed/dev/
├── lrm-seed/              LRM Shape 파일 (lrm.shp 등)
└── ldgr-seed/             seed-TB_RLA_LDGR_BAS.sql
```

---

## 인증 정보

| DB | 사용자 | 비밀번호 | 권한 | 용도 |
|----|--------|---------|------|------|
| Oracle (ORCL) | sys | oracle | SYSDBA | 관리/유저 생성 |
| Oracle (ORCL) | gis | gis#123 | CONNECT, RESOURCE, DBA | 지적도 데이터 |
| Oracle (ORCL) | ngnp | ngnp#123 | CONNECT, RESOURCE, DBA | 국유재산 업무 |
| PostgreSQL | postgres | postgres | SUPERUSER | 관리/DB 생성 |
| PostgreSQL (ngnp) | ngnp | ngnp#123 | SUPERUSER | 국유재산 업무 |
| PostgreSQL (kcmco_cds) | postgres | postgres | SUPERUSER | 다비오 AI 데이터 |

---

## 포트 매핑

| DB | 호스트 포트 | 컨테이너 포트 |
|----|-----------|-------------|
| Oracle 19c | 11521 | 1521 |
| PostgreSQL 17 | 15432 | 5432 |

---

## 마이그레이션 추가 방법

### Oracle 테이블 추가

1. `db-migrations/oracle/{스키마명}/` 디렉토리에 SQL 파일 추가
   - 새 스키마인 경우 `CREATE-USER-{스키마명}.sql` 도 함께 생성
2. SQL 내에 `CREATE TABLE`, `CREATE VIEW` 등 DDL 작성
3. `WHENEVER SQLERROR CONTINUE`는 init 스크립트가 자동 주입하므로 SQL에 넣지 않아도 됨

### PostgreSQL 테이블 추가

1. `db-migrations/postgres/{그룹명}/` 디렉토리에 SQL 파일 추가
   - 새 그룹인 경우 `.db` 파일에 대상 DB명 기재
2. `CREATE TABLE IF NOT EXISTS` 등 멱등한 SQL 작성 권장

---

## 트러블슈팅

### Oracle init 컨테이너가 계속 재시작됨

Oracle 19c는 최초 기동 시 데이터 파일을 생성하는 데 수 분이 소요됩니다.
init 컨테이너는 `restart: on-failure:30`으로 설정되어 Oracle이 준비될 때까지 자동 재시도합니다.
`docker logs oracle19c-kcd`에서 `DATABASE IS READY TO USE!` 메시지를 확인하세요.

### db-verify에서 네트워크를 찾지 못함

```
network innopam-network declared as external, but could not be found
```

`docker-compose.databases.yml`이 먼저 실행되어 있어야 합니다.
네트워크 존재 확인: `docker network ls | grep innopam`

### oradata 권한 오류

Oracle 이미지는 `oradata` 디렉토리가 UID 54321 소유여야 합니다.
`oracle19c-dir-init` 컨테이너가 자동으로 처리하지만, 수동으로 해결하려면:

```bash
sudo chown -R 54321:54321 .docker/database/oracle19c/oradata
sudo chmod -R 775 .docker/database/oracle19c/oradata
```

### 전체 초기화 (데이터 삭제 후 재구축)

```bash
# 컨테이너 중지 및 제거
docker compose -f .docker/database/docker-compose.databases.yml down

# 데이터 디렉토리 삭제
sudo rm -rf .docker/database/oracle19c/oradata
sudo rm -rf .docker/database/postgres17/data

# 재구축
docker compose -f .docker/database/docker-compose.databases.yml up -d
```

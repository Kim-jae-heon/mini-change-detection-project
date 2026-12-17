#!/bin/bash
# PostgreSQL 17 초기화 스크립트
# - PostgreSQL이 준비될 때까지 대기 후 db-migrations/postgres 디렉토리를 자동 스캔하여 실행
# - DB 매핑 규칙: 각 디렉토리의 .db 파일에 대상 DB명을 기재
# - 멱등성: psql 기본 동작(ON_ERROR_STOP 미설정)으로 오류 시 계속 진행 (이미 존재하는 객체 무시)

set -e

PG_HOST="${PGHOST:-postgres17-kcd}"
PG_PORT="${PGPORT:-5432}"
PG_USER="${PGUSER:-postgres}"
export PGPASSWORD="${PGPASSWORD:-postgres}"
INITDB_SCRIPTS_DIR="/initdb-scripts"
DB_MIGRATIONS_DIR="/db-migrations/postgres"
MAX_RETRIES=30
RETRY_INTERVAL=10

# -------------------------------------------------------
# PostgreSQL 준비 대기
# -------------------------------------------------------
wait_for_postgres() {
  local retry=0
  echo "[$(date '+%H:%M:%S')] PostgreSQL 준비 대기 중 (최대 ${MAX_RETRIES}회 × ${RETRY_INTERVAL}s)..."

  until pg_isready -h "$PG_HOST" -p "$PG_PORT" -U "$PG_USER" -q; do
    retry=$((retry + 1))
    if [ $retry -ge $MAX_RETRIES ]; then
      echo "[$(date '+%H:%M:%S')] ERROR: PostgreSQL 준비 시간 초과. 종료합니다."
      exit 1
    fi
    echo "[$(date '+%H:%M:%S')] 대기 중... (${retry}/${MAX_RETRIES}) - ${RETRY_INTERVAL}초 후 재시도"
    sleep $RETRY_INTERVAL
  done

  echo "[$(date '+%H:%M:%S')] PostgreSQL 준비 완료!"
}

# -------------------------------------------------------
# SQL 파일 실행
# -------------------------------------------------------
run_sql() {
  local db="$1"
  local sql_file="$2"
  echo "[$(date '+%H:%M:%S')] 실행 (${db}): ${sql_file}"
  psql -h "$PG_HOST" -p "$PG_PORT" -U "$PG_USER" -d "$db" -f "$sql_file"
  echo "[$(date '+%H:%M:%S')] 완료: ${sql_file}"
}

# -------------------------------------------------------
# 메인 실행
# -------------------------------------------------------
wait_for_postgres

echo ""
echo "========================================="
echo " PostgreSQL 스키마 초기화 시작"
echo "========================================="

echo ""
echo "--- [1/2] DB/Role 생성 ---"
run_sql "postgres" "${INITDB_SCRIPTS_DIR}/0-ngnp-initdb.sql"
run_sql "postgres" "${INITDB_SCRIPTS_DIR}/1-kcmco_cds-initdb.sql"

echo ""
echo "--- [2/2] 테이블 생성 (db-migrations/postgres 자동 스캔) ---"
for dir in $(find "${DB_MIGRATIONS_DIR}" -mindepth 1 -maxdepth 1 -type d | sort); do
  db_file="${dir}/.db"
  if [ ! -f "$db_file" ]; then
    echo "[WARN] .db 파일 없음, 건너뜀: ${dir}"
    continue
  fi
  target_db=$(tr -d '[:space:]' < "$db_file")
  echo "[$(date '+%H:%M:%S')] === 디렉토리: $(basename "$dir") → DB: ${target_db} ==="
  for sql_file in $(find "$dir" -maxdepth 1 -name "*.sql" | sort); do
    run_sql "$target_db" "$sql_file"
  done
done

echo ""
echo "========================================="
echo " PostgreSQL 초기화 완료!"
echo "========================================="

#!/bin/bash
# PostgreSQL 스키마 검증 스크립트
# - db-migrations/postgres 디렉토리를 자동 스캔하여 각 테이블이 실제로 존재하는지 확인
# - init-postgres.sh 와 동일한 규칙으로 대상 DB 및 테이블명을 도출:
#     .db 파일        → 대상 DB명
#     단일 *.sql 파일 → 파일명 = 테이블명
#     복합 *.sql 파일 → SQL 내 CREATE TABLE 구문을 파싱하여 테이블명 추출

PG_HOST="${PGHOST:-postgres17-kcd}"
PG_PORT="${PGPORT:-5432}"
PG_USER="${PGUSER:-postgres}"
export PGPASSWORD="${PGPASSWORD:-postgres}"
DB_MIGRATIONS_DIR="/db-migrations/postgres"
MAX_RETRIES=30
RETRY_INTERVAL=10

PASS=0
FAIL=0
ERRORS=()

# -------------------------------------------------------
# PostgreSQL 연결 대기
# -------------------------------------------------------
wait_for_postgres() {
  local retry=0
  echo "[$(date '+%H:%M:%S')] PostgreSQL 연결 대기 중 (최대 ${MAX_RETRIES}회 × ${RETRY_INTERVAL}s)..."

  until pg_isready -h "$PG_HOST" -p "$PG_PORT" -U "$PG_USER" -q; do
    retry=$((retry + 1))
    if [ $retry -ge $MAX_RETRIES ]; then
      echo "[$(date '+%H:%M:%S')] ERROR: PostgreSQL 연결 시간 초과. 종료합니다."
      exit 1
    fi
    echo "[$(date '+%H:%M:%S')] 대기 중... (${retry}/${MAX_RETRIES}) - ${RETRY_INTERVAL}초 후 재시도"
    sleep $RETRY_INTERVAL
  done

  echo "[$(date '+%H:%M:%S')] PostgreSQL 연결 완료!"
}

# -------------------------------------------------------
# 테이블/뷰 존재 여부 확인
# -------------------------------------------------------
check_table_exists() {
  local db="$1"
  local table_lower="$2"
  local result
  result=$(psql -h "$PG_HOST" -p "$PG_PORT" -U "$PG_USER" -d "$db" -tAc \
    "SELECT 'EXISTS' FROM information_schema.tables \
     WHERE table_name='${table_lower}' AND table_type='BASE TABLE' \
       AND table_schema NOT IN ('pg_catalog','information_schema') \
     LIMIT 1;" 2>/dev/null)
  [ "$result" = "EXISTS" ]
}

check_view_exists() {
  local db="$1"
  local view_lower="$2"
  local result
  result=$(psql -h "$PG_HOST" -p "$PG_PORT" -U "$PG_USER" -d "$db" -tAc \
    "SELECT 'EXISTS' FROM information_schema.views \
     WHERE table_name='${view_lower}' \
       AND table_schema NOT IN ('pg_catalog','information_schema') \
     LIMIT 1;" 2>/dev/null)
  [ "$result" = "EXISTS" ]
}

# -------------------------------------------------------
# SQL 파일에서 CREATE TABLE / CREATE VIEW 대상 객체명 추출
# 출력 형식: "TABLE 객체명" 또는 "VIEW 객체명"
# -------------------------------------------------------
extract_object_names() {
  local sql_file="$1"
  grep -iE 'CREATE[[:space:]]+(TABLE|VIEW|OR[[:space:]]+REPLACE[[:space:]]+VIEW)' "$sql_file" \
    | awk '{
        obj_type = ""
        for (i = 1; i <= NF; i++) {
          t = tolower($i)
          if (t == "table") { obj_type = "TABLE"; name = $(i+1); break }
          if (t == "view")  { obj_type = "VIEW";  name = $(i+1); break }
        }
        if (obj_type == "") next
        # IF NOT EXISTS 처리
        if (tolower(name) == "if") {
          if (obj_type == "TABLE") name = $(i+4)
          else                     name = $(i+4)
        }
        # schema.table 형식에서 마지막 부분만 추출
        n = split(name, parts, /\./)
        name = (n > 0) ? parts[n] : name
        gsub(/[^a-zA-Z0-9_]/, "", name)
        if (name != "") print obj_type " " tolower(name)
      }'
}

# -------------------------------------------------------
# 결과 출력
# -------------------------------------------------------
report() {
  local status="$1"
  local label="$2"
  if [ "$status" = "PASS" ]; then
    echo "  [ PASS ] ${label}"
    PASS=$((PASS + 1))
  else
    echo "  [ FAIL ] ${label}"
    FAIL=$((FAIL + 1))
    ERRORS+=("${label}")
  fi
}

# -------------------------------------------------------
# 메인
# -------------------------------------------------------
wait_for_postgres

echo ""
echo "========================================="
echo " PostgreSQL 스키마 검증 시작"
echo "========================================="

for dir in $(find "${DB_MIGRATIONS_DIR}" -mindepth 1 -maxdepth 1 -type d | sort); do
  db_file="${dir}/.db"
  if [ ! -f "$db_file" ]; then
    echo "[WARN] .db 파일 없음, 건너뜀: ${dir}"
    continue
  fi
  target_db=$(tr -d '[:space:]' < "$db_file")
  dir_name=$(basename "$dir")

  echo ""
  echo "--- 디렉토리: ${dir_name} → DB: ${target_db} ---"

  for sql_file in $(find "$dir" -maxdepth 1 -name "*.sql" | sort); do
    sql_filename=$(basename "$sql_file" .sql)

    while IFS= read -r line; do
      [ -z "$line" ] && continue
      obj_type="${line%% *}"
      obj_name="${line#* }"

      if [ "$obj_type" = "VIEW" ]; then
        if check_view_exists "$target_db" "$obj_name"; then
          report "PASS" "${target_db}.${obj_name}  (VIEW, from ${sql_filename}.sql)"
        else
          report "FAIL" "${target_db}.${obj_name}  (VIEW, from ${sql_filename}.sql)"
        fi
      else
        if check_table_exists "$target_db" "$obj_name"; then
          report "PASS" "${target_db}.${obj_name}  (TABLE, from ${sql_filename}.sql)"
        else
          report "FAIL" "${target_db}.${obj_name}  (TABLE, from ${sql_filename}.sql)"
        fi
      fi
    done < <(extract_object_names "$sql_file")
  done
done

echo ""
echo "========================================="
echo " PostgreSQL 검증 결과:  PASS=${PASS}  FAIL=${FAIL}"
echo "========================================="

if [ ${#ERRORS[@]} -gt 0 ]; then
  echo ""
  echo "미존재 테이블 목록:"
  for err in "${ERRORS[@]}"; do
    echo "  - ${err}"
  done
fi

if [ $FAIL -gt 0 ]; then
  exit 1
fi

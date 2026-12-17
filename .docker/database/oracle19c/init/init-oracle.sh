#!/bin/bash
# Oracle 19c 초기화 스크립트
# - Oracle이 준비될 때까지 대기 후 db-migrations/oracle 디렉토리를 자동 스캔하여 실행
# - 파일 규칙: CREATE-USER-*.sql → SYSDBA 실행 / 나머지 → 스키마 유저 실행
# - 유저명 규칙: 디렉토리명 소문자 = 유저명, 패스워드 = 유저명#123
# - 멱등성: WHENEVER SQLERROR CONTINUE + EXIT; 자동 주입
# - SQL 파일 끝에 줄바꿈이 없어도 EXIT; 가 마지막 문장에 붙지 않도록 빈 줄(echo)을 먼저 넣음

set -e

ORACLE_HOST="${ORACLE_HOST:-oracle19c-kcd}"
ORACLE_PORT="${ORACLE_PORT:-1521}"
ORACLE_SID="${ORACLE_SID:-ORCL}"
ORACLE_SYS_PWD="${ORACLE_PWD:-oracle}"
DB_MIGRATIONS_DIR="/db-migrations/oracle"
MAX_RETRIES=60
RETRY_INTERVAL=15

# -------------------------------------------------------
# Oracle 준비 대기
# -------------------------------------------------------
wait_for_oracle() {
  local retry=0
  echo "[$(date '+%H:%M:%S')] Oracle 준비 대기 중 (최대 ${MAX_RETRIES}회 × ${RETRY_INTERVAL}s)..."

  until sqlplus -s "sys/${ORACLE_SYS_PWD}@//${ORACLE_HOST}:${ORACLE_PORT}/${ORACLE_SID}" as sysdba <<'HEALTH_CHECK' 2>&1 | grep -q "ORACLE_READY"
SET PAGESIZE 0
SET FEEDBACK OFF
SET HEADING OFF
SELECT 'ORACLE_READY' FROM DUAL;
EXIT;
HEALTH_CHECK
  do
    retry=$((retry + 1))
    if [ $retry -ge $MAX_RETRIES ]; then
      echo "[$(date '+%H:%M:%S')] ERROR: Oracle 준비 시간 초과. 종료합니다."
      exit 1
    fi
    echo "[$(date '+%H:%M:%S')] 대기 중... (${retry}/${MAX_RETRIES}) - ${RETRY_INTERVAL}초 후 재시도"
    sleep $RETRY_INTERVAL
  done

  echo "[$(date '+%H:%M:%S')] Oracle 준비 완료!"
}

# -------------------------------------------------------
# SYSDBA로 SQL 파일 실행
# WHENEVER SQLERROR CONTINUE: 객체 중복 등 오류 무시하고 계속 진행 (멱등성)
# EXIT; 자동 주입: sqlplus hanging 방지
# -------------------------------------------------------
run_sql_as_sysdba() {
  local sql_file="$1"
  echo "[$(date '+%H:%M:%S')] 실행 (SYSDBA): ${sql_file}"
  { echo "WHENEVER SQLERROR CONTINUE"; cat "$sql_file"; echo; echo "EXIT;"; } \
    | sqlplus -s "sys/${ORACLE_SYS_PWD}@//${ORACLE_HOST}:${ORACLE_PORT}/${ORACLE_SID}" as sysdba
  echo "[$(date '+%H:%M:%S')] 완료: ${sql_file}"
}

# -------------------------------------------------------
# 일반 사용자로 SQL 파일 실행
# -------------------------------------------------------
run_sql_as_user() {
  local user="$1"
  local pass="$2"
  local sql_file="$3"
  echo "[$(date '+%H:%M:%S')] 실행 (${user}): ${sql_file}"
  { echo "WHENEVER SQLERROR CONTINUE"; cat "$sql_file"; echo; echo "EXIT;"; } \
    | sqlplus -s "${user}/\"${pass}\"@//${ORACLE_HOST}:${ORACLE_PORT}/${ORACLE_SID}"
  echo "[$(date '+%H:%M:%S')] 완료: ${sql_file}"
}

# -------------------------------------------------------
# 스키마 디렉토리 자동 처리
# - 디렉토리명 소문자 = 유저명, 패스워드 = 유저명#123
# - CREATE-USER-*.sql : SYSDBA로 실행
# - 나머지 *.sql      : 스키마 유저로 실행
# -------------------------------------------------------
run_schema() {
  local schema_dir="$1"
  local schema_user
  schema_user=$(basename "$schema_dir" | tr '[:upper:]' '[:lower:]')
  local schema_pass="${schema_user}#123"

  echo "[$(date '+%H:%M:%S')] === 스키마: ${schema_user} (${schema_dir}) ==="

  for sql_file in $(find "$schema_dir" -maxdepth 1 -name "CREATE-USER-*.sql" | sort); do
    run_sql_as_sysdba "$sql_file"
  done

  for sql_file in $(find "$schema_dir" -maxdepth 1 -name "*.sql" ! -name "CREATE-USER-*.sql" | sort); do
    run_sql_as_user "$schema_user" "$schema_pass" "$sql_file"
  done
}

# -------------------------------------------------------
# 메인 실행: db-migrations/oracle 하위 디렉토리 자동 스캔
# -------------------------------------------------------
wait_for_oracle

echo ""
echo "========================================="
echo " Oracle 스키마 초기화 시작"
echo "========================================="

for schema_dir in $(find "${DB_MIGRATIONS_DIR}" -mindepth 1 -maxdepth 1 -type d | sort); do
  echo ""
  run_schema "$schema_dir"
done

echo ""
echo "========================================="
echo " Oracle 초기화 완료!"
echo "========================================="

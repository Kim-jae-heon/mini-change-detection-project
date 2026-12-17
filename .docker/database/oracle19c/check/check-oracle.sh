#!/bin/bash
# Oracle 스키마 검증 스크립트
# - db-migrations/oracle 디렉토리를 자동 스캔하여 각 객체(USER/TABLE/VIEW)가 실제로 존재하는지 확인
# - init-oracle.sh 와 동일한 규칙으로 대상 객체를 도출:
#     CREATE-USER-*.sql → 유저 존재 여부
#     V_*.sql           → VIEW 존재 여부
#     나머지 *.sql      → TABLE 존재 여부

ORACLE_HOST="${ORACLE_HOST:-oracle19c-kcd}"
ORACLE_PORT="${ORACLE_PORT:-1521}"
ORACLE_SID="${ORACLE_SID:-ORCL}"
ORACLE_SYS_PWD="${ORACLE_PWD:-oracle}"
DB_MIGRATIONS_DIR="/db-migrations/oracle"
MAX_RETRIES=60
RETRY_INTERVAL=15

PASS=0
FAIL=0
ERRORS=()

# -------------------------------------------------------
# Oracle 연결 대기
# -------------------------------------------------------
wait_for_oracle() {
  local retry=0
  echo "[$(date '+%H:%M:%S')] Oracle 연결 대기 중 (최대 ${MAX_RETRIES}회 × ${RETRY_INTERVAL}s)..."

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
      echo "[$(date '+%H:%M:%S')] ERROR: Oracle 연결 시간 초과. 종료합니다."
      exit 1
    fi
    echo "[$(date '+%H:%M:%S')] 대기 중... (${retry}/${MAX_RETRIES}) - ${RETRY_INTERVAL}초 후 재시도"
    sleep $RETRY_INTERVAL
  done

  echo "[$(date '+%H:%M:%S')] Oracle 연결 완료!"
}

# -------------------------------------------------------
# SYSDBA 쿼리 실행 (단일 행 결과 반환)
# -------------------------------------------------------
query_sysdba() {
  sqlplus -s "sys/${ORACLE_SYS_PWD}@//${ORACLE_HOST}:${ORACLE_PORT}/${ORACLE_SID}" as sysdba <<EOF
SET PAGESIZE 0
SET FEEDBACK OFF
SET HEADING OFF
$1
EXIT;
EOF
}

check_user_exists() {
  local username_upper="$1"
  query_sysdba "SELECT 'EXISTS' FROM DBA_USERS WHERE USERNAME='${username_upper}';" 2>/dev/null | grep -q "EXISTS"
}

check_table_exists() {
  local owner_upper="$1"
  local table_upper="$2"
  query_sysdba "SELECT 'EXISTS' FROM DBA_TABLES WHERE OWNER='${owner_upper}' AND TABLE_NAME='${table_upper}';" 2>/dev/null | grep -q "EXISTS"
}

check_view_exists() {
  local owner_upper="$1"
  local view_upper="$2"
  query_sysdba "SELECT 'EXISTS' FROM DBA_VIEWS WHERE OWNER='${owner_upper}' AND VIEW_NAME='${view_upper}';" 2>/dev/null | grep -q "EXISTS"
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
wait_for_oracle

echo ""
echo "========================================="
echo " Oracle 스키마 검증 시작"
echo "========================================="

for schema_dir in $(find "${DB_MIGRATIONS_DIR}" -mindepth 1 -maxdepth 1 -type d | sort); do
  schema_name=$(basename "$schema_dir")
  schema_user_upper=$(echo "$schema_name" | tr '[:lower:]' '[:upper:]')

  echo ""
  echo "--- 스키마: ${schema_user_upper} ---"

  # 유저 존재 확인
  if check_user_exists "$schema_user_upper"; then
    report "PASS" "USER ${schema_user_upper}"
  else
    report "FAIL" "USER ${schema_user_upper}"
  fi

  # 각 SQL 파일에 대응하는 객체 존재 확인 (CREATE-USER-*.sql 제외)
  for sql_file in $(find "$schema_dir" -maxdepth 1 -name "*.sql" ! -name "CREATE-USER-*.sql" | sort); do
    obj_name=$(basename "$sql_file" .sql | tr '[:lower:]' '[:upper:]')

    if grep -qiE 'CREATE[[:space:]]+(OR[[:space:]]+REPLACE[[:space:]]+)?VIEW' "$sql_file"; then
      if check_view_exists "$schema_user_upper" "$obj_name"; then
        report "PASS" "${schema_user_upper}.${obj_name}  (VIEW)"
      else
        report "FAIL" "${schema_user_upper}.${obj_name}  (VIEW)"
      fi
    else
      if check_table_exists "$schema_user_upper" "$obj_name"; then
        report "PASS" "${schema_user_upper}.${obj_name}  (TABLE)"
      else
        report "FAIL" "${schema_user_upper}.${obj_name}  (TABLE)"
      fi
    fi
  done
done

echo ""
echo "========================================="
echo " Oracle 검증 결과:  PASS=${PASS}  FAIL=${FAIL}"
echo "========================================="

if [ ${#ERRORS[@]} -gt 0 ]; then
  echo ""
  echo "미존재 객체 목록:"
  for err in "${ERRORS[@]}"; do
    echo "  - ${err}"
  done
fi

if [ $FAIL -gt 0 ]; then
  exit 1
fi

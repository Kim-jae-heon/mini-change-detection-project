#!/usr/bin/env bash
# 데모 DB 시드: 지적도·국유재산 원장 더미를 Oracle에 넣고, 지적도를 PostgreSQL로 동기화해 둔다.
# - 시나리오 실행 전 '지적도가 이미 동기화된 상태'를 만드는 준비 작업 (시나리오에는 동기화 단계 없음)
# - 여러 번 실행해도 안전: 시드는 DELETE 후 INSERT, 동기화는 오늘 날짜 파티션 기준
#
# 사전 조건: docker-compose.databases.yml(DB)과 .docker/docker-compose.yml(BE)이 떠 있어야 함
# 실행: bash .docker/database/seed-demo.sh   (저장소 루트에서)
set -euo pipefail
# 어떤 명령에서 멈췄는지 항상 보이게 (set -e는 실패한 명령을 알려 주지 않음)
trap 'rc=$?; echo; echo "✖ 실패: ${BASH_SOURCE[0]##*/} ${LINENO}번째 줄 (종료 코드 ${rc})"; echo "  명령: ${BASH_COMMAND}"' ERR
# 시드 compose는 DB compose와 같은 폴더(같은 프로젝트명)라 DB 컨테이너를 orphan으로 경고함 → 숨김
export COMPOSE_IGNORE_ORPHANS=True
cd "$(dirname "$0")"
BE="${BE_URL:-http://127.0.0.1:8191}"
API="$BE/api/kcd/cdi"
YMD="$(date +%Y%m%d)"

step() { printf '\n\033[1m[%s] %s\033[0m\n' "$(date +%H:%M:%S)" "$*"; }

step "1/5 BE 상태 확인 ($BE)"
curl -sf "$BE/actuator/health" | grep -q '"UP"' || { echo "BE가 응답하지 않습니다. 먼저 BE를 띄우세요."; exit 1; }

step "2/5 PostgreSQL 원장 사본 초기화"
# 원장 사본(tb_rla_ldgr_bas_cont/_mst)은 파이프라인 NAT_PROP 단계가 '오늘 동기화 기록(mst)이 없을 때' Oracle에서 다시 가져온다.
# 빈 사본이 오늘 날짜로 남아 있으면 그날은 다시 가져오지 않으므로, Oracle 시드 성공 여부와 무관하게 먼저 비운다.
PSQL=(docker exec -i postgres17-kcd psql -U postgres -d ngnp -v ON_ERROR_STOP=1 -At)
echo "  비우기 전: cont $("${PSQL[@]}" -c 'SELECT count(*) FROM tb_rla_ldgr_bas_cont') 건 / mst $("${PSQL[@]}" -c 'SELECT count(*) FROM tb_rla_ldgr_bas_mst') 건"
"${PSQL[@]}" -c "DELETE FROM tb_rla_ldgr_bas_cont; DELETE FROM tb_rla_ldgr_bas_mst;" >/dev/null
after_cont="$("${PSQL[@]}" -c 'SELECT count(*) FROM tb_rla_ldgr_bas_cont')"; after_mst="$("${PSQL[@]}" -c 'SELECT count(*) FROM tb_rla_ldgr_bas_mst')"
echo "  비운 후  : cont ${after_cont} 건 / mst ${after_mst} 건"
[ "$after_cont" = "0" ] && [ "$after_mst" = "0" ] || { echo "사본을 비우지 못했습니다."; exit 1; }

step "3/5 Oracle 시드: 지적도(GIS.V_LP_PA_CBND_LX) → 원장(NGNP.TB_RLA_LDGR_BAS)"
echo "  [지적도] sqlplus로 적재 (2,745필지, 1~2분)"
docker compose -f docker-compose.seed.yml run --rm --no-deps -T oracle-seed-lrm
echo "  [원장] 컨테이너 실행"
docker compose -f docker-compose.seed.yml run --rm --no-deps -T oracle-seed-ldgr

step "4/5 지적도 동기화 (Oracle → PostgreSQL, 일자 $YMD)"
curl -sf -X POST "$API/chn/lrm/$YMD/sync-from" -H 'Content-Type: application/json' -d '{"reqEpno":"SEED","reqIp":"127.0.0.1"}' >/dev/null
for i in $(seq 1 120); do
  status="$(curl -sf "$API/chn/lrm/mast" | grep -o '"syncStatus":"[A-Z]*"' | cut -d'"' -f4 || true)"
  printf '  %3ds  syncStatus=%s\n' $((i*5)) "${status:--}"
  [ "$status" = "DONE" ] && break
  [ "$status" = "ERROR" ] && { echo "동기화 실패: .docker/logs/app.log 를 확인하세요."; exit 1; }
  sleep 5
done
[ "${status:-}" = "DONE" ] || { echo "10분 안에 동기화가 끝나지 않았습니다."; exit 1; }

step "5/5 결과 확인"
docker exec -i postgres17-kcd psql -U postgres -d ngnp -At -F ' | ' <<'SQL'
SELECT 'PostgreSQL 지적도(lrm_cont_partition) ' || lrm_sync_ymd, count(*) FROM lrm_cont_partition GROUP BY lrm_sync_ymd ORDER BY 1;
SQL
docker exec -i oracle19c-kcd bash -c 'sqlplus -s "sys/\"${ORACLE_PASSWORD}\"@//localhost:1521/FREEPDB1" as sysdba' <<'SQL'
SET HEADING OFF FEEDBACK OFF
SELECT 'Oracle 지적도 ' || COUNT(*) FROM GIS.V_LP_PA_CBND_LX;
SELECT 'Oracle 원장(토지대장, BE가 가져오는 대상) ' || COUNT(*) FROM NGNP.TB_RLA_LDGR_BAS WHERE del_yn = 'N' AND SUBSTR(ldgno, 9, 1) = 'A';
SQL
echo "완료. 이제 가이드의 시나리오 A를 2단계부터 다시 실행하면 PNU 매핑·국유재산 판정 결과가 나옵니다."

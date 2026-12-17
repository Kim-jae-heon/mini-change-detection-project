/**
 * 변화탐지 회차 처리 흐름 — BE 코드 기준
 * - ChnController.chnDetectMastRegist (동기 검증 → 응답 → 별도 스레드로 파이프라인)
 * - ChnServiceImpl.chnDetectMastExcnStepAll (READY → LOAD → MPNG → NAT_PROP → DONE)
 * - 진행률·단계 코드는 ChnDetectExcnStep enum 값
 */
export type FlowKey = "regist" | "READY" | "LOAD" | "MPNG" | "NAT_PROP" | "DONE" | "query";

export interface FlowStep {
  key: FlowKey;
  title: string;
  sub: string;
  code?: string; // excnStepCd
  pgrt?: string; // 진행률
  db: ("PG" | "ORA" | "CDS" | "FILE")[];
  what: string;
  internals: string[];
  tables: string[];
}

export const FLOW: FlowStep[] = [
  {
    key: "regist",
    title: "등록·검증",
    sub: "동기 처리",
    db: ["PG"],
    what: "요청을 검증하고 회차 마스터를 만든 뒤, 응답을 먼저 돌려주고 파이프라인을 별도 스레드에서 시작합니다.",
    internals: [
      "필수값 검사: reqEpno·reqIp·pathNm·chnDtctId·cprsYr·crtrYr·chnDtctSno",
      "전국 단위가 아니면 prevChnDtctId가 같은 연도의 '삭제되지 않은 최신 회차'와 일치해야 함",
      "지적도(LRM) 동기화가 RUNNING/ERROR면 등록 차단",
      "chnDtctId 중복, (비교연도·기준연도·순번) 중복 차단",
      "마스터 INSERT 후 탐지 결과 폴더가 없으면 마스터를 다시 삭제(롤백)하고 오류 반환",
    ],
    tables: ["tb_cdi_chn_dtct_mst", "tb_cdi_chn_dtct_mst_excn", "tb_cdi_api_log"],
  },
  {
    key: "READY",
    title: "준비",
    sub: "5%",
    code: "1",
    pgrt: "5",
    db: ["PG", "CDS"],
    what: "같은 회차를 다시 돌려도 결과가 겹치지 않도록 이전 처리 결과를 정리합니다.",
    internals: [
      "회차의 이전 판정·PNU 매핑·탐지 객체·파일 이력 삭제 (재실행 멱등성)",
      "연계 파이프라인 상태 테이블에 RUNNING 기록 (외부 시스템이 진행 상황 조회)",
    ],
    tables: ["tb_cdi_chn_dtct_mst_excn", "tb_cdi_pipeline_status (kcmco_cds)"],
  },
  {
    key: "LOAD",
    title: "입력",
    sub: "50%",
    code: "2",
    pgrt: "50",
    db: ["FILE", "PG"],
    what: "탐지 결과 폴더를 도엽(지도 한 장) 단위로 돌며 GeoJSON/SHP 객체를 적재합니다.",
    internals: [
      "회차 전용 파티션 테이블이 없으면 생성",
      "도엽 폴더마다 .geojson/.shp 파일을 읽어 1,000건 단위 배치 INSERT",
      "변화 전·후 분류코드로 변화유형 산정 (같으면 면적변화, 다르면 분류변화, 한쪽 없으면 검출불가)",
      "도엽 목록과 파일별 적재 건수 기록, 회차 탐지 건수 갱신",
    ],
    tables: ["tb_cdi_chn_dtct_cont_partition", "tb_cdi_chn_dtct_mpqd_lst", "tb_cdi_chn_dtct_mst_files"],
  },
  {
    key: "MPNG",
    title: "매핑",
    sub: "60%",
    code: "3",
    pgrt: "60",
    db: ["PG"],
    what: "탐지 폴리곤과 지적도 필지를 공간 교차(PostGIS)해 어떤 필지(PNU)에 걸치는지 계산합니다.",
    internals: [
      "회차의 기존 PNU 매핑 삭제 후 재생성",
      "탐지 폴리곤 ∩ 지적도 필지 → 필지 면적·교차 면적과 함께 저장",
      "회차 PNU 매핑 건수 갱신",
    ],
    tables: ["tb_cdi_pnu_dtct_mpng_partition", "lrm_cont_partition"],
  },
  {
    key: "NAT_PROP",
    title: "국유재산",
    sub: "75→85%",
    code: "6",
    pgrt: "75",
    db: ["ORA", "PG"],
    what: "국유재산 원장과 매핑 결과를 결합해 '국유재산 위에서 일어난 변화'만 판정 대상으로 만듭니다.",
    internals: [
      "오늘 동기화된 원장이 없으면 Oracle 원장(NGNP.TB_RLA_LDGR_BAS)을 PostgreSQL로 가져옴 (75%)",
      "PNU 매핑 × 원장 → 판정 목록(TB_RLB_CHN_DTCT_LST) 생성 (85%)",
      "회차 판정 건수 갱신, 집계(TB_RLB_CHN_DTCT_TOT) 생성",
    ],
    tables: ["tb_rla_ldgr_bas_cont", "tb_rlb_chn_dtct_lst", "tb_rlb_chn_dtct_tot"],
  },
  {
    key: "DONE",
    title: "완료",
    sub: "100%",
    code: "4",
    pgrt: "100",
    db: ["PG", "ORA", "CDS", "FILE"],
    what: "판정 결과를 운영 원장 쪽(Oracle)과 연계 시스템으로 내보내고, 지도 서비스용 SHP를 만듭니다.",
    internals: [
      "집계 재생성 후 판정 목록·집계를 Oracle(NGNP)로 동기화",
      "이전 회차 대비 '변화없음' 데이터 생성 (Oracle에서 대용량 INSERT)",
      "연계 DB(kcmco_cds)에 필지 정보·국유재산 여부 반영",
      "GeoServer 레이어용 SHP 파일 생성 후 진행률 100% 기록",
    ],
    tables: ["NGNP.TB_RLB_CHN_DTCT_LST", "NGNP.TB_RLB_CHN_DTCT_TOT", "tb_pnu (kcmco_cds)"],
  },
  {
    key: "query",
    title: "조회·연계",
    sub: "외부 제공",
    db: ["PG", "ORA"],
    what: "업무 화면이 탐지 객체·PNU·판정 결과를 조회하고, 담당자 라벨(적합여부)을 두 DB에 즉시 반영합니다.",
    internals: [
      "탐지 객체 + 매핑 PNU 목록 조회 (페이지 단위)",
      "객체별 적합여부 조회, 라벨 수정 시 PostgreSQL·Oracle 동시 갱신",
    ],
    tables: ["tb_cdi_chn_dtct_cont_partition", "tb_rlb_chn_dtct_lst", "NGNP.TB_RLB_CHN_DTCT_LST"],
  },
];

export const STEP_BY_CODE: Record<string, FlowKey> = { "1": "READY", "2": "LOAD", "3": "MPNG", "6": "NAT_PROP", "4": "DONE" };

export const DB_LABEL: Record<string, string> = {
  PG: "PostgreSQL",
  ORA: "Oracle",
  CDS: "연계 DB",
  FILE: "파일",
};

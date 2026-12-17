/**
 * 화면 문구 모음 — 소개·역할·설계 판단은 이 파일만 고치면 됩니다.
 * 설계 판단은 BE 코드에서 확인되는 구조를 근거로 쓴 초안입니다. 본인 경험(왜 그렇게 했는지)으로 다듬어 주세요.
 */
export const INTRO = {
  title: "변화탐지 연계 시스템 (데모)",
  oneLiner: "항공영상 AI 변화탐지 결과를 받아 지적도·국유재산 원장과 공간 매핑하고, 담당자가 확인할 '국유재산 위의 변화'만 골라 운영 시스템에 연계하는 백엔드입니다.",
  problem: [
    "AI가 찾아낸 변화 객체는 전국 단위로 수백만 건(코드의 진행률 추정 기준: 도엽 17,000개·객체 약 450만 건)이지만, 실제로 조사가 필요한 것은 국유재산 필지 위의 변화뿐입니다.",
    "탐지 결과(파일)·지적도(Oracle → PostGIS)·국유재산 원장(Oracle)이 서로 다른 저장소에 있어, 이를 한 흐름으로 묶는 연계가 필요했습니다.",
    "결과는 다시 운영 원장(Oracle)과 외부 연계 DB, 지도 서비스(GeoServer)로 나가야 합니다.",
  ],
  role: "이노팸 소속 개발자로 연계 BE를 담당했습니다. (담당 범위는 본인 기준으로 수정하세요)",
  stack: ["Java 25", "Spring Boot 3.5", "MyBatis", "PostgreSQL 17 + PostGIS", "Oracle Database (Free 23ai)", "GeoTools / JTS", "Docker Compose", "nginx"],
  notice: "이 데모의 모든 데이터는 가상입니다. 실제 탐지 결과·지번·좌표·고객 정보는 포함하지 않습니다.",
};

export interface Decision {
  title: string;
  context: string;
  choice: string;
  why: string[];
  tradeoff: string[];
  evidence: string;
}

export const DECISIONS: Decision[] = [
  {
    title: "등록은 동기 검증, 처리는 비동기 파이프라인",
    context: "회차 하나의 처리(적재·공간 매핑·원장 결합·외부 동기화)는 전국 단위에서 오래 걸립니다. 코드의 진행률 추정치로는 적재 단계만 약 20분입니다.",
    choice: "등록 API는 검증과 마스터 생성까지만 하고 즉시 응답합니다. 이후 5단계는 별도 스레드에서 실행하고, 진행률은 실행 이력 테이블에 남겨 조회 API로 확인하게 했습니다.",
    why: ["호출 측(외부 시스템·화면)이 긴 요청에 묶이지 않음", "단계마다 진행률·오류가 남아 운영 중 어디서 멈췄는지 바로 보임"],
    tradeoff: ["호출 측은 폴링해야 함", "스레드를 직접 생성하므로 동시 등록이 많아지면 작업 큐나 스레드 풀로 바꿀 여지가 있음"],
    evidence: "ChnController.chnDetectMastRegist → new Thread(chnDetectMastExcnStepAll)",
  },
  {
    title: "회차별 파티션 테이블",
    context: "탐지 객체와 PNU 매핑 결과는 회차마다 대량으로 쌓이고, 회차 단위로 다시 처리하거나 지우는 일이 잦습니다.",
    choice: "객체·매핑 테이블을 회차(chn_dtct_mst_id) 기준 파티션으로 두고, 회차 등록 시 파티션을 만들어 사용합니다.",
    why: ["회차 삭제·재처리가 큰 테이블 전체 DELETE가 아니라 파티션 단위 작업이 됨", "조회가 회차 파티션 안으로 좁혀짐"],
    tradeoff: ["회차 수만큼 파티션이 늘어 관리·모니터링 대상이 많아짐"],
    evidence: "chnDetectContPartitionCheckAndCreate, pnuDetectMpngPartitionCreate",
  },
  {
    title: "공간 연산은 PostGIS에서, 결과만 Oracle로",
    context: "운영 원장은 Oracle에 있지만 대량 공간 교차 연산은 PostGIS가 다루기 쉽습니다.",
    choice: "원장을 PostgreSQL로 가져와 매핑·판정을 PostGIS에서 끝내고, 판정 목록·집계만 Oracle(NGNP)로 내보냅니다.",
    why: ["운영 DB에 무거운 공간 연산 부하를 주지 않음", "공간 SQL(ST_Intersects, ST_Intersection)을 한 곳에서 관리"],
    tradeoff: ["원장·판정 데이터가 두 DB에 존재 → 동기화 시점 관리가 필요 (당일 동기화 여부로 판단)", "라벨 수정처럼 양쪽을 함께 바꾸는 작업은 분산 트랜잭션 없이 순서대로 갱신"],
    evidence: "excnStepNatProp → chnRlaLdgrBasSyncFrom, excnStepDone → chnRlbChnDetectListSyncInto",
  },
  {
    title: "재실행 가능한 단계 + 실패 시 롤백",
    context: "파일 누락, DB 오류 등으로 중간에 실패한 회차를 처음부터 다시 돌려야 할 때가 있습니다.",
    choice: "READY 단계에서 회차의 이전 결과를 지우고 시작해 같은 회차를 여러 번 돌려도 결과가 겹치지 않게 했습니다. 등록 직후 결과 폴더가 없으면 만든 마스터를 바로 삭제합니다.",
    why: ["운영자가 '다시 실행'만으로 복구 가능", "실패한 등록이 흔적을 남기지 않음 (시나리오 B에서 확인)"],
    tradeoff: ["재실행 시 이전 결과가 사라지므로, 결과 보존이 필요하면 회차를 새로 등록해야 함"],
    evidence: "chnDetectMastActionExcnStep(READY), chnDetectMastRegist 롤백 분기",
  },
  {
    title: "DB별 데이터소스 분리",
    context: "한 서비스가 PostgreSQL 업무 DB, Oracle 원장(2개 스키마), 외부 연계 DB에 동시에 접근합니다.",
    choice: "DB마다 DataSource·SqlSessionFactory·매퍼 패키지를 따로 두었습니다(5개).",
    why: ["매퍼가 어느 DB를 쓰는지 패키지 경로만 봐도 드러남", "DB별 접속 정보·드라이버를 환경변수로 독립 교체"],
    tradeoff: ["DB 간 트랜잭션 원자성은 보장되지 않음 → 단계 이력과 재실행으로 보완"],
    evidence: "DataSourceBaseConfig 외 4개 설정 클래스",
  },
];

export interface ApiDoc {
  method: "GET" | "POST";
  path: string;
  summary: string;
  scenario: string;
}

/** 데모에서 사용하는 API (BE @ApiUsage 요약 기준) */
export const API_DOCS: ApiDoc[] = [
  { method: "GET", path: "/api/kcd/cdi/chn/lrm/mast", summary: "지적도 동기화 마스터 최신 1건 조회", scenario: "A1" },
  { method: "GET", path: "/api/kcd/cdi/chn/mast", summary: "변화탐지 회차 목록 조회 (연도·순번 필터)", scenario: "A2 · B5 · C1" },
  { method: "POST", path: "/api/kcd/cdi/chn/mast/regist", summary: "변화탐지 회차 등록 + 5단계 파이프라인 자동 실행", scenario: "A3 · B1~B4" },
  { method: "GET", path: "/api/kcd/cdi/chn/mast/{chnDtctId}", summary: "회차 단건 조회 (단계별 실행 이력 포함)", scenario: "A4" },
  { method: "GET", path: "/api/kcd/cdi/chn/cont/{chnDtctId}", summary: "탐지 객체 목록 + PNU 매핑 결과 조회", scenario: "A5 · C2" },
  { method: "GET", path: "/api/kcd/cdi/chn/pnu/{chnDtctId}/objt/{chnDtctObjtId}", summary: "객체별 PNU 매핑 조회", scenario: "C3" },
  { method: "GET", path: "/api/kcd/cdi/rlb/objt/{chnDtctObjtId}", summary: "객체 단건 국유재산 판정(적합여부) 조회", scenario: "A5 · C4" },
  { method: "POST", path: "/api/kcd/cdi/rlb/objt/{chnDtctObjtId}/lbl/{lblYn}", summary: "라벨 수정 — PostgreSQL·Oracle 즉시 반영", scenario: "C5" },
];

export const ERROR_CODES: [number, string][] = [
  [200000, "성공"],
  [901001, "데이터 없음"],
  [901002, "중복 데이터"],
  [902001, "파일·경로 없음"],
  [904000, "내부 로직 오류 (예: 지적도 동기화 진행 중)"],
  [904001, "잘못된 요청 (필수값 누락·형식 오류)"],
  [901000, "DB 오류 (Oracle/PostgreSQL 구분 메시지)"],
  [999999, "알 수 없는 오류"],
];

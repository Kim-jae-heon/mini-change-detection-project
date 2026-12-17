import { REQ, beCode, beMessage, beResult, callApi, isBeSuccess, qs, uuid, type CallRecord, type HttpMethod } from "../lib/api";
import { createStore, loadSession, saveSession } from "../lib/store";
import type { FlowKey } from "./pipeline";

/** 시나리오 사이에서 공유하는 데모 상태 (sessionStorage에 보관 → 새로고침해도 이어서 진행) */
export interface DemoCtx {
  cprsYr: string;
  crtrYr: string;
  nextSno?: string;
  draftId?: string; // 등록에 쓸 chnDtctId (curl과 실제 요청이 같은 값을 쓰도록 미리 생성)
  round?: { chnDtctId: string; chnDtctSno: string; pathNm: string };
  badSno?: string; // 시나리오 B 롤백 확인용
  b3Id: string; // 시나리오 B 요청용 회차 ID — 화면의 curl과 실제 요청이 같은 값을 쓰도록 미리 고정
  b4Id: string;
  target?: string; // 시나리오 C 대상 회차
  objtId?: string; // 시나리오 C 대상 객체
}

const KEY = "cdi-demo-ctx";
/** 데모 회차의 비교연도·기준연도 (demo-data GeoJSON의 before_yr/after_yr와 같은 값) */
export const DEMO_YEARS = { cprsYr: "2023", crtrYr: "2024" } as const;
const fresh = (): DemoCtx => ({ ...DEMO_YEARS, b3Id: uuid(), b4Id: uuid() });
// 연도는 세션에 남은 이전 값이 아니라 항상 코드의 값을 사용
export const demoCtx = createStore<DemoCtx>({ ...fresh(), ...loadSession<Partial<DemoCtx>>(KEY, {}), ...DEMO_YEARS });
demoCtx.subscribe(() => saveSession(KEY, demoCtx.get()));
export function resetDemoCtx() {
  demoCtx.set(fresh());
}

export const DATASET_ROOT = "/kamco-nfs/dataset/export";
const API = "/api/kcd/cdi";

export interface Outcome {
  ok: boolean;
  summary: string;
  patch?: Partial<DemoCtx>;
}

export interface StepDef {
  id: string;
  title: string;
  what: string;
  flow?: FlowKey;
  /** 실행할 요청 (화면·curl·실제 호출이 모두 이 값을 사용) */
  request: (ctx: DemoCtx) => { method: HttpMethod; path: string; body?: unknown } | null;
  /** 요청을 만들 수 없을 때 이유 (선행 조건) */
  blockedReason?: (ctx: DemoCtx) => string | null;
  expect: string;
  internals: string[];
  check: string;
  evaluate: (rec: CallRecord, ctx: DemoCtx) => Outcome;
  /** 진행 상황 폴링이 필요한 단계 */
  poll?: boolean;
  /** 성공 후 이어서 실행할 보조 조회 (예: 객체별 국유재산 판정). 결과는 화면 표시용으로 보관 */
  enrich?: (rec: CallRecord, ctx: DemoCtx) => Promise<unknown>;
}

export interface NatPropResult {
  objtId: string;
  nat: boolean; // 국유재산 위의 변화로 판정됐는지 (판정 목록 존재 여부)
  pnu?: string;
  ldgno?: string;
  code?: number;
}

export interface Scenario {
  id: "A" | "B" | "C";
  title: string;
  shows: string;
  minutes: string;
  steps: StepDef[];
}

const roundBody = (ctx: DemoCtx, over: Record<string, unknown> = {}) => ({
  ...REQ,
  chnDtctId: ctx.draftId,
  cprsYr: ctx.cprsYr,
  crtrYr: ctx.crtrYr,
  chnDtctSno: ctx.nextSno,
  pathNm: `${DATASET_ROOT}/demo-r1`,
  isNationwide: true,
  ...over,
});

type Mast = { chnDtctId?: string; chnDtctSno?: string; excnStepCd?: string; excnPgrt?: string; chnDtctCnt?: string; delYn?: string };

export const SCENARIOS: Scenario[] = [
  {
    id: "A",
    title: "변화탐지 회차 연계 (핵심)",
    shows: "외부 탐지 결과 수신 → 적재 → 공간 매핑 → 국유재산 판정 → 결과 조회까지 전체 흐름",
    minutes: "약 4분",
    steps: [
      {
        id: "A1",
        title: "지적도 동기화 상태 확인",
        what: "공간 매핑의 기준이 되는 지적도가 PostgreSQL에 동기화되어 있는지 확인합니다. 동기화가 진행 중이거나 실패한 상태면 BE가 등록을 막습니다.",
        flow: "regist",
        request: () => ({ method: "GET", path: `${API}/chn/lrm/mast` }),
        expect: "200000 + 최신 동기화 1건 (syncStatus = DONE)",
        internals: [
          "PostgreSQL 지적도 동기화 마스터에서 최신 1건 조회",
          "등록 시 이 동기화 일자(lrmSyncYmd)가 회차에 기록되고, 매핑 단계는 그 일자의 지적도만 사용",
        ],
        check: "syncStatus가 DONE이어야 합니다. 데모 환경에서는 시드 단계에서 미리 동기화해 둡니다.",
        evaluate: (rec) => {
          if (!isBeSuccess(rec)) return { ok: false, summary: `조회 실패: ${beMessage(rec)}` };
          const r = beResult<{ syncStatus?: string; lrmSyncYmd?: string; cnt?: string }>(rec);
          if (!r) return { ok: false, summary: "지적도 동기화 이력이 없습니다. 이대로 진행하면 PNU 매핑이 0건이 됩니다. 데모 시드(.docker/database/seed-demo.sh)를 먼저 실행하세요." };
          if (r.syncStatus === "RUNNING" || r.syncStatus === "ERROR")
            return { ok: false, summary: `지적도 동기화 상태가 ${r.syncStatus}라 등록이 차단됩니다.` };
          return { ok: true, summary: `지적도 동기화 ${r.lrmSyncYmd ?? "-"} · ${r.syncStatus ?? "-"}${r.cnt ? ` · 필지 ${Number(r.cnt).toLocaleString()}건` : ""}` };
        },
      },
      {
        id: "A2",
        title: "기존 회차 조회 → 다음 순번 계산",
        what: "같은 비교·기준연도에 이미 등록된 회차를 조회해, 겹치지 않는 다음 순번과 새 회차 ID를 정합니다.",
        flow: "regist",
        request: (ctx) => ({ method: "GET", path: `${API}/chn/mast${qs({ cprsYr: ctx.cprsYr, crtrYr: ctx.crtrYr })}` }),
        expect: "200000 + 회차 목록 (처음이면 빈 배열)",
        internals: ["회차 마스터와 단계별 실행 이력을 함께 조회"],
        check: "BE는 (비교연도·기준연도·순번) 중복을 막습니다. 여기서 계산한 순번이 다음 단계 요청에 들어갑니다.",
        evaluate: (rec) => {
          if (!isBeSuccess(rec)) return { ok: false, summary: `조회 실패: ${beMessage(rec)}` };
          const list = beResult<Mast[]>(rec) ?? [];
          const max = list.reduce((m, x) => Math.max(m, Number(x.chnDtctSno) || 0), 0);
          const nextSno = String(Math.min(max + 1, 899));
          return { ok: true, summary: `기존 회차 ${list.length}건 → 다음 순번 ${nextSno}`, patch: { nextSno, draftId: uuid() } };
        },
      },
      {
        id: "A3",
        title: "변화탐지 회차 등록",
        what: "탐지 결과 폴더(demo-r1, 가상 데이터)를 하나의 회차로 등록합니다. BE는 검증 후 바로 응답하고, 처리는 백그라운드에서 이어집니다.",
        flow: "regist",
        request: (ctx) => ({ method: "POST", path: `${API}/chn/mast/regist`, body: roundBody(ctx) }),
        blockedReason: (ctx) => (!ctx.nextSno || !ctx.draftId ? "2단계(다음 순번 계산)를 먼저 실행하세요." : null),
        expect: "200000 + 회차 정보 (응답 직후 파이프라인이 별도 스레드에서 시작)",
        internals: [
          "필수값·이전 회차·지적도 동기화 상태·중복 검증",
          "회차 마스터 INSERT + 실행 이력에 READY 기록",
          "탐지 결과 폴더 존재 확인 (없으면 마스터 롤백)",
          "응답 반환 후 새 스레드에서 5단계 파이프라인 실행",
        ],
        check: "응답이 바로 오는지 보세요. 실제 처리는 다음 단계에서 진행률로 확인합니다.",
        evaluate: (rec, ctx) => {
          if (!isBeSuccess(rec)) return { ok: false, summary: `등록 실패 (${beCode(rec) ?? rec.status}): ${beMessage(rec)}` };
          return {
            ok: true,
            summary: `회차 등록 완료 · chnDtctId ${ctx.draftId?.slice(0, 8)}… · 응답 ${rec.ms}ms`,
            patch: { round: { chnDtctId: ctx.draftId!, chnDtctSno: ctx.nextSno!, pathNm: `${DATASET_ROOT}/demo-r1` }, target: ctx.draftId },
          };
        },
      },
      {
        id: "A4",
        title: "파이프라인 진행 관찰",
        what: "회차 조회 API를 1.5초마다 호출해 READY → LOAD → MPNG → NAT_PROP → DONE 진행을 따라갑니다.",
        flow: "LOAD",
        poll: true,
        request: (ctx) => (ctx.round ? { method: "GET", path: `${API}/chn/mast/${ctx.round.chnDtctId}` } : null),
        blockedReason: (ctx) => (!ctx.round ? "3단계(회차 등록)를 먼저 실행하세요." : null),
        expect: "excnStepCd = 4 (DONE), excnPgrt = 100",
        internals: [
          "각 단계가 시작·종료될 때 실행 이력 테이블에 단계 코드와 진행률 기록",
          "오류 시 errCd·errMsg 기록 (DB 오류는 Oracle/PostgreSQL 구분)",
        ],
        check: "왼쪽 흐름도에서 현재 단계 상자가 하이라이트되는지, 단계별 소요 시간이 관측 페이지에 남는지 확인하세요.",
        evaluate: (rec) => {
          if (!isBeSuccess(rec)) return { ok: false, summary: `조회 실패: ${beMessage(rec)}` };
          const m = (beResult<Mast[]>(rec) ?? [])[0];
          if (!m) return { ok: false, summary: "회차를 찾을 수 없습니다." };
          return { ok: m.excnStepCd === "4" && m.excnPgrt === "100", summary: `탐지 객체 ${m.chnDtctCnt ?? 0}건 적재` };
        },
      },
      {
        id: "A5",
        title: "결과 조회 — PNU 매핑·국유재산 판별",
        what: "적재된 탐지 객체와 매핑된 PNU를 조회하고, 이어서 객체마다 국유재산 판정 결과를 조회해 지도와 표에 함께 보여 줍니다.",
        flow: "query",
        request: (ctx) => (ctx.round ? { method: "GET", path: `${API}/chn/cont/${ctx.round.chnDtctId}${qs({ pageIndex: 0, pageSize: 50 })}` } : null),
        blockedReason: (ctx) => (!ctx.round ? "3단계(회차 등록)를 먼저 실행하세요." : null),
        expect: "200000 + 탐지 객체 12건(객체별 PNU 목록 포함) → 객체별 판정 조회: 판정 있음 200000 / 국유재산 아님 901001",
        internals: [
          "① 공간 매핑(MPNG 결과): 탐지 폴리곤 ∩ 지적도 필지 → 객체마다 겹치는 PNU 목록 (string_agg)",
          "② 국유재산 판별(NAT_PROP 결과): 객체별 판정 조회(/rlb/objt/{객체ID}) — 국유재산 원장과 PNU가 일치한 경우만 판정 목록에 존재",
          "판정 목록에 없으면 오류가 아니라 '데이터 없음(901001)'으로 구분해 응답",
        ],
        check: "PNU 열에는 겹친 필지가, 국유재산 열에는 원장과 일치한 대장번호가 나오는지 보세요. 지도에서 보라색 테두리가 국유재산 판정 객체입니다.",
        evaluate: (rec) => {
          if (!isBeSuccess(rec)) return { ok: false, summary: `조회 실패: ${beMessage(rec)}` };
          const list = beResult<{ pnuList?: string[] }[]>(rec) ?? [];
          if (!list.length) return { ok: false, summary: "객체가 없습니다. 4단계가 DONE인지 확인하세요." };
          const mapped = list.filter((r) => r.pnuList?.length).length;
          const pnus = list.reduce((n, r) => n + (r.pnuList?.length ?? 0), 0);
          return { ok: true, summary: `탐지 객체 ${list.length}건 · PNU 매핑 ${pnus}건(객체 ${mapped}/${list.length})` };
        },
        enrich: async (rec) => {
          const list = beResult<{ chnDtctObjtId?: string }[]>(rec) ?? [];
          const ids = list.map((r) => r.chnDtctObjtId).filter((x): x is string => !!x);
          const out: NatPropResult[] = [];
          for (let i = 0; i < ids.length; i += 4) {
            const part = await Promise.all(
              ids.slice(i, i + 4).map((id) => callApi("GET", `${API}/rlb/objt/${encodeURIComponent(id)}${qs(REQ)}`, { tag: "A5 객체별 국유재산 판정" })),
            );
            part.forEach((r, k) => {
              const row = beResult<{ pnu?: string; ldgno?: string }>(r);
              out.push({ objtId: ids[i + k], nat: isBeSuccess(r) && !!row, pnu: row?.pnu, ldgno: row?.ldgno, code: beCode(r) });
            });
          }
          return out;
        },
      },
    ],
  },
  {
    id: "B",
    title: "입력 검증과 오류 처리",
    shows: "잘못된 입력에 대한 검증 순서, 오류 코드 체계, 실패 시 롤백",
    minutes: "약 2분",
    steps: [
      {
        id: "B1",
        title: "필수값 누락",
        what: "회차 ID·순번·경로를 빼고 등록을 요청합니다.",
        flow: "regist",
        request: (ctx) => ({ method: "POST", path: `${API}/chn/mast/regist`, body: { ...REQ, cprsYr: ctx.cprsYr, crtrYr: ctx.crtrYr } }),
        expect: "904001 Bad Request + 누락된 필드 목록",
        internals: ["필수값을 한 번에 모두 검사해 누락 목록을 만들어 반환 (첫 번째에서 멈추지 않음)", "DB에는 아무것도 쓰지 않고 호출 이력만 실패로 기록"],
        check: "message에 누락 필드가 모두 나열되는지 보세요.",
        evaluate: (rec) => {
          const ok = beCode(rec) === 904001 && /missing/i.test(beMessage(rec));
          return { ok, summary: ok ? `예상대로 거부됨: ${beMessage(rec)}` : `예상과 다른 응답: ${beCode(rec)} ${beMessage(rec)}` };
        },
      },
      {
        id: "B2",
        title: "중복 회차 재등록",
        what: "시나리오 A에서 등록한 회차 ID로 다시 등록을 요청합니다.",
        flow: "regist",
        request: (ctx) =>
          ctx.round ? { method: "POST", path: `${API}/chn/mast/regist`, body: roundBody(ctx, { chnDtctId: ctx.round.chnDtctId, chnDtctSno: "898" }) } : null,
        blockedReason: (ctx) => (!ctx.round ? "시나리오 A의 3단계(회차 등록)를 먼저 실행하세요." : null),
        expect: "901002 Data Already Exists (chnDtctId)",
        internals: ["회차 ID로 기존 마스터 존재 여부 확인 → 있으면 즉시 거부", "같은 방식으로 (연도·순번) 조합 중복도 검사"],
        check: "외부 시스템이 같은 결과를 두 번 보내도 데이터가 중복되지 않는다는 점이 핵심입니다.",
        evaluate: (rec) => {
          const ok = beCode(rec) === 901002;
          return { ok, summary: ok ? `예상대로 거부됨: ${beMessage(rec)}` : `예상과 다른 응답: ${beCode(rec)} ${beMessage(rec)}` };
        },
      },
      {
        id: "B3",
        title: "잘못된 이전 회차",
        what: "전국 단위가 아닌 회차를 존재하지 않는 이전 회차 ID와 함께 등록합니다.",
        flow: "regist",
        request: (ctx) => ({
          method: "POST",
          path: `${API}/chn/mast/regist`,
          body: roundBody(ctx, { chnDtctId: ctx.b3Id, chnDtctSno: "897", isNationwide: false, prevChnDtctId: "00000000-0000-0000-0000-000000000000" }),
        }),
        expect: "904001 Invalid prevChnDtctId",
        internals: ["같은 연도의 '삭제되지 않은 최신 회차'를 조회해 요청의 이전 회차와 비교", "회차가 순서대로만 이어지도록 강제"],
        check: "회차 간 선후 관계를 BE가 보장한다는 점을 보세요.",
        evaluate: (rec) => {
          const ok = beCode(rec) === 904001 && /prevChnDtctId/.test(beMessage(rec));
          return { ok, summary: ok ? `예상대로 거부됨: ${beMessage(rec)}` : `예상과 다른 응답: ${beCode(rec)} ${beMessage(rec)}` };
        },
      },
      {
        id: "B4",
        title: "존재하지 않는 결과 폴더",
        what: "검증은 모두 통과하지만, 탐지 결과 폴더가 없는 경로로 등록합니다.",
        flow: "regist",
        request: (ctx) => ({
          method: "POST",
          path: `${API}/chn/mast/regist`,
          body: roundBody(ctx, { chnDtctId: ctx.b4Id, chnDtctSno: "896", pathNm: `${DATASET_ROOT}/not-exists` }),
        }),
        expect: "902001 File Not Found",
        internals: ["검증 통과 → 회차 마스터 INSERT", "폴더 확인 실패 → 방금 만든 마스터와 연쇄 데이터를 삭제(롤백)", "오류 응답 반환"],
        check: "다음 단계에서 이 회차가 DB에 남아 있지 않은지 확인합니다.",
        evaluate: (rec) => {
          const ok = beCode(rec) === 902001;
          return { ok, summary: ok ? `예상대로 거부됨: ${beMessage(rec)} → 마스터는 롤백됨` : `예상과 다른 응답: ${beCode(rec)} ${beMessage(rec)}`, patch: { badSno: "896" } };
        },
      },
      {
        id: "B5",
        title: "롤백 확인",
        what: "방금 실패한 순번으로 회차를 조회해, 마스터가 남지 않았는지 확인합니다.",
        flow: "regist",
        request: (ctx) => ({ method: "GET", path: `${API}/chn/mast${qs({ cprsYr: ctx.cprsYr, crtrYr: ctx.crtrYr, chnDtctSno: ctx.badSno ?? "896" })}` }),
        expect: "200000 + 빈 배열",
        internals: ["연도·순번 조건으로 회차 마스터 조회"],
        check: "빈 배열이면 실패한 등록이 흔적을 남기지 않은 것입니다.",
        evaluate: (rec) => {
          if (!isBeSuccess(rec)) return { ok: false, summary: `조회 실패: ${beMessage(rec)}` };
          const list = beResult<Mast[]>(rec) ?? [];
          return { ok: list.length === 0, summary: list.length === 0 ? "남은 회차 없음 → 롤백 확인" : `회차 ${list.length}건이 남아 있습니다.` };
        },
      },
    ],
  },
  {
    id: "C",
    title: "조회·연계 API와 라벨 반영",
    shows: "공간 조회 결과(PNU 매핑), 국유재산 판정 조회, 라벨 수정 시 두 DB 동시 반영",
    minutes: "약 2분",
    steps: [
      {
        id: "C1",
        title: "회차 목록 조회",
        what: "처리가 끝난 회차 중 하나를 대상으로 고릅니다.",
        flow: "query",
        request: (ctx) => ({ method: "GET", path: `${API}/chn/mast${qs({ cprsYr: ctx.cprsYr, crtrYr: ctx.crtrYr })}` }),
        expect: "200000 + 회차 목록 (DONE 회차 1건 이상)",
        internals: ["회차 마스터 + 단계별 실행 이력 조회"],
        check: "진행률 100%인 회차가 대상으로 선택됩니다.",
        evaluate: (rec, ctx) => {
          if (!isBeSuccess(rec)) return { ok: false, summary: `조회 실패: ${beMessage(rec)}` };
          const list = (beResult<Mast[]>(rec) ?? []).filter((m) => m.delYn !== "Y");
          const done = list.find((m) => m.chnDtctId === ctx.round?.chnDtctId && m.excnPgrt === "100") ?? list.find((m) => m.excnPgrt === "100");
          if (!done?.chnDtctId) return { ok: false, summary: "완료된 회차가 없습니다. 시나리오 A를 먼저 끝까지 실행하세요." };
          return { ok: true, summary: `대상 회차 ${done.chnDtctId.slice(0, 8)}… (순번 ${done.chnDtctSno})`, patch: { target: done.chnDtctId } };
        },
      },
      {
        id: "C2",
        title: "탐지 객체 + PNU 조회",
        what: "대상 회차의 탐지 객체를 페이지 단위로 조회합니다. 각 객체에는 교차하는 필지(PNU) 목록이 붙어 옵니다.",
        flow: "query",
        request: (ctx) => (ctx.target ? { method: "GET", path: `${API}/chn/cont/${ctx.target}${qs({ pageIndex: 0, pageSize: 50 })}` } : null),
        blockedReason: (ctx) => (!ctx.target ? "1단계를 먼저 실행하세요." : null),
        expect: "200000 + 객체 목록",
        internals: ["회차 파티션 테이블에서 객체 조회", "PNU 매핑 파티션과 결합해 객체별 PNU 배열 생성"],
        check: "PNU가 매핑된 첫 번째 객체가 다음 단계의 대상이 됩니다.",
        evaluate: (rec) => {
          if (!isBeSuccess(rec)) return { ok: false, summary: `조회 실패: ${beMessage(rec)}` };
          const list = beResult<{ chnDtctObjtId?: string; pnuList?: string[] }[]>(rec) ?? [];
          // PNU가 매핑된 객체를 우선 대상으로 선택 (다음 단계들에서 매핑·판정 결과를 보기 위함)
          const objtId = (list.find((r) => r.pnuList?.length) ?? list[0])?.chnDtctObjtId;
          return objtId ? { ok: true, summary: `객체 ${list.length}건 · 대상 객체 ${objtId}`, patch: { objtId } } : { ok: false, summary: "객체가 없습니다." };
        },
      },
      {
        id: "C3",
        title: "객체별 PNU 매핑",
        what: "선택한 객체 하나가 어떤 필지와 얼마나 겹치는지(필지 면적·교차 면적) 조회합니다.",
        flow: "MPNG",
        request: (ctx) => (ctx.target && ctx.objtId ? { method: "GET", path: `${API}/chn/pnu/${ctx.target}/objt/${encodeURIComponent(ctx.objtId)}` } : null),
        blockedReason: (ctx) => (!ctx.objtId ? "2단계를 먼저 실행하세요." : null),
        expect: "200000 + PNU 매핑 목록 (객체와 겹치는 필지마다 1건)",
        internals: ["MPNG 단계에서 PostGIS ST_Intersection으로 만든 결과를 조회"],
        check: "필지 면적(pnuSqms)과 교차 면적(pnuDtctSqms)을 비교해 보세요. 객체가 필지 경계에 걸치면 여러 건이 나옵니다.",
        evaluate: (rec) => {
          if (!isBeSuccess(rec)) return { ok: false, summary: `조회 실패: ${beMessage(rec)}` };
          const list = beResult<unknown[]>(rec) ?? [];
          return { ok: true, summary: list.length ? `매핑된 필지 ${list.length}건` : "이 객체와 겹치는 필지가 없습니다." };
        },
      },
      {
        id: "C4",
        title: "국유재산 판정 조회",
        what: "선택한 객체가 국유재산 위의 변화로 판정됐는지(적합여부 대상) 조회합니다.",
        flow: "NAT_PROP",
        request: (ctx) => (ctx.objtId ? { method: "GET", path: `${API}/rlb/objt/${encodeURIComponent(ctx.objtId)}${qs(REQ)}` } : null),
        blockedReason: (ctx) => (!ctx.objtId ? "2단계를 먼저 실행하세요." : null),
        expect: "국유재산 필지 위면 200000 + 판정 정보(PNU·대장번호), 아니면 901001 Data Not Found",
        internals: ["PostgreSQL 판정 목록(TB_RLB_CHN_DTCT_LST)에서 객체 단건 조회", "없으면 실패가 아니라 '데이터 없음' 코드로 구분해 응답"],
        check: "'오류'와 '데이터 없음'을 서로 다른 코드로 돌려준다는 점을 보세요.",
        evaluate: (rec) => {
          const code = beCode(rec);
          if (code === 200000) {
            const r = beResult<{ pnu?: string; ldgno?: string }>(rec);
            return { ok: true, summary: `국유재산 판정 · PNU ${r?.pnu ?? "-"} · 대장번호 ${r?.ldgno ?? "-"}` };
          }
          if (code === 901001) return { ok: true, summary: "국유재산 필지 위의 변화가 아니어서 판정 대상이 아닙니다 (901001)." };
          return { ok: false, summary: `예상과 다른 응답: ${code} ${beMessage(rec)}` };
        },
      },
      {
        id: "C5",
        title: "라벨(적합여부) 수정",
        what: "담당자가 판정 결과를 '적합(Y)'으로 표시합니다. 같은 값이 PostgreSQL과 Oracle에 동시에 반영됩니다.",
        flow: "query",
        request: (ctx) => (ctx.objtId ? { method: "POST", path: `${API}/rlb/objt/${encodeURIComponent(ctx.objtId)}/lbl/Y`, body: { ...REQ } } : null),
        blockedReason: (ctx) => (!ctx.objtId ? "2단계를 먼저 실행하세요." : null),
        expect: "200000 + 수정된 판정 정보, 또는 901001 (판정 대상이 아닐 때)",
        internals: ["PostgreSQL 판정 목록 라벨 갱신", "Oracle NGNP.TB_RLB_CHN_DTCT_LST 라벨 즉시 갱신", "수정자·IP를 변경 이력 컬럼에 기록"],
        check: "같은 요청을 여러 번 보내도 결과가 같습니다(멱등).",
        evaluate: (rec) => {
          const code = beCode(rec);
          if (code === 200000) return { ok: true, summary: "라벨 Y 반영 (PostgreSQL + Oracle)" };
          if (code === 901001) return { ok: true, summary: "판정 대상이 아니어서 수정할 행 없음 (901001)" };
          return { ok: false, summary: `예상과 다른 응답: ${code} ${beMessage(rec)}` };
        },
      },
    ],
  },
];

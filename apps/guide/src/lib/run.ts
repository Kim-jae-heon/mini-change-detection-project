import { callApi, beResult, isBeSuccess, type CallRecord } from "./api";
import { createStore } from "./store";
import { demoCtx, SCENARIOS, type StepDef } from "../data/scenarios";

export type StepStatus = "idle" | "running" | "ok" | "fail";

export interface StepState {
  status: StepStatus;
  summary?: string;
  rec?: CallRecord;
  extra?: unknown; // 보조 조회 결과 (StepDef.enrich)
}

/** 단계별 실행 결과 (화면 상태 — 초기화 시 비움) */
export const runState = createStore<Record<string, StepState>>({});

/** 파이프라인 진행 관찰 기록: 단계가 바뀔 때마다 1건 */
export interface PipelineTick {
  at: number;
  stepCd: string;
  pgrt: string;
  errCd?: string;
  errMsg?: string;
}
export interface PipelineWatch {
  chnDtctId?: string;
  startedAt?: number;
  ticks: PipelineTick[];
  last?: Record<string, unknown>;
  finished?: "done" | "error" | "timeout";
}
export const pipelineWatch = createStore<PipelineWatch>({ ticks: [] });

export function resetRunState() {
  runState.set({});
  pipelineWatch.set({ ticks: [] });
}

function setStep(id: string, s: StepState) {
  runState.set((prev) => ({ ...prev, [id]: s }));
}

/** 앞 단계가 성공해야 다음 단계를 실행할 수 있음 (순서 강제) */
export function canRun(scenarioId: string, index: number, states: Record<string, StepState>): boolean {
  const sc = SCENARIOS.find((s) => s.id === scenarioId);
  if (!sc) return false;
  for (let i = 0; i < index; i++) if (states[sc.steps[i].id]?.status !== "ok") return false;
  return states[sc.steps[index].id]?.status !== "running";
}

/** 단계를 다시 실행하면 그 뒤 단계 결과는 무효이므로 지움 */
function clearAfter(scenarioId: string, index: number) {
  const sc = SCENARIOS.find((s) => s.id === scenarioId);
  if (!sc) return;
  runState.set((prev) => {
    const next = { ...prev };
    sc.steps.slice(index + 1).forEach((s) => delete next[s.id]);
    return next;
  });
}

export async function runStep(scenarioId: string, index: number, step: StepDef) {
  const ctx = demoCtx.get();
  const req = step.request(ctx);
  if (!req) {
    setStep(step.id, { status: "fail", summary: step.blockedReason?.(ctx) ?? "선행 단계를 먼저 실행하세요." });
    return;
  }
  clearAfter(scenarioId, index);
  setStep(step.id, { status: "running", summary: step.poll ? "진행 상황을 확인하는 중…" : "요청 중…" });

  if (step.poll) {
    await watchPipeline(step, req.path);
    return;
  }
  const rec = await callApi(req.method, req.path, { body: req.body, tag: `${step.id} ${step.title}` });
  const out = step.evaluate(rec, demoCtx.get());
  if (out.patch) demoCtx.set((c) => ({ ...c, ...out.patch }));
  if (out.ok && step.enrich) {
    setStep(step.id, { status: "running", summary: `${out.summary} · 추가 조회 중…`, rec });
    const extra = await step.enrich(rec, demoCtx.get());
    const nat = Array.isArray(extra) ? extra.filter((x) => (x as { nat?: boolean }).nat).length : 0;
    setStep(step.id, { status: "ok", summary: Array.isArray(extra) ? `${out.summary} · 국유재산 판정 ${nat}건` : out.summary, rec, extra });
    return;
  }
  setStep(step.id, { status: out.ok ? "ok" : "fail", summary: out.summary, rec });
}

type MastRow = { excnStepCd?: string; excnPgrt?: string; excnList?: { excnStepCd?: string; excnPgrt?: string; errCd?: string; errMsg?: string }[] };

/** 1.5초 간격으로 회차를 조회해 단계 변화를 기록 (최대 10분) */
async function watchPipeline(step: StepDef, path: string) {
  const chnDtctId = demoCtx.get().round?.chnDtctId;
  pipelineWatch.set({ chnDtctId, startedAt: Date.now(), ticks: [] });
  const deadline = Date.now() + 10 * 60 * 1000;
  const STALL_WARN_MS = 30 * 1000; // 이 시간 동안 단계·진행률 변화가 없으면 경고
  const STALL_FAIL_MS = 3 * 60 * 1000; // 이 시간 동안 변화가 없으면 멈춘 것으로 판단
  let lastChangeAt = Date.now();
  let lastKey = "";
  let rec: CallRecord | undefined;
  let first = true;

  while (Date.now() < deadline) {
    // 첫 호출과 마지막 호출만 관측 로그에 남기고, 중간 폴링은 조용히
    rec = await callApi("GET", path, { tag: `${step.id} ${step.title}`, quiet: !first });
    first = false;
    if (!isBeSuccess(rec)) {
      setStep(step.id, { status: "fail", summary: "회차 조회에 실패했습니다.", rec });
      pipelineWatch.set((w) => ({ ...w, finished: "error" }));
      return;
    }
    const m = (beResult<MastRow[]>(rec) ?? [])[0];
    const err = m?.excnList?.find((e) => e.errCd);
    const stepCd = m?.excnStepCd ?? "";
    const pgrt = m?.excnPgrt ?? "";
    const key = `${stepCd}:${pgrt}:${err?.errCd ?? ""}`;
    if (key !== lastKey) {
      lastKey = key;
      lastChangeAt = Date.now();
      pipelineWatch.set((w) => ({
        ...w,
        last: m as Record<string, unknown>,
        ticks: [...w.ticks, { at: Date.now(), stepCd, pgrt, errCd: err?.errCd, errMsg: err?.errMsg }],
      }));
    } else {
      pipelineWatch.set((w) => ({ ...w, last: m as Record<string, unknown> }));
    }
    if (err) {
      await callApi("GET", path, { tag: `${step.id} ${step.title} (오류 시점)` });
      setStep(step.id, { status: "fail", summary: `파이프라인 오류 (${err.errCd}): ${err.errMsg ?? ""}`, rec });
      pipelineWatch.set((w) => ({ ...w, finished: "error" }));
      return;
    }
    const out = step.evaluate(rec, demoCtx.get());
    if (out.ok) {
      const finalRec = await callApi("GET", path, { tag: `${step.id} ${step.title} (완료 시점)` });
      setStep(step.id, { status: "ok", summary: `DONE · ${out.summary}`, rec: finalRec });
      pipelineWatch.set((w) => ({ ...w, finished: "done" }));
      return;
    }
    const idle = Date.now() - lastChangeAt;
    if (idle > STALL_FAIL_MS) {
      await callApi("GET", path, { tag: `${step.id} ${step.title} (멈춤 감지)` });
      setStep(step.id, {
        status: "fail",
        summary: `단계 ${stepCd || "-"}(${pgrt || 0}%)에서 ${Math.round(idle / 1000)}초 동안 변화가 없습니다. BE가 오류를 기록하지 못하고 멈췄을 수 있으니 BE 로그(.docker/logs/app.log)를 확인하세요.`,
        rec,
      });
      pipelineWatch.set((w) => ({ ...w, finished: "timeout" }));
      return;
    }
    const warn = idle > STALL_WARN_MS ? ` · ${Math.round(idle / 1000)}초째 변화 없음` : "";
    setStep(step.id, { status: "running", summary: `진행 중 · 단계 ${stepCd || "-"} · ${pgrt || 0}%${warn}`, rec });
    await new Promise((r) => setTimeout(r, 1500));
  }
  setStep(step.id, { status: "fail", summary: "10분 안에 끝나지 않았습니다. BE 로그를 확인하세요.", rec });
  pipelineWatch.set((w) => ({ ...w, finished: "timeout" }));
}

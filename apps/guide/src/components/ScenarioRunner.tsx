import { lazy, Suspense, useMemo, useState } from "react";
import { beCode, beResult } from "../lib/api";
import { useStore } from "../lib/store";
import { canRun, pipelineWatch, runState, runStep, type StepState } from "../lib/run";
import { demoCtx, type NatPropResult, type Scenario } from "../data/scenarios";
import { FLOW, STEP_BY_CODE, type FlowKey } from "../data/pipeline";
import { FlowDiagram } from "./FlowDiagram";
import { Badge, JsonView, RequestBox } from "./Bits";
import { CHN_NAME, PolygonMap, clsName } from "./PolygonMap";
import { go } from "../lib/router";

// 지도 라이브러리(OpenLayers)는 무거우므로 결과 화면에서만 지연 로딩, 로딩 중에는 SVG 지도로 표시
const BaseMap = lazy(() => import("./BaseMap"));

const TONE: Record<StepState["status"], "ok" | "fail" | "run" | "idle"> = { ok: "ok", fail: "fail", running: "run", idle: "idle" };
const LABEL: Record<StepState["status"], string> = { ok: "성공", fail: "확인 필요", running: "실행 중", idle: "대기" };

type ContRow = { chnDtctObjtId?: string; chnDtctPolygon?: string; chnCd?: string; bfClsCd?: string; afClsCd?: string; chnDtctProb?: string; chnDtctSqms?: string; mpqdNo?: string; pnuList?: string[] };

/** 시나리오 실행기: 왼쪽 흐름도 + 단계 목록, 오른쪽 선택 단계 상세 */
export function ScenarioRunner({ scenario }: { scenario: Scenario }) {
  const states = useStore(runState);
  const ctx = useStore(demoCtx);
  const watch = useStore(pipelineWatch);
  const firstOpen = scenario.steps.findIndex((s) => states[s.id]?.status !== "ok");
  const [sel, setSel] = useState(Math.max(0, firstOpen));
  const step = scenario.steps[sel];
  const st: StepState = states[step.id] ?? { status: "idle" };
  const req = step.request(ctx);
  const blocked = !req ? step.blockedReason?.(ctx) : null;
  const runnable = canRun(scenario.id, sel, states) && !!req;

  // 흐름도 하이라이트: 폴링 중이면 실제 BE 단계, 아니면 선택한 단계가 담당하는 상자
  const liveKey = step.poll && watch.last ? STEP_BY_CODE[String(watch.last.excnStepCd ?? "")] : undefined;
  const active: FlowKey | undefined = liveKey ?? step.flow;
  const doneKeys = liveKey ? FLOW.slice(0, FLOW.findIndex((f) => f.key === liveKey)).map((f) => f.key) : [];

  const contRows = useMemo(() => ((step.id === "A5" || step.id === "C2") && st.status === "ok" ? beResult<ContRow[]>(st.rec) ?? [] : []), [step.id, st]);
  // A5의 보조 조회: 객체별 국유재산 판정 (객체 ID → 결과)
  const natMap = useMemo(() => {
    const m = new Map<string, NatPropResult>();
    if (Array.isArray(st.extra)) (st.extra as NatPropResult[]).forEach((x) => m.set(x.objtId, x));
    return m;
  }, [st.extra]);
  const hasNat = natMap.size > 0;
  const mapItems = useMemo(
    () =>
      contRows.map((r, i) => {
        const n = natMap.get(r.chnDtctObjtId ?? "");
        const pnus = r.pnuList?.length ? ` · PNU ${r.pnuList.join(", ")}` : " · 매핑된 필지 없음";
        return {
          id: r.chnDtctObjtId ?? String(i),
          geom: r.chnDtctPolygon,
          chnCd: r.chnCd,
          nat: !!n?.nat,
          label: `${r.chnDtctObjtId} · ${CHN_NAME[r.chnCd ?? ""] ?? "-"}${pnus}${n ? (n.nat ? ` · 국유재산(대장 ${n.ldgno ?? "-"})` : " · 국유재산 아님") : ""}`,
        };
      }),
    [contRows, natMap],
  );
  const mappedObjs = contRows.filter((r) => r.pnuList?.length).length;
  const mappedPnus = new Set(contRows.flatMap((r) => r.pnuList ?? [])).size;
  const natObjs = [...natMap.values()].filter((x) => x.nat).length;

  return (
    <div className="runner">
      <aside className="runner-left">
        <FlowDiagram active={active} done={st.status === "ok" && step.poll ? FLOW.slice(0, 6).map((f) => f.key) : doneKeys} vertical />
        <ol className="steps">
          {scenario.steps.map((s, i) => {
            const ss = states[s.id]?.status ?? "idle";
            const locked = !canRun(scenario.id, i, states) && ss === "idle";
            return (
              <li key={s.id}>
                <button type="button" className={`step-btn ${i === sel ? "on" : ""} ${locked ? "locked" : ""}`} onClick={() => setSel(i)}>
                  <span className={`step-num s-${ss}`}>{ss === "ok" ? "✓" : i + 1}</span>
                  <span className="step-name">{s.title}</span>
                  {locked && <span className="lock" aria-label="앞 단계 필요">🔒</span>}
                </button>
              </li>
            );
          })}
        </ol>
      </aside>

      <article className="runner-main">
        <header className="step-head">
          <div>
            <p className="eyebrow">
              시나리오 {scenario.id} · {sel + 1}/{scenario.steps.length}단계
            </p>
            <h3>{step.title}</h3>
          </div>
          <Badge tone={TONE[st.status]}>{LABEL[st.status]}</Badge>
        </header>

        <p className="lead">{step.what}</p>

        <div className="grid2">
          <div className="card">
            <h4>요청</h4>
            {req ? <RequestBox method={req.method} path={req.path} body={req.body} /> : <p className="muted">{blocked}</p>}
            <p className="expect">
              <b>기대 결과</b> {step.expect}
            </p>
            <div className="actions">
              <button type="button" className="btn btn-primary" disabled={!runnable} onClick={() => runStep(scenario.id, sel, step)}>
                {st.status === "running" ? "실행 중…" : st.status === "idle" ? "이 단계 실행" : "다시 실행"}
              </button>
              {!runnable && st.status === "idle" && sel > 0 && <span className="muted">앞 단계를 먼저 성공시켜야 실행할 수 있습니다.</span>}
              {st.status === "ok" && sel < scenario.steps.length - 1 && (
                <button type="button" className="btn" onClick={() => setSel(sel + 1)}>
                  다음 단계 →
                </button>
              )}
              {st.status === "ok" && sel === scenario.steps.length - 1 && (
                <button type="button" className="btn" onClick={() => go("observe")}>
                  관측 페이지에서 보기 →
                </button>
              )}
            </div>
          </div>

          <div className="card">
            <h4>BE 내부에서 일어나는 일</h4>
            <ul className="internals">
              {step.internals.map((t) => (
                <li key={t}>{t}</li>
              ))}
            </ul>
            <p className="check">
              <b>확인 포인트</b> {step.check}
            </p>
          </div>
        </div>

        {step.poll && (watch.ticks.length > 0 || st.status === "running") && <PipelineProgress />}

        {st.summary && (
          <div className={`result r-${st.status}`}>
            <b>결과</b> {st.summary}
            {st.rec?.ms !== undefined && <span className="muted"> · HTTP {st.rec.status ?? "-"} · BE 코드 {beCode(st.rec) ?? "-"} · {st.rec.ms}ms</span>}
          </div>
        )}

        {contRows.length > 0 && (
          <div className="card">
            <h4>탐지 객체 지도 <span className="muted">· 폴리곤에 마우스를 올리면 상세 정보</span></h4>
            <Suspense fallback={<PolygonMap items={mapItems} />}>
              <BaseMap items={mapItems} />
            </Suspense>
            {hasNat && (
              <div className="roles">
                <div className="role">
                  <span className="role-no">①</span>
                  <div>
                    <b>공간 매핑 (MPNG)</b>
                    <p>탐지 폴리곤 ∩ 지적도 필지 → PNU</p>
                    <strong>{mappedObjs}/{contRows.length} 객체 · 필지 {mappedPnus}개</strong>
                  </div>
                </div>
                <div className="role">
                  <span className="role-no">②</span>
                  <div>
                    <b>국유재산 판별 (NAT_PROP)</b>
                    <p>매핑된 PNU × 국유재산 원장 → 대장번호</p>
                    <strong>{natObjs}/{contRows.length} 객체가 국유재산 위의 변화</strong>
                  </div>
                </div>
              </div>
            )}
            <div className="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>객체 ID</th>
                    <th>변화유형</th>
                    <th>전→후 분류</th>
                    <th>면적(㎡)</th>
                    <th>PNU (공간 매핑)</th>
                    {hasNat && <th>국유재산 (판별)</th>}
                  </tr>
                </thead>
                <tbody>
                  {contRows.slice(0, 50).map((r) => {
                    const n = natMap.get(r.chnDtctObjtId ?? "");
                    return (
                      <tr key={r.chnDtctObjtId} className={n?.nat ? "row-nat" : ""}>
                        <td>
                          <code>{r.chnDtctObjtId}</code>
                          <div className="muted small">도엽 {r.mpqdNo} · 확률 {r.chnDtctProb ? Number(r.chnDtctProb).toFixed(2) : "-"}</div>
                        </td>
                        <td>{CHN_NAME[r.chnCd ?? ""] ?? "-"}</td>
                        <td>{clsName(r.bfClsCd)} → {clsName(r.afClsCd)}</td>
                        <td>{r.chnDtctSqms ? Math.round(Number(r.chnDtctSqms)).toLocaleString() : "-"}</td>
                        <td>
                          {r.pnuList?.length ? (
                            r.pnuList.map((p) => (
                              <code key={p} className={`pnu ${n?.nat && n.pnu === p ? "pnu-nat" : ""}`}>{p}</code>
                            ))
                          ) : (
                            <span className="muted">매핑된 필지 없음</span>
                          )}
                        </td>
                        {hasNat && (
                          <td>
                            {n?.nat ? (
                              <>
                                <span className="badge badge-nat">국유재산</span>
                                <div className="muted small">대장 <code>{n.ldgno ?? "-"}</code></div>
                              </>
                            ) : n ? (
                              <span className="muted" title={`BE 코드 ${n.code ?? "-"}`}>아님</span>
                            ) : (
                              <span className="muted">-</span>
                            )}
                          </td>
                        )}
                      </tr>
                    );
                  })}
                </tbody>
              </table>
            </div>
          </div>
        )}

        {st.rec && (
          <details className="card" open={st.status === "fail"}>
            <summary>
              <h4 className="inline">응답 원문</h4>
            </summary>
            <JsonView value={st.rec.error ? { error: st.rec.error } : st.rec.response} />
          </details>
        )}
      </article>
    </div>
  );
}

/** 파이프라인 진행률 + 단계별 소요 시간 */
export function PipelineProgress() {
  const w = useStore(pipelineWatch);
  const order: FlowKey[] = ["READY", "LOAD", "MPNG", "NAT_PROP", "DONE"];
  const lastTick = w.ticks[w.ticks.length - 1];
  const pct = Number(lastTick?.pgrt ?? 0);
  const firstAt = new Map<FlowKey, number>();
  w.ticks.forEach((t) => {
    const k = STEP_BY_CODE[t.stepCd];
    if (k && !firstAt.has(k)) firstAt.set(k, t.at);
  });
  const elapsed = (k: FlowKey, i: number) => {
    const s = firstAt.get(k);
    if (!s) return "-";
    const nextKey = order.slice(i + 1).find((n) => firstAt.has(n));
    const e = nextKey ? firstAt.get(nextKey)! : w.finished ? lastTick.at : Date.now();
    return `${((e - s) / 1000).toFixed(1)}s`;
  };
  return (
    <div className="card">
      <h4>
        파이프라인 진행 <span className="muted">· 1.5초 간격 조회</span>
      </h4>
      <div className="bar" role="progressbar" aria-valuenow={pct} aria-valuemin={0} aria-valuemax={100}>
        <span style={{ width: `${pct}%` }} className={w.finished === "error" ? "err" : ""} />
      </div>
      <ol className="ticks">
        {order.map((k, i) => (
          <li key={k} className={firstAt.has(k) ? "seen" : ""}>
            <b>{k}</b>
            <span>{elapsed(k, i)}</span>
          </li>
        ))}
      </ol>
      {lastTick?.errCd && (
        <p className="result r-fail">
          오류 코드 {lastTick.errCd}: {lastTick.errMsg}
        </p>
      )}
    </div>
  );
}

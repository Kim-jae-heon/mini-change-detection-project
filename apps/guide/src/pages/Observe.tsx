import { beCode, callLog } from "../lib/api";
import { useStore } from "../lib/store";
import { pipelineWatch } from "../lib/run";
import { JsonView, Section } from "../components/Bits";
import { PipelineProgress } from "../components/ScenarioRunner";

const pad = (n: number, w = 2) => String(n).padStart(w, "0");
const time = (t: number) => {
  const d = new Date(t);
  return `${pad(d.getHours())}:${pad(d.getMinutes())}:${pad(d.getSeconds())}.${pad(d.getMilliseconds(), 3)}`;
};

export function Observe() {
  const calls = useStore(callLog);
  const watch = useStore(pipelineWatch);
  const last = watch.last as { chnDtctCnt?: string; pnuMpngCnt?: string; rlbDtctCnt?: string; excnList?: unknown[] } | undefined;

  return (
    <div className="page">
      <h1>관측</h1>
      <p className="lead">
        이 화면에서 보낸 요청을 시간순으로 모았습니다. 모든 요청에는 <code>X-Request-Id</code> 헤더가 붙어 있어, BE 로그와 대조할 때 같은 ID로 찾을 수 있습니다.
      </p>

      <Section title="요청 타임라인" aside={<span className="muted">{calls.length}건 (폴링 중간 호출 제외)</span>}>
        {calls.length === 0 ? (
          <p className="muted">
            아직 요청이 없습니다. <a href="#/guide/A">시나리오 A</a>를 실행해 보세요.
          </p>
        ) : (
          <div className="timeline">
            {calls.map((c) => {
              const code = beCode(c);
              const tone = c.error || (c.status ?? 0) >= 400 ? "fail" : code === 200000 ? "ok" : "warn";
              return (
                <details key={c.id} className={`tl tl-${tone}`}>
                  <summary>
                    <span className="tl-time">{time(c.at)}</span>
                    <span className={`method m-${c.method}`}>{c.method}</span>
                    <code className="tl-path">{c.path}</code>
                    <span className="tl-code">{c.error ? "네트워크 오류" : `${c.status} · ${code ?? "-"}`}</span>
                    <span className="tl-ms">{c.ms}ms</span>
                    {c.tag && <span className="tl-tag">{c.tag}</span>}
                  </summary>
                  <div className="grid2">
                    <div>
                      <h4>요청</h4>
                      <p className="muted">X-Request-Id: <code>{c.id}</code></p>
                      {c.body !== undefined ? <JsonView value={c.body} maxHeight={240} /> : <p className="muted">본문 없음</p>}
                    </div>
                    <div>
                      <h4>응답</h4>
                      <JsonView value={c.error ? { error: c.error } : c.response} maxHeight={240} />
                    </div>
                  </div>
                </details>
              );
            })}
          </div>
        )}
      </Section>

      <Section title="파이프라인 단계별 소요 시간">
        {watch.ticks.length ? (
          <>
            <PipelineProgress />
            {last && (
              <div className="stats">
                <div><b>{last.chnDtctCnt ?? 0}</b><span>탐지 객체</span></div>
                <div><b>{last.pnuMpngCnt ?? 0}</b><span>PNU 매핑</span></div>
                <div><b>{last.rlbDtctCnt ?? 0}</b><span>국유재산 판정</span></div>
              </div>
            )}
            <details className="card">
              <summary><h4 className="inline">실행 이력 원문 (excnList)</h4></summary>
              <JsonView value={last?.excnList ?? []} />
            </details>
          </>
        ) : (
          <p className="muted">시나리오 A의 4단계(파이프라인 진행 관찰)를 실행하면 단계별 시각이 기록됩니다.</p>
        )}
      </Section>

      <Section title="서버 로그 · DB 상태 변화">
        <div className="card soon">
          <p>
            BE 쪽 관측 API(<code>/api/demo/trace</code>, <code>/api/demo/state</code>)를 연결하면 이 자리에 요청 ID별 서버 로그와 실행 전·후 테이블 건수 변화가 표시됩니다.
          </p>
          <p className="muted">준비 중 — 현재는 위의 요청 타임라인과 실행 이력(excnList)으로 같은 흐름을 확인할 수 있습니다.</p>
        </div>
      </Section>
    </div>
  );
}

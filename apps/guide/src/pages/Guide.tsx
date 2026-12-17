import { SCENARIOS } from "../data/scenarios";
import { ScenarioRunner } from "../components/ScenarioRunner";
import { useStore } from "../lib/store";
import { runState } from "../lib/run";
import { go } from "../lib/router";

export function Guide({ param }: { param?: string }) {
  const states = useStore(runState);
  const sc = SCENARIOS.find((s) => s.id === param);

  if (!sc) {
    return (
      <div className="page">
        <h1>실행 가이드</h1>
        <p className="lead">
          버튼을 순서대로 누르면 실제 BE가 동작합니다. 각 단계마다 요청·기대 결과·BE 내부 동작·확인 포인트가 함께 표시되고, 앞 단계가 성공해야 다음 단계가 열립니다.
        </p>
        <div className="scenarios">
          {SCENARIOS.map((s) => {
            const done = s.steps.filter((st) => states[st.id]?.status === "ok").length;
            return (
              <button key={s.id} type="button" className="card scenario" onClick={() => go("guide", s.id)}>
                <span className="scenario-id">{s.id}</span>
                <span className="scenario-body">
                  <b>{s.title}</b>
                  <span>{s.shows}</span>
                  <span className="muted">
                    {s.steps.length}단계 · {s.minutes}
                    {done > 0 && ` · ${done}/${s.steps.length} 완료`}
                  </span>
                </span>
              </button>
            );
          })}
        </div>
        <p className="muted">권장 순서: A → B → C. B의 중복 검사와 C의 조회는 A에서 만든 회차를 사용합니다.</p>
      </div>
    );
  }

  return (
    <div className="page wide">
      <nav className="crumbs">
        <a href="#/guide">실행 가이드</a> / 시나리오 {sc.id}
        <span className="crumb-tabs">
          {SCENARIOS.map((s) => (
            <a key={s.id} href={`#/guide/${s.id}`} className={s.id === sc.id ? "on" : ""}>
              {s.id}
            </a>
          ))}
        </span>
      </nav>
      <h1>{sc.title}</h1>
      <p className="lead">{sc.shows}</p>
      <ScenarioRunner key={sc.id} scenario={sc} />
    </div>
  );
}

import { useState } from "react";
import { DB_LABEL, FLOW, type FlowKey } from "../data/pipeline";
import { FlowDiagram } from "../components/FlowDiagram";
import { go } from "../lib/router";

export function Flow() {
  const [sel, setSel] = useState<FlowKey>("regist");
  const s = FLOW.find((f) => f.key === sel)!;
  return (
    <div className="page">
      <h1>처리 흐름</h1>
      <p className="lead">
        회차 등록 요청은 <b>동기 검증</b> 후 즉시 응답하고, 나머지 5단계는 <b>별도 스레드</b>에서 이어집니다. 상자를 누르면 단계별로 BE가 하는 일을 볼 수 있습니다.
      </p>
      <FlowDiagram selected={sel} onSelect={setSel} />

      <div className="card flow-detail">
        <header className="step-head">
          <div>
            <p className="eyebrow">{s.code ? `단계 코드 ${s.code} · 진행률 ${s.sub}` : s.sub}</p>
            <h3>{s.title}</h3>
          </div>
          <span className="flow-db">
            {s.db.map((d) => (
              <i key={d} className={`db db-${d}`}>{DB_LABEL[d]}</i>
            ))}
          </span>
        </header>
        <p className="lead">{s.what}</p>
        <div className="grid2">
          <div>
            <h4>BE 내부 동작</h4>
            <ul className="internals">
              {s.internals.map((t) => (
                <li key={t}>{t}</li>
              ))}
            </ul>
          </div>
          <div>
            <h4>관련 테이블</h4>
            <ul className="mono-list">
              {s.tables.map((t) => (
                <li key={t}><code>{t}</code></li>
              ))}
            </ul>
          </div>
        </div>
      </div>

      <div className="card">
        <h3>오류가 나면</h3>
        <p>
          어느 단계에서든 예외가 나면 실행 이력에 <code>errCd</code>·<code>errMsg</code>가 남고, DB 오류는 Oracle/PostgreSQL을 구분한 메시지로 기록됩니다.
          같은 회차를 다시 실행하면 준비(READY) 단계가 이전 결과를 지우고 처음부터 다시 처리합니다.
        </p>
        <button type="button" className="btn btn-primary" onClick={() => go("guide", "A")}>
          이 흐름을 직접 실행해 보기 →
        </button>
      </div>
    </div>
  );
}

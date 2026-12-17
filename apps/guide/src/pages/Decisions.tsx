import { DECISIONS } from "../data/content";

export function Decisions() {
  return (
    <div className="page">
      <h1>설계 판단</h1>
      <p className="lead">이 시스템을 만들며 고른 방식과 그 이유, 그리고 감수한 비용입니다. 각 항목 끝에 근거가 되는 코드 위치를 적었습니다.</p>
      <div className="decisions">
        {DECISIONS.map((d, i) => (
          <article key={d.title} className="card decision">
            <header>
              <span className="decision-no">{i + 1}</span>
              <h3>{d.title}</h3>
            </header>
            <p className="muted">{d.context}</p>
            <p>{d.choice}</p>
            <div className="grid2">
              <div>
                <h4>이유</h4>
                <ul className="internals">
                  {d.why.map((w) => (
                    <li key={w}>{w}</li>
                  ))}
                </ul>
              </div>
              <div>
                <h4>트레이드오프</h4>
                <ul className="internals tradeoff">
                  {d.tradeoff.map((w) => (
                    <li key={w}>{w}</li>
                  ))}
                </ul>
              </div>
            </div>
            <p className="evidence">
              근거 코드 <code>{d.evidence}</code>
            </p>
          </article>
        ))}
      </div>
    </div>
  );
}

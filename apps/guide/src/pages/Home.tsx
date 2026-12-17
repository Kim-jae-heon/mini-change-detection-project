import { INTRO } from "../data/content";
import { FlowDiagram } from "../components/FlowDiagram";
import { go, ROUTES } from "../lib/router";

export function Home() {
  return (
    <div className="page">
      <section className="hero">
        <p className="eyebrow">백엔드 포트폴리오 · 공공 SI</p>
        <h1>{INTRO.title}</h1>
        <p className="lead big">{INTRO.oneLiner}</p>
        <div className="actions">
          <button type="button" className="btn btn-primary btn-lg" onClick={() => go("guide", "A")}>
            ▶ 핵심 시나리오 실행 (약 4분)
          </button>
          <button type="button" className="btn btn-lg" onClick={() => go("architecture")}>
            아키텍처 보기
          </button>
          <button type="button" className="btn btn-lg" onClick={() => go("flow")}>
            처리 흐름 보기
          </button>
        </div>
        <p className="notice">{INTRO.notice}</p>
      </section>

      <FlowDiagram />

      <div className="grid2">
        <section className="card">
          <h3>무엇을 해결했나</h3>
          <ul className="internals">
            {INTRO.problem.map((p) => (
              <li key={p}>{p}</li>
            ))}
          </ul>
        </section>
        <section className="card">
          <h3>내 역할</h3>
          <p>{INTRO.role}</p>
          <h4>기술 스택</h4>
          <div className="chips">
            {INTRO.stack.map((s) => (
              <span key={s} className="chip">{s}</span>
            ))}
          </div>
        </section>
      </div>

      <section className="card">
        <h3>둘러보는 순서</h3>
        <ol className="tour">
          {ROUTES.filter((r) => r.id !== "home").map((r) => (
            <li key={r.id}>
              <a href={`#/${r.id}`}>{r.label}</a> <span className="muted">{r.minutes}</span>
            </li>
          ))}
        </ol>
      </section>
    </div>
  );
}

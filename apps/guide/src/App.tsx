import { useEffect, useState } from "react";
import { ROUTES, useRoute } from "./lib/router";
import { callLog } from "./lib/api";
import { resetRunState } from "./lib/run";
import { resetDemoCtx } from "./data/scenarios";
import { Home } from "./pages/Home";
import { Architecture } from "./pages/Architecture";
import { Flow } from "./pages/Flow";
import { Guide } from "./pages/Guide";
import { Observe } from "./pages/Observe";
import { Decisions } from "./pages/Decisions";
import { ApiRef } from "./pages/ApiRef";

type Health = "up" | "down" | "checking";

/** BE 상태: 15초마다 actuator health 확인 */
function useBeHealth(): Health {
  const [h, setH] = useState<Health>("checking");
  useEffect(() => {
    let alive = true;
    const check = async () => {
      try {
        const r = await fetch("/actuator/health", { headers: { Accept: "application/json" } });
        const j = (await r.json().catch(() => ({}))) as { status?: string };
        if (alive) setH(r.ok && j.status === "UP" ? "up" : "down");
      } catch {
        if (alive) setH("down");
      }
    };
    check();
    const t = setInterval(check, 15000);
    return () => {
      alive = false;
      clearInterval(t);
    };
  }, []);
  return h;
}

export function App() {
  const { route, param } = useRoute();
  const health = useBeHealth();
  const [menu, setMenu] = useState(false);

  const reset = () => {
    if (!window.confirm("화면의 진행 상태와 요청 기록을 모두 지우고 처음부터 시작할까요?\n(DB 데이터는 유지되며, 시나리오는 순번을 자동 계산해 다시 실행할 수 있습니다.)")) return;
    resetRunState();
    resetDemoCtx();
    callLog.set([]);
    window.location.hash = "/home";
  };

  return (
    <div className="app">
      <header className="topbar">
        <a href="#/home" className="brand">
          <img src="/favicon.svg" alt="" width={22} height={22} />
          <span>변화탐지 연계 시스템 <em>데모</em></span>
        </a>
        <button type="button" className="menu-btn" aria-label="메뉴" onClick={() => setMenu(!menu)}>
          ☰
        </button>
        <nav className={`nav ${menu ? "open" : ""}`} onClick={() => setMenu(false)}>
          {ROUTES.map((r) => (
            <a key={r.id} href={`#/${r.id}`} className={r.id === route ? "on" : ""}>
              {r.label}
            </a>
          ))}
        </nav>
        <div className="top-right">
          <span className={`health h-${health}`} title="BE /actuator/health">
            <i /> BE {health === "up" ? "정상" : health === "down" ? "응답 없음" : "확인 중"}
          </span>
          <button type="button" className="btn btn-sm" onClick={reset} title="화면 진행 상태 초기화 (DB 초기화 API는 준비 중)">
            데모 초기화
          </button>
        </div>
      </header>

      {health === "down" && (
        <div className="banner">BE가 응답하지 않습니다. 컨테이너가 기동 중이거나 중지된 상태일 수 있습니다. 시나리오 실행 전에 상단 상태가 '정상'인지 확인하세요.</div>
      )}

      <main>
        {route === "home" && <Home />}
        {route === "architecture" && <Architecture />}
        {route === "flow" && <Flow />}
        {route === "guide" && <Guide param={param} />}
        {route === "observe" && <Observe />}
        {route === "decisions" && <Decisions />}
        {route === "api" && <ApiRef />}
      </main>

      <footer className="footer">
        <span>가상 데이터로 동작하는 데모입니다.</span>
        <a href="/swagger-ui.html" target="_blank" rel="noreferrer">
          Swagger
        </a>
      </footer>
    </div>
  );
}

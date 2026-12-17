import { DB_LABEL, FLOW, type FlowKey } from "../data/pipeline";

interface Props {
  active?: FlowKey;
  done?: FlowKey[];
  selected?: FlowKey;
  onSelect?: (k: FlowKey) => void;
  vertical?: boolean;
}

/** 처리 흐름도: 현재 단계 하이라이트, 완료 단계 표시 */
export function FlowDiagram({ active, done = [], selected, onSelect, vertical }: Props) {
  return (
    <ol className={`flow ${vertical ? "flow-v" : ""}`} aria-label="처리 흐름">
      {FLOW.map((s, i) => {
        const state = s.key === active ? "active" : done.includes(s.key) ? "done" : "";
        return (
          <li key={s.key} className="flow-item">
            <button
              type="button"
              className={`flow-box ${state} ${selected === s.key ? "selected" : ""} ${s.key === "regist" || s.key === "query" ? "edge" : ""}`}
              onClick={() => onSelect?.(s.key)}
              disabled={!onSelect}
              aria-current={state === "active" ? "step" : undefined}
            >
              <span className="flow-title">{s.title}</span>
              <span className="flow-sub">{s.code ? `${s.key} · ${s.sub}` : s.sub}</span>
              <span className="flow-db">
                {s.db.map((d) => (
                  <i key={d} className={`db db-${d}`}>{DB_LABEL[d]}</i>
                ))}
              </span>
            </button>
            {i < FLOW.length - 1 && <span className="flow-arrow" aria-hidden>{vertical ? "↓" : "→"}</span>}
          </li>
        );
      })}
    </ol>
  );
}

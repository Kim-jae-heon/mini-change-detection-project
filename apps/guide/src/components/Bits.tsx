import { useState, type ReactNode } from "react";
import { toCurl, type HttpMethod } from "../lib/api";

export function JsonView({ value, maxHeight = 320 }: { value: unknown; maxHeight?: number }) {
  const text = typeof value === "string" ? value : JSON.stringify(value, null, 2);
  return (
    <pre className="json" style={{ maxHeight }}>
      {text ?? "null"}
    </pre>
  );
}

export function CopyButton({ text, label = "복사" }: { text: string; label?: string }) {
  const [done, setDone] = useState(false);
  return (
    <button
      type="button"
      className="btn btn-ghost btn-sm"
      onClick={async () => {
        try {
          await navigator.clipboard.writeText(text);
          setDone(true);
          setTimeout(() => setDone(false), 1200);
        } catch {
          /* 클립보드 권한이 없으면 무시 */
        }
      }}
    >
      {done ? "복사됨" : label}
    </button>
  );
}

export function RequestBox({ method, path, body }: { method: HttpMethod; path: string; body?: unknown }) {
  const curl = toCurl(method, path, body);
  return (
    <div className="req">
      <div className="req-line">
        <span className={`method m-${method}`}>{method}</span>
        <code className="req-path">{path}</code>
      </div>
      {body !== undefined && <JsonView value={body} maxHeight={220} />}
      <details className="curl">
        <summary>
          curl로 직접 호출 <CopyButton text={curl} />
        </summary>
        <pre className="json">{curl}</pre>
      </details>
    </div>
  );
}

export function Badge({ tone, children }: { tone: "ok" | "fail" | "run" | "idle" | "info"; children: ReactNode }) {
  return <span className={`badge badge-${tone}`}>{children}</span>;
}

export function Section({ title, children, aside }: { title: string; children: ReactNode; aside?: ReactNode }) {
  return (
    <section className="section">
      <div className="section-head">
        <h2>{title}</h2>
        {aside}
      </div>
      {children}
    </section>
  );
}

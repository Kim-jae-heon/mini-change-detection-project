import { createStore } from "./store";

/** BE 공통 응답 형식 (ApiResponseDto) */
export interface ApiEnvelope<T = unknown> {
  code: number;
  message: string;
  result?: T;
  success?: boolean;
  isSuccess?: boolean;
}

export const BE_SUCCESS = 200000;

/** 데모에서 고정으로 쓰는 요청자 정보 (BE가 필수로 요구하는 값) */
export const REQ = { reqEpno: "DEMO", reqIp: "127.0.0.1" } as const;

export type HttpMethod = "GET" | "POST";

export interface CallRecord {
  id: string; // X-Request-Id 로도 전송
  at: number; // 요청 시각 (epoch ms)
  method: HttpMethod;
  path: string;
  body?: unknown;
  status?: number; // HTTP 상태
  ms?: number; // 소요 시간
  response?: unknown;
  error?: string;
  tag?: string; // 어느 시나리오/단계에서 호출했는지
}

/** 관측 페이지에서 보여 줄 호출 기록 (최근 200건) */
export const callLog = createStore<CallRecord[]>([]);

function newRequestId() {
  try {
    return crypto.randomUUID();
  } catch {
    return `req-${Date.now()}-${Math.random().toString(16).slice(2)}`;
  }
}

export function uuid() {
  return newRequestId();
}

export interface CallOptions {
  body?: unknown;
  tag?: string;
  /** 폴링처럼 반복 호출은 관측 로그에 남기지 않음 */
  quiet?: boolean;
}

export async function callApi<T = unknown>(method: HttpMethod, path: string, opts: CallOptions = {}): Promise<CallRecord & { response?: ApiEnvelope<T> }> {
  const rec: CallRecord = { id: newRequestId(), at: Date.now(), method, path, body: opts.body, tag: opts.tag };
  const started = performance.now();
  try {
    const res = await fetch(path, {
      method,
      headers: { "Content-Type": "application/json", Accept: "application/json", "X-Request-Id": rec.id },
      body: opts.body !== undefined ? JSON.stringify(opts.body) : undefined,
    });
    rec.status = res.status;
    const text = await res.text();
    try {
      rec.response = text ? JSON.parse(text) : null;
    } catch {
      rec.response = text;
    }
  } catch (e) {
    rec.error = e instanceof Error ? e.message : String(e);
  }
  rec.ms = Math.round(performance.now() - started);
  if (!opts.quiet) callLog.set((prev) => [rec, ...prev].slice(0, 200));
  return rec as CallRecord & { response?: ApiEnvelope<T> };
}

export function isBeSuccess(r?: CallRecord): boolean {
  const env = r?.response as ApiEnvelope | undefined;
  return !!env && typeof env === "object" && env.code === BE_SUCCESS;
}

export function beCode(r?: CallRecord): number | undefined {
  const env = r?.response as ApiEnvelope | undefined;
  return env && typeof env === "object" ? env.code : undefined;
}

export function beMessage(r?: CallRecord): string {
  if (!r) return "";
  if (r.error) return `네트워크 오류: ${r.error}`;
  const env = r.response as ApiEnvelope | undefined;
  return env && typeof env === "object" ? env.message ?? "" : String(r.response ?? "");
}

export function beResult<T>(r?: CallRecord): T | undefined {
  const env = r?.response as ApiEnvelope<T> | undefined;
  return env && typeof env === "object" ? env.result : undefined;
}

/** 같은 요청을 터미널에서 재현할 수 있는 curl 문자열 */
export function toCurl(method: HttpMethod, path: string, body?: unknown): string {
  const origin = typeof window !== "undefined" ? window.location.origin : "";
  const url = `${origin}${path}`;
  if (method === "GET") return `curl -s '${url}'`;
  const json = JSON.stringify(body ?? {}).replace(/'/g, "'\\''");
  return `curl -s -X POST '${url}' \\\n  -H 'Content-Type: application/json' \\\n  -d '${json}'`;
}

export function qs(params: Record<string, string | number | undefined>): string {
  const s = Object.entries(params)
    .filter(([, v]) => v !== undefined && v !== "")
    .map(([k, v]) => `${encodeURIComponent(k)}=${encodeURIComponent(String(v))}`)
    .join("&");
  return s ? `?${s}` : "";
}

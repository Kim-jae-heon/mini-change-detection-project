import { useSyncExternalStore } from "react";

/** 해시 라우터: nginx에서 SPA 폴백 설정 없이도 새로고침·링크 공유가 동작 */
export type Route = "home" | "architecture" | "flow" | "guide" | "observe" | "decisions" | "api";

export const ROUTES: { id: Route; label: string; minutes: string }[] = [
  { id: "home", label: "개요", minutes: "1분" },
  { id: "architecture", label: "아키텍처", minutes: "2분" },
  { id: "flow", label: "처리 흐름", minutes: "2분" },
  { id: "guide", label: "실행 가이드", minutes: "5~8분" },
  { id: "observe", label: "관측", minutes: "실행과 함께" },
  { id: "decisions", label: "설계 판단", minutes: "2분" },
  { id: "api", label: "API 레퍼런스", minutes: "선택" },
];

function parse(): { route: Route; param?: string } {
  const [r, param] = window.location.hash.replace(/^#\/?/, "").split("/");
  const route = (ROUTES.find((x) => x.id === r)?.id ?? "home") as Route;
  return { route, param };
}

let current = parse();
const listeners = new Set<() => void>();
window.addEventListener("hashchange", () => {
  current = parse();
  listeners.forEach((l) => l());
  window.scrollTo({ top: 0 });
});

export function useRoute() {
  return useSyncExternalStore(
    (l) => {
      listeners.add(l);
      return () => listeners.delete(l);
    },
    () => current,
  );
}

export function go(route: Route, param?: string) {
  window.location.hash = `/${route}${param ? `/${param}` : ""}`;
}

import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";

// 개발 서버: /api 등을 로컬 BE(127.0.0.1:8191)로 프록시 — 운영(nginx)과 같은 동일 출처 구조
const BE = process.env.VITE_BE_TARGET ?? "http://127.0.0.1:8191";
const proxy = Object.fromEntries(
  // changeOrigin: false → 브라우저의 Host(127.0.0.1:8180)를 그대로 넘겨 BE CORS 필터가 같은 출처로 판단 (nginx의 $http_host와 같은 원리)
  ["/api", "/actuator", "/swagger-ui", "/swagger-ui.html", "/api-docs"].map((p) => [p, { target: BE, changeOrigin: false }]),
);

export default defineConfig({
  plugins: [react()],
  server: { host: "127.0.0.1", proxy },
  build: { outDir: "dist", sourcemap: false },
});

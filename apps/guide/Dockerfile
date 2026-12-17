# ── 1단계: 빌드 (Node 최신 LTS) ──
FROM node:26.13.1-alpine AS build
WORKDIR /src
COPY package.json package-lock.json ./
RUN npm ci --no-audit --no-fund
COPY . .
# VWorld 배경지도 키 (선택). 없으면 화면이 OpenStreetMap으로 대체. 브라우저에서 쓰는 키라 번들에 포함됨 → VWorld에서 서비스 도메인 제한 필수
ARG VITE_VWORLD_KEY=""
ENV VITE_VWORLD_KEY=$VITE_VWORLD_KEY
RUN npm run build

# ── 2단계: 실행 (정적 파일 + 프록시만 담당) ──
FROM nginx:1.30.7-alpine
COPY nginx/default.conf /etc/nginx/conf.d/default.conf
COPY --from=build /src/dist /usr/share/nginx/html
EXPOSE 8080

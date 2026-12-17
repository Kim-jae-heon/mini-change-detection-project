# guide — 변화탐지 연계 시스템 데모 가이드

면접관이 BE 처리 흐름을 직접 실행해 볼 수 있는 가이드 사이트입니다. (React 19 + Vite 8 + TypeScript, 외부 UI 라이브러리 없음)

## 화면
개요 · 아키텍처 · 처리 흐름 · 실행 가이드(시나리오 A/B/C) · 관측 · 설계 판단 · API 레퍼런스

## 로컬 개발
```bash
nvm use            # Node 26.13.1
npm ci
npm run dev        # http://127.0.0.1:8180  (/api 등은 127.0.0.1:8191 BE로 프록시)
```
BE 주소가 다르면 `VITE_BE_TARGET=http://host:port npm run dev`

## 컨테이너
`.docker/docker-compose.yml`의 `guide` 서비스가 이 폴더를 빌드합니다. nginx가 정적 파일을 서빙하고 `/api/kcd/cdi/*`, `/actuator/health`, Swagger 경로만 BE로 넘깁니다.

## 배경 지도 (VWorld / OSM)
결과 조회 지도는 VWorld 일반지도·항공사진을 쓰고, 키가 없거나 타일을 못 불러오면 OpenStreetMap으로 자동 전환합니다.
- 키 발급: vworld.kr 오픈API → 인증키 신청. **서비스 URL에 실제 접속 주소를 등록**해야 합니다 (로컬: `http://127.0.0.1:8181`, 공개 시 터널 도메인).
- 컨테이너: `.docker/.env`에 `VWORLD_KEY=...` 작성 후 `docker compose -f .docker/docker-compose.yml up -d --build guide`
- 로컬 개발: `.env.example`을 `.env.local`로 복사해 `VITE_VWORLD_KEY` 입력
- 키는 브라우저에서 쓰이므로 빌드 결과(JS)에 포함됩니다. 노출을 전제로 VWorld의 도메인 제한으로 보호합니다.

## 문구 수정
소개·역할·설계 판단·API 목록은 `src/data/content.ts`, 시나리오는 `src/data/scenarios.ts`, 처리 흐름 설명은 `src/data/pipeline.ts`에 있습니다.

import { useMemo, useState } from "react";
import { bbox, parseGeometry, type Poly } from "../lib/geom";

export interface MapItem {
  id: string;
  geom: unknown; // EWKB hex 또는 WKT
  chnCd?: string;
  label?: string;
  nat?: boolean; // 국유재산 판정 객체
}

const CHN_COLOR: Record<string, string> = { "1": "var(--c-class)", "2": "var(--c-area)", "3": "var(--c-cant)" };
export const CLS_NAME: Record<string, string> = {
  "010": "도로", "020": "건물", "030": "비닐하우스", "040": "논/밭", "050": "과수원", "060": "초지", "070": "숲", "080": "물",
  "090": "모래/자갈", "100": "적치물", "110": "컨테이너", "120": "일반토지", "130": "태양광", "140": "물탱크", "150": "미분류", "160": "기타",
};
export const clsName = (c?: string) => (c ? CLS_NAME[c] ?? c : "-");
export const CHN_NAME: Record<string, string> = { "0": "변화없음", "1": "분류변화", "2": "면적변화", "3": "검출불가", "4": "탐지실패" };

/** 지도 라이브러리 없이 SVG로 탐지 폴리곤을 그림 (좌표계 EPSG:5186, 미터 단위) */
export function PolygonMap({ items, height = 300 }: { items: MapItem[]; height?: number }) {
  const [hover, setHover] = useState<string | null>(null);
  const parsed = useMemo(() => items.map((it) => ({ ...it, polys: parseGeometry(it.geom) })).filter((x) => x.polys.length), [items]);
  const box = bbox(parsed.map((p) => p.polys));
  if (!box) return <div className="map-empty">그릴 수 있는 폴리곤이 없습니다.</div>;

  const [minX, minY, maxX, maxY] = box;
  const pad = Math.max(maxX - minX, maxY - minY) * 0.08 + 10;
  const w = maxX - minX + pad * 2;
  const h = maxY - minY + pad * 2;
  const toPath = (p: Poly) =>
    p.map((ring) => ring.map(([x, y], i) => `${i ? "L" : "M"}${(x - minX + pad).toFixed(2)},${(maxY - y + pad).toFixed(2)}`).join("") + "Z").join("");
  const hovered = parsed.find((p) => p.id === hover);

  return (
    <figure className="map">
      <svg viewBox={`0 0 ${w} ${h}`} style={{ height }} role="img" aria-label={`탐지 폴리곤 ${parsed.length}개`}>
        {parsed.map((it) => (
          <path
            key={it.id}
            d={it.polys.map(toPath).join("")}
            fill={CHN_COLOR[it.chnCd ?? ""] ?? "var(--c-other)"}
            className={`map-poly ${hover === it.id ? "hover" : ""}`}
            fillRule="evenodd"
            onMouseEnter={() => setHover(it.id)}
            onMouseLeave={() => setHover(null)}
          >
            <title>{it.label ?? it.id}</title>
          </path>
        ))}
      </svg>
      <figcaption>
        <span className="legend">
          <i style={{ background: "var(--c-class)" }} /> 분류변화 <i style={{ background: "var(--c-area)" }} /> 면적변화{" "}
          <i style={{ background: "var(--c-cant)" }} /> 검출불가
        </span>
        <span className="muted">{hovered ? hovered.label ?? hovered.id : `${parsed.length}개 · EPSG:5186 (가상 좌표)`}</span>
      </figcaption>
    </figure>
  );
}

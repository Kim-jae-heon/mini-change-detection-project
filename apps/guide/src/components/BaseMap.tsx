import { useEffect, useRef, useState } from "react";
import "ol/ol.css";
import OlMap from "ol/Map";
import View from "ol/View";
import TileLayer from "ol/layer/Tile";
import VectorLayer from "ol/layer/Vector";
import VectorSource from "ol/source/Vector";
import XYZ from "ol/source/XYZ";
import OSM from "ol/source/OSM";
import Feature from "ol/Feature";
import Polygon from "ol/geom/Polygon";
import { Fill, Stroke, Style } from "ol/style";
import { register } from "ol/proj/proj4";
import proj4 from "proj4";
import { parseGeometry } from "../lib/geom";
import type { MapItem } from "./PolygonMap";

// 탐지 폴리곤 좌표계: EPSG:5186 (Korea 2000 / Central Belt 2010) → 배경 지도(EPSG:3857)로 변환
proj4.defs("EPSG:5186", "+proj=tmerc +lat_0=38 +lon_0=127 +k=1 +x_0=200000 +y_0=600000 +ellps=GRS80 +towgs84=0,0,0,0,0,0,0 +units=m +no_defs");
register(proj4);

/** VWorld 키는 빌드 시점 환경변수 (.docker/.env 의 VWORLD_KEY → Dockerfile ARG → VITE_VWORLD_KEY) */
const VWORLD_KEY = (import.meta.env.VITE_VWORLD_KEY as string | undefined)?.trim() ?? "";
const VWORLD_ATTR = '© <a href="https://www.vworld.kr" target="_blank" rel="noreferrer">VWorld</a> 국토교통부';

type Mode = "base" | "satellite" | "osm";

const vworld = (layer: "Base" | "Satellite" | "Hybrid", ext: "png" | "jpeg") =>
  new XYZ({ url: `https://api.vworld.kr/req/wmts/1.0.0/${VWORLD_KEY}/${layer}/{z}/{y}/{x}.${ext}`, attributions: VWORLD_ATTR, maxZoom: 19, crossOrigin: "anonymous" });

const COLORS: Record<string, [string, string]> = {
  "1": ["rgba(220, 60, 40, 0.45)", "#b4231a"], // 분류변화
  "2": ["rgba(30, 110, 220, 0.42)", "#1a4f9c"], // 면적변화
  "3": ["rgba(140, 140, 140, 0.45)", "#555"], // 검출불가
};
const NAT_STROKE = "#7b2cbf"; // 국유재산 판정 객체 테두리
const styleOf = (chnCd: string | undefined, hover: boolean, nat = false) => {
  const [fill, stroke] = COLORS[chnCd ?? ""] ?? ["rgba(60, 140, 100, 0.45)", "#2d6b4f"];
  return new Style({
    fill: new Fill({ color: fill }),
    stroke: new Stroke({ color: hover ? "#ffd400" : nat ? NAT_STROKE : stroke, width: hover ? 3.5 : nat ? 3.5 : 1.6 }),
  });
};

/** 배경 지도 위에 탐지 폴리곤 표시 — VWorld(일반/항공) 우선, 키가 없거나 타일 로딩이 실패하면 OSM으로 자동 대체 */
export default function BaseMap({ items, height = 380 }: { items: MapItem[]; height?: number }) {
  const el = useRef<HTMLDivElement>(null);
  const mapRef = useRef<OlMap | null>(null);
  const baseRef = useRef<TileLayer<XYZ | OSM> | null>(null);
  const labelRef = useRef<TileLayer<XYZ> | null>(null);
  const [mode, setMode] = useState<Mode>(VWORLD_KEY ? "base" : "osm");
  const [notice, setNotice] = useState<string | null>(VWORLD_KEY ? null : "VWorld 키가 설정되지 않아 OpenStreetMap을 사용합니다.");
  const [hover, setHover] = useState<string | null>(null);

  // 지도·폴리곤 생성 (items가 바뀔 때마다 다시 그림)
  useEffect(() => {
    if (!el.current) return;
    const source = new VectorSource();
    for (const it of items) {
      for (const poly of parseGeometry(it.geom)) {
        const g = new Polygon(poly);
        g.transform("EPSG:5186", "EPSG:3857");
        const f = new Feature({ geometry: g, label: it.label ?? it.id, chnCd: it.chnCd, nat: !!it.nat });
        f.setId(it.id + ":" + source.getFeatures().length);
        f.setStyle(styleOf(it.chnCd, false, !!it.nat));
        source.addFeature(f);
      }
    }
    const base = new TileLayer<XYZ | OSM>({ source: new OSM() });
    const label = new TileLayer<XYZ>({ visible: false });
    const map = new OlMap({ target: el.current, layers: [base, label, new VectorLayer({ source })], view: new View({ center: [0, 0], zoom: 2 }) });
    mapRef.current = map;
    baseRef.current = base;
    labelRef.current = label;
    const extent = source.getExtent();
    if (source.getFeatures().length && extent) map.getView().fit(extent, { padding: [40, 40, 40, 40], maxZoom: 18 });

    let hovered: Feature | null = null;
    map.on("pointermove", (e) => {
      const f = (map.forEachFeatureAtPixel(e.pixel, (x) => x) as Feature | undefined) ?? null;
      if (f === hovered) return;
      hovered?.setStyle(styleOf(hovered.get("chnCd"), false, hovered.get("nat")));
      f?.setStyle(styleOf(f.get("chnCd"), true, f.get("nat")));
      hovered = f;
      setHover(f ? (f.get("label") as string) : null);
      const target = map.getTargetElement();
      if (target) target.style.cursor = f ? "pointer" : "";
    });
    return () => {
      map.setTarget(undefined);
      mapRef.current = null;
    };
  }, [items]);

  // 배경 지도 전환 + VWorld 실패 시 OSM 대체
  useEffect(() => {
    const base = baseRef.current;
    const label = labelRef.current;
    if (!base || !label) return;
    if (mode === "osm") {
      base.setSource(new OSM());
      label.setVisible(false);
      return;
    }
    const src = mode === "base" ? vworld("Base", "png") : vworld("Satellite", "jpeg");
    let ok = 0;
    let fail = 0;
    src.on("tileloadend", () => (ok += 1));
    src.on("tileloaderror", () => {
      fail += 1;
      // 성공한 타일 없이 연속 실패하면 키·도메인 등록 문제로 보고 OSM으로 전환
      if (ok === 0 && fail >= 4) {
        setNotice("VWorld 타일을 불러오지 못해 OpenStreetMap으로 전환했습니다. (API 키 또는 등록 도메인을 확인하세요)");
        setMode("osm");
      }
    });
    base.setSource(src);
    if (mode === "satellite") {
      label.setSource(vworld("Hybrid", "png"));
      label.setVisible(true);
    } else label.setVisible(false);
  }, [mode, items]); // items가 바뀌면 지도가 새로 만들어지므로 현재 배경을 다시 적용

  return (
    <figure className="map basemap">
      <div className="basemap-tools">
        {VWORLD_KEY && (
          <>
            <button type="button" className={`btn btn-sm ${mode === "base" ? "on" : ""}`} onClick={() => setMode("base")}>일반지도</button>
            <button type="button" className={`btn btn-sm ${mode === "satellite" ? "on" : ""}`} onClick={() => setMode("satellite")}>항공사진</button>
          </>
        )}
        <button type="button" className={`btn btn-sm ${mode === "osm" ? "on" : ""}`} onClick={() => setMode("osm")}>OSM</button>
      </div>
      <div ref={el} className="basemap-canvas" style={{ height }} role="img" aria-label={`배경 지도 위 탐지 폴리곤 ${items.length}개`} />
      <figcaption>
        <span className="legend">
          <i style={{ background: COLORS["1"][0] }} /> 분류변화 <i style={{ background: COLORS["2"][0] }} /> 면적변화{" "}
          <i style={{ background: COLORS["3"][0] }} /> 검출불가 <i className="legend-nat" style={{ borderColor: NAT_STROKE }} /> 국유재산 판정
        </span>
        <span className="muted">{hover ?? `${items.length}개 · EPSG:5186 → 3857 변환`}</span>
      </figcaption>
      {notice && <p className="map-notice">{notice}</p>}
    </figure>
  );
}

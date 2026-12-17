/**
 * 탐지 폴리곤 해석기
 * - BE 조회 API는 PostGIS geometry 컬럼을 그대로 반환하므로 값이 16진수 EWKB 문자열로 온다.
 * - WKT(POLYGON((...)))로 오는 경우도 함께 처리한다.
 * 지원: Polygon, MultiPolygon (2D, Z/M 좌표는 무시)
 */
export type Ring = [number, number][];
export type Poly = Ring[]; // 외곽 + 구멍

export function parseGeometry(value: unknown): Poly[] {
  if (typeof value !== "string" || !value) return [];
  const s = value.trim();
  if (/^[0-9a-fA-F]+$/.test(s) && s.length > 18) return parseEwkbHex(s);
  if (/^(SRID=\d+;)?\s*(MULTI)?POLYGON/i.test(s)) return parseWkt(s.replace(/^SRID=\d+;/i, ""));
  return [];
}

function parseEwkbHex(hex: string): Poly[] {
  const bytes = new Uint8Array(hex.length / 2);
  for (let i = 0; i < bytes.length; i++) bytes[i] = parseInt(hex.substr(i * 2, 2), 16);
  const view = new DataView(bytes.buffer);
  let off = 0;

  function readGeom(): Poly[] {
    const le = view.getUint8(off) === 1;
    off += 1;
    const raw = view.getUint32(off, le);
    off += 4;
    // EWKB 플래그(Z/M/SRID) + ISO WKB 코드(1000=Z, 2000=M, 3000=ZM) 모두 처리
    const code = raw & 0x0fffffff;
    const iso = Math.floor(code / 1000);
    const hasZ = (raw & 0x80000000) !== 0 || iso === 1 || iso === 3;
    const hasM = (raw & 0x40000000) !== 0 || iso === 2 || iso === 3;
    if ((raw & 0x20000000) !== 0) off += 4; // SRID
    const dims = 2 + (hasZ ? 1 : 0) + (hasM ? 1 : 0);
    const base = code % 1000;

    const readRing = (): Ring => {
      const n = view.getUint32(off, le);
      off += 4;
      const ring: Ring = [];
      for (let i = 0; i < n; i++) {
        const x = view.getFloat64(off, le);
        const y = view.getFloat64(off + 8, le);
        off += 8 * dims;
        ring.push([x, y]);
      }
      return ring;
    };

    if (base === 3) {
      const nr = view.getUint32(off, le);
      off += 4;
      const poly: Poly = [];
      for (let r = 0; r < nr; r++) poly.push(readRing());
      return [poly];
    }
    if (base === 6) {
      const np = view.getUint32(off, le);
      off += 4;
      const out: Poly[] = [];
      for (let p = 0; p < np; p++) out.push(...readGeom());
      return out;
    }
    return [];
  }

  try {
    return readGeom();
  } catch {
    return [];
  }
}

function parseWkt(wkt: string): Poly[] {
  const nums = (ring: string): Ring =>
    ring
      .split(",")
      .map((p) => p.trim().split(/\s+/).map(Number))
      .filter((a) => a.length >= 2 && a.every((n) => !Number.isNaN(n)))
      .map((a) => [a[0], a[1]] as [number, number]);
  const polys: Poly[] = [];
  const polyRe = /\(\s*(\([^()]+\)(?:\s*,\s*\([^()]+\))*)\s*\)/g;
  let m: RegExpExecArray | null;
  while ((m = polyRe.exec(wkt))) {
    const rings = m[1].match(/\([^()]+\)/g) ?? [];
    polys.push(rings.map((r) => nums(r.slice(1, -1))));
  }
  return polys;
}

export function bbox(polys: Poly[][]): [number, number, number, number] | null {
  let minX = Infinity, minY = Infinity, maxX = -Infinity, maxY = -Infinity;
  for (const ps of polys) for (const p of ps) for (const r of p) for (const [x, y] of r) {
    if (x < minX) minX = x;
    if (y < minY) minY = y;
    if (x > maxX) maxX = x;
    if (y > maxY) maxY = y;
  }
  return Number.isFinite(minX) ? [minX, minY, maxX, maxY] : null;
}

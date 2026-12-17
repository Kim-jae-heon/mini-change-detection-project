#!/usr/bin/env python3
"""
SHP → Oracle V_LP_PA_CBND_LX 시드 스크립트

멱등성 보장: 매 실행마다 기존 데이터를 DELETE 후 재삽입.
Oracle 및 대상 테이블이 준비될 때까지 자동 대기.
"""

import os
import sys
import time
from datetime import datetime

# SHP 읽기는 순수 Python 라이브러리 pyshp 사용 (fiona는 GDAL이 필요해 Apple Silicon 등에서 빌드 실패)
import shapefile
import oracledb


def _ring(r):
    return "(" + ", ".join(f"{x!r} {y!r}" for x, y, *_ in r) + ")"


def geo_to_wkt(gi):
    """pyshp __geo_interface__(Polygon/MultiPolygon) → WKT.
    shapely(numpy·GEOS 네이티브 바이너리)는 Apple Silicon Docker에서 SIGILL(종료 코드 132)로 죽는 경우가 있어 순수 Python으로 변환.
    lrm.shp 2,745필지 전체에서 shapely 결과와 좌표·링 순서까지 동일함을 확인."""
    t, c = gi["type"], gi["coordinates"]
    if t == "Polygon":
        return "POLYGON (" + ", ".join(_ring(r) for r in c) + ")"
    if t == "MultiPolygon":
        return "MULTIPOLYGON (" + ", ".join("(" + ", ".join(_ring(r) for r in p) + ")" for p in c) + ")"
    raise ValueError(f"지원하지 않는 도형: {t}")

# ── 환경 변수 ──────────────────────────────────────────
ORACLE_HOST = os.environ.get("ORACLE_HOST", "oracle19c-kcd")
ORACLE_PORT = int(os.environ.get("ORACLE_PORT", "1521"))
ORACLE_SID = os.environ.get("ORACLE_SID", "ORCL")
ORACLE_SYS_PWD = os.environ.get("ORACLE_PWD", "oracle")
ORACLE_USER = os.environ.get("ORACLE_USER", "gis")
ORACLE_PASS = os.environ.get("ORACLE_PASS", "gis#123")
SHP_PATH = os.environ.get("SHP_PATH", "/seed-data/lrm.shp")
SRID = int(os.environ.get("SRID", "5186"))
TABLE_NAME = "V_LP_PA_CBND_LX"

MAX_RETRIES = 60
RETRY_INTERVAL = 10


def log(msg: str) -> None:
    print(f"[{datetime.now().strftime('%H:%M:%S')}] {msg}", flush=True)


def get_connection() -> oracledb.Connection:
    """Oracle thin-mode 연결 (Instant Client 불필요)."""
    dsn = f"{ORACLE_HOST}:{ORACLE_PORT}/{ORACLE_SID}"
    return oracledb.connect(user=ORACLE_USER, password=ORACLE_PASS, dsn=dsn)


def wait_for_table() -> oracledb.Connection:
    """Oracle 기동 + 테이블 존재 확인까지 대기."""
    log(f"Oracle 대기 중 (최대 {MAX_RETRIES}회 × {RETRY_INTERVAL}s)...")
    for attempt in range(1, MAX_RETRIES + 1):
        try:
            conn = get_connection()
            with conn.cursor() as cur:
                cur.execute(
                    "SELECT COUNT(*) FROM user_tables WHERE table_name = :1",
                    [TABLE_NAME],
                )
                if cur.fetchone()[0] > 0:
                    log("Oracle 준비 완료 — 테이블 확인됨.")
                    return conn
                log(f"테이블 {TABLE_NAME} 미존재, 대기 중... ({attempt}/{MAX_RETRIES})")
            conn.close()
        except Exception as e:
            log(f"연결 실패 ({attempt}/{MAX_RETRIES}): {e}")
        time.sleep(RETRY_INTERVAL)

    log("ERROR: Oracle/테이블 준비 시간 초과.")
    sys.exit(1)


def seed(conn: oracledb.Connection) -> None:
    """SHP 파일 읽어 V_LP_PA_CBND_LX 에 삽입."""
    # SYSDBA로 테이블스페이스 쿼터 보장
    dsn = f"{ORACLE_HOST}:{ORACLE_PORT}/{ORACLE_SID}"
    with oracledb.connect(
        user="sys", password=ORACLE_SYS_PWD, dsn=dsn, mode=oracledb.AUTH_MODE_SYSDBA
    ) as sys_conn:
        with sys_conn.cursor() as cur:
            cur.execute(f"ALTER USER {ORACLE_USER} QUOTA UNLIMITED ON USERS")
            log("테이블스페이스 쿼터 설정 완료.")

    with conn.cursor() as cur:
        # 멱등성: 기존 데이터 삭제
        cur.execute(f"DELETE FROM {TABLE_NAME}")
        deleted = cur.rowcount
        log(f"기존 데이터 {deleted}건 삭제.")

        # SHP 읽기
        with shapefile.Reader(SHP_PATH, encoding="utf-8") as src:  # lrm.cpg = UTF-8
            total = len(src)
            log(f"SHP 레코드 수: {total}")

            insert_sql = (
                f"INSERT INTO {TABLE_NAME} (FID, PNU, JIBUN, INSERT_DT, SHAPE) "
                f"VALUES (:fid, :pnu, :jibun, SYSDATE, SDO_GEOMETRY(:wkt, {SRID}))"
            )

            # WKT가 4000바이트 초과 가능 → CLOB 바인드
            cur.setinputsizes(wkt=oracledb.DB_TYPE_CLOB)

            batch = []
            for idx, sr in enumerate(src.iterShapeRecords(), start=1):
                props = sr.record.as_dict()
                wkt = geo_to_wkt(sr.shape.__geo_interface__)
                batch.append(
                    {
                        "fid": idx,
                        "pnu": props.get("pnu"),
                        "jibun": props.get("jibun"),
                        "wkt": wkt,
                    }
                )

                if len(batch) >= 500:
                    cur.executemany(insert_sql, batch)
                    log(f"  진행: {idx}/{total}")
                    batch = []

            if batch:
                cur.executemany(insert_sql, batch)

        conn.commit()
        log(f"시드 완료: {total}건 삽입.")


def main() -> None:
    log("=== LRM → V_LP_PA_CBND_LX 시드 시작 ===")

    if not os.path.exists(SHP_PATH):
        log(f"ERROR: SHP 파일 없음: {SHP_PATH}")
        sys.exit(1)

    conn = wait_for_table()
    try:
        seed(conn)
    finally:
        conn.close()

    log("=== 시드 완료 ===")


if __name__ == "__main__":
    main()

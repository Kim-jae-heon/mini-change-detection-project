import { Section } from "../components/Bits";

const LAYERS = [
  { name: "Controller", items: ["ChnController — 회차 등록·조회", "RlxController — 판정 조회·라벨", "LrmController — 지적도 동기화", "AdmController — 행정재산 (데모 범위 밖)"] },
  { name: "Service", items: ["ChnService — 5단계 파이프라인", "RlxService — 원장 동기화·판정·Oracle 내보내기·SHP", "PnuService — 공간 매핑", "LrmService — 지적도 Oracle → PostGIS"] },
  { name: "Mapper (MyBatis)", items: ["postgres — 업무 DB (ngnp)", "oracle — 국유재산 원장 (NGNP)", "oracle_lrm — 지적도 (GIS)", "kamcocds — 외부 연계 DB", "base — 공통"] },
];

const TABLES = [
  { db: "PostgreSQL · ngnp", tone: "PG", rows: [
    ["tb_cdi_chn_dtct_mst", "변화탐지 회차 마스터"],
    ["tb_cdi_chn_dtct_mst_excn", "단계별 실행 이력 (진행률·오류)"],
    ["tb_cdi_chn_dtct_cont_partition", "탐지 객체 (회차별 파티션, EPSG:5186)"],
    ["tb_cdi_pnu_dtct_mpng_partition", "객체 × 필지 공간 매핑 (회차별 파티션)"],
    ["lrm_cont_partition", "지적도 필지 (Oracle에서 동기화)"],
    ["tb_rla_ldgr_bas_cont", "국유재산 원장 사본 (Oracle에서 동기화)"],
    ["tb_rlb_chn_dtct_lst / _tot", "국유재산 변화 판정 목록·집계"],
    ["tb_cdi_api_log", "API 호출 이력"],
  ] },
  { db: "Oracle · FREEPDB1", tone: "ORA", rows: [
    ["NGNP.TB_RLA_LDGR_BAS", "국유재산 원장 (원본)"],
    ["NGNP.TB_RLB_CHN_DTCT_LST / _TOT", "판정 결과 (운영 화면이 사용)"],
    ["GIS.V_LP_PA_CBND_LX", "지적도 (SDO_GEOMETRY)"],
  ] },
  { db: "PostgreSQL · kcmco_cds", tone: "CDS", rows: [
    ["tb_cdi_pipeline_status", "외부 시스템용 파이프라인 진행 상태"],
    ["tb_pnu", "연계 필지 정보"],
  ] },
];

export function Architecture() {
  return (
    <div className="page">
      <h1>아키텍처</h1>
      <p className="lead">면접관 브라우저부터 DB까지 요청이 지나가는 경로와, BE 내부 계층·데이터 배치를 보여 줍니다.</p>

      <Section title="컨테이너 구성">
        <div className="arch">
          <div className="arch-node ext">면접관 브라우저</div>
          <div className="arch-link">HTTPS</div>
          <div className="arch-node ext">Cloudflare Access · Tunnel<small>인증 · 외부 포트 없이 공개</small></div>
          <div className="arch-link">터널</div>
          <div className="arch-node">guide (nginx)<small>이 화면 + /api 프록시</small></div>
          <div className="arch-link">/api</div>
          <div className="arch-node main">be (Spring Boot)<small>Java 25 · 5개 데이터소스</small></div>
          <div className="arch-link">JDBC · 파일</div>
          <div className="arch-dbs">
            <div className="arch-node db-PG">PostgreSQL 17 + PostGIS<small>ngnp · kcmco_cds</small></div>
            <div className="arch-node db-ORA">Oracle Database Free<small>FREEPDB1 · NGNP · GIS</small></div>
            <div className="arch-node db-FILE">탐지 결과 폴더<small>GeoJSON/SHP (가상 데이터, 읽기 전용)</small></div>
          </div>
        </div>
        <p className="muted">외부에 열린 포트는 없습니다. 브라우저는 같은 도메인의 /api만 호출하므로 CORS 설정도 필요 없습니다.</p>
      </Section>

      <Section title="BE 계층">
        <div className="layers">
          {LAYERS.map((l) => (
            <div key={l.name} className="layer">
              <h4>{l.name}</h4>
              <ul>
                {l.items.map((i) => (
                  <li key={i}>{i}</li>
                ))}
              </ul>
            </div>
          ))}
        </div>
        <p className="muted">DB마다 DataSource·SqlSessionFactory·매퍼 패키지가 분리되어 있어, 매퍼 경로만 봐도 어느 DB를 쓰는지 알 수 있습니다.</p>
      </Section>

      <Section title="주요 테이블과 DB 배치">
        <div className="grid3">
          {TABLES.map((t) => (
            <div key={t.db} className={`card tbl-${t.tone}`}>
              <h4>{t.db}</h4>
              <table>
                <tbody>
                  {t.rows.map(([n, d]) => (
                    <tr key={n}>
                      <td><code>{n}</code></td>
                      <td>{d}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          ))}
        </div>
      </Section>
    </div>
  );
}

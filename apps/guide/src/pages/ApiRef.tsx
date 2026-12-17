import { API_DOCS, ERROR_CODES } from "../data/content";
import { Section } from "../components/Bits";

export function ApiRef() {
  return (
    <div className="page">
      <h1>API 레퍼런스</h1>
      <p className="lead">
        데모 시나리오에서 사용하는 API만 모았습니다. 전체 명세는{" "}
        <a href="/swagger-ui.html" target="_blank" rel="noreferrer">
          Swagger UI
        </a>
        에서 볼 수 있습니다.
      </p>

      <Section title="데모에서 사용하는 API">
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>메서드</th>
                <th>경로</th>
                <th>설명</th>
                <th>시나리오</th>
              </tr>
            </thead>
            <tbody>
              {API_DOCS.map((a) => (
                <tr key={a.method + a.path}>
                  <td><span className={`method m-${a.method}`}>{a.method}</span></td>
                  <td><code>{a.path}</code></td>
                  <td>{a.summary}</td>
                  <td className="muted">{a.scenario}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </Section>

      <Section title="공통 응답 형식">
        <pre className="json">{`{
  "code": 200000,        // BE 업무 코드 (HTTP 상태는 항상 200)
  "message": "Success",
  "result": { ... },     // 성공 시 데이터
  "success": true
}`}</pre>
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>코드</th>
                <th>의미</th>
              </tr>
            </thead>
            <tbody>
              {ERROR_CODES.map(([c, m]) => (
                <tr key={c}>
                  <td><code>{c}</code></td>
                  <td>{m}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </Section>
    </div>
  );
}

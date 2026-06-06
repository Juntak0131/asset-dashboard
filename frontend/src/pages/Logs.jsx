import { useState, useEffect } from 'react';
import api from '../api/axios';

// 로그 리포트 화면 (Genian NAC 벤치마크의 "로그 리포트"에 해당).
// 여기 표시되는 로그는 사용자가 직접 적는 게 아니라,
// 백엔드의 AOP(LogAspect)가 쓰기 작업을 가로채 자동으로 쌓은 감사 기록입니다.
function Logs() {
  const [logs, setLogs] = useState([]);

  const load = async () => {
    const res = await api.get('/logs');
    setLogs(res.data);
  };

  useEffect(() => { load(); }, []);

  // ISO 시간 문자열을 보기 좋게 변환 (예: 2026-06-06T13:05:21 → 06-06 13:05:21)
  const fmt = (iso) => {
    if (!iso) return '—';
    return iso.replace('T', ' ').substring(5, 19);
  };

  return (
    <>
      <div className="top">
        <div><h1>로그 리포트</h1><div className="sub">AOP가 자동 기록한 시스템 감사 로그 (누가·언제·무엇을)</div></div>
        <button className="btn" onClick={load}>새로고침</button>
      </div>

      <div className="card">
        <table>
          <thead>
            <tr><th>ID</th><th>수행자</th><th>작업</th><th>상세</th><th>결과</th><th>시각</th></tr>
          </thead>
          <tbody>
            {logs.length > 0 ? (
              logs.map((log) => (
                <tr key={log.id}>
                  <td>#{log.id}</td>
                  <td>{log.actor}</td>
                  <td><span className="tag t-use">{log.action}</span></td>
                  <td style={{ color: 'var(--ink-dim)', fontFamily: 'var(--mono)', fontSize: 11 }}>{log.detail}</td>
                  <td><span className={log.success ? 'tag t-ok' : 'tag t-dis'}>{log.success ? '성공' : '실패'}</span></td>
                  <td style={{ fontFamily: 'var(--mono)', fontSize: 11 }}>{fmt(log.createdAt)}</td>
                </tr>
              ))
            ) : (
              <tr><td colSpan="6" className="empty">기록된 로그가 없습니다. (자산을 등록/수정해 보세요)</td></tr>
            )}
          </tbody>
        </table>
      </div>
    </>
  );
}

export default Logs;

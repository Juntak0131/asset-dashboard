import { useState, useEffect } from 'react';
import api from '../api/axios';

function Dashboard() {
  const [summary, setSummary] = useState({ total: 0, available: 0, inUse: 0, repair: 0, disposed: 0 });
  const [metrics, setMetrics] = useState([]);

  // KPI 집계는 처음 한 번만 불러옵니다.
  const loadSummary = async () => {
    const res = await api.get('/dashboard/summary');
    setSummary(res.data);
  };

  // 실시간 메트릭은 주기적으로 다시 불러옵니다.
  const loadMetrics = async () => {
    const res = await api.get('/dashboard/metrics');
    setMetrics(res.data);
  };

  // useEffect: 화면이 처음 그려질 때 1번 실행됩니다.
  // 여기서 데이터를 불러오고, 3초마다 메트릭을 다시 부르는 타이머(setInterval)를 겁니다.
  useEffect(() => {
    loadSummary();
    loadMetrics();

    const timer = setInterval(() => {
      loadMetrics();
    }, 3000);

    // useEffect가 반환하는 함수는 "정리(cleanup)" 함수입니다.
    // 화면을 떠날 때 타이머를 해제해 메모리 누수를 막습니다.
    return () => clearInterval(timer);
  }, []); // 빈 배열 = 최초 1회만 설정

  // 현재 평균 CPU (가장 최근 측정값)
  const latestCpu = metrics.length > 0 ? metrics[metrics.length - 1].cpuUsage : 0;
  const usageRate = summary.total > 0 ? Math.round((summary.inUse / summary.total) * 100) : 0;

  // 도넛 차트용 conic-gradient 문자열 만들기 (상태별 누적 비율)
  const buildDonut = () => {
    const t = summary.total;
    if (t === 0) return 'conic-gradient(var(--line) 0 100%)';
    const a = (summary.available / t) * 100;
    const b = a + (summary.inUse / t) * 100;
    const c = b + (summary.repair / t) * 100;
    return `conic-gradient(var(--accent) 0 ${a}%, var(--accent-2) ${a}% ${b}%, var(--warn) ${b}% ${c}%, var(--danger) ${c}% 100%)`;
  };

  // 비율(%) 계산 헬퍼
  const pct = (n) => (summary.total > 0 ? Math.round((n / summary.total) * 100) : 0);

  return (
    <>
      <div className="top">
        <div>
          <h1>리소스 모니터링 대시보드</h1>
          <div className="sub">실시간 자산 상태 및 시스템 리소스 추이</div>
        </div>
        <div className="live"><span className="pulse"></span> LIVE · 3초마다 갱신</div>
      </div>

      {/* KPI 카드 4개 */}
      <div className="kpis">
        <div className="card kpi"><div className="lbl">전체 자산</div><div className="val">{summary.total}</div><div className="delta neu">대 등록됨</div></div>
        <div className="card kpi"><div className="lbl">사용 중</div><div className="val">{summary.inUse}</div><div className="delta up">▲ {usageRate}% 가동률</div></div>
        <div className="card kpi"><div className="lbl">현재 CPU</div><div className="val">{latestCpu}<span style={{ fontSize: 16, color: 'var(--ink-dim)' }}>%</span></div><div className="delta up">실시간</div></div>
        <div className="card kpi"><div className="lbl">수리 / 폐기</div><div className="val">{summary.repair + summary.disposed}</div><div className="delta down">점검 필요</div></div>
      </div>

      {/* 차트 영역 */}
      <div className="grid2">
        <div className="card">
          <h3>시간대별 리소스 사용률</h3>
          <div className="desc">CPU · Memory 사용률 — 최근 {metrics.length}개 구간 (실시간 polling)</div>
          <div className="chart">
            {metrics.length === 0
              ? <div className="empty">측정 데이터를 기다리는 중...</div>
              : metrics.map((m) => (
                  // 각 측정 시점마다 CPU(파랑) / Memory(초록) 막대 2개를 표시
                  <div key={m.id} style={{ flex: 1, display: 'flex', gap: 2, alignItems: 'flex-end', height: '100%' }}>
                    <div className="bar" style={{ height: `${m.cpuUsage}%`, background: 'linear-gradient(180deg,var(--accent-2),rgba(37,99,235,.18))' }} title={`CPU ${m.cpuUsage}%`}></div>
                    <div className="bar" style={{ height: `${m.memoryUsage}%`, background: 'linear-gradient(180deg,var(--accent),rgba(22,163,74,.15))' }} title={`Memory ${m.memoryUsage}%`}></div>
                  </div>
                ))}
          </div>
          <div className="legend">
            <span><i style={{ background: 'var(--accent-2)' }}></i>CPU %</span>
            <span><i style={{ background: 'var(--accent)' }}></i>Memory %</span>
          </div>
        </div>

        <div className="card">
          <h3>자산 상태 분포</h3>
          <div className="desc">AssetStatus 비율</div>
          <div className="donut" style={{ background: buildDonut() }}>
            <b>{summary.total}</b><small>TOTAL</small>
          </div>
          <div className="legend" style={{ flexWrap: 'wrap', gap: '8px 16px', marginTop: 18 }}>
            <span><i style={{ background: 'var(--accent)' }}></i>사용가능 {pct(summary.available)}%</span>
            <span><i style={{ background: 'var(--accent-2)' }}></i>사용중 {pct(summary.inUse)}%</span>
            <span><i style={{ background: 'var(--warn)' }}></i>수리중 {pct(summary.repair)}%</span>
            <span><i style={{ background: 'var(--danger)' }}></i>폐기 {pct(summary.disposed)}%</span>
          </div>
        </div>
      </div>
    </>
  );
}

export default Dashboard;

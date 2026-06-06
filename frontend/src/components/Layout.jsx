import { useNavigate, useLocation } from 'react-router-dom';

// 로그인 후 모든 화면을 감싸는 공통 레이아웃 (왼쪽 사이드바 + 본문).
// children 으로 각 페이지 내용을 받아서 오른쪽 본문 영역에 보여줍니다.
function Layout({ children }) {
  const nav = useNavigate();
  const location = useLocation();

  // 현재 로그인한 사용자 정보 (로그인 시 localStorage에 저장해 둔 값)
  const role = localStorage.getItem('role');
  const nickname = localStorage.getItem('nickname') || '사용자';
  const isAdmin = role === 'ADMIN';

  // 로그아웃: 저장된 인증 정보를 지우고 로그인 화면으로 이동
  const onLogout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('role');
    localStorage.removeItem('nickname');
    nav('/login');
  };

  // 메뉴 정의. adminOnly가 true인 항목은 관리자에게만 보입니다.
  const menus = [
    { path: '/', label: '대시보드', icon: '▦', group: '모니터링' },
    { path: '/assets', label: '자산 관리', icon: '▤', group: '관리' },
    { path: '/assignments', label: '할당 / 대여 이력', icon: '⇄', group: '관리' },
    { path: '/users', label: '사용자 / 권한', icon: '◉', group: '관리', adminOnly: true },
    { path: '/logs', label: '로그 리포트', icon: '☰', group: '관리' },
  ];

  // 화살표 함수 안에서 현재 경로와 비교해 활성 메뉴를 표시
  const isActive = (path) => location.pathname === path;

  let lastGroup = null;

  return (
    <div className="app">
      <aside className="side">
        <div className="brand">
          <div className="dot"></div>
          <div><b>AssetManager</b><span>v1.0 · ops console</span></div>
        </div>

        {menus.map((m) => {
          // 관리자 전용 메뉴인데 관리자가 아니면 렌더링하지 않음
          if (m.adminOnly && !isAdmin) return null;
          // 그룹 라벨(모니터링/관리)을 그룹이 바뀔 때만 출력
          const showLabel = m.group !== lastGroup;
          lastGroup = m.group;
          return (
            <div key={m.path}>
              {showLabel && <div className="nav-label">{m.group}</div>}
              <div
                className={isActive(m.path) ? 'nav-item active' : 'nav-item'}
                onClick={() => nav(m.path)}
              >
                <span className="ic">{m.icon}</span> {m.label}
              </div>
            </div>
          );
        })}

        <div className="foot">
          <div className="who">
            <div className="av">{nickname.charAt(0)}</div>
            <div>
              <div style={{ fontSize: '13px', fontWeight: 500 }}>{nickname}</div>
              <small>ROLE_{role}</small>
            </div>
          </div>
          <button className="logout" onClick={onLogout}>로그아웃</button>
        </div>
      </aside>

      <main className="main">{children}</main>
    </div>
  );
}

export default Layout;

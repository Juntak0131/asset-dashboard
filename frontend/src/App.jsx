import { Routes, Route, Navigate } from 'react-router-dom';
import Layout from './components/Layout';
import Login from './pages/Login';
import Dashboard from './pages/Dashboard';
import Assets from './pages/Assets';
import Assignments from './pages/Assignments';
import Users from './pages/Users';
import Logs from './pages/Logs';

// 로그인 여부를 확인하는 가드 컴포넌트.
// 토큰이 없으면 로그인 화면으로 돌려보내고, 있으면 Layout으로 감싼 페이지를 보여줍니다.
function RequireAuth({ children }) {
  const token = localStorage.getItem('token');
  if (!token) {
    return <Navigate to="/login" replace />;
  }
  return <Layout>{children}</Layout>;
}

function App() {
  return (
    <Routes>
      {/* 로그인 화면은 가드 없이 접근 가능 */}
      <Route path="/login" element={<Login />} />

      {/* 아래 화면들은 모두 로그인해야 접근 가능 (RequireAuth로 보호) */}
      <Route path="/" element={<RequireAuth><Dashboard /></RequireAuth>} />
      <Route path="/assets" element={<RequireAuth><Assets /></RequireAuth>} />
      <Route path="/assignments" element={<RequireAuth><Assignments /></RequireAuth>} />
      <Route path="/users" element={<RequireAuth><Users /></RequireAuth>} />
      <Route path="/logs" element={<RequireAuth><Logs /></RequireAuth>} />

      {/* 그 외 주소는 대시보드로 */}
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}

export default App;

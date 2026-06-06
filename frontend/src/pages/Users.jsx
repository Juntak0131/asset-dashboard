import { useState, useEffect } from 'react';
import api from '../api/axios';

function Users() {
  const [users, setUsers] = useState([]);

  const load = async () => {
    const res = await api.get('/users');
    setUsers(res.data);
  };

  useEffect(() => { load(); }, []);

  // 권한 토글: USER면 ADMIN으로, ADMIN이면 USER로 변경
  const onChangeRole = async (user) => {
    const newRole = user.role === 'ADMIN' ? 'USER' : 'ADMIN';
    if (!window.confirm(`${user.nickname}님의 권한을 ${newRole}(으)로 변경할까요?`)) return;
    await api.patch(`/users/${user.id}/role`, { role: newRole });
    load();
  };

  return (
    <>
      <div className="top">
        <div><h1>사용자 / 권한 관리</h1><div className="sub">Spring Security 기반 — ADMIN만 접근 가능한 화면</div></div>
      </div>

      <div className="card">
        <table>
          <thead>
            <tr><th>ID</th><th>로그인 ID</th><th>닉네임</th><th>권한 (Role)</th><th>보유 자산</th><th>관리</th></tr>
          </thead>
          <tbody>
            {users.length > 0 ? (
              users.map((u) => (
                <tr key={u.id}>
                  <td>#{u.id}</td>
                  <td>{u.loginId}</td>
                  <td>{u.nickname}</td>
                  <td><span className={u.role === 'ADMIN' ? 'tag t-admin' : 'tag t-user'}>{u.role}</span></td>
                  <td>{u.heldAssets}</td>
                  <td><button className="btn" onClick={() => onChangeRole(u)}>권한변경</button></td>
                </tr>
              ))
            ) : (
              <tr><td colSpan="6" className="empty">사용자가 없습니다.</td></tr>
            )}
          </tbody>
        </table>
      </div>
    </>
  );
}

export default Users;

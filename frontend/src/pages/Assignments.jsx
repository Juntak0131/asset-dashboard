import { useState, useEffect } from 'react';
import api from '../api/axios';

function Assignments() {
  const [list, setList] = useState([]);
  const [showModal, setShowModal] = useState(false);
  const [assets, setAssets] = useState([]); // 할당 가능한 자산
  const [users, setUsers] = useState([]);
  const [form, setForm] = useState({ assetId: '', userId: '' });

  // 관리자만 할당/반납 버튼을 사용 (사용자 목록 조회가 ADMIN 권한이기 때문)
  const isAdmin = localStorage.getItem('role') === 'ADMIN';

  const load = async () => {
    const res = await api.get('/assignments');
    setList(res.data);
  };

  useEffect(() => { load(); }, []);

  // 신규 할당 모달 열기 → 자산/사용자 목록을 함께 불러옴
  const openAssign = async () => {
    const [assetRes, userRes] = await Promise.all([
      api.get('/assets'),
      api.get('/users'),
    ]);
    // 사용가능(AVAILABLE) 상태인 자산만 할당 후보로 사용
    const available = [];
    for (let i = 0; i < assetRes.data.length; i++) {
      if (assetRes.data[i].status === 'AVAILABLE') available.push(assetRes.data[i]);
    }
    setAssets(available);
    setUsers(userRes.data);
    setForm({ assetId: '', userId: '' });
    setShowModal(true);
  };

  const onChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const onAssign = async () => {
    if (!form.assetId || !form.userId) {
      alert('자산과 사용자를 모두 선택해 주세요.');
      return;
    }
    await api.post('/assignments', { assetId: Number(form.assetId), userId: Number(form.userId) });
    setShowModal(false);
    load();
  };

  const onReturn = async (id) => {
    if (!window.confirm('이 자산을 반납 처리하시겠습니까?')) return;
    await api.patch(`/assignments/${id}/return`);
    load();
  };

  return (
    <>
      <div className="top">
        <div><h1>할당 / 대여 이력</h1><div className="sub">자산이 누구에게 언제 할당·반납되었는지 추적</div></div>
        {isAdmin && <button className="btn btn-p" onClick={openAssign}>+ 신규 할당</button>}
      </div>

      <div className="card">
        <table>
          <thead>
            <tr><th>이력 ID</th><th>자산</th><th>사용자</th><th>할당일</th><th>반납일</th><th>상태</th>{isAdmin && <th>관리</th>}</tr>
          </thead>
          <tbody>
            {list.length > 0 ? (
              list.map((a) => (
                <tr key={a.id}>
                  <td>#{a.id}</td>
                  <td>{a.assetName}</td>
                  <td>{a.userNickname}</td>
                  <td>{a.assignedDate}</td>
                  <td>{a.returnedDate || '—'}</td>
                  <td>
                    <span className={a.status === '대여중' ? 'tag t-use' : 'tag t-ok'}>{a.status}</span>
                  </td>
                  {isAdmin && (
                    <td>
                      {a.status === '대여중'
                        ? <button className="btn" onClick={() => onReturn(a.id)}>반납</button>
                        : <span style={{ color: 'var(--ink-faint)', fontSize: 12 }}>완료</span>}
                    </td>
                  )}
                </tr>
              ))
            ) : (
              <tr><td colSpan={isAdmin ? 7 : 6} className="empty">할당 이력이 없습니다.</td></tr>
            )}
          </tbody>
        </table>
      </div>

      {/* 신규 할당 모달 */}
      {showModal && (
        <div className="overlay" onClick={() => setShowModal(false)}>
          <div className="modal" onClick={(e) => e.stopPropagation()}>
            <h3>신규 할당</h3>
            <div className="fld">
              <label>자산 (사용가능)</label>
              <select name="assetId" value={form.assetId} onChange={onChange}>
                <option value="">선택하세요</option>
                {assets.map((a) => <option key={a.id} value={a.id}>{a.name} ({a.type})</option>)}
              </select>
            </div>
            <div className="fld">
              <label>사용자</label>
              <select name="userId" value={form.userId} onChange={onChange}>
                <option value="">선택하세요</option>
                {users.map((u) => <option key={u.id} value={u.id}>{u.nickname} ({u.loginId})</option>)}
              </select>
            </div>
            <div className="modal-actions">
              <button className="btn" onClick={() => setShowModal(false)}>취소</button>
              <button className="btn btn-p" onClick={onAssign}>할당</button>
            </div>
          </div>
        </div>
      )}
    </>
  );
}

export default Assignments;

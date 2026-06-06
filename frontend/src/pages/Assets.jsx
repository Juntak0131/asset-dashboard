import { useState, useEffect } from 'react';
import api from '../api/axios';

// 자산 상태 Enum → 한글 라벨 + 색상 태그 매핑
const STATUS_INFO = {
  AVAILABLE: { label: '사용가능', cls: 't-ok' },
  IN_USE: { label: '사용중', cls: 't-use' },
  REPAIR: { label: '수리중', cls: 't-rep' },
  DISPOSED: { label: '폐기', cls: 't-dis' },
};

const TYPE_OPTIONS = ['SERVER', 'LAPTOP', 'MONITOR', 'NETWORK'];
const STATUS_OPTIONS = ['AVAILABLE', 'IN_USE', 'REPAIR', 'DISPOSED'];

function Assets() {
  const [assets, setAssets] = useState([]);
  const [keyword, setKeyword] = useState('');
  const [showModal, setShowModal] = useState(false);
  const [editingId, setEditingId] = useState(null); // null이면 신규 등록, 값이 있으면 수정
  const [form, setForm] = useState({ name: '', type: 'SERVER', status: 'AVAILABLE', manager: '' });

  // 목록 불러오기 (검색어가 있으면 검색)
  const load = async () => {
    const url = keyword ? `/assets?keyword=${encodeURIComponent(keyword)}` : '/assets';
    const res = await api.get(url);
    setAssets(res.data);
  };

  useEffect(() => { load(); }, []);

  const onChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  // "자산 등록" 버튼 → 빈 폼으로 모달 열기
  const openCreate = () => {
    setEditingId(null);
    setForm({ name: '', type: 'SERVER', status: 'AVAILABLE', manager: '' });
    setShowModal(true);
  };

  // "수정" 버튼 → 해당 자산 값을 폼에 채워 모달 열기
  const openEdit = (asset) => {
    setEditingId(asset.id);
    setForm({ name: asset.name, type: asset.type, status: asset.status, manager: asset.manager || '' });
    setShowModal(true);
  };

  // 저장: editingId 유무로 등록/수정을 구분 (학교 article-frontend의 onSubmit과 동일한 패턴)
  const onSave = async () => {
    if (editingId) {
      await api.patch(`/assets/${editingId}`, form);
    } else {
      await api.post('/assets', form);
    }
    setShowModal(false);
    load();
  };

  const onDelete = async (id) => {
    if (!window.confirm('정말 삭제하시겠습니까?')) return;
    await api.delete(`/assets/${id}`);
    load();
  };

  return (
    <>
      <div className="top">
        <div><h1>자산 관리</h1><div className="sub">컴퓨팅 자산 등록 · 수정 · 삭제 (CRUD)</div></div>
        <button className="btn btn-p" onClick={openCreate}>+ 자산 등록</button>
      </div>

      <div className="card">
        <div className="bar-actions">
          <input
            className="search"
            placeholder="자산명 검색..."
            value={keyword}
            onChange={(e) => setKeyword(e.target.value)}
            onKeyDown={(e) => { if (e.key === 'Enter') load(); }}
          />
          <button className="btn" onClick={load}>검색</button>
        </div>

        <table>
          <thead>
            <tr><th>ID</th><th>자산명</th><th>종류</th><th>상태</th><th>담당자</th><th>등록일</th><th>관리</th></tr>
          </thead>
          <tbody>
            {assets.length > 0 ? (
              assets.map((a) => {
                const s = STATUS_INFO[a.status] || { label: a.status, cls: 't-user' };
                return (
                  <tr key={a.id}>
                    <td>#{a.id}</td>
                    <td>{a.name}</td>
                    <td>{a.type}</td>
                    <td><span className={`tag ${s.cls}`}>{s.label}</span></td>
                    <td>{a.manager || '—'}</td>
                    <td>{a.registeredDate}</td>
                    <td>
                      <button className="btn" onClick={() => openEdit(a)}>수정</button>{' '}
                      <button className="btn btn-d" onClick={() => onDelete(a.id)}>삭제</button>
                    </td>
                  </tr>
                );
              })
            ) : (
              <tr><td colSpan="7" className="empty">등록된 자산이 없습니다.</td></tr>
            )}
          </tbody>
        </table>
      </div>

      {/* 등록/수정 모달 */}
      {showModal && (
        <div className="overlay" onClick={() => setShowModal(false)}>
          {/* 모달 내부 클릭 시 닫힘 방지 (이벤트 전파 중단) */}
          <div className="modal" onClick={(e) => e.stopPropagation()}>
            <h3>{editingId ? '자산 수정' : '자산 등록'}</h3>
            <div className="fld">
              <label>자산명</label>
              <input name="name" value={form.name} onChange={onChange} placeholder="web-server-01" />
            </div>
            <div className="fld">
              <label>종류</label>
              <select name="type" value={form.type} onChange={onChange}>
                {TYPE_OPTIONS.map((t) => <option key={t} value={t}>{t}</option>)}
              </select>
            </div>
            <div className="fld">
              <label>상태</label>
              <select name="status" value={form.status} onChange={onChange}>
                {STATUS_OPTIONS.map((s) => <option key={s} value={s}>{STATUS_INFO[s].label}</option>)}
              </select>
            </div>
            <div className="fld">
              <label>담당자</label>
              <input name="manager" value={form.manager} onChange={onChange} placeholder="(선택)" />
            </div>
            <div className="modal-actions">
              <button className="btn" onClick={() => setShowModal(false)}>취소</button>
              <button className="btn btn-p" onClick={onSave}>{editingId ? '수정' : '등록'}</button>
            </div>
          </div>
        </div>
      )}
    </>
  );
}

export default Assets;

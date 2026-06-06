import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../api/axios';

// 로그인 / 회원가입 화면.
function Login() {
  const nav = useNavigate();

  // 입력값 상태 (학교 article-frontend의 inputs 패턴과 동일)
  const [inputs, setInputs] = useState({ loginId: '', password: '', nickname: '' });
  const [isJoin, setIsJoin] = useState(false); // false=로그인, true=회원가입
  const [error, setError] = useState('');

  // 공통 입력 핸들러 (학교 코드와 동일한 방식)
  const onChange = (e) => setInputs({ ...inputs, [e.target.name]: e.target.value });

  // 로그인 처리
  const onLogin = async () => {
    setError('');
    try {
      const res = await api.post('/login', {
        loginId: inputs.loginId,
        password: inputs.password,
      });
      // 응답으로 받은 토큰/권한/닉네임을 브라우저에 저장 → 이후 모든 요청에 사용
      localStorage.setItem('token', res.data.token);
      localStorage.setItem('role', res.data.role);
      localStorage.setItem('nickname', res.data.nickname);
      nav('/'); // 대시보드로 이동
    } catch (e) {
      setError('아이디 또는 비밀번호가 올바르지 않습니다.');
    }
  };

  // 회원가입 처리
  const onJoin = async () => {
    setError('');
    try {
      await api.post('/join', {
        loginId: inputs.loginId,
        password: inputs.password,
        nickname: inputs.nickname,
        role: 'USER', // 일반 사용자로 가입
      });
      alert('회원가입 성공! 로그인해 주세요.');
      setIsJoin(false);
      setInputs({ loginId: '', password: '', nickname: '' });
    } catch (e) {
      setError('회원가입에 실패했습니다. (아이디 중복 등)');
    }
  };

  return (
    <div className="login-wrap">
      <div className="login">
        <div className="lg">
          <div className="dot" style={{ width: 11, height: 11, borderRadius: 3, background: 'var(--accent)', boxShadow: '0 0 10px rgba(22,163,74,.5)' }}></div>
          <h2>AssetManager</h2>
        </div>
        <p>JWT 기반 로그인 · Spring Security</p>

        <div className="fld">
          <label>로그인 ID</label>
          <input name="loginId" value={inputs.loginId} onChange={onChange} placeholder="admin" />
        </div>
        <div className="fld">
          <label>비밀번호</label>
          <input name="password" type="password" value={inputs.password} onChange={onChange} placeholder="••••••••" />
        </div>

        {/* 회원가입 모드일 때만 닉네임 입력칸 표시 */}
        {isJoin && (
          <div className="fld">
            <label>닉네임</label>
            <input name="nickname" value={inputs.nickname} onChange={onChange} placeholder="홍길동" />
          </div>
        )}

        {isJoin
          ? <button className="btn-p" onClick={onJoin}>회원가입</button>
          : <button className="btn-p" onClick={onLogin}>로그인</button>}

        {error && <div className="err">{error}</div>}

        <div className="toggle" onClick={() => { setIsJoin(!isJoin); setError(''); }}>
          {isJoin ? '← 로그인으로 돌아가기' : '계정이 없으신가요? 회원가입'}
        </div>

        {!isJoin && (
          <div className="hint">기본 관리자 계정<br/>admin / 1234</div>
        )}
      </div>
    </div>
  );
}

export default Login;

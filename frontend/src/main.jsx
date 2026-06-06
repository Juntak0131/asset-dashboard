import { BrowserRouter } from 'react-router-dom';
import { createRoot } from 'react-dom/client';
import './index.css';
import App from './App.jsx';

// 학교 article-frontend의 main.jsx와 동일한 구조.
// BrowserRouter로 감싸 라우팅(주소별 화면 전환)을 가능하게 합니다.
createRoot(document.getElementById('root')).render(
  <BrowserRouter>
    <App />
  </BrowserRouter>
);

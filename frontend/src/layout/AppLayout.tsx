import type { ReactNode } from 'react';
import { NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext';

const ROLE_LABEL: Record<string, string> = {
  ADMIN: '관리자',
  OPERATOR: '운영자',
  SUPERVISOR: '승인권자',
};

export function AppLayout({ children }: { children: ReactNode }) {
  const { operatorName, roleCode, logout } = useAuth();
  const navigate = useNavigate();

  function handleLogout() {
    logout();
    navigate('/login', { replace: true });
  }

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="sidebar-brand">펀드 백오피스</div>
        <div className="sidebar-section-label">운영 업무</div>
        <nav className="sidebar-nav">
          <NavLink to="/orders" title="주문 모니터링" className={({ isActive }) => (isActive ? 'active' : '')}>
            <OrdersIcon />
            <span className="nav-label">주문 모니터링</span>
          </NavLink>
          <NavLink to="/navs" title="기준가 관리" className={({ isActive }) => (isActive ? 'active' : '')}>
            <NavIcon />
            <span className="nav-label">기준가 관리</span>
          </NavLink>
        </nav>
        <div className="sidebar-footer">
          <div className="operator-info">
            <strong>{operatorName}</strong>
            <span className="role-badge">{roleCode ? ROLE_LABEL[roleCode] ?? roleCode : ''}</span>
          </div>
          <button className="logout-btn" onClick={handleLogout} title="로그아웃">
            <LogoutIcon />
            <span className="nav-label">로그아웃</span>
          </button>
        </div>
      </aside>
      <main className="main-content">{children}</main>
    </div>
  );
}

function OrdersIcon() {
  return (
    <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <path d="M9 6h11M9 12h11M9 18h11" />
      <path d="M4 6h.01M4 12h.01M4 18h.01" />
    </svg>
  );
}

function NavIcon() {
  return (
    <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <path d="M3 3v18h18" />
      <path d="M18 17V9M13 17V5M8 17v-5" />
    </svg>
  );
}

function LogoutIcon() {
  return (
    <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4" />
      <path d="M16 17l5-5-5-5M21 12H9" />
    </svg>
  );
}

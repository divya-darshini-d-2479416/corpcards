import React, { useEffect, useState } from 'react';
import { Outlet, useLocation, Link } from 'react-router-dom';
import Sidebar from './Sidebar';
import { useAuth } from '../../context/AuthContext';
import { notifApi } from '../../api';

const PAGE_TITLES = {
  '/dashboard': 'Dashboard',
  '/notifications': 'Notifications',
  '/cards/my': 'My Cards',
  '/cards/requests': 'Card Requests',
  '/transactions': 'Transactions',
  '/expenses/lines': 'Expense Lines',
  '/expenses/reports': 'Expense Reports',
  '/expenses/approvals': 'Approvals Queue',
  '/organizations': 'Organizations',
  '/programs': 'Programs',
  '/controls': 'Card Controls',
  '/statements': 'Statements',
  '/disputes': 'Disputes',
  '/exports': 'Exports',
  '/compliance/rules': 'Policy Rules',
  '/compliance/breaches': 'Breaches',
  '/analytics': 'Analytics',
};

export default function AppLayout() {
  const { user, logout } = useAuth();
  const location = useLocation();
  const [unread, setUnread] = useState(0);
  const [sidebarOpen, setSidebarOpen] = useState(false);

  const title = PAGE_TITLES[location.pathname] ?? 'CorpCards';
  const initials = user?.name?.split(' ').map(n => n[0]).join('').toUpperCase().slice(0, 2) ?? 'U';

  // ── Lock body scroll when sidebar is open on mobile ──
  // Prevents the page content from scrolling behind the open sidebar
  useEffect(() => {
    if (sidebarOpen) {
      document.body.style.overflow = 'hidden';  // lock scroll
    } else {
      document.body.style.overflow = '';         // restore scroll
    }
    // Cleanup — always restore scroll when component unmounts
    return () => { document.body.style.overflow = ''; };
  }, [sidebarOpen]);

  // ── Close sidebar when navigating to a new page ──────
  useEffect(() => {
    setSidebarOpen(false);
  }, [location.pathname]);

  // ── Fetch unread notification count every 30s ────────
  useEffect(() => {
    if (!user) return;
    const fetch = () => notifApi.getCount().then(r => setUnread(r.data.data?.count ?? 0)).catch(() => { });
    fetch();
    const interval = setInterval(fetch, 30000);
    return () => clearInterval(interval);
  }, [user]);

  return (
    <div className="cc-app">

      {/* Dark overlay — clicking it closes the sidebar */}
      <div
        className={`cc-sidebar-overlay${sidebarOpen ? ' visible' : ''}`}
        onClick={() => setSidebarOpen(false)}
      />

      <Sidebar isOpen={sidebarOpen} />

      <div className="cc-main">
        <header className="cc-header">

          {/* Hamburger — only visible on mobile via CSS */}
          <button
            className="cc-menu-btn"
            onClick={() => setSidebarOpen(prev => !prev)}
            aria-label="Toggle menu"
          >
            {sidebarOpen ? '✕' : '☰'}
          </button>

          <span className="cc-header-title">{title}</span>

          <div className="cc-header-actions">
            <Link to="/notifications" className="cc-notif-btn" title="Notifications">
              🔔
              {unread > 0 && <span className="cc-notif-badge">{unread > 99 ? '99+' : unread}</span>}
            </Link>
            <div className="cc-avatar" title={user?.name}>{initials}</div>
            <button
              onClick={logout}
              className="cc-btn cc-btn-ghost cc-btn-sm"
              style={{ color: 'var(--cc-text-muted)', fontSize: '0.8rem' }}
            >
              Logout
            </button>
          </div>
        </header>

        <div className="cc-content">
          <Outlet />
        </div>
      </div>
    </div>
  );
}
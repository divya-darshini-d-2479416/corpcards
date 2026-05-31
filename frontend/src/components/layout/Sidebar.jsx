import React from 'react';
import { NavLink } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';

const NAV = [
  {
    label: 'Overview',
    items: [
      { to: '/dashboard', icon: '▦', label: 'Dashboard' },
      { to: '/notifications', icon: '◉', label: 'Notifications' },
    ],
  },
  {
    label: 'Cards',
    items: [
      { to: '/cards/my', icon: '▣', label: 'My Cards', roles: ['EMPLOYEE', 'MANAGER', 'ISSUER_OPS'] },
      { to: '/cards/requests', icon: '⊞', label: 'Card Requests' },
      { to: '/transactions', icon: '⇄', label: 'Transactions' },
    ],
  },
  {
    label: 'Expenses',
    items: [
      { to: '/expenses/lines', icon: '≡', label: 'Expense Lines', roles: ['EMPLOYEE', 'MANAGER'] },
      { to: '/expenses/reports', icon: '⊟', label: 'My Reports', roles: ['EMPLOYEE'] },
      { to: '/expenses/reports', icon: '⊟', label: 'Expense Reports', roles: ['ADMIN', 'CORP_ADMIN', 'FINANCE'] },
      { to: '/expenses/approvals', icon: '✓', label: 'Approvals Queue', roles: ['MANAGER', 'CORP_ADMIN', 'ADMIN', 'FINANCE'] },
    ],
  },
  {
    label: 'Administration',
    items: [
      { to: '/organizations', icon: '⬡', label: 'Organizations', roles: ['CORP_ADMIN', 'ADMIN'] },
      { to: '/programs', icon: '⊕', label: 'Programs', roles: ['CORP_ADMIN', 'ADMIN'] },
      { to: '/controls', icon: '⊛', label: 'Card Controls', roles: ['CORP_ADMIN', 'ADMIN', 'ISSUER_OPS'] },
      { to: '/users/create', icon: '👤', label: 'Create User', roles: ['ADMIN', 'CORP_ADMIN'] },
    ],
  },
  {
    label: 'Finance & Ops',
    items: [
      { to: '/statements', icon: '⊜', label: 'Statements', roles: ['FINANCE', 'ADMIN', 'ISSUER_OPS', 'CORP_ADMIN'] },
      { to: '/disputes', icon: '⚡', label: 'Disputes', roles: ['COMPLIANCE', 'ADMIN', 'ISSUER_OPS', 'FINANCE', 'CORP_ADMIN', 'EMPLOYEE', 'MANAGER'] },
      { to: '/exports', icon: '↗', label: 'Exports', roles: ['FINANCE', 'ADMIN'] },
    ],
  },
  {
    label: 'Compliance',
    items: [
      { to: '/compliance/rules', icon: '⊷', label: 'Policy Rules', roles: ['COMPLIANCE', 'ADMIN'] },
      { to: '/compliance/breaches', icon: '⚠', label: 'Breaches', roles: ['COMPLIANCE', 'ADMIN', 'MANAGER'] },
      { to: '/analytics', icon: '⊹', label: 'Analytics', roles: ['FINANCE', 'ADMIN', 'CORP_ADMIN'] },
    ],
  },
];

const ROLE_COLORS = {
  ADMIN: '#F59E0B',
  CORP_ADMIN: '#8B5CF6',
  EMPLOYEE: '#10B981',
  MANAGER: '#3B82F6',
  ISSUER_OPS: '#EC4899',
  FINANCE: '#06B6D4',
  COMPLIANCE: '#F97316',
};

// isOpen — passed from AppLayout, controls mobile open/close via CSS class
export default function Sidebar({ isOpen }) {
  const { user, hasRole, logout } = useAuth();
  const initials = user?.name?.split(' ').map(n => n[0]).join('').toUpperCase().slice(0, 2) ?? 'U';
  const roleColor = ROLE_COLORS[user?.role] ?? '#64748B';

  return (
    // 'open' class is added on mobile when hamburger is clicked
    <aside className={`cc-sidebar${isOpen ? ' open' : ''}`}>

      {/* Logo */}
      <div className="cc-sidebar-logo">
        <div className="logo-icon">CC</div>
        <div>
          <div className="logo-text">CorpCards</div>
          <div className="logo-sub">Enterprise Platform</div>
        </div>
      </div>

      {/* User info */}
      <div style={{ padding: '12px 16px', borderBottom: '1px solid rgba(255,255,255,.05)', display: 'flex', alignItems: 'center', gap: 10 }}>
        <div style={{
          width: 34, height: 34, borderRadius: '50%',
          background: `linear-gradient(135deg, ${roleColor}33, ${roleColor}22)`,
          border: `2px solid ${roleColor}55`,
          display: 'flex', alignItems: 'center', justifyContent: 'center',
          fontSize: '0.78rem', fontWeight: 700, color: roleColor, flexShrink: 0
        }}>
          {initials}
        </div>
        <div style={{ flex: 1, minWidth: 0 }}>
          <div style={{ fontSize: '0.83rem', fontWeight: 600, color: '#E2E8F0', lineHeight: 1.2, overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>
            {user?.name ?? 'User'}
          </div>
          <div style={{ fontSize: '0.65rem', color: roleColor, textTransform: 'uppercase', letterSpacing: '.06em', marginTop: 1 }}>
            {user?.role?.replace(/_/g, ' ')}
          </div>
        </div>
      </div>

      {/* Navigation links */}
      <div style={{ flex: 1, paddingBottom: 8 }}>
        {NAV.map(section => {
          const visibleItems = section.items.filter(item =>
            !item.roles || hasRole(...item.roles)
          );
          if (!visibleItems.length) return null;
          return (
            <div key={section.label} className="cc-nav-section">
              <div className="cc-nav-label">{section.label}</div>
              {visibleItems.map(item => (
                <NavLink
                  key={item.to + item.label}
                  to={item.to}
                  className={({ isActive }) => `cc-nav-item${isActive ? ' active' : ''}`}
                >
                  <span style={{ fontSize: '0.9rem', width: 16, textAlign: 'center', flexShrink: 0, fontFamily: 'monospace' }}>
                    {item.icon}
                  </span>
                  {item.label}
                </NavLink>
              ))}
            </div>
          );
        })}
      </div>

      {/* Footer / sign out */}
      <div style={{ padding: '12px 16px', borderTop: '1px solid rgba(255,255,255,.05)' }}>
        <button
          onClick={logout}
          style={{ width: '100%', display: 'flex', alignItems: 'center', gap: 8, padding: '7px 10px', background: 'rgba(220,38,38,.08)', border: '1px solid rgba(220,38,38,.15)', borderRadius: 7, cursor: 'pointer', color: '#F87171', fontSize: '0.8rem', fontWeight: 500, fontFamily: 'var(--cc-font)' }}
        >
          <span>↩</span> Sign Out
        </button>
        <div style={{ fontSize: '0.65rem', color: '#334155', textAlign: 'center', marginTop: 8 }}>
          CorpCards v1.0 © 2024
        </div>
      </div>
    </aside>
  );
}
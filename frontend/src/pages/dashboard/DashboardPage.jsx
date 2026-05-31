import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { cardsApi, expensesApi, notifApi } from '../../api';
import { useAuth } from '../../context/AuthContext';

function StatCard({ icon, label, value, sub, colorClass, to }) {
  const inner = (
    <div className="cc-stat">
      <div className={`cc-stat-icon ${colorClass}`}>{icon}</div>
      <div>
        <div className="cc-stat-label">{label}</div>
        <div className="cc-stat-value">{value ?? '—'}</div>
        {sub && <div className="cc-stat-delta">{sub}</div>}
      </div>
    </div>
  );
  return to
    ? <Link to={to} style={{ textDecoration: 'none', color: 'inherit', display: 'block' }}>{inner}</Link>
    : inner;
}

function QuickLink({ to, icon, label, desc }) {
  return (
    <Link to={to} style={{ textDecoration: 'none' }}>
      <div style={{ display: 'flex', alignItems: 'center', gap: 12, padding: '12px 14px', border: '1px solid var(--cc-border)', borderRadius: 'var(--cc-radius-sm)', background: 'var(--cc-surface)', transition: 'all 0.15s', cursor: 'pointer' }}
        onMouseEnter={e => { e.currentTarget.style.borderColor = 'var(--cc-primary)'; e.currentTarget.style.boxShadow = '0 0 0 3px rgba(37,99,235,.06)'; }}
        onMouseLeave={e => { e.currentTarget.style.borderColor = 'var(--cc-border)'; e.currentTarget.style.boxShadow = 'none'; }}>
        <span style={{ fontSize: '1.2rem' }}>{icon}</span>
        <div>
          <div style={{ fontSize: '0.85rem', fontWeight: 600, color: 'var(--cc-text)' }}>{label}</div>
          <div style={{ fontSize: '0.75rem', color: 'var(--cc-text-muted)' }}>{desc}</div>
        </div>
        <span style={{ marginLeft: 'auto', color: 'var(--cc-text-light)', fontSize: '0.8rem' }}>→</span>
      </div>
    </Link>
  );
}

const GREETINGS = ['Good morning', 'Good afternoon', 'Good evening'];

export default function DashboardPage() {
  const { user, hasRole } = useAuth();
  const isAdmin = hasRole('ADMIN','CORP_ADMIN');
  const isEmployee = hasRole('EMPLOYEE');
  const isManager = hasRole('MANAGER');
  const isFinance = hasRole('FINANCE');
  const isCompliance = hasRole('COMPLIANCE');
  const isIssuerOps = hasRole('ISSUER_OPS');

  const [stats, setStats] = useState({});
  const [loading, setLoading] = useState(true);

  const hour = new Date().getHours();
  const greeting = GREETINGS[hour < 12 ? 0 : hour < 17 ? 1 : 2];
  const firstName = user?.name?.split(' ')[0] ?? 'there';

  useEffect(() => {
    (async () => {
      const results = {};
      try {
        const [notifR] = await Promise.allSettled([notifApi.getCount()]);
        results.unread = notifR.value?.data?.data?.count ?? 0;

        if (isEmployee || isAdmin) {
          const [cardsR] = await Promise.allSettled([cardsApi.getMyAccounts()]);
          results.cards = cardsR.value?.data?.data?.totalElements ?? 0;
        }

        if (isEmployee) {
          const [repsR] = await Promise.allSettled([expensesApi.getMyReports()]);
          results.reports = repsR.value?.data?.data?.totalElements ?? 0;
        }

        if (isAdmin || isManager || isFinance) {
          const [pendR] = await Promise.allSettled([expensesApi.getPendingApprovals()]);
          results.pendingApprovals = pendR.value?.data?.data?.totalElements ?? 0;
        }

        if (isAdmin || isIssuerOps) {
          const [reqR] = await Promise.allSettled([cardsApi.getPendingRequests()]);
          results.pendingRequests = reqR.value?.data?.data?.totalElements ?? 0;
        }
      } finally {
        setStats(results);
        setLoading(false);
      }
    })();
  }, []);

  if (loading) return <div className="cc-spinner-center"><div className="cc-spinner" /></div>;

  return (<>
    {/* Welcome banner */}
    <div style={{ background: 'linear-gradient(135deg, var(--cc-sidebar-bg) 0%, #1E3A5F 100%)', borderRadius: 'var(--cc-radius)', padding: '24px 28px', marginBottom: 24, display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
      <div>
        <div style={{ fontSize: '0.75rem', color: '#64748B', textTransform: 'uppercase', letterSpacing: '.1em', marginBottom: 4 }}>{new Date().toLocaleDateString('en-IN', { weekday: 'long', year: 'numeric', month: 'long', day: 'numeric' })}</div>
        <div style={{ fontSize: '1.4rem', fontWeight: 700, color: '#fff', letterSpacing: '-0.3px' }}>{greeting}, {firstName} 👋</div>
        <div style={{ fontSize: '0.875rem', color: '#94A3B8', marginTop: 4 }}>
          {user?.role?.replace(/_/g,' ')} · CorpCards Enterprise
        </div>
      </div>
      {stats.unread > 0 && (
        <Link to="/notifications" style={{ textDecoration: 'none' }}>
          <div style={{ background: 'rgba(245,158,11,.15)', border: '1px solid rgba(245,158,11,.3)', borderRadius: 10, padding: '10px 16px', textAlign: 'center' }}>
            <div style={{ fontSize: '1.4rem', fontWeight: 700, color: '#F59E0B' }}>{stats.unread}</div>
            <div style={{ fontSize: '0.72rem', color: '#F59E0B', marginTop: 2 }}>Unread Alerts</div>
          </div>
        </Link>
      )}
    </div>

    {/* Stats */}
    <div className="cc-stat-grid">
      {isEmployee && <>
        <StatCard icon="💳" label="My Cards"       value={stats.cards}   sub="Active accounts"      colorClass="blue"  to="/cards/my" />
        <StatCard icon="📁" label="My Reports"     value={stats.reports} sub="Expense reports"      colorClass="green" to="/expenses/reports" />
        <StatCard icon="🔔" label="Notifications"  value={stats.unread}  sub="Unread alerts"        colorClass="amber" to="/notifications" />
      </>}
      {(isAdmin || isIssuerOps) && (
        <StatCard icon="📋" label="Pending Requests"  value={stats.pendingRequests}  sub="Card requests"     colorClass="blue"   to="/cards/requests" />
      )}
      {(isAdmin || isManager || isFinance) && (
        <StatCard icon="✅" label="Pending Approvals" value={stats.pendingApprovals} sub="Expense reports"   colorClass="green"  to="/expenses/approvals" />
      )}
      {isAdmin && (
        <StatCard icon="🔔" label="Notifications"     value={stats.unread}           sub="Unread alerts"    colorClass="amber"  to="/notifications" />
      )}
      {(isManager || isFinance || isCompliance || isIssuerOps) && (
        <StatCard icon="🔔" label="Notifications"     value={stats.unread}           sub="Unread alerts"    colorClass="amber"  to="/notifications" />
      )}
    </div>

    {/* Quick actions */}
    <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 20 }}>
      <div>
        <div className="cc-card">
          <div className="cc-card-header"><span className="cc-card-title">⚡ Quick Actions</span></div>
          <div className="cc-card-body" style={{ display: 'flex', flexDirection: 'column', gap: 8 }}>
            {isEmployee && <>
              <QuickLink to="/transactions"     icon="💸" label="Add Transaction"     desc="Record a card spend" />
              <QuickLink to="/expenses/lines"   icon="🧾" label="Add Expense Line"    desc="Capture expense item" />
              <QuickLink to="/expenses/reports" icon="📁" label="Submit Report"       desc="Create & submit report" />
              <QuickLink to="/cards/requests"   icon="📋" label="Request a Card"      desc="Apply for corporate card" />
            </>}
            {(isAdmin || isIssuerOps) && <>
              <QuickLink to="/cards/requests"    icon="📋" label="Review Card Requests" desc="Approve & issue cards" />
              <QuickLink to="/organizations"     icon="🏢" label="Manage Organizations" desc="Orgs, programs, users" />
            </>}
            {(isAdmin || isManager || isFinance) && (
              <QuickLink to="/expenses/approvals" icon="✅" label="Approvals Queue"   desc="Review submitted reports" />
            )}
            {(isAdmin || isFinance) && <>
              <QuickLink to="/statements"         icon="📄" label="Generate Statement" desc="Card & program statements" />
              <QuickLink to="/exports"            icon="📤" label="Create Export"      desc="ERP/GL/Tax exports" />
            </>}
            {(isAdmin || isCompliance) && <>
              <QuickLink to="/compliance/rules"    icon="📜" label="Policy Rules"     desc="Set expense policies" />
              <QuickLink to="/compliance/breaches" icon="🚨" label="View Breaches"    desc="Policy violations" />
            </>}
            {(isAdmin || isFinance || isCompliance) && (
              <QuickLink to="/analytics"           icon="📈" label="Analytics"        desc="KPIs & spend trends" />
            )}
          </div>
        </div>
      </div>

      <div>
        <div className="cc-card">
          <div className="cc-card-header"><span className="cc-card-title">📋 Workflow</span></div>
          <div className="cc-card-body">
            {isEmployee && (
              <div style={{ display: 'flex', flexDirection: 'column', gap: 0 }}>
                {[
                  { step: '1', label: 'Request Card', sub: 'Submit card application', to: '/cards/requests', done: true },
                  { step: '2', label: 'Activate Card', sub: 'Activate once issued', to: '/cards/my', done: true },
                  { step: '3', label: 'Add Transactions', sub: 'Record card spends', to: '/transactions', done: false },
                  { step: '4', label: 'Attach Receipts', sub: 'Upload bills/invoices', to: '/transactions', done: false },
                  { step: '5', label: 'Add Expense Lines', sub: 'Categorize expenses', to: '/expenses/lines', done: false },
                  { step: '6', label: 'Submit Report', sub: 'Group & submit for approval', to: '/expenses/reports', done: false },
                ].map((s, i) => (
                  <Link key={s.step} to={s.to} style={{ textDecoration: 'none', display: 'flex', alignItems: 'center', gap: 12, padding: '9px 0', borderBottom: i < 5 ? '1px solid var(--cc-border-light)' : 'none' }}>
                    <div style={{ width: 24, height: 24, borderRadius: '50%', background: 'var(--cc-primary-light)', color: 'var(--cc-primary)', display: 'flex', alignItems: 'center', justifyContent: 'center', fontSize: '0.72rem', fontWeight: 700, flexShrink: 0 }}>{s.step}</div>
                    <div>
                      <div style={{ fontSize: '0.83rem', fontWeight: 600, color: 'var(--cc-text)' }}>{s.label}</div>
                      <div style={{ fontSize: '0.75rem', color: 'var(--cc-text-muted)' }}>{s.sub}</div>
                    </div>
                    <span style={{ marginLeft: 'auto', fontSize: '0.75rem', color: 'var(--cc-text-light)' }}>→</span>
                  </Link>
                ))}
              </div>
            )}
            {isAdmin && (
              <div style={{ display: 'flex', flexDirection: 'column', gap: 0 }}>
                {[
                  { step: '1', label: 'Setup Organization', sub: 'Create org & programs', to: '/organizations' },
                  { step: '2', label: 'Assign Employees', sub: 'Link users to programs', to: '/organizations' },
                  { step: '3', label: 'Issue Cards', sub: 'Review & issue card requests', to: '/cards/requests' },
                  { step: '4', label: 'Set Card Controls', sub: 'Define spending limits', to: '/controls' },
                  { step: '5', label: 'Approve Reports', sub: 'Review expense reports', to: '/expenses/approvals' },
                  { step: '6', label: 'Monitor Analytics', sub: 'Track KPIs & breaches', to: '/analytics' },
                ].map((s, i) => (
                  <Link key={s.step} to={s.to} style={{ textDecoration: 'none', display: 'flex', alignItems: 'center', gap: 12, padding: '9px 0', borderBottom: i < 5 ? '1px solid var(--cc-border-light)' : 'none' }}>
                    <div style={{ width: 24, height: 24, borderRadius: '50%', background: 'var(--cc-primary-light)', color: 'var(--cc-primary)', display: 'flex', alignItems: 'center', justifyContent: 'center', fontSize: '0.72rem', fontWeight: 700, flexShrink: 0 }}>{s.step}</div>
                    <div>
                      <div style={{ fontSize: '0.83rem', fontWeight: 600, color: 'var(--cc-text)' }}>{s.label}</div>
                      <div style={{ fontSize: '0.75rem', color: 'var(--cc-text-muted)' }}>{s.sub}</div>
                    </div>
                    <span style={{ marginLeft: 'auto', fontSize: '0.75rem', color: 'var(--cc-text-light)' }}>→</span>
                  </Link>
                ))}
              </div>
            )}
            {(isManager || isFinance || isCompliance || isIssuerOps) && (
              <div style={{ fontSize: '0.875rem', color: 'var(--cc-text-muted)', lineHeight: 1.6 }}>
                Use the sidebar to navigate to your assigned modules. Your role gives you access to specific features as per your responsibilities.
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  </>);
}

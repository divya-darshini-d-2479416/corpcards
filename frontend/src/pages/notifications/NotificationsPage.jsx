import React, { useEffect, useState } from 'react';
import { notifApi } from '../../api';

const CATEGORY_COLORS = {
  CARD:      { bg: '#EFF6FF', color: '#2563EB', icon: '💳' },
  APPROVAL:  { bg: '#ECFDF5', color: '#059669', icon: '✅' },
  POLICY:    { bg: '#FEF2F2', color: '#DC2626', icon: '⚠️' },
  LIMIT:     { bg: '#FFFBEB', color: '#D97706', icon: '🔔' },
  STATEMENT: { bg: '#F0FDF4', color: '#15803D', icon: '📄' },
  DISPUTE:   { bg: '#FFF7ED', color: '#C2410C', icon: '⚡' },
};

export default function NotificationsPage() {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [page, setPage] = useState(0);
  const [markingAll, setMarkingAll] = useState(false);

  const load = (p = 0) => {
    setLoading(true);
    notifApi.getAll(p).then(r => setData(r.data.data)).finally(() => setLoading(false));
  };

  useEffect(() => { load(page); }, [page]);

  const markRead = async (id) => {
    try {
      await notifApi.markRead(id);
      load(page);
    } catch {}
  };

  const markAllRead = async () => {
    setMarkingAll(true);
    try { await notifApi.markAllRead(); load(0); }
    catch {} finally { setMarkingAll(false); }
  };

  const unreadCount = data?.content?.filter(n => n.status === 'UNREAD').length ?? 0;

  return (<>
    <div className="cc-page-header">
      <div>
        <div className="cc-page-title">◉ Notifications</div>
        <div className="cc-page-sub">
          {unreadCount > 0 ? `${unreadCount} unread notification${unreadCount > 1 ? 's' : ''}` : 'All caught up!'}
        </div>
      </div>
      {unreadCount > 0 && (
        <button className="cc-btn cc-btn-outline" onClick={markAllRead} disabled={markingAll}>
          {markingAll ? 'Marking…' : '✓ Mark All Read'}
        </button>
      )}
    </div>

    <div className="cc-card"><div className="cc-card-body" style={{ padding: 0 }}>
      {loading
        ? <div className="cc-spinner-center"><div className="cc-spinner" /></div>
        : !data?.content?.length
          ? <div className="cc-empty">
              <div className="cc-empty-icon">◉</div>
              <p>No notifications yet. They will appear here as you use the platform.</p>
            </div>
          : <div>
              {data.content.map((n, i) => {
                const cat = CATEGORY_COLORS[n.category] ?? { bg: '#F8FAFC', color: '#64748B', icon: '🔔' };
                const isUnread = n.status === 'UNREAD';
                return (
                  <div key={n.notificationId}
                    style={{ display: 'flex', alignItems: 'flex-start', gap: 14, padding: '14px 20px', borderBottom: i < data.content.length - 1 ? '1px solid var(--cc-border-light)' : 'none', background: isUnread ? '#FAFBFF' : 'transparent', cursor: isUnread ? 'pointer' : 'default', transition: 'background 0.15s' }}
                    onClick={() => isUnread && markRead(n.notificationId)}>
                    <div style={{ width: 36, height: 36, borderRadius: 10, background: cat.bg, display: 'flex', alignItems: 'center', justifyContent: 'center', fontSize: '1rem', flexShrink: 0 }}>
                      {cat.icon}
                    </div>
                    <div style={{ flex: 1, minWidth: 0 }}>
                      <div style={{ fontSize: '0.875rem', color: isUnread ? 'var(--cc-text)' : 'var(--cc-text-muted)', fontWeight: isUnread ? 500 : 400, lineHeight: 1.4 }}>
                        {n.message}
                      </div>
                      <div style={{ display: 'flex', alignItems: 'center', gap: 8, marginTop: 4 }}>
                        <span style={{ fontSize: '0.72rem', background: cat.bg, color: cat.color, padding: '1px 7px', borderRadius: 999, fontWeight: 600, letterSpacing: '.03em' }}>
                          {n.category}
                        </span>
                        <span style={{ fontSize: '0.72rem', color: 'var(--cc-text-light)' }}>
                          {n.createdDate ? new Date(n.createdDate).toLocaleString() : '—'}
                        </span>
                      </div>
                    </div>
                    {isUnread && (
                      <div style={{ width: 8, height: 8, borderRadius: '50%', background: 'var(--cc-primary)', flexShrink: 0, marginTop: 4 }} />
                    )}
                  </div>
                );
              })}
              {data.totalPages > 1 && (
                <div className="cc-pagination">
                  <button className="cc-page-btn" disabled={page === 0} onClick={() => setPage(p => p-1)}>‹</button>
                  <span style={{ fontSize: '0.8rem', color: 'var(--cc-text-muted)' }}>Page {page+1} / {data.totalPages}</span>
                  <button className="cc-page-btn" disabled={page >= data.totalPages-1} onClick={() => setPage(p => p+1)}>›</button>
                </div>
              )}
            </div>}
    </div></div>
  </>);
}

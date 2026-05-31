import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { cardsApi } from '../../api';

export default function MyCardsPage() {
  const [data, setData] = useState(null);
  const [page, setPage] = useState(0);
  const [loading, setLoading] = useState(true);
  const [activateModal, setActivateModal] = useState(null);
  const [activating, setActivating] = useState(false);

  const load = (p = 0) => {
    setLoading(true);
    cardsApi.getMyAccounts(p).then(r => setData(r.data.data)).finally(() => setLoading(false));
  };

  useEffect(() => { load(page); }, [page]);

  const activate = async () => {
    setActivating(true);
    try {
      await cardsApi.activate(activateModal.cardAccountId, { method: 'PORTAL' });
      setActivateModal(null);
      load(page);
      alert('Card activated successfully! You can now use your card.');
    } catch (err) {
      alert(err.response?.data?.message ?? 'Failed to activate card');
    } finally { setActivating(false); }
  };

  return (<>
    <div className="cc-page-header">
      <div>
        <div className="cc-page-title">My Cards</div>
        <div className="cc-page-sub">All corporate card accounts assigned to you</div>
      </div>
      <Link to="/cards/requests" className="cc-btn cc-btn-primary">➕ Request New Card</Link>
    </div>

    <div className="cc-card"><div className="cc-card-body">
      {loading ? <div className="cc-spinner-center"><div className="cc-spinner" /></div>
        : !data?.content?.length ? <div className="cc-empty"><div className="cc-empty-icon">💳</div><p>No cards found. Request a new card to get started.</p></div>
        : <div className="cc-table-wrap">
            <table className="cc-table">
              <thead>
                <tr><th>Card Ref</th><th>Type</th><th>Program</th><th>Credit Limit</th><th>Available</th><th>Status</th><th>Opened</th><th>Actions</th></tr>
              </thead>
              <tbody>
                {data.content.map(c => (
                  <tr key={c.cardAccountId}>
                    <td><code style={{ fontFamily: 'monospace', background: '#f3f4f6', padding: '2px 8px', borderRadius: 4 }}>{c.cardRef}</code></td>
                    <td>{c.cardType}</td>
                    <td>{c.programId}</td>
                    <td><strong>₹{parseFloat(c.creditLimit).toLocaleString()}</strong></td>
                    <td style={{ color: c.availableLimit < c.creditLimit * 0.2 ? '#e02424' : '#059669' }}>
                      ₹{parseFloat(c.availableLimit).toLocaleString()}
                    </td>
                    <td><span className={`cc-badge ${c.status?.toLowerCase()}`}>{c.status}</span></td>
                    <td style={{ color: '#6b7280', fontSize: '0.8rem' }}>{c.openDate}</td>
                    <td>
                      {c.status === 'ISSUED' && (
                        <button className="cc-btn cc-btn-primary cc-btn-sm" onClick={() => setActivateModal(c)}>
                          ⚡ Activate
                        </button>
                      )}
                      {c.status === 'ACTIVE' && (
                        <span style={{ color: '#059669', fontSize: '0.85rem' }}>✅ Active</span>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
            {data.totalPages > 1 && (
              <div className="cc-pagination">
                <button className="cc-page-btn" disabled={page === 0} onClick={() => setPage(p => p - 1)}>‹</button>
                <span style={{ fontSize: '0.85rem', color: '#6b7280' }}>Page {page + 1} of {data.totalPages}</span>
                <button className="cc-page-btn" disabled={page >= data.totalPages - 1} onClick={() => setPage(p => p + 1)}>›</button>
              </div>
            )}
          </div>}
    </div></div>

    {/* Activate Card Modal */}
    {activateModal && <div className="cc-modal-overlay" onClick={e => e.target === e.currentTarget && setActivateModal(null)}>
      <div className="cc-modal">
        <div className="cc-modal-header">
          <span className="cc-modal-title">Activate Card</span>
          <button className="cc-btn cc-btn-outline cc-btn-sm" onClick={() => setActivateModal(null)}>✕</button>
        </div>
        <div className="cc-modal-body">
          <div style={{ textAlign: 'center', padding: '20px 0' }}>
            <div style={{ fontSize: '3rem', marginBottom: 12 }}>💳</div>
            <div style={{ fontWeight: 500, fontSize: '1.1rem', marginBottom: 8 }}>
              {activateModal.cardRef}
            </div>
            <div style={{ color: '#6b7280', fontSize: '0.9rem', marginBottom: 4 }}>
              {activateModal.cardType} — ₹{parseFloat(activateModal.creditLimit).toLocaleString()}
            </div>
            <div style={{ color: '#6b7280', fontSize: '0.85rem' }}>
              Click Activate to start using your card
            </div>
          </div>
        </div>
        <div className="cc-modal-footer">
          <button className="cc-btn cc-btn-outline" onClick={() => setActivateModal(null)}>Cancel</button>
          <button className="cc-btn cc-btn-primary" onClick={activate} disabled={activating}>
            {activating ? 'Activating…' : '⚡ Activate Card'}
          </button>
        </div>
      </div></div>}
  </>);
}
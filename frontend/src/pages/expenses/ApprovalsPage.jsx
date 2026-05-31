import React, { useEffect, useState } from 'react';
import { expensesApi, usersApi } from '../../api';
import { useAuth } from '../../context/AuthContext';

export default function ApprovalsPage() {
  const { hasRole } = useAuth();
  const canDecide = hasRole('ADMIN','CORP_ADMIN','MANAGER');

  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [page, setPage] = useState(0);
  const [remarkModal, setRemarkModal] = useState(null);
  const [remark, setRemark] = useState('');
  const [deciding, setDeciding] = useState(false);
  const [detailModal, setDetailModal] = useState(null);
  const [usersMap, setUsersMap] = useState({});

  const load = (p = 0) => {
    setLoading(true);
    expensesApi.getPendingApprovals(p).then(r => setData(r.data.data)).finally(() => setLoading(false));
  };

  useEffect(() => {
    load(page);
    usersApi.getAll(0, 100).then(r => {
      const map = {};
      (r.data.data?.content || []).forEach(u => { map[u.userId] = u.name; });
      setUsersMap(map);
    }).catch(() => {});
  }, [page]);

  const decide = async (id, decision) => {
    setDeciding(true);
    try {
      await expensesApi.decide(id, { decision, remarks: remark });
      setRemarkModal(null); setRemark('');
      load(page);
      alert(`Report ${decision === 'APPROVED' ? '✅ approved' : '❌ rejected'} successfully!`);
    } catch (err) { alert(err.response?.data?.message ?? 'Failed'); }
    finally { setDeciding(false); }
  };

  return (<>
    <div className="cc-page-header">
      <div>
        <div className="cc-page-title">✓ Approvals Queue</div>
        <div className="cc-page-sub">Expense reports pending your approval</div>
      </div>
      {data?.content?.length > 0 && (
        <div style={{ fontSize: '0.85rem', color: 'var(--cc-text-muted)', background: 'var(--cc-bg)', padding: '6px 12px', borderRadius: 'var(--cc-radius-xs)', border: '1px solid var(--cc-border)' }}>
          {data.totalElements} report{data.totalElements !== 1 ? 's' : ''} pending
        </div>
      )}
    </div>

    <div className="cc-card"><div className="cc-card-body">
      {loading ? <div className="cc-spinner-center"><div className="cc-spinner" /></div>
        : !data?.content?.length
          ? <div className="cc-empty">
              <div className="cc-empty-icon">✓</div>
              <p>No reports pending approval. All caught up!</p>
            </div>
          : <div className="cc-table-wrap">
              <table className="cc-table">
                <thead><tr>
                  <th>Report ID</th><th>Employee</th><th>Period</th><th>Total</th><th>Submitted</th><th>Actions</th>
                </tr></thead>
                <tbody>{data.content.map(r => (
                  <tr key={r.reportId}>
                    <td><strong>#{r.reportId}</strong></td>
                    <td><strong>{usersMap[r.userId] || `User #${r.userId}`}</strong></td>
                    <td style={{ fontSize: '0.83rem', color: 'var(--cc-text-muted)' }}>{r.periodStart} → {r.periodEnd}</td>
                    <td><strong>₹{parseFloat(r.totalAmount || 0).toLocaleString()}</strong></td>
                    <td style={{ fontSize: '0.8rem', color: 'var(--cc-text-muted)' }}>{r.submittedDate?.slice(0,10) ?? '—'}</td>
                    <td>
                      <div style={{ display: 'flex', gap: 6 }}>
                        <button className="cc-btn cc-btn-outline cc-btn-sm"
                          onClick={() => setDetailModal(r)}>📋 Details</button>
                        {canDecide && <>
                          <button className="cc-btn cc-btn-success cc-btn-sm"
                            onClick={() => { setRemarkModal({ id: r.reportId, decision: 'APPROVED' }); setRemark(''); }}>
                            ✅ Approve
                          </button>
                          <button className="cc-btn cc-btn-danger cc-btn-sm"
                            onClick={() => { setRemarkModal({ id: r.reportId, decision: 'REJECTED' }); setRemark(''); }}>
                            ❌ Reject
                          </button>
                        </>}
                      </div>
                    </td>
                  </tr>
                ))}</tbody>
              </table>
              {data.totalPages > 1 && (
                <div className="cc-pagination">
                  <button className="cc-page-btn" disabled={page === 0} onClick={() => setPage(p => p-1)}>‹</button>
                  <span style={{ fontSize: '0.85rem', color: 'var(--cc-text-muted)' }}>Page {page+1} / {data.totalPages}</span>
                  <button className="cc-page-btn" disabled={page >= data.totalPages-1} onClick={() => setPage(p => p+1)}>›</button>
                </div>
              )}
            </div>}
    </div></div>

    {/* Approve/Reject Modal */}
    {remarkModal && (
      <div className="cc-modal-overlay" onClick={e => e.target === e.currentTarget && setRemarkModal(null)}>
        <div className="cc-modal">
          <div className="cc-modal-header">
            <span className="cc-modal-title">
              {remarkModal.decision === 'APPROVED' ? '✅ Approve' : '❌ Reject'} Report #{remarkModal.id}
            </span>
            <button className="cc-btn cc-btn-outline cc-btn-sm" onClick={() => setRemarkModal(null)}>✕</button>
          </div>
          <div className="cc-modal-body">
            <div className="cc-form-group"><label className="cc-label">Remarks</label>
              <textarea className="cc-textarea" value={remark} onChange={e => setRemark(e.target.value)}
                placeholder={remarkModal.decision === 'APPROVED'
                  ? 'e.g. Approved — valid business expenses'
                  : 'e.g. Missing receipts — please resubmit with supporting documents'}
                rows={3} />
            </div>
          </div>
          <div className="cc-modal-footer">
            <button className="cc-btn cc-btn-outline" onClick={() => setRemarkModal(null)}>Cancel</button>
            <button className={`cc-btn ${remarkModal.decision === 'APPROVED' ? 'cc-btn-success' : 'cc-btn-danger'}`}
              onClick={() => decide(remarkModal.id, remarkModal.decision)} disabled={deciding}>
              {deciding ? 'Processing…' : remarkModal.decision === 'APPROVED' ? '✅ Confirm Approve' : '❌ Confirm Reject'}
            </button>
          </div>
        </div>
      </div>
    )}

    {/* Detail Modal */}
    {detailModal && (
      <div className="cc-modal-overlay" onClick={e => e.target === e.currentTarget && setDetailModal(null)}>
        <div className="cc-modal">
          <div className="cc-modal-header">
            <span className="cc-modal-title">📋 Report #{detailModal.reportId} Details</span>
            <button className="cc-btn cc-btn-outline cc-btn-sm" onClick={() => setDetailModal(null)}>✕</button>
          </div>
          <div className="cc-modal-body">
            <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 10, marginBottom: 16 }}>
              {[
                { label: 'Employee', value: usersMap[detailModal.userId] || `User #${detailModal.userId}` },
                { label: 'Total Amount', value: `₹${parseFloat(detailModal.totalAmount || 0).toLocaleString()}` },
                { label: 'Period Start', value: detailModal.periodStart },
                { label: 'Period End', value: detailModal.periodEnd },
                { label: 'Submitted', value: detailModal.submittedDate?.slice(0,10) ?? '—' },
                { label: 'Status', value: detailModal.status },
              ].map(item => (
                <div key={item.label} style={{ background: 'var(--cc-surface-2)', padding: '10px 12px', borderRadius: 'var(--cc-radius-sm)' }}>
                  <div style={{ fontSize: '0.72rem', color: 'var(--cc-text-muted)', textTransform: 'uppercase', letterSpacing: '.05em', marginBottom: 3 }}>{item.label}</div>
                  <div style={{ fontWeight: 600, fontSize: '0.9rem' }}>{item.value}</div>
                </div>
              ))}
            </div>
            {canDecide && (
              <div style={{ display: 'flex', gap: 8 }}>
                <button className="cc-btn cc-btn-success" style={{ flex: 1 }}
                  onClick={() => { setDetailModal(null); setRemarkModal({ id: detailModal.reportId, decision: 'APPROVED' }); setRemark(''); }}>
                  ✅ Approve
                </button>
                <button className="cc-btn cc-btn-danger" style={{ flex: 1 }}
                  onClick={() => { setDetailModal(null); setRemarkModal({ id: detailModal.reportId, decision: 'REJECTED' }); setRemark(''); }}>
                  ❌ Reject
                </button>
              </div>
            )}
          </div>
        </div>
      </div>
    )}
  </>);
}

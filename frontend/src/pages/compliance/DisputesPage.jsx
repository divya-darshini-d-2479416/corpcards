import React, { useState, useEffect } from 'react';
import { disputesApi, txnApi, cardsApi } from '../../api';
import { useAuth } from '../../context/AuthContext';

const REASON_CODES = ['UNAUTHORIZED','DUPLICATE','NOT_RECEIVED','DEFECTIVE','OTHER'];

export default function DisputesPage() {
  const { user, hasRole } = useAuth();
  const isEmployee  = hasRole('EMPLOYEE');
  const canApprove  = hasRole('ADMIN','FINANCE');
  const canManage   = hasRole('ADMIN','ISSUER_OPS','COMPLIANCE','CORP_ADMIN','FINANCE','MANAGER');

  const [data, setData] = useState(null);
  const [page, setPage] = useState(0);
  const [loading, setLoading] = useState(true);
  const [modal, setModal] = useState(false);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');
  const [myTransactions, setMyTransactions] = useState([]);
  const [form, setForm] = useState({ txnId: '', reasonCode: 'UNAUTHORIZED', description: '' });

  const load = (p = 0) => {
    setLoading(true);
    setError('');
    const req = isEmployee ? disputesApi.getMy(p) : disputesApi.getOpen(p);
    req
      .then(r => setData(r.data.data))
      .catch(err => setError(err.response?.data?.message ?? 'Failed to load disputes'))
      .finally(() => setLoading(false));
  };

  useEffect(() => { load(page); }, [page]);

  // Load employee's transactions for dropdown
  const openModal = async () => {
    setModal(true);
    setError('');
    setForm({ txnId: '', reasonCode: 'UNAUTHORIZED', description: '' });
    if (isEmployee) {
      try {
        const cardsRes = await cardsApi.getMyAccounts();
        const cards = cardsRes.data.data?.content || [];
        let allTxns = [];
        for (const card of cards) {
          try {
            const txnRes = await txnApi.getByCard(card.cardAccountId, 0);
            allTxns = [...allTxns, ...(txnRes.data.data?.content || [])];
          } catch {}
        }
        setMyTransactions(allTxns);
      } catch {}
    }
  };

  const submit = async (e) => {
    e.preventDefault(); setSaving(true); setError('');
    try {
      await disputesApi.open({ ...form, txnId: +form.txnId });
      setModal(false);
      setForm({ txnId: '', reasonCode: 'UNAUTHORIZED', description: '' });
      load(0);
      alert('Dispute raised successfully! Issuer Ops will review it.');
    } catch (err) {
      setError(err.response?.data?.message ?? 'Failed to open dispute');
    } finally { setSaving(false); }
  };

  const updateStatus = async (id, status) => {
    const msg = status === 'APPROVED'
      ? 'Approve this dispute? The transaction amount will be refunded to the card.'
      : status === 'REJECTED'
      ? 'Reject this dispute? No refund will be issued.'
      : `Change status to ${status}?`;
    if (!window.confirm(msg)) return;
    try {
      await disputesApi.updateStatus(id, { status });
      load(page);
      if (status === 'APPROVED') alert('Dispute approved. Transaction amount refunded to the card.');
    } catch (err) { alert(err.response?.data?.message ?? err.message ?? 'Failed to update dispute status'); }
  };

  const f = k => e => setForm(p => ({ ...p, [k]: e.target.value }));

  const statusColor = (s) => {
    if (s === 'OPEN') return 'submitted';
    if (s === 'UNDER_REVIEW') return 'issued';
    if (s === 'APPROVED') return 'approved';
    if (s === 'REJECTED') return 'cancelled';
    if (s === 'CLOSED') return 'draft';
    return 'draft';
  };

  return (<>
    <div className="cc-page-header">
      <div>
        <div className="cc-page-title">⚡ Disputes</div>
        <div className="cc-page-sub">
          {isEmployee ? 'Raise and track your transaction disputes' : 'Review and manage all transaction disputes'}
        </div>
      </div>
      {(isEmployee || hasRole('MANAGER')) && (
        <button className="cc-btn cc-btn-primary" onClick={openModal}>➕ Raise Dispute</button>
      )}
    </div>

    <div className="cc-card"><div className="cc-card-body">
      {error && !loading && <div className="cc-alert cc-alert-error" style={{ marginBottom: 14 }}>⚠️ {error}</div>}
      {loading ? <div className="cc-spinner-center"><div className="cc-spinner" /></div>
        : !data?.content?.length
          ? <div className="cc-empty">
              <div className="cc-empty-icon">⚡</div>
              <p>{isEmployee ? 'No disputes raised yet. If you see a wrong transaction, raise a dispute.' : 'No disputes found.'}</p>
            </div>
          : <div className="cc-table-wrap">
              <table className="cc-table">
                <thead><tr>
                  <th>Case ID</th><th>Txn ID</th><th>Reason</th>
                  <th>Description</th><th>Opened</th><th>Status</th>
                  {canManage && <th>Actions</th>}
                </tr></thead>
                <tbody>{data.content.map(d => (
                  <tr key={d.caseId}>
                    <td><strong>#{d.caseId}</strong></td>
                    <td><span className="cc-chip">#{d.txnId}</span></td>
                    <td><span className="cc-chip">{d.reasonCode}</span></td>
                    <td style={{ fontSize: '0.85rem', color: '#6b7280', maxWidth: 200 }}>{d.description}</td>
                    <td style={{ fontSize: '0.8rem', color: '#6b7280' }}>{d.openedDate?.slice(0,10)}</td>
                    <td><span className={`cc-badge ${statusColor(d.status)}`}>{d.status}</span></td>
                    {canManage && (
                      <td>
                        <div style={{ display: 'flex', gap: 6 }}>
                          {d.status === 'OPEN' && (
                            <button className="cc-btn cc-btn-outline cc-btn-sm"
                              onClick={() => updateStatus(d.caseId, 'UNDER_REVIEW')}>
                              🔍 Review
                            </button>
                          )}
                          {d.status === 'UNDER_REVIEW' && canApprove && (<>
                            <button className="cc-btn cc-btn-primary cc-btn-sm"
                              onClick={() => updateStatus(d.caseId, 'APPROVED')}
                              style={{ background: '#059669', borderColor: '#059669' }}>
                              ✅ Approve
                            </button>
                            <button className="cc-btn cc-btn-outline cc-btn-sm"
                              onClick={() => updateStatus(d.caseId, 'REJECTED')}
                              style={{ color: '#dc2626', borderColor: '#dc2626' }}>
                              ✕ Reject
                            </button>
                          </>)}
                          {d.status === 'UNDER_REVIEW' && !canApprove && (
                            <span style={{ fontSize: '0.78rem', color: '#6b7280' }}>Awaiting manager</span>
                          )}
                          {(d.status === 'APPROVED' || d.status === 'REJECTED') && !canApprove && (
                            <button className="cc-btn cc-btn-outline cc-btn-sm"
                              onClick={() => updateStatus(d.caseId, 'CLOSED')}>
                              📁 Close
                            </button>
                          )}
                        </div>
                      </td>
                    )}
                  </tr>
                ))}</tbody>
              </table>
              {data.totalPages > 1 && (
                <div className="cc-pagination">
                  <button className="cc-page-btn" disabled={page === 0} onClick={() => setPage(p => p-1)}>‹</button>
                  <span style={{ fontSize: '0.85rem', color: '#6b7280' }}>Page {page+1}/{data.totalPages}</span>
                  <button className="cc-page-btn" disabled={page >= data.totalPages-1} onClick={() => setPage(p => p+1)}>›</button>
                </div>
              )}
            </div>}
    </div></div>

    {/* Raise Dispute Modal — Employee only */}
    {modal && (
      <div className="cc-modal-overlay" onClick={e => e.target === e.currentTarget && setModal(false)}>
        <div className="cc-modal">
          <div className="cc-modal-header">
            <span className="cc-modal-title">➕ Raise New Dispute</span>
            <button className="cc-btn cc-btn-outline cc-btn-sm" onClick={() => setModal(false)}>✕</button>
          </div>
          <form onSubmit={submit}><div className="cc-modal-body">
            {error && <div className="cc-alert cc-alert-error" style={{ marginBottom: 12 }}>{error}</div>}

            <div className="cc-form-group">
              <label className="cc-label">Select Transaction *</label>
              <select className="cc-select" value={form.txnId} onChange={f('txnId')} required>
                <option value="">-- Select Transaction --</option>
                {myTransactions.map(t => (
                  <option key={t.txnId} value={t.txnId}>
                    #{t.txnId} — {t.merchantName} — ₹{parseFloat(t.amount).toLocaleString()} — {t.txnDate}
                  </option>
                ))}
              </select>
              {myTransactions.length === 0 && (
                <small style={{ color: '#6b7280', fontSize: '0.78rem' }}>
                  No transactions found. Add transactions first.
                </small>
              )}
            </div>

            <div className="cc-form-group">
              <label className="cc-label">Reason *</label>
              <select className="cc-select" value={form.reasonCode} onChange={f('reasonCode')}>
                {REASON_CODES.map(r => <option key={r}>{r}</option>)}
              </select>
            </div>

            <div className="cc-form-group">
              <label className="cc-label">Description *</label>
              <textarea className="cc-textarea" value={form.description}
                onChange={f('description')} required rows={3}
                placeholder="Describe the issue with this transaction..." />
            </div>

          </div><div className="cc-modal-footer">
            <button type="button" className="cc-btn cc-btn-outline" onClick={() => setModal(false)}>Cancel</button>
            <button type="submit" className="cc-btn cc-btn-primary" disabled={saving || !form.txnId}>
              {saving ? 'Raising…' : '⚡ Raise Dispute'}
            </button>
          </div></form>
        </div>
      </div>
    )}
  </>);
}
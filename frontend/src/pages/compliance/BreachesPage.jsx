import React, { useEffect, useState } from 'react';
import { breachesApi } from '../../api';
import { useAuth } from '../../context/AuthContext';

const DISPOSITIONS = ['JUSTIFIED', 'WAIVED', 'REJECTED'];

const SEVERITY_STYLE = {
  FLAG:  { bg: '#FFFBEB', color: '#D97706', label: '🚩 FLAG' },
  BLOCK: { bg: '#FEF2F2', color: '#DC2626', label: '🚫 BLOCK' },
  INFO:  { bg: '#EFF6FF', color: '#2563EB', label: 'ℹ️ INFO' },
};

export default function BreachesPage() {
  const { hasRole } = useAuth();
  const canDispose = hasRole('COMPLIANCE', 'ADMIN');

  const [data, setData] = useState(null);
  const [page, setPage] = useState(0);
  const [loading, setLoading] = useState(true);
  const [disposeModal, setDisposeModal] = useState(null);
  const [scanning, setScanning] = useState(false);
  const [disposition, setDisposition] = useState('JUSTIFIED');
  const [disposing, setDisposing] = useState(false);

  const load = (p = 0) => {
    setLoading(true);
    breachesApi.getAll(p)
      .then(r => setData(r.data.data))
      .finally(() => setLoading(false));
  };

  useEffect(() => { load(page); }, [page]);

  const scanTransactions = async () => {
    setScanning(true);
    try {
      const r = await breachesApi.scan();
      const result = r.data.data;
      load(0);
      alert(result.message || 'Scan complete!');
    } catch (err) {
      alert(err.response?.data?.message ?? 'Scan failed');
    } finally { setScanning(false); }
  };

  const dispose = async () => {
    setDisposing(true);
    try {
      await breachesApi.dispose(disposeModal.breachId, disposition);
      setDisposeModal(null);
      load(page);
      alert('Breach disposed successfully!');
    } catch (err) {
      alert(err.response?.data?.message ?? 'Failed');
    } finally { setDisposing(false); }
  };

  return (<>
    <div className="cc-page-header">
      <div>
        <div className="cc-page-title">⚠ Breaches</div>
        <div className="cc-page-sub">Policy violation breaches — review and dispose</div>
      </div>
      <button className="cc-btn cc-btn-outline" onClick={scanTransactions} disabled={scanning}>
        {scanning ? '🔍 Scanning...' : '🔍 Scan Transactions'}
      </button>
      {data?.totalElements > 0 && (
        <div style={{ background: '#FEF2F2', border: '1px solid #FECACA', borderRadius: 8, padding: '6px 14px', fontSize: '0.85rem', color: '#DC2626', fontWeight: 600 }}>
          {data.totalElements} undisposed breach{data.totalElements !== 1 ? 'es' : ''}
        </div>
      )}
    </div>

    {/* Severity legend */}
    <div style={{ display: 'flex', gap: 10, marginBottom: 18 }}>
      {Object.entries(SEVERITY_STYLE).map(([k, v]) => (
        <div key={k} style={{ background: v.bg, border: `1px solid ${v.color}33`, borderRadius: 8, padding: '6px 14px', fontSize: '0.78rem', color: v.color, fontWeight: 600 }}>
          {v.label} {k === 'FLAG' ? '→ Manager notified' : k === 'BLOCK' ? '→ Compliance notified' : '→ Info only'}
        </div>
      ))}
    </div>

    <div className="cc-card"><div className="cc-card-body">
      {loading ? <div className="cc-spinner-center"><div className="cc-spinner" /></div>
        : !data?.content?.length
          ? <div className="cc-empty">
              <div className="cc-empty-icon">✅</div>
              <p>No undisposed breaches. All policy violations have been handled.</p>
            </div>
          : <div className="cc-table-wrap">
              <table className="cc-table">
                <thead><tr>
                  <th>Breach ID</th><th>Txn ID</th><th>Rule</th>
                  <th>Severity</th><th>Notes</th><th>Date</th><th>Status</th>
                  {canDispose && <th>Actions</th>}
                </tr></thead>
                <tbody>{data.content.map(b => {
                  const sev = SEVERITY_STYLE[b.severity] ?? SEVERITY_STYLE.INFO;
                  return (
                    <tr key={b.breachId}>
                      <td><strong>#{b.breachId}</strong></td>
                      <td>{b.txnId ? <span className="cc-chip">Txn #{b.txnId}</span> : b.reportId ? <span className="cc-chip">Report #{b.reportId}</span> : '—'}</td>
                      <td><strong>{b.ruleName || `Rule #${b.ruleId}`}</strong></td>
                      <td>
                        <span style={{ background: sev.bg, color: sev.color, padding: '2px 10px', borderRadius: 999, fontSize: '0.72rem', fontWeight: 700 }}>
                          {sev.label}
                        </span>
                      </td>
                      <td style={{ fontSize: '0.82rem', color: 'var(--cc-text-muted)', maxWidth: 220 }}>{b.notes}</td>
                      <td style={{ fontSize: '0.78rem', color: 'var(--cc-text-muted)' }}>{b.createdAt?.slice(0,10)}</td>
                      <td>
                        {b.disposition
                          ? <span className="cc-badge approved">{b.disposition}</span>
                          : <span className="cc-badge submitted">OPEN</span>}
                      </td>
                      {canDispose && (
                        <td>
                          {!b.disposition && (
                            <button className="cc-btn cc-btn-outline cc-btn-sm"
                              onClick={() => { setDisposeModal(b); setDisposition('JUSTIFIED'); }}>
                              ⚖️ Dispose
                            </button>
                          )}
                        </td>
                      )}
                    </tr>
                  );
                })}</tbody>
              </table>
              {data.totalPages > 1 && (
                <div className="cc-pagination">
                  <button className="cc-page-btn" disabled={page === 0} onClick={() => setPage(p => p-1)}>‹</button>
                  <span style={{ fontSize: '0.85rem', color: 'var(--cc-text-muted)' }}>Page {page+1}/{data.totalPages}</span>
                  <button className="cc-page-btn" disabled={page >= data.totalPages-1} onClick={() => setPage(p => p+1)}>›</button>
                </div>
              )}
            </div>}
    </div></div>

    {/* Dispose Modal */}
    {disposeModal && (
      <div className="cc-modal-overlay" onClick={e => e.target === e.currentTarget && setDisposeModal(null)}>
        <div className="cc-modal">
          <div className="cc-modal-header">
            <span className="cc-modal-title">⚖️ Dispose Breach #{disposeModal.breachId}</span>
            <button className="cc-btn cc-btn-outline cc-btn-sm" onClick={() => setDisposeModal(null)}>✕</button>
          </div>
          <div className="cc-modal-body">
            <div style={{ background: '#f9fafb', borderRadius: 8, padding: '12px 14px', marginBottom: 14, fontSize: '0.88rem' }}>
              <div><strong>Rule:</strong> {disposeModal.ruleName}</div>
              <div><strong>Severity:</strong> {disposeModal.severity}</div>
              <div><strong>Notes:</strong> {disposeModal.notes}</div>
            </div>
            <div className="cc-form-group">
              <label className="cc-label">Disposition *</label>
              <select className="cc-select" value={disposition} onChange={e => setDisposition(e.target.value)}>
                {DISPOSITIONS.map(d => <option key={d}>{d}</option>)}
              </select>
              <small style={{ color: 'var(--cc-text-muted)', fontSize: '0.78rem', marginTop: 4, display: 'block' }}>
                JUSTIFIED = valid business reason | WAIVED = exception granted | REJECTED = violation confirmed
              </small>
            </div>
          </div>
          <div className="cc-modal-footer">
            <button className="cc-btn cc-btn-outline" onClick={() => setDisposeModal(null)}>Cancel</button>
            <button className="cc-btn cc-btn-primary" onClick={dispose} disabled={disposing}>
              {disposing ? 'Disposing…' : '⚖️ Confirm Dispose'}
            </button>
          </div>
        </div>
      </div>
    )}
  </>);
}
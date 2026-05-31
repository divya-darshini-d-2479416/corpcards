import React, { useEffect, useState } from 'react';
import { expensesApi, usersApi } from '../../api';
import { useAuth } from '../../context/AuthContext';

export default function ExpenseReportsPage() {
  const { user, hasRole } = useAuth();
  const isAdmin = hasRole('ADMIN','CORP_ADMIN','FINANCE');

  const [data, setData] = useState(null);
  const [page, setPage] = useState(0);
  const [loading, setLoading] = useState(true);
  const [modal, setModal] = useState(false);
  const [form, setForm] = useState({ periodStart: '', periodEnd: '' });
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');
  const [expenseLines, setExpenseLines] = useState([]);
  const [selectedLineIds, setSelectedLineIds] = useState(new Set());
  const [linesLoading, setLinesLoading] = useState(false);
  const [usersMap, setUsersMap] = useState({});

  // eslint-disable-next-line react-hooks/exhaustive-deps
  useEffect(() => {
    setLoading(true);
    const req = isAdmin
      ? expensesApi.getPendingApprovals(page)
      : expensesApi.getMyReports(page);
    req.then(r => setData(r.data.data)).finally(() => setLoading(false));

    if (isAdmin) {
      usersApi.getAll(0, 100).then(r => {
        const map = {};
        (r.data.data?.content || []).forEach(u => { map[u.userId] = u.name; });
        setUsersMap(map);
      }).catch(() => {});
    }
  }, [page]);

  const openModal = async () => {
    setModal(true);
    setForm({ periodStart: '', periodEnd: '' });
    setError('');
    setSelectedLineIds(new Set());
    setLinesLoading(true);
    try {
      const r = await expensesApi.getMyLines();
      setExpenseLines(r.data.data || []);
    } catch { setExpenseLines([]); }
    finally { setLinesLoading(false); }
  };

  const toggleLine = (id) => {
    setSelectedLineIds(prev => {
      const next = new Set(prev);
      next.has(id) ? next.delete(id) : next.add(id);
      return next;
    });
  };

  const toggleAll = () => {
    if (selectedLineIds.size === filteredLines.length) {
      setSelectedLineIds(new Set());
    } else {
      setSelectedLineIds(new Set(filteredLines.map(l => l.expenseLineId)));
    }
  };

  const filteredLines = expenseLines.filter(l => {
    if (l.status !== 'DRAFT') return false;
    if (!form.periodStart || !form.periodEnd) return false;
    return l.expenseDate >= form.periodStart && l.expenseDate <= form.periodEnd;
  });

  const selectedLines = filteredLines.filter(l => selectedLineIds.has(l.expenseLineId));
  const totalAmount = selectedLines.reduce((sum, l) => sum + parseFloat(l.amount || 0), 0);

  const submit = async (e) => {
    e.preventDefault();
    if (selectedLines.length === 0) { setError('Please select at least one expense line.'); return; }
    setSaving(true); setError('');
    try {
      await expensesApi.createReport({
        periodStart: form.periodStart,
        periodEnd: form.periodEnd,
        expenseLineIds: selectedLines.map(l => Number(l.expenseLineId))
      });
      setModal(false);
      setLoading(true);
      expensesApi.getMyReports(0).then(r => setData(r.data.data)).finally(() => setLoading(false));
    } catch (err) {
      setError(err.response?.data?.message ?? 'Failed to create report');
    } finally { setSaving(false); }
  };

  const submitForApproval = async (id) => {
    if (!window.confirm('Submit this report for approval?')) return;
    try {
      await expensesApi.submitReport(id);
      setLoading(true);
      expensesApi.getMyReports(page).then(r => setData(r.data.data)).finally(() => setLoading(false));
    } catch (err) { alert(err.response?.data?.message ?? 'Failed to submit'); }
  };

  const statusBadge = (s) => <span className={`cc-badge ${s?.toLowerCase()}`}>{s}</span>;

  return (<>
    <div className="cc-page-header">
      <div>
        <div className="cc-page-title">⊟ {isAdmin ? 'Expense Reports' : 'My Reports'}</div>
        <div className="cc-page-sub">
          {isAdmin ? 'Submitted employee expense reports' : 'Track and submit your expense reports'}
        </div>
      </div>
      {!isAdmin && <button className="cc-btn cc-btn-primary" onClick={openModal}>➕ New Report</button>}
    </div>

    <div className="cc-card"><div className="cc-card-body">
      {loading ? <div className="cc-spinner-center"><div className="cc-spinner" /></div>
        : !data?.content?.length
          ? <div className="cc-empty">
              <div className="cc-empty-icon">📁</div>
              <p>{isAdmin ? 'No submitted reports pending approval.' : 'No expense reports yet. Add expense lines and create a report.'}</p>
            </div>
          : <div className="cc-table-wrap">
              <table className="cc-table">
                <thead><tr>
                  <th>Report ID</th>
                  {isAdmin && <th>Employee</th>}
                  <th>Period</th><th>Total</th><th>Submitted</th><th>Status</th>
                  {!isAdmin && <th>Actions</th>}
                </tr></thead>
                <tbody>{data.content.map(r => (
                  <tr key={r.reportId}>
                    <td><strong>#{r.reportId}</strong></td>
                    {isAdmin && <td><strong>{usersMap[r.userId] || `User #${r.userId}`}</strong></td>}
                    <td style={{ fontSize: '0.83rem', color: 'var(--cc-text-muted)' }}>{r.periodStart} → {r.periodEnd}</td>
                    <td><strong>₹{parseFloat(r.totalAmount || 0).toLocaleString()}</strong></td>
                    <td style={{ fontSize: '0.8rem', color: 'var(--cc-text-muted)' }}>{r.submittedDate?.slice(0,10) ?? '—'}</td>
                    <td>{statusBadge(r.status)}</td>
                    {!isAdmin && <td>
                      {r.status === 'DRAFT' && (
                        <button className="cc-btn cc-btn-primary cc-btn-sm" onClick={() => submitForApproval(r.reportId)}>
                          Submit
                        </button>
                      )}
                    </td>}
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

    {/* New Report Modal */}
    {modal && !isAdmin && (
      <div className="cc-modal-overlay" onClick={e => e.target === e.currentTarget && setModal(false)}>
        <div className="cc-modal">
          <div className="cc-modal-header">
            <span className="cc-modal-title">New Expense Report</span>
            <button className="cc-btn cc-btn-outline cc-btn-sm" onClick={() => setModal(false)}>✕</button>
          </div>
          <form onSubmit={submit}><div className="cc-modal-body">
            {error && <div className="cc-alert cc-alert-error" style={{ marginBottom: 14 }}>{error}</div>}
            <div className="cc-form-group"><label className="cc-label">Period Start *</label>
              <input className="cc-input" type="date" value={form.periodStart}
                onChange={e => setForm(p => ({ ...p, periodStart: e.target.value }))} required /></div>
            <div className="cc-form-group"><label className="cc-label">Period End *</label>
              <input className="cc-input" type="date" value={form.periodEnd}
                onChange={e => setForm(p => ({ ...p, periodEnd: e.target.value }))} required /></div>
            <div className="cc-form-group">
              <label className="cc-label">Expense Lines in Period</label>
              {linesLoading ? <div style={{ color: 'var(--cc-text-muted)', fontSize: '0.85rem' }}>Loading…</div>
                : (!form.periodStart || !form.periodEnd)
                  ? <div className="cc-alert cc-alert-warning">📅 Select a period above to see your expense lines.</div>
                  : filteredLines.length === 0
                  ? <div className="cc-alert cc-alert-warning">⚠️ No unassigned expense lines in this period. Add expense lines first.</div>
                  : <div style={{ border: '1px solid var(--cc-border)', borderRadius: 8, overflow: 'hidden' }}>
                      {/* Select All header */}
                      <div style={{ display: 'flex', alignItems: 'center', gap: 10, padding: '8px 14px', background: '#F8FAFC', borderBottom: '1px solid var(--cc-border)' }}>
                        <input type="checkbox"
                          checked={selectedLineIds.size === filteredLines.length && filteredLines.length > 0}
                          onChange={toggleAll}
                          style={{ width: 16, height: 16, cursor: 'pointer' }} />
                        <span style={{ fontSize: '0.8rem', fontWeight: 600, color: 'var(--cc-text-muted)' }}>
                          {selectedLineIds.size === filteredLines.length ? 'Deselect All' : 'Select All'} ({filteredLines.length} lines)
                        </span>
                      </div>
                      {filteredLines.map((l, i) => {
                        const checked = selectedLineIds.has(l.expenseLineId);
                        return (
                          <div key={l.expenseLineId}
                            onClick={() => toggleLine(l.expenseLineId)}
                            style={{ display: 'flex', alignItems: 'center', gap: 12, padding: '10px 14px', borderBottom: i < filteredLines.length - 1 ? '1px solid var(--cc-border-light)' : 'none', background: checked ? '#F0FDF4' : 'var(--cc-surface)', cursor: 'pointer', transition: 'background 0.12s' }}>
                            <input type="checkbox" checked={checked} onChange={() => toggleLine(l.expenseLineId)}
                              onClick={e => e.stopPropagation()}
                              style={{ width: 16, height: 16, cursor: 'pointer', flexShrink: 0 }} />
                            <div style={{ flex: 1 }}>
                              <div style={{ fontSize: '0.88rem', fontWeight: 500, color: 'var(--cc-text)' }}>{l.category}</div>
                              <div style={{ fontSize: '0.78rem', color: 'var(--cc-text-muted)' }}>{l.expenseDate}{l.notes ? ` · ${l.notes}` : ''}</div>
                            </div>
                            <div style={{ fontWeight: 600, color: checked ? 'var(--cc-success)' : 'var(--cc-text-muted)' }}>
                              ₹{parseFloat(l.amount || 0).toLocaleString()}
                            </div>
                          </div>
                        );
                      })}
                      {/* Selected total */}
                      <div style={{ padding: '10px 14px', background: selectedLines.length > 0 ? '#DCFCE7' : '#F8FAFC', display: 'flex', justifyContent: 'space-between', fontWeight: 600, borderTop: '1px solid var(--cc-border)' }}>
                        <span style={{ color: 'var(--cc-text-muted)', fontSize: '0.88rem' }}>
                          Selected {selectedLines.length} of {filteredLines.length} lines
                        </span>
                        <span style={{ color: selectedLines.length > 0 ? 'var(--cc-success)' : 'var(--cc-text-muted)' }}>
                          ₹{totalAmount.toLocaleString()}
                        </span>
                      </div>
                    </div>}
            </div>
          </div><div className="cc-modal-footer">
            <button type="button" className="cc-btn cc-btn-outline" onClick={() => setModal(false)}>Cancel</button>
            <button type="submit" className="cc-btn cc-btn-primary" disabled={saving || selectedLines.length === 0}>
              {saving ? 'Creating…' : `Create Report (₹${totalAmount.toLocaleString()})`}
            </button>
          </div></form>
        </div>
      </div>
    )}
  </>);
}

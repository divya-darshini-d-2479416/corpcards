import React, { useState } from 'react';
import { statementsApi, cardsApi, programsApi } from '../../api';

export default function StatementsPage() {
  const [tab, setTab] = useState('card');
  const [cardId, setCardId] = useState('1');
  const [progId, setProgId] = useState('1');
  const [from, setFrom] = useState('2026-05-01');
  const [to, setTo] = useState('2026-05-31');
  const [statements, setStatements] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const generate = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError('');
    setStatements(null);
    try {
      if (tab === 'card') {
        await statementsApi.genCard(cardId, from, to);
        const r = await statementsApi.getCard(cardId);
        setStatements(r.data.data?.content || []);
      } else {
        await statementsApi.genProg(progId, from, to);
        const r = await statementsApi.getProg(progId);
        setStatements(r.data.data?.content || []);
      }
    } catch (err) {
      setError(err.response?.data?.message ?? 'Failed to generate statement. Check the ID and date range.');
    } finally {
      setLoading(false);
    }
  };

  return (<>
    <div className="cc-page-header">
      <div>
        <div className="cc-page-title">⊜ Statements</div>
        <div className="cc-page-sub">Generate card and program statements</div>
      </div>
    </div>

    <div className="cc-card" style={{ marginBottom: 18 }}>
      <div className="cc-card-header">
        <div style={{ display: 'flex', gap: 8 }}>
          <button className={`cc-btn ${tab === 'card' ? 'cc-btn-primary' : 'cc-btn-outline'}`}
            onClick={() => { setTab('card'); setStatements(null); setError(''); }}>
            💳 Card Statement
          </button>
          <button className={`cc-btn ${tab === 'program' ? 'cc-btn-primary' : 'cc-btn-outline'}`}
            onClick={() => { setTab('program'); setStatements(null); setError(''); }}>
            🗂️ Program Statement
          </button>
        </div>
      </div>
      <div className="cc-card-body">
        {error && <div className="cc-alert cc-alert-error" style={{ marginBottom: 14 }}>{error}</div>}
        <form onSubmit={generate} style={{ display: 'flex', gap: 12, flexWrap: 'wrap', alignItems: 'flex-end' }}>
          {tab === 'card'
            ? <div className="cc-form-group" style={{ marginBottom: 0 }}>
                <label className="cc-label">Card Account ID</label>
                <input className="cc-input" type="number" value={cardId}
                  onChange={e => setCardId(e.target.value)} required style={{ width: 160 }}
                  placeholder="e.g. 1" />
              </div>
            : <div className="cc-form-group" style={{ marginBottom: 0 }}>
                <label className="cc-label">Program ID</label>
                <input className="cc-input" type="number" value={progId}
                  onChange={e => setProgId(e.target.value)} required style={{ width: 160 }}
                  placeholder="e.g. 1" />
              </div>
          }
          <div className="cc-form-group" style={{ marginBottom: 0 }}>
            <label className="cc-label">From Date</label>
            <input className="cc-input" type="date" value={from} onChange={e => setFrom(e.target.value)} required />
          </div>
          <div className="cc-form-group" style={{ marginBottom: 0 }}>
            <label className="cc-label">To Date</label>
            <input className="cc-input" type="date" value={to} onChange={e => setTo(e.target.value)} required />
          </div>
          <button type="submit" className="cc-btn cc-btn-primary" disabled={loading}>
            {loading ? 'Generating…' : '📄 Generate Statement'}
          </button>
        </form>
      </div>
    </div>

    {statements !== null && (
      <div className="cc-card"><div className="cc-card-body">
        {!statements.length
          ? <div className="cc-empty">
              <div className="cc-empty-icon">📄</div>
              <p>No statements found for this period. Try a different date range.</p>
            </div>
          : <div className="cc-table-wrap">
              <table className="cc-table">
                <thead><tr>
                  <th>ID</th><th>Period Start</th><th>Period End</th>
                  <th>Closing Balance</th><th>Min Due</th><th>Generated</th><th>Status</th>
                </tr></thead>
                <tbody>{statements.map(s => (
                  <tr key={s.statementId || s.progStmtId}>
                    <td><strong>#{s.statementId || s.progStmtId}</strong></td>
                    <td>{s.periodStart}</td>
                    <td>{s.periodEnd}</td>
                    <td><strong>₹{parseFloat(s.closingBalance || s.totalDue || 0).toLocaleString()}</strong></td>
                    <td>{s.minDue ? `₹${parseFloat(s.minDue).toLocaleString()}` : '—'}</td>
                    <td style={{ fontSize: '0.8rem', color: 'var(--cc-text-muted)' }}>{s.generatedDate?.slice(0, 10)}</td>
                    <td><span className={`cc-badge ${s.status?.toLowerCase()}`}>{s.status}</span></td>
                  </tr>
                ))}</tbody>
              </table>
            </div>}
      </div></div>
    )}
  </>);
}
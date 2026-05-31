import React, { useEffect, useState } from 'react';
import { expensesApi, txnApi, cardsApi } from '../../api';

const CATS = ['AIR','HOTEL','MEAL','MILEAGE','OTHER'];
const CURRENCIES = ['INR','USD','EUR','GBP','AED'];

export default function ExpenseLinesPage() {
  const [lines, setLines] = useState([]);
  const [loading, setLoading] = useState(true);
  const [modal, setModal] = useState(false);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [transactions, setTransactions] = useState([]);
  const [form, setForm] = useState({
    txnId: '', expenseDate: '', category: 'MEAL', amount: '',
    currency: 'INR', taxAmount: '', costCenterCode: '', notes: ''
  });

  const load = async () => {
    setLoading(true);
    try {
      const r = await expensesApi.getMyLines();
      setLines(r.data.data || []);
    } catch { setLines([]); }
    finally { setLoading(false); }
  };

  const loadTransactions = async () => {
    try {
      // Load employee's cards first then transactions
      const cardsRes = await cardsApi.getMyAccounts();
      const cards = cardsRes.data.data?.content || [];
      let allTxns = [];
      for (const card of cards) {
        try {
          const txnRes = await txnApi.getByCard(card.cardAccountId, 0);
          const txns = txnRes.data.data?.content || [];
          allTxns = [...allTxns, ...txns];
        } catch {}
      }
      setTransactions(allTxns);
    } catch { setTransactions([]); }
  };

  useEffect(() => { load(); }, []);

  const handleTxnSelect = (e) => {
    const txnId = e.target.value;
    if (txnId) {
      const txn = transactions.find(t => String(t.txnId) === String(txnId));
      if (txn) {
        setForm(p => ({
          ...p,
          txnId,
          expenseDate: txn.txnDate,
          amount: String(txn.amount),
          currency: txn.currency || 'INR',
          notes: txn.merchantName || ''
        }));
      }
    } else {
      setForm(p => ({ ...p, txnId: '' }));
    }
  };

  const openModal = async () => {
    setModal(true);
    setError('');
    setSuccess('');
    setForm({ txnId: '', expenseDate: '', category: 'MEAL', amount: '', currency: 'INR', taxAmount: '', costCenterCode: '', notes: '' });
    await loadTransactions();
  };

  const submit = async (e) => {
    e.preventDefault(); setSaving(true); setError(''); setSuccess('');
    try {
      await expensesApi.createLine({
        txnId: form.txnId ? +form.txnId : null,
        expenseDate: form.expenseDate,
        category: form.category,
        amount: +form.amount,
        currency: form.currency,
        taxAmount: form.taxAmount ? +form.taxAmount : null,
        costCenterCode: form.costCenterCode || null,
        notes: form.notes || null
      });
      setSuccess('Expense line saved successfully!');
      setForm({ txnId: '', expenseDate: '', category: 'MEAL', amount: '', currency: 'INR', taxAmount: '', costCenterCode: '', notes: '' });
      load();
      setTimeout(() => { setModal(false); setSuccess(''); }, 1500);
    } catch (err) { setError(err.response?.data?.message ?? 'Failed'); }
    finally { setSaving(false); }
  };

  const f = k => e => setForm(p => ({ ...p, [k]: e.target.value }));

  return (<>
    <div className="cc-page-header">
      <div><div className="cc-page-title">🧾 Expense Lines</div>
        <div className="cc-page-sub">Capture individual expense items</div></div>
      <button className="cc-btn cc-btn-primary" onClick={openModal}>➕ Add Expense</button>
    </div>

    <div className="cc-card"><div className="cc-card-body">
      {loading ? <div className="cc-spinner-center"><div className="cc-spinner" /></div>
        : !lines.length
          ? <div className="cc-empty"><div className="cc-empty-icon">🧾</div>
              <p>No expense lines yet. Add expense lines then group them into a report.</p>
            </div>
          : <div className="cc-table-wrap"><table className="cc-table">
              <thead><tr>
                <th>Date</th><th>Category</th><th>Amount</th><th>Currency</th><th>Linked Transaction</th><th>Notes</th><th>Status</th>
              </tr></thead>
              <tbody>{lines.map(l => <tr key={l.expenseLineId}>
                <td>{l.expenseDate}</td>
                <td><span className="cc-chip">{l.category}</span></td>
                <td><strong>₹{parseFloat(l.amount || 0).toLocaleString()}</strong></td>
                <td>{l.currency}</td>
                <td>
                  {l.txnId
                    ? <span style={{ color: '#1a56db', fontSize: '0.85rem' }}>🔗 Txn #{l.txnId}</span>
                    : <span style={{ color: '#9ca3af', fontSize: '0.85rem' }}>Out of Pocket</span>
                  }
                </td>
                <td style={{ color: '#6b7280', fontSize: '0.85rem' }}>{l.notes || '—'}</td>
                <td><span className={`cc-badge ${l.status?.toLowerCase()}`}>{l.status}</span></td>
              </tr>)}</tbody>
            </table></div>}
    </div></div>

    {modal && <div className="cc-modal-overlay" onClick={e => e.target === e.currentTarget && setModal(false)}>
      <div className="cc-modal">
        <div className="cc-modal-header">
          <span className="cc-modal-title">New Expense Line</span>
          <button className="cc-btn cc-btn-outline cc-btn-sm" onClick={() => setModal(false)}>✕</button>
        </div>
        <form onSubmit={submit}><div className="cc-modal-body">
          {error && <div className="cc-alert cc-alert-error" style={{ marginBottom: 12 }}>{error}</div>}
          {success && <div className="cc-alert cc-alert-success" style={{ marginBottom: 12 }}>✅ {success}</div>}

          {/* Transaction Dropdown */}
          <div className="cc-form-group">
            <label className="cc-label">Link to Transaction (optional)</label>
            <select className="cc-select" value={form.txnId} onChange={handleTxnSelect}>
              <option value="">-- Out of Pocket (no card transaction) --</option>
              {transactions.map(t => (
                <option key={t.txnId} value={t.txnId}>
                  #{t.txnId} — {t.merchantName} — ₹{parseFloat(t.amount).toLocaleString()} — {t.txnDate}
                </option>
              ))}
            </select>
            {form.txnId && (
              <small style={{ color: '#059669', fontSize: '0.78rem', marginTop: 4, display: 'block' }}>
                ✅ Amount auto-filled from transaction. Change if claiming different amount.
              </small>
            )}
          </div>

          <div className="cc-form-group"><label className="cc-label">Date *</label>
            <input className="cc-input" type="date" value={form.expenseDate} onChange={f('expenseDate')} required /></div>

          <div className="cc-form-group"><label className="cc-label">Category *</label>
            <select className="cc-select" value={form.category} onChange={f('category')}>
              {CATS.map(c => <option key={c}>{c}</option>)}
            </select></div>

          <div style={{ display: 'flex', gap: 10 }}>
            <div className="cc-form-group" style={{ flex: 2 }}><label className="cc-label">Amount *</label>
              <input className="cc-input" type="number" step="0.01" min="0.01" value={form.amount} onChange={f('amount')} required placeholder="e.g. 1500" /></div>
            <div className="cc-form-group" style={{ flex: 1 }}><label className="cc-label">Currency</label>
              <select className="cc-select" value={form.currency} onChange={f('currency')}>
                {CURRENCIES.map(c => <option key={c}>{c}</option>)}
              </select></div>
          </div>

          <div className="cc-form-group"><label className="cc-label">Tax Amount</label>
            <input className="cc-input" type="number" step="0.01" min="0" value={form.taxAmount} onChange={f('taxAmount')} placeholder="Optional" /></div>

          <div className="cc-form-group"><label className="cc-label">Cost Center</label>
            <input className="cc-input" value={form.costCenterCode} onChange={f('costCenterCode')} placeholder="e.g. CC001" /></div>

          <div className="cc-form-group"><label className="cc-label">Notes</label>
            <textarea className="cc-textarea" value={form.notes} onChange={f('notes')} placeholder="e.g. Hotel stay for business trip" /></div>

        </div><div className="cc-modal-footer">
          <button type="button" className="cc-btn cc-btn-outline" onClick={() => setModal(false)}>Cancel</button>
          <button type="submit" className="cc-btn cc-btn-primary" disabled={saving}>{saving ? 'Saving…' : 'Save Expense'}</button>
        </div></form>
      </div></div>}
  </>);
}
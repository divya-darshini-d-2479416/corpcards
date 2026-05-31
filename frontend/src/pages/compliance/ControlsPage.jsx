import React, { useState } from 'react';
import { controlsApi } from '../../api';

const CONTROL_TYPES = ['PER_TXN_LIMIT', 'DAILY_LIMIT', 'MONTHLY_LIMIT', 'GEO', 'MERCHANT'];

export default function ControlsPage() {
  const [cardId, setCardId] = useState(''); const [controls, setControls] = useState(null); const [loading, setLoading] = useState(false);
  const [modal, setModal] = useState(false); const [saving, setSaving] = useState(false); const [error, setError] = useState('');
  const [form, setForm] = useState({ controlType: 'DailyLimit', valueJson: '', effectiveFrom: '', effectiveTo: '' });
  const search = async (e) => {
    e.preventDefault(); setLoading(true);

    try { const r = await controlsApi.getControls(cardId); setControls(r.data.data || []); }
    catch (err) { alert(err.response?.data?.message ?? 'Failed'); } finally { setLoading(false); };
  };

  const submit = async (e) => {
    e.preventDefault(); setSaving(true); setError('');

    try {
      await controlsApi.createControl(cardId, form); setModal(false);
      setForm({ controlType: 'DailyLimit', valueJson: '', effectiveFrom: '', effectiveTo: '' });
      const r = await controlsApi.getControls(cardId); setControls(r.data.data || []);
    }
    catch (err) { setError(err.response?.data?.message ?? 'Failed'); } finally { setSaving(false); };
  };

  const f = k => e => setForm(p => ({ ...p, [k]: e.target.value }));

  return (
    <>
      <div className="cc-page-header"><div><div className="cc-page-title">🔒 Card Controls</div><div className="cc-page-sub">Set limits and controls per card</div></div></div>
      <div className="cc-card" style={{ marginBottom: 18 }}><div className="cc-card-body">
        <form onSubmit={search} style={{ display: 'flex', gap: 10, alignItems: 'flex-end' }}>
          <div><label className="cc-label">Card Account ID</label>
            <input className="cc-input" type="number" value={cardId} onChange={e => setCardId(e.target.value)} required style={{ width: 200 }} placeholder="Enter card account ID" /></div>
          <button type="submit" className="cc-btn cc-btn-primary" disabled={loading}>{loading ? 'Loading…' : 'Load Controls'}</button>
        </form></div></div>

      {controls !== null &&
        <>
          <div className="cc-page-header" style={{ marginBottom: 12 }}>
            <div><div className="cc-page-title" style={{ fontSize: '1rem' }}>Controls for Card #{cardId}</div></div>
            <button className="cc-btn cc-btn-primary" onClick={() => setModal(true)}>➕ Add Control</button></div>
          <div className="cc-card"><div className="cc-card-body">
            {!controls.length ? <div className="cc-empty"><div className="cc-empty-icon">🔒</div><p>No controls set for this card.</p></div>
              : <div className="cc-table-wrap"><table className="cc-table">
                <thead><tr><th>ID</th><th>Type</th><th>Value</th><th>From</th><th>To</th><th>Status</th></tr></thead>
                <tbody>{controls.map(c => <tr key={c.controlId}><td>#{c.controlId}</td>
                  <td><span className="cc-chip">{c.controlType}</span></td>
                  <td><code style={{ fontSize: '0.8rem', background: '#f3f4f6', padding: '2px 6px', borderRadius: 4 }}>{c.valueJson}</code></td>
                  <td style={{ fontSize: '0.8rem', color: '#6b7280' }}>{c.effectiveFrom ?? '—'}</td>
                  <td style={{ fontSize: '0.8rem', color: '#6b7280' }}>{c.effectiveTo ?? '—'}</td>
                  <td><span className={`cc-badge ${c.status?.toLowerCase()}`}>{c.status}</span></td></tr>)}
                </tbody></table></div>}
          </div></div></>}
      {modal && <div className="cc-modal-overlay" onClick={e => e.target === e.currentTarget && setModal(false)}><div className="cc-modal">
        <div className="cc-modal-header"><span className="cc-modal-title">Add Control to Card #{cardId}</span>
          <button className="cc-btn cc-btn-outline cc-btn-sm" onClick={() => setModal(false)}>✕</button></div>
        <form onSubmit={submit}><div className="cc-modal-body">
          {error && <div className="cc-alert cc-alert-error" style={{ marginBottom: 12 }}>{error}</div>}
          <div className="cc-form-group"><label className="cc-label">Control Type</label>
            <select className="cc-select" value={form.controlType} onChange={f('controlType')}>
              {CONTROL_TYPES.map(t => <option key={t}>{t}</option>)}</select></div>
          <div className="cc-form-group"><label className="cc-label">Value (JSON) *</label>
            <input className="cc-input" value={form.valueJson} onChange={f('valueJson')} required placeholder='e.g. {"limit":5000}' /></div>
          <div className="cc-form-group"><label className="cc-label">Effective From</label>
            <input className="cc-input" type="date" value={form.effectiveFrom} onChange={f('effectiveFrom')} /></div>
          <div className="cc-form-group"><label className="cc-label">Effective To</label>
            <input className="cc-input" type="date" value={form.effectiveTo} onChange={f('effectiveTo')} /></div>
        </div><div className="cc-modal-footer">
            <button type="button" className="cc-btn cc-btn-outline" onClick={() => setModal(false)}>Cancel</button>
            <button type="submit" className="cc-btn cc-btn-primary" disabled={saving}>{saving ? 'Saving…' : 'Add Control'}</button>
          </div></form></div></div>}
    </>);
}

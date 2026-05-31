// import React, { useState } from 'react';
// import { complianceApi } from '../../api';
// const SEVERITIES=[
//   { value: 'INFO', label: 'Info' },
//   { value: 'FLAG', label: 'Flag' },
//   { value: 'BLOCK', label: 'Block' },
// ];
// export default function PolicyRulesPage() {
//   const [programId,setProgramId]=useState(''); const [rules,setRules]=useState(null); const [loading,setLoading]=useState(false);
//   const [modal,setModal]=useState(false); const [saving,setSaving]=useState(false); const [error,setError]=useState('');
//   const [form,setForm]=useState({ruleName:'',ruleExpression:'',severity:'FLAG'});
//   const load=async(e)=>{e.preventDefault();setLoading(true);
//     try{const r=await complianceApi.getRules(programId);setRules(r.data.data||[]);}
//     catch(err){alert(err.response?.data?.message??'Failed');}finally{setLoading(false);}};
//   const submit=async(e)=>{e.preventDefault();setSaving(true);setError('');
//     try{await complianceApi.createRule(programId,form);setModal(false);setForm({ruleName:'',ruleExpression:'',severity:'FLAG'});
//       const r=await complianceApi.getRules(programId);setRules(r.data.data||[]);}
//     catch(err){
//       const apiMessage = err.response?.data?.message ?? 'Failed';
//       const validationErrors = err.response?.data?.errors ? Object.values(err.response.data.errors).join(' ') : '';
//       setError([apiMessage, validationErrors].filter(Boolean).join(' '));
//     }finally{setSaving(false);}};
//   const f=k=>e=>setForm(p=>({...p,[k]:e.target.value}));
//   return(<>
//     <div className="cc-page-header"><div><div className="cc-page-title">📜 Policy Rules</div><div className="cc-page-sub">Configure policy rules per program</div></div></div>
//     <div className="cc-card" style={{marginBottom:18}}><div className="cc-card-body">
//       <form onSubmit={load} style={{display:'flex',gap:10,alignItems:'flex-end'}}>
//         <div><label className="cc-label">Program ID</label>
//           <input className="cc-input" type="number" value={programId} onChange={e=>setProgramId(e.target.value)} required style={{width:200}} placeholder="Enter program ID"/></div>
//         <button type="submit" className="cc-btn cc-btn-primary" disabled={loading}>{loading?'Loading…':'Load Rules'}</button>
//       </form></div></div>
//     {rules!==null&&<>
//       <div className="cc-page-header" style={{marginBottom:12}}>
//         <div><div className="cc-page-title" style={{fontSize:'1rem'}}>Rules for Program #{programId}</div></div>
//         <button className="cc-btn cc-btn-primary" onClick={()=>setModal(true)}>➕ Add Rule</button></div>
//       <div className="cc-card"><div className="cc-card-body">
//         {!rules.length?<div className="cc-empty"><div className="cc-empty-icon">📜</div><p>No rules configured for this program.</p></div>
//         :<div className="cc-table-wrap"><table className="cc-table">
//           <thead><tr><th>Rule ID</th><th>Expression</th><th>Severity</th><th>Status</th></tr></thead>
//           <tbody>{rules.map(r=><tr key={r.ruleId}><td>#{r.ruleId}</td>
//             <td><code style={{fontSize:'0.82rem',background:'#f3f4f6',padding:'2px 8px',borderRadius:4}}>{r.ruleExpression}</code></td>
//             <td><span className={`cc-badge ${r.severity?.toLowerCase()}`}>{r.severity}</span></td>
//             <td><span className={`cc-badge ${r.status?.toLowerCase()}`}>{r.status}</span></td></tr>)}
//           </tbody></table></div>}
//       </div></div></>}
//     {modal&&<div className="cc-modal-overlay" onClick={e=>e.target===e.currentTarget&&setModal(false)}><div className="cc-modal">
//       <div className="cc-modal-header"><span className="cc-modal-title">Add Policy Rule</span>
//         <button className="cc-btn cc-btn-outline cc-btn-sm" onClick={()=>setModal(false)}>✕</button></div>
//       <form onSubmit={submit}><div className="cc-modal-body">
//         {error&&<div className="cc-alert cc-alert-error" style={{marginBottom:12}}>{error}</div>}
//         <div className="cc-form-group"><label className="cc-label">Rule Name *</label>
//           <input className="cc-input" value={form.ruleName} onChange={f('ruleName')} required placeholder='e.g. Amount threshold'/></div>
//         <div className="cc-form-group"><label className="cc-label">Rule Expression *</label>
//           <input className="cc-input" value={form.ruleExpression} onChange={f('ruleExpression')} required placeholder='e.g. amount > 10000'/></div>
//         <div className="cc-form-group"><label className="cc-label">Severity</label>
//           <select className="cc-select" value={form.severity} onChange={f('severity')}>
//             {SEVERITIES.map(s=><option key={s.value} value={s.value}>{s.label}</option>)}</select></div>
//       </div><div className="cc-modal-footer">
//         <button type="button" className="cc-btn cc-btn-outline" onClick={()=>setModal(false)}>Cancel</button>
//         <button type="submit" className="cc-btn cc-btn-primary" disabled={saving}>{saving?'Saving…':'Add Rule'}</button>
//       </div></form></div></div>}
//   </>);}

import React, { useState } from 'react';
import { complianceApi } from '../../api';

const SEVERITIES = [
  { value: 'INFO',  label: 'Info',  sub: 'Log only' },
  { value: 'FLAG',  label: 'Flag',  sub: 'Notify Manager' },
  { value: 'BLOCK', label: 'Block', sub: 'Notify Compliance' },
];

const CATEGORIES = ['MEAL', 'HOTEL', 'AIR', 'TRANSPORT', 'ENTERTAINMENT', 'OFFICE', 'OTHER'];

const QUICK_PRESETS = [
  { label: '+ High Amount Alert',     form: { ruleName: 'High Amount Alert',     scope: 'all',      category: '',      amountExpr: 'amount > 10000', severity: 'FLAG'  } },
  { label: '+ Excessive Spend Block', form: { ruleName: 'Excessive Spend Block', scope: 'all',      category: '',      amountExpr: 'amount > 50000', severity: 'BLOCK' } },
  { label: '+ Meal Overspend',        form: { ruleName: 'Meal Overspend',        scope: 'category', category: 'MEAL',  amountExpr: 'amount > 2000',  severity: 'FLAG'  } },
  { label: '+ Hotel Limit',           form: { ruleName: 'Hotel Limit',           scope: 'category', category: 'HOTEL', amountExpr: 'amount > 15000', severity: 'FLAG'  } },
  { label: '+ Air Ticket Limit',      form: { ruleName: 'Air Ticket Limit',      scope: 'category', category: 'AIR',   amountExpr: 'amount > 30000', severity: 'FLAG'  } },
];

const EMPTY_FORM = { ruleName: '', scope: 'all', category: '', amountExpr: '', severity: 'FLAG' };

function buildExpression({ scope, category, amountExpr }) {
  const amt = amountExpr.trim();
  if (scope === 'category' && category && amt) return `category == ${category} AND ${amt}`;
  return amt;
}

export default function PolicyRulesPage() {
  const [programId, setProgramId] = useState('');
  const [rules, setRules]         = useState(null);
  const [loading, setLoading]     = useState(false);
  const [modal, setModal]         = useState(false);
  const [saving, setSaving]       = useState(false);
  const [error, setError]         = useState('');
  const [form, setForm]           = useState(EMPTY_FORM);

  const loadRules = async (e) => {
    e.preventDefault();
    setLoading(true);
    try {
      const r = await complianceApi.getRules(programId);
      setRules(r.data.data || []);
    } catch (err) {
      alert(err.response?.data?.message ?? 'Failed to load rules');
    } finally {
      setLoading(false);
    }
  };

  const openModal = (preset = null) => {
    setForm(preset ? { ...preset } : { ...EMPTY_FORM });
    setError('');
    setModal(true);
  };

  const f   = (key) => (e) => setForm((p) => ({ ...p, [key]: e.target.value }));
  const set = (key, val)    => setForm((p) => ({ ...p, [key]: val }));

  const preview = buildExpression(form);

  const submit = async (e) => {
    e.preventDefault();
    const ruleExpression = preview;
    if (!ruleExpression) { setError('Please fill in the amount condition.'); return; }
    setSaving(true); setError('');
    try {
      await complianceApi.createRule(programId, {
        ruleName: form.ruleName,
        ruleExpression,
        severity: form.severity,
      });
      setModal(false);
      const r = await complianceApi.getRules(programId);
      setRules(r.data.data || []);
    } catch (err) {
      const msg    = err.response?.data?.message ?? 'Failed';
      const valErr = err.response?.data?.errors
        ? Object.values(err.response.data.errors).join(' ')
        : '';
      setError([msg, valErr].filter(Boolean).join(' '));
    } finally {
      setSaving(false);
    }
  };

  return (
    <>
      {/* ── Page Header ── */}
      <div className="cc-page-header">
        <div>
          <div className="cc-page-title">📜 Policy Rules</div>
          <div className="cc-page-sub">
            Configure spend controls — amount limits &amp; category-based rules per program
          </div>
        </div>
      </div>

      {/* ── Program ID Loader ── */}
      <div className="cc-card" style={{ marginBottom: 18 }}>
        <div className="cc-card-body">
          <form onSubmit={loadRules} style={{ display: 'flex', gap: 10, alignItems: 'flex-end' }}>
            <div>
              <label className="cc-label">Program ID</label>
              <input
                className="cc-input"
                type="number"
                value={programId}
                onChange={(e) => setProgramId(e.target.value)}
                required
                style={{ width: 200 }}
                placeholder="Enter program ID"
              />
            </div>
            <button type="submit" className="cc-btn cc-btn-primary" disabled={loading}>
              {loading ? 'Loading…' : 'Load Rules'}
            </button>
          </form>
        </div>
      </div>

      {/* ── Quick Add Presets ── */}
      {programId && (
        <div className="cc-card" style={{ marginBottom: 18 }}>
          <div className="cc-card-body">
            <div style={{ fontWeight: 600, marginBottom: 10 }}>Quick Add — Common Rules</div>
            <div style={{ display: 'flex', gap: 8, flexWrap: 'wrap' }}>
              {QUICK_PRESETS.map((p) => (
                <button
                  key={p.label}
                  className="cc-btn cc-btn-outline"
                  onClick={() => openModal(p.form)}
                >
                  {p.label}
                </button>
              ))}
            </div>
          </div>
        </div>
      )}

      {/* ── Rules Table ── */}
      {rules !== null && (
        <>
          <div className="cc-page-header" style={{ marginBottom: 12 }}>
            <div>
              <div className="cc-page-title" style={{ fontSize: '1rem' }}>
                Rules for Program #{programId}
                <span style={{ fontWeight: 400, color: '#6b7280', marginLeft: 8 }}>
                  ({rules.length} total)
                </span>
              </div>
            </div>
            <button className="cc-btn cc-btn-primary" onClick={() => openModal()}>
              + Add Rule
            </button>
          </div>

          <div className="cc-card">
            <div className="cc-card-body">
              {!rules.length ? (
                <div className="cc-empty">
                  <div className="cc-empty-icon">📜</div>
                  <p>No rules configured for this program.</p>
                </div>
              ) : (
                <div className="cc-table-wrap">
                  <table className="cc-table">
                    <thead>
                      <tr>
                        <th>#</th>
                        <th>Name</th>
                        <th>Expression</th>
                        <th>Severity</th>
                        <th>Status</th>
                      </tr>
                    </thead>
                    <tbody>
                      {rules.map((r, i) => (
                        <tr key={r.ruleId}>
                          <td>#{i + 1}</td>
                          <td><strong>{r.ruleName}</strong></td>
                          <td>
                            <code style={{
                              fontSize: '0.82rem',
                              background: '#f3f4f6',
                              padding: '2px 8px',
                              borderRadius: 4,
                            }}>
                              {r.ruleExpression}
                            </code>
                          </td>
                          <td>
                            <span className={`cc-badge ${r.severity?.toLowerCase()}`}>
                              {r.severity}
                            </span>
                          </td>
                          <td>
                            <span className={`cc-badge ${r.status?.toLowerCase()}`}>
                              {r.status}
                            </span>
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}
            </div>
          </div>
        </>
      )}

      {/* ── Add Rule Modal ── */}
      {modal && (
        <div
          className="cc-modal-overlay"
          onClick={(e) => e.target === e.currentTarget && setModal(false)}
        >
          <div className="cc-modal">
            <div className="cc-modal-header">
              <span className="cc-modal-title">Add Policy Rule</span>
              <button
                className="cc-btn cc-btn-outline cc-btn-sm"
                onClick={() => setModal(false)}
              >
                ✕
              </button>
            </div>

            <form onSubmit={submit}>
              <div className="cc-modal-body" style={{ display: 'flex', flexDirection: 'column', gap: 16 }}>
                {error && (
                  <div className="cc-alert cc-alert-error" style={{ marginBottom: 4 }}>
                    {error}
                  </div>
                )}

                {/* Rule Name */}
                <div className="cc-form-group">
                  <label className="cc-label">Rule Name *</label>
                  <input
                    className="cc-input"
                    value={form.ruleName}
                    onChange={f('ruleName')}
                    required
                    placeholder="e.g. Meal Overspend"
                  />
                </div>

                {/* Scope Toggle */}
                <div className="cc-form-group">
                  <label className="cc-label">Rule Applies To</label>
                  <div style={{
                    display: 'flex',
                    borderRadius: 6,
                    overflow: 'hidden',
                    border: '1px solid #d1d5db',
                    width: 'fit-content',
                  }}>
                    {['all', 'category'].map((s) => (
                      <button
                        key={s}
                        type="button"
                        onClick={() => set('scope', s)}
                        style={{
                          padding: '6px 18px',
                          border: 'none',
                          cursor: 'pointer',
                          background: form.scope === s ? '#1e3a5f' : '#fff',
                          color: form.scope === s ? '#fff' : '#374151',
                          fontWeight: form.scope === s ? 600 : 400,
                          transition: 'all 0.15s',
                        }}
                      >
                        {s === 'all' ? 'All Transactions' : 'Specific Category'}
                      </button>
                    ))}
                  </div>
                </div>

                {/* Category Picker */}
                {form.scope === 'category' && (
                  <div className="cc-form-group">
                    <label className="cc-label">Expense Category *</label>
                    <select
                      className="cc-select"
                      value={form.category}
                      onChange={f('category')}
                      required
                    >
                      <option value="">Select category…</option>
                      {CATEGORIES.map((c) => (
                        <option key={c} value={c}>{c}</option>
                      ))}
                    </select>
                    {form.category && (
                      <div style={{ fontSize: '0.78rem', color: '#6b7280', marginTop: 4 }}>
                        Rule triggers only for {form.category} expense lines
                      </div>
                    )}
                  </div>
                )}

                {/* Amount Condition */}
                <div className="cc-form-group">
                  <label className="cc-label">Amount Condition *</label>
                  <input
                    className="cc-input"
                    value={form.amountExpr}
                    onChange={f('amountExpr')}
                    required
                    placeholder="e.g. amount > 2000"
                  />
                  {preview && (
                    <div style={{
                      fontSize: '0.78rem',
                      color: '#2563eb',
                      marginTop: 4,
                      fontFamily: 'monospace',
                    }}>
                      Preview: {preview}
                    </div>
                  )}
                </div>

                {/* Severity Cards */}
                <div className="cc-form-group">
                  <label className="cc-label">Severity</label>
                  <div style={{ display: 'flex', gap: 10 }}>
                    {SEVERITIES.map((s) => (
                      <button
                        key={s.value}
                        type="button"
                        onClick={() => set('severity', s.value)}
                        style={{
                          flex: 1,
                          padding: '10px 0',
                          borderRadius: 8,
                          cursor: 'pointer',
                          border: form.severity === s.value
                            ? '2px solid #ca8a04'
                            : '2px solid #e5e7eb',
                          background: form.severity === s.value ? '#fefce8' : '#fff',
                          fontWeight: 600,
                          transition: 'all 0.15s',
                        }}
                      >
                        {s.label}
                        <div style={{
                          fontWeight: 400,
                          fontSize: '0.75rem',
                          color: '#6b7280',
                          marginTop: 2,
                        }}>
                          {s.sub}
                        </div>
                      </button>
                    ))}
                  </div>
                </div>
              </div>

              <div className="cc-modal-footer">
                <button
                  type="button"
                  className="cc-btn cc-btn-outline"
                  onClick={() => setModal(false)}
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="cc-btn cc-btn-primary"
                  disabled={saving}
                >
                  {saving ? 'Saving…' : 'Add Rule'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </>
  );
}
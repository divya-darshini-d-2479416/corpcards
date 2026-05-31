import React, { useState, useEffect } from 'react';
import { statementsApi } from '../../api';
const EXPORT_TYPES=['ERP','GL','Tax'];
export default function ExportsPage() {
  const [exports,setExports]=useState(null); const [loading,setLoading]=useState(true);
  const [modal,setModal]=useState(false); const [saving,setSaving]=useState(false); const [error,setError]=useState('');
  const [form,setForm]=useState({reportId:'',exportType:'ERP'});
  const load=()=>{setLoading(true);statementsApi.getExports().then(r=>setExports(r.data.data?.content||[])).finally(()=>setLoading(false));};
  useEffect(()=>{load();},[]);
  const submit=async(e)=>{e.preventDefault();setSaving(true);setError('');
    try{await statementsApi.createExp(form.reportId,form.exportType);setModal(false);setForm({reportId:'',exportType:'ERP'});load();}
    catch(err){setError(err.response?.data?.message??'Failed');}finally{setSaving(false);}};
  const f=k=>e=>setForm(p=>({...p,[k]:e.target.value}));
  return(<>
    <div className="cc-page-header"><div><div className="cc-page-title">📤 Exports</div><div className="cc-page-sub">ERP/GL/Tax export references</div></div>
      <button className="cc-btn cc-btn-primary" onClick={()=>setModal(true)}>➕ Create Export</button></div>
    <div className="cc-card"><div className="cc-card-body">
      {loading?<div className="cc-spinner-center"><div className="cc-spinner"/></div>
      :!exports?.length?<div className="cc-empty"><div className="cc-empty-icon">📤</div><p>No exports yet. Create one from an approved expense report.</p></div>
      :<div className="cc-table-wrap"><table className="cc-table">
        <thead><tr><th>Export ID</th><th>Report ID</th><th>Type</th><th>Export Date</th><th>Status</th></tr></thead>
        <tbody>{exports.map(e=><tr key={e.exportId}><td>#{e.exportId}</td><td>#{e.reportId}</td>
          <td><span className="cc-chip">{e.exportType}</span></td>
          <td style={{fontSize:'0.8rem',color:'#6b7280'}}>{e.exportDate?.slice(0,10)}</td>
          <td><span className={`cc-badge ${e.status?.toLowerCase()}`}>{e.status}</span></td>
        </tr>)}</tbody></table></div>}
    </div></div>
    {modal&&<div className="cc-modal-overlay" onClick={e=>e.target===e.currentTarget&&setModal(false)}><div className="cc-modal">
      <div className="cc-modal-header"><span className="cc-modal-title">Create Export</span>
        <button className="cc-btn cc-btn-outline cc-btn-sm" onClick={()=>setModal(false)}>✕</button></div>
      <form onSubmit={submit}><div className="cc-modal-body">
        {error&&<div className="cc-alert cc-alert-error" style={{marginBottom:12}}>{error}</div>}
        <div className="cc-form-group"><label className="cc-label">Report ID *</label>
          <input className="cc-input" type="number" value={form.reportId} onChange={f('reportId')} required placeholder="Approved expense report ID"/></div>
        <div className="cc-form-group"><label className="cc-label">Export Type</label>
          <select className="cc-select" value={form.exportType} onChange={f('exportType')}>
            {EXPORT_TYPES.map(t=><option key={t}>{t}</option>)}</select></div>
      </div><div className="cc-modal-footer">
        <button type="button" className="cc-btn cc-btn-outline" onClick={()=>setModal(false)}>Cancel</button>
        <button type="submit" className="cc-btn cc-btn-primary" disabled={saving}>{saving?'Creating…':'Create Export'}</button>
      </div></form></div></div>}
  </>);}

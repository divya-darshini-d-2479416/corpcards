import React, { useState, useEffect } from 'react';
import { orgsApi } from '../../api';
const PRODUCT_TYPES=['CORPORATE','PCARD','T_AND_E','VIRTUAL'];
const CURRENCIES=['USD','EUR','GBP','INR'];
export default function ProgramsPage() {
  const [orgs,setOrgs]=useState([]); const [programs,setPrograms]=useState([]); const [loading,setLoading]=useState(true);
  const [modal,setModal]=useState(false); const [saving,setSaving]=useState(false); const [error,setError]=useState('');
  const [form,setForm]=useState({orgId:'',programName:'',productType:'CORPORATE',currency:'USD'});
  const load=async()=>{setLoading(true);
    try{const r=await orgsApi.getAll();const allOrgs=r.data.data||[];setOrgs(allOrgs);
      let all=[];for(const o of allOrgs){try{const pr=await orgsApi.getPrograms(o.orgId);
        all=[...all,...(pr.data.data||[]).map(p=>({...p,orgName:o.legalName}))];}catch{}}setPrograms(all);}
    finally{setLoading(false);}};
  useEffect(()=>{load();},[]);
  const submit=async(e)=>{e.preventDefault();setSaving(true);setError('');
    try{await orgsApi.createProgram(form.orgId,{programName:form.programName,productType:form.productType,currency:form.currency});
      setModal(false);setForm({orgId:'',programName:'',productType:'CORPORATE',currency:'USD'});load();}
    catch(err){setError(err.response?.data?.message??'Failed');}finally{setSaving(false);}};
  const f=k=>e=>setForm(p=>({...p,[k]:e.target.value}));
  return(<>
    <div className="cc-page-header"><div><div className="cc-page-title">🗂️ Programs</div><div className="cc-page-sub">Manage card programs</div></div>
      <button className="cc-btn cc-btn-primary" onClick={()=>setModal(true)}>➕ New Program</button></div>
    <div className="cc-card"><div className="cc-card-body">
      {loading?<div className="cc-spinner-center"><div className="cc-spinner"/></div>
      :!programs.length?<div className="cc-empty"><div className="cc-empty-icon">🗂️</div><p>No programs yet. Create an organization first then add programs.</p></div>
      :<div className="cc-table-wrap"><table className="cc-table">
        <thead><tr><th>ID</th><th>Program Name</th><th>Organization</th><th>Product Type</th><th>Currency</th><th>Status</th></tr></thead>
        <tbody>{programs.map(p=><tr key={p.programId}><td><strong>#{p.programId}</strong></td><td>{p.programName}</td>
          <td>{p.orgName}</td><td><span className="cc-chip">{p.productType}</span></td><td>{p.currency}</td>
          <td><span className={`cc-badge ${p.status?.toLowerCase()}`}>{p.status}</span></td></tr>)}
        </tbody></table></div>}
    </div></div>
    {modal&&<div className="cc-modal-overlay" onClick={e=>e.target===e.currentTarget&&setModal(false)}><div className="cc-modal">
      <div className="cc-modal-header"><span className="cc-modal-title">New Program</span>
        <button className="cc-btn cc-btn-outline cc-btn-sm" onClick={()=>setModal(false)}>✕</button></div>
      <form onSubmit={submit}><div className="cc-modal-body">
        {error&&<div className="cc-alert cc-alert-error" style={{marginBottom:12}}>{error}</div>}
        <div className="cc-form-group"><label className="cc-label">Organization *</label>
          <select className="cc-select" value={form.orgId} onChange={f('orgId')} required>
            <option value="">Select Organization</option>
            {orgs.map(o=><option key={o.orgId} value={o.orgId}>{o.legalName} (#{o.orgId})</option>)}
          </select></div>
        <div className="cc-form-group"><label className="cc-label">Program Name *</label>
          <input className="cc-input" value={form.programName} onChange={f('programName')} required placeholder="e.g. Travel Program"/></div>
        <div className="cc-form-group"><label className="cc-label">Product Type</label>
          <select className="cc-select" value={form.productType} onChange={f('productType')}>
            {PRODUCT_TYPES.map(t=><option key={t}>{t}</option>)}</select></div>
        <div className="cc-form-group"><label className="cc-label">Currency</label>
          <select className="cc-select" value={form.currency} onChange={f('currency')}>
            {CURRENCIES.map(c=><option key={c}>{c}</option>)}</select></div>
      </div><div className="cc-modal-footer">
        <button type="button" className="cc-btn cc-btn-outline" onClick={()=>setModal(false)}>Cancel</button>
        <button type="submit" className="cc-btn cc-btn-primary" disabled={saving}>{saving?'Creating…':'Create Program'}</button>
      </div></form></div></div>}
  </>);}

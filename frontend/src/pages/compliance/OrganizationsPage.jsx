import React, { useState, useEffect } from 'react';
import { orgsApi, usersApi } from '../../api';

export default function OrganizationsPage() {
  const [orgs, setOrgs] = useState([]);
  const [loading, setLoading] = useState(true);
  const [tab, setTab] = useState('orgs');
  const [modal, setModal] = useState(false);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');
  const [form, setForm] = useState({ legalName: '', taxId: '', addressJson: '' });

  const [users, setUsers] = useState([]);
  const [programs, setPrograms] = useState([]);
  const [assignForm, setAssignForm] = useState({ userId: '', orgId: '', programId: '', role: 'EMPLOYEE' });
  const [assignSaving, setAssignSaving] = useState(false);
  const [assignError, setAssignError] = useState('');
  const [assignSuccess, setAssignSuccess] = useState('');

  const load = () => {
    setLoading(true);
    orgsApi.getAll().then(r => setOrgs(r.data.data || [])).finally(() => setLoading(false));
  };

  const loadUsers = async () => {
    try { const r = await usersApi.getAll(); setUsers(r.data.data?.content || []); } catch {}
  };

  const loadPrograms = async (orgId) => {
    if (!orgId) return;
    try { const r = await orgsApi.getPrograms(orgId); setPrograms(r.data.data || []); } catch {}
  };

  useEffect(() => { load(); loadUsers(); }, []);

  const handleOrgChange = (e) => {
    const orgId = e.target.value;
    setAssignForm(p => ({ ...p, orgId, programId: '' }));
    setPrograms([]);
    loadPrograms(orgId);
  };

  const submitOrg = async (e) => {
    e.preventDefault(); setSaving(true); setError('');
    try {
      await orgsApi.create(form);
      setModal(false);
      setForm({ legalName: '', taxId: '', addressJson: '' });
      load();
    } catch (err) { setError(err.response?.data?.message ?? 'Failed'); }
    finally { setSaving(false); }
  };

  const submitAssign = async (e) => {
    e.preventDefault(); setAssignSaving(true); setAssignError(''); setAssignSuccess('');
    try {
      await orgsApi.assignRole({
        userId: +assignForm.userId,
        orgId: +assignForm.orgId,
        programId: assignForm.programId ? +assignForm.programId : null,
        role: assignForm.role
      });
      setAssignSuccess('User assigned successfully! They can now request cards.');
      setAssignForm({ userId: '', orgId: '', programId: '', role: 'EMPLOYEE' });
      setPrograms([]);
    } catch (err) { setAssignError(err.response?.data?.message ?? 'Failed to assign'); }
    finally { setAssignSaving(false); }
  };

  const f = k => e => setForm(p => ({ ...p, [k]: e.target.value }));
  const af = k => e => setAssignForm(p => ({ ...p, [k]: e.target.value }));

  return (<>
    <div className="cc-page-header">
      <div><div className="cc-page-title">🏢 Organizations</div><div className="cc-page-sub">Manage organizations and assign users</div></div>
      <button className="cc-btn cc-btn-primary" onClick={() => setModal(true)}>➕ New Organization</button>
    </div>

    <div style={{ display: 'flex', gap: 8, marginBottom: 18 }}>
      <button className={`cc-btn ${tab === 'orgs' ? 'cc-btn-primary' : 'cc-btn-outline'}`} onClick={() => setTab('orgs')}>🏢 Organizations</button>
      <button className={`cc-btn ${tab === 'assign' ? 'cc-btn-primary' : 'cc-btn-outline'}`} onClick={() => setTab('assign')}>👤 Assign User to Org</button>
    </div>

    {tab === 'orgs' && (
      <div className="cc-card"><div className="cc-card-body">
        {loading ? <div className="cc-spinner-center"><div className="cc-spinner" /></div>
          : !orgs.length ? <div className="cc-empty"><div className="cc-empty-icon">🏢</div><p>No organizations yet.</p></div>
          : <div className="cc-table-wrap"><table className="cc-table">
              <thead><tr><th>ID</th><th>Legal Name</th><th>Tax ID</th><th>Address</th><th>Status</th></tr></thead>
              <tbody>{orgs.map(o => <tr key={o.orgId}>
                <td><strong>#{o.orgId}</strong></td>
                <td>{o.legalName}</td>
                <td>{o.taxId ?? '—'}</td>
                <td style={{ color: '#6b7280', fontSize: '0.85rem' }}>{o.addressJson ?? '—'}</td>
                <td><span className={`cc-badge ${o.status?.toLowerCase()}`}>{o.status}</span></td>
              </tr>)}</tbody>
            </table></div>}
      </div></div>
    )}

    {tab === 'assign' && (
      <div className="cc-card">
        <div className="cc-card-header"><span className="cc-card-title">👤 Assign User to Organization & Program</span></div>
        <div className="cc-card-body">
          <p style={{ fontSize: '0.88rem', color: '#6b7280', marginBottom: 16 }}>
            Assign an employee to an organization and program so they can request cards automatically.
          </p>

          {assignError && <div className="cc-alert cc-alert-error" style={{ marginBottom: 14 }}>{assignError}</div>}
          {assignSuccess && <div className="cc-alert cc-alert-success" style={{ marginBottom: 14 }}>✅ {assignSuccess}</div>}

          <form onSubmit={submitAssign}>
            <div className="cc-form-group"><label className="cc-label">Select Employee *</label>
              <select className="cc-select" value={assignForm.userId} onChange={af('userId')} required>
                <option value="">Select User</option>
                {users.map(u => <option key={u.userId} value={u.userId}>{u.name} — {u.email} ({u.role})</option>)}
              </select></div>

            <div className="cc-form-group"><label className="cc-label">Select Organization *</label>
              <select className="cc-select" value={assignForm.orgId} onChange={handleOrgChange} required>
                <option value="">Select Organization</option>
                {orgs.map(o => <option key={o.orgId} value={o.orgId}>{o.legalName}</option>)}
              </select></div>

            <div className="cc-form-group"><label className="cc-label">Select Program *</label>
              <select className="cc-select" value={assignForm.programId} onChange={af('programId')} required disabled={!assignForm.orgId}>
                <option value="">Select Program</option>
                {programs.map(p => <option key={p.programId} value={p.programId}>{p.programName}</option>)}
              </select>
              {!assignForm.orgId && <small style={{ color: '#9ca3af' }}>Select an organization first</small>}
            </div>

            <div className="cc-form-group"><label className="cc-label">Role</label>
              <select className="cc-select" value={assignForm.role} onChange={af('role')}>
                <option value="EMPLOYEE">EMPLOYEE</option>
                <option value="APPROVER">APPROVER</option>
                <option value="CORP_ADMIN">CORP_ADMIN</option>
                <option value="FINANCE">FINANCE</option>
              </select></div>

            <button type="submit" className="cc-btn cc-btn-primary" disabled={assignSaving}>
              {assignSaving ? 'Assigning…' : '👤 Assign User'}
            </button>
          </form>
        </div>
      </div>
    )}

    {modal && <div className="cc-modal-overlay" onClick={e => e.target === e.currentTarget && setModal(false)}>
      <div className="cc-modal">
        <div className="cc-modal-header"><span className="cc-modal-title">New Organization</span>
          <button className="cc-btn cc-btn-outline cc-btn-sm" onClick={() => setModal(false)}>✕</button></div>
        <form onSubmit={submitOrg}><div className="cc-modal-body">
          {error && <div className="cc-alert cc-alert-error" style={{ marginBottom: 12 }}>{error}</div>}
          <div className="cc-form-group"><label className="cc-label">Legal Name *</label>
            <input className="cc-input" value={form.legalName} onChange={f('legalName')} required placeholder="e.g. CorpCards Company" /></div>
          <div className="cc-form-group"><label className="cc-label">Tax ID</label>
            <input className="cc-input" value={form.taxId} onChange={f('taxId')} placeholder="e.g. TAX001" /></div>
          <div className="cc-form-group"><label className="cc-label">Address</label>
            <input className="cc-input" value={form.addressJson} onChange={f('addressJson')} placeholder="e.g. Chennai, India" /></div>
        </div>
        <div className="cc-modal-footer">
          <button type="button" className="cc-btn cc-btn-outline" onClick={() => setModal(false)}>Cancel</button>
          <button type="submit" className="cc-btn cc-btn-primary" disabled={saving}>{saving ? 'Creating…' : 'Create Organization'}</button>
        </div></form>
      </div></div>}
  </>);
}
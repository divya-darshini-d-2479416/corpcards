import React, { useState } from 'react';
import { authApi } from '../../api';
import { useAuth } from '../../context/AuthContext';
import { Navigate } from 'react-router-dom';

const ROLES = ['EMPLOYEE','MANAGER','CORP_ADMIN','ISSUER_OPS','FINANCE','COMPLIANCE','ADMIN'];

export default function RegisterPage() {
  const { hasRole } = useAuth();
  const [form, setForm] = useState({ name: '', email: '', password: '', phone: '', role: 'EMPLOYEE' });
  const [error, setError]     = useState('');
  const [success, setSuccess] = useState('');
  const [loading, setLoading] = useState(false);

  if (!hasRole('ADMIN', 'CORP_ADMIN')) {
    return <Navigate to="/dashboard" replace />;
  }

  const handleSubmit = async (e) => {
    e.preventDefault(); setError(''); setSuccess(''); setLoading(true);
    try {
      await authApi.register(form);
      setSuccess(`User "${form.name}" (${form.role}) created successfully.`);
      setForm({ name: '', email: '', password: '', phone: '', role: 'EMPLOYEE' });
    } catch (err) {
      setError(err.response?.data?.message ?? 'Failed to create user.');
    } finally { setLoading(false); }
  };

  const f = (k) => (e) => setForm(p => ({ ...p, [k]: e.target.value }));

  return (<>
    <div className="cc-page-header">
      <div>
        <div className="cc-page-title">👤 Create User</div>
        <div className="cc-page-sub">Add a new employee or administrator account</div>
      </div>
    </div>

    <div className="cc-card" style={{ maxWidth: 520 }}>
      <div className="cc-card-header"><span className="cc-card-title">New User Account</span></div>
      <div className="cc-card-body">
        {error   && <div className="cc-alert cc-alert-error"   style={{ marginBottom: 16 }}>⚠️ {error}</div>}
        {success && <div className="cc-alert cc-alert-success" style={{ marginBottom: 16 }}>✅ {success}</div>}

        <form onSubmit={handleSubmit}>
          <div className="cc-form-group">
            <label className="cc-label">Full Name *</label>
            <input className="cc-input" placeholder="John Smith" value={form.name} onChange={f('name')} required />
          </div>
          <div className="cc-form-group">
            <label className="cc-label">Email *</label>
            <input className="cc-input" type="email" placeholder="john@company.com" value={form.email} onChange={f('email')} required />
          </div>
          <div className="cc-form-group">
            <label className="cc-label">Password *</label>
            <input className="cc-input" type="password" placeholder="Min 6 characters" value={form.password} onChange={f('password')} required minLength={6} />
          </div>
          <div className="cc-form-group">
            <label className="cc-label">Phone (optional)</label>
            <input className="cc-input" placeholder="555-0100" value={form.phone} onChange={f('phone')} />
          </div>
          <div className="cc-form-group">
            <label className="cc-label">Role *</label>
            <select className="cc-select" value={form.role} onChange={f('role')}>
              {ROLES.map(r => <option key={r} value={r}>{r.replace(/_/g, ' ')}</option>)}
            </select>
          </div>
          <button type="submit" className="cc-btn cc-btn-primary" style={{ marginTop: 8 }} disabled={loading}>
            {loading ? 'Creating…' : '➕ Create User'}
          </button>
        </form>
      </div>
    </div>
  </>);
}

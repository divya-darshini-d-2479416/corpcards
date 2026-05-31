import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';

export default function LoginPage() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const [form, setForm]   = useState({ email: '', password: '' });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError(''); setLoading(true);
    try {
      await login(form.email, form.password);
      navigate('/dashboard');
    } catch (err) {
      setError(err.response?.data?.message ?? 'Login failed. Check your credentials.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="cc-login-wrap">
      <div className="cc-login-card">
        <div className="cc-login-logo">
          <div style={{ width: 56, height: 56, borderRadius: 14, background: 'linear-gradient(135deg,#1a56db,#1140a6)', display: 'flex', alignItems: 'center', justifyContent: 'center', margin: '0 auto 14px', fontSize: '1.6rem', fontWeight: 800, color: '#fff' }}>CC</div>
          <div className="cc-login-title">CorpCards</div>
          <div className="cc-login-sub">Corporate Card Management Platform</div>
        </div>

        {error && (
          <div className="cc-alert cc-alert-error" style={{ marginBottom: 18 }}>
            <span>⚠️</span> {error}
          </div>
        )}

        <form onSubmit={handleSubmit}>
          <div className="cc-form-group">
            <label className="cc-label">Email address</label>
            <input
              className="cc-input"
              type="email"
              placeholder="you@company.com"
              value={form.email}
              onChange={e => setForm(p => ({ ...p, email: e.target.value }))}
              required
              autoFocus
            />
          </div>
          <div className="cc-form-group">
            <label className="cc-label">Password</label>
            <input
              className="cc-input"
              type="password"
              placeholder="••••••••"
              value={form.password}
              onChange={e => setForm(p => ({ ...p, password: e.target.value }))}
              required
            />
          </div>
          <button
            type="submit"
            className="cc-btn cc-btn-primary"
            style={{ width: '100%', justifyContent: 'center', marginTop: 8, padding: '11px' }}
            disabled={loading}
          >
            {loading ? <><span className="cc-spinner" style={{ width: 16, height: 16, borderWidth: 2, borderTopColor: '#fff' }} /> Signing in…</> : 'Sign In'}
          </button>
        </form>

        <div style={{ textAlign: 'center', marginTop: 20, fontSize: '0.82rem', color: '#6b7280' }}>
          Contact your administrator to get your login credentials.
        </div>

        <div style={{ marginTop: 24, padding: '12px', background: '#f9fafb', borderRadius: 8, border: '1px solid #e5e7eb' }}>
          <p style={{ fontSize: '0.75rem', color: '#6b7280', fontWeight: 600, marginBottom: 6 }}>Demo Credentials</p>
          <p style={{ fontSize: '0.73rem', color: '#374151', fontFamily: 'monospace' }}>admin@corpcards.com / Admin@123</p>
          <p style={{ fontSize: '0.73rem', color: '#374151', fontFamily: 'monospace' }}>employee@corpcards.com / Pass@123</p>
        </div>
      </div>
    </div>
  );
}

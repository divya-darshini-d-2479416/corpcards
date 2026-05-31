import React, { useState } from 'react';
import { analyticsApi } from '../../api';
import {
  BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, Legend,
  PieChart, Pie, Cell, LineChart, Line, ResponsiveContainer
} from 'recharts';

const COLORS = ['#2563EB', '#10B981', '#F59E0B', '#EF4444', '#8B5CF6', '#06B6D4'];

function parseMetrics(metricsStr) {
  try {
    return typeof metricsStr === 'string' ? JSON.parse(metricsStr) : metricsStr;
  } catch { return null; }
}

export default function AnalyticsPage() {
  const [form, setForm] = useState({ orgId: '1', programId: '1', periodLabel: 'Q1-2026' });
  const [reports, setReports] = useState(null);
  const [loading, setLoading] = useState(false);
  const [selectedReport, setSelectedReport] = useState(null);

  const generate = async (e) => {
    e.preventDefault(); setLoading(true);
    try {
      await analyticsApi.generate(form.programId, form.orgId, form.periodLabel);
      const r = await analyticsApi.getByOrg(form.orgId);
      const rpts = r.data.data?.content || [];
      setReports(rpts);
      if (rpts.length > 0) setSelectedReport(rpts[0]);
    } catch (err) { alert(err.response?.data?.message ?? 'Failed'); }
    finally { setLoading(false); }
  };

  const f = k => e => setForm(p => ({ ...p, [k]: e.target.value }));

  const metrics = selectedReport ? parseMetrics(selectedReport.metrics) : null;

  // Build chart data from metrics
  const topMCCs = metrics?.topMCCs?.slice(0, 6).map(m => ({
    name: m.mcc || 'Unknown',
    amount: parseFloat(m.totalAmount || 0),
    count: parseInt(m.count || 0)
  })) || [];

  const spendData = metrics?.totalAmount ? [
    { name: 'Total Spend', value: parseFloat(metrics.totalAmount || 0) },
    { name: 'Available', value: parseFloat(metrics.availableLimit || 0) },
  ] : [];

  const kpis = [
    { label: 'Total Transactions', value: metrics?.totalTransactions ?? '—', icon: '💳', color: 'blue' },
    { label: 'Total Spend', value: metrics?.totalAmount ? `₹${parseFloat(metrics.totalAmount).toLocaleString()}` : '—', icon: '💰', color: 'green' },
    { label: 'Avg Transaction', value: metrics?.avgAmount ? `₹${parseFloat(metrics.avgAmount).toLocaleString()}` : '—', icon: '📊', color: 'amber' },
    { label: 'Policy Breaches', value: metrics?.breachCount ?? '—', icon: '⚠️', color: 'red' },
    { label: 'Utilization %', value: metrics?.utilizationRate ? `${parseFloat(metrics.utilizationRate).toFixed(1)}%` : '—', icon: '📈', color: 'purple' },
    { label: 'Approval TAT', value: metrics?.avgApprovalDays ? `${metrics.avgApprovalDays} days` : '—', icon: '⏱️', color: 'blue' },
  ];

  return (<>
    <div className="cc-page-header">
      <div>
        <div className="cc-page-title">📈 Analytics & KPIs</div>
        <div className="cc-page-sub">Spend analytics, utilization, breach rates, approval TAT</div>
      </div>
    </div>

    {/* Generate Form */}
    <div className="cc-card" style={{ marginBottom: 20 }}>
      <div className="cc-card-header"><span className="cc-card-title">Generate KPI Report</span></div>
      <div className="cc-card-body">
        <form onSubmit={generate} style={{ display: 'flex', gap: 12, flexWrap: 'wrap', alignItems: 'flex-end' }}>
          <div className="cc-form-group" style={{ marginBottom: 0 }}>
            <label className="cc-label">Org ID *</label>
            <input className="cc-input" type="number" value={form.orgId} onChange={f('orgId')} required style={{ width: 120 }} />
          </div>
          <div className="cc-form-group" style={{ marginBottom: 0 }}>
            <label className="cc-label">Program ID *</label>
            <input className="cc-input" type="number" value={form.programId} onChange={f('programId')} required style={{ width: 120 }} />
          </div>
          <div className="cc-form-group" style={{ marginBottom: 0 }}>
            <label className="cc-label">Period Label</label>
            <input className="cc-input" value={form.periodLabel} onChange={f('periodLabel')} style={{ width: 140 }} placeholder="e.g. Q1-2026" />
          </div>
          <button type="submit" className="cc-btn cc-btn-primary" disabled={loading}>
            {loading ? 'Generating…' : '📈 Generate Report'}
          </button>
        </form>
      </div>
    </div>

    {reports !== null && (<>
      {/* Report selector */}
      {reports.length > 0 && (
        <div style={{ display: 'flex', gap: 8, marginBottom: 16, flexWrap: 'wrap' }}>
          {reports.slice(0, 5).map(r => (
            <button key={r.reportId}
              className={`cc-btn ${selectedReport?.reportId === r.reportId ? 'cc-btn-primary' : 'cc-btn-outline'}`}
              onClick={() => setSelectedReport(r)}>
              #{r.reportId} — {r.periodLabel}
            </button>
          ))}
        </div>
      )}

      {!reports.length
        ? <div className="cc-empty"><div className="cc-empty-icon">📈</div><p>No reports yet.</p></div>
        : (<>
          {/* KPI Cards */}
          <div className="cc-stat-grid" style={{ marginBottom: 20 }}>
            {kpis.map(k => (
              <div key={k.label} className="cc-stat">
                <div className={`cc-stat-icon ${k.color}`}>{k.icon}</div>
                <div>
                  <div className="cc-stat-label">{k.label}</div>
                  <div className="cc-stat-value" style={{ fontSize: '1.2rem' }}>{k.value}</div>
                </div>
              </div>
            ))}
          </div>

          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 20, marginBottom: 20 }}>
            {/* Spend by MCC - Bar Chart */}
            <div className="cc-card">
              <div className="cc-card-header"><span className="cc-card-title">💳 Spend by MCC Category</span></div>
              <div className="cc-card-body">
                {topMCCs.length > 0 ? (
                  <ResponsiveContainer width="100%" height={240}>
                    <BarChart data={topMCCs} margin={{ top: 5, right: 10, left: 0, bottom: 5 }}>
                      <CartesianGrid strokeDasharray="3 3" stroke="#f0f0f0" />
                      <XAxis dataKey="name" tick={{ fontSize: 11 }} />
                      <YAxis tick={{ fontSize: 11 }} />
                      <Tooltip formatter={(v) => `₹${parseFloat(v).toLocaleString()}`} />
                      <Bar dataKey="amount" name="Amount (₹)" fill="#2563EB" radius={[4,4,0,0]} />
                    </BarChart>
                  </ResponsiveContainer>
                ) : <div className="cc-empty" style={{ padding: 24 }}><p>No MCC data available</p></div>}
              </div>
            </div>

            {/* Spend Distribution - Pie Chart */}
            <div className="cc-card">
              <div className="cc-card-header"><span className="cc-card-title">🥧 Spend Distribution</span></div>
              <div className="cc-card-body" style={{ display: 'flex', justifyContent: 'center' }}>
                {topMCCs.length > 0 ? (
                  <ResponsiveContainer width="100%" height={240}>
                    <PieChart>
                      <Pie data={topMCCs} dataKey="amount" nameKey="name"
                        cx="50%" cy="50%" outerRadius={90}
                        label={({ name, percent }) => `${name} ${(percent * 100).toFixed(0)}%`}
                        labelLine={false}>
                        {topMCCs.map((_, i) => <Cell key={i} fill={COLORS[i % COLORS.length]} />)}
                      </Pie>
                      <Tooltip formatter={(v) => `₹${parseFloat(v).toLocaleString()}`} />
                      <Legend />
                    </PieChart>
                  </ResponsiveContainer>
                ) : <div className="cc-empty" style={{ padding: 24 }}><p>No distribution data</p></div>}
              </div>
            </div>
          </div>

          {/* Transaction Count by MCC - Bar Chart */}
          {topMCCs.length > 0 && (
            <div className="cc-card" style={{ marginBottom: 20 }}>
              <div className="cc-card-header"><span className="cc-card-title">📊 Transaction Count by MCC</span></div>
              <div className="cc-card-body">
                <ResponsiveContainer width="100%" height={200}>
                  <BarChart data={topMCCs} margin={{ top: 5, right: 10, left: 0, bottom: 5 }}>
                    <CartesianGrid strokeDasharray="3 3" stroke="#f0f0f0" />
                    <XAxis dataKey="name" tick={{ fontSize: 11 }} />
                    <YAxis tick={{ fontSize: 11 }} />
                    <Tooltip />
                    <Bar dataKey="count" name="Transactions" fill="#10B981" radius={[4,4,0,0]} />
                  </BarChart>
                </ResponsiveContainer>
              </div>
            </div>
          )}

          {/* Report History Table */}
          <div className="cc-card">
            <div className="cc-card-header"><span className="cc-card-title">📋 Report History</span></div>
            <div className="cc-card-body">
              <div className="cc-table-wrap">
                <table className="cc-table">
                  <thead><tr>
                    <th>ID</th><th>Scope</th><th>Period</th><th>Generated</th><th>Actions</th>
                  </tr></thead>
                  <tbody>{reports.map(r => (
                    <tr key={r.reportId} style={{ background: selectedReport?.reportId === r.reportId ? '#EFF6FF' : '' }}>
                      <td><strong>#{r.reportId}</strong></td>
                      <td>{r.scope}</td>
                      <td><span className="cc-chip">{r.periodLabel}</span></td>
                      <td style={{ fontSize: '0.8rem', color: '#6b7280' }}>{r.generatedDate?.slice(0, 16)}</td>
                      <td>
                        <button className="cc-btn cc-btn-outline cc-btn-sm"
                          onClick={() => setSelectedReport(r)}>
                          📊 View Charts
                        </button>
                      </td>
                    </tr>
                  ))}</tbody>
                </table>
              </div>
            </div>
          </div>
        </>)}
    </>)}
  </>);
}

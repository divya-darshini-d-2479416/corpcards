import React, { useEffect, useState } from 'react';
import { cardsApi, orgsApi, usersApi } from '../../api';
import { useAuth } from '../../context/AuthContext';

export default function CardRequestsPage() {
  const { user } = useAuth();
  const isAdmin = ['ADMIN','CORP_ADMIN','ISSUER_OPS'].includes(user?.role);

  const [data, setData] = useState(null);
  const [page, setPage] = useState(0);
  const [loading, setLoading] = useState(true);
  const [modal, setModal] = useState(false);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');
  const [userRoles, setUserRoles] = useState([]);
  const [programs, setPrograms] = useState([]);
  const [usersMap, setUsersMap] = useState({});
  const [reviewModal, setReviewModal] = useState(null);
  const [reviewForm, setReviewForm] = useState({ decision: 'APPROVED', remarks: '' });
  const [reviewSaving, setReviewSaving] = useState(false);
  const [issueModal, setIssueModal] = useState(null);
  const [issueForm, setIssueForm] = useState({ creditLimit: '' });
  const [issueSaving, setIssueSaving] = useState(false);
  const [form, setForm] = useState({ orgId: '', programId: '', cardType: 'PLASTIC', justification: '', requestedLimit: '' });

  const load = (p = 0) => {
    setLoading(true);
    const req = isAdmin ? cardsApi.getAllRequests(p) : cardsApi.getMyRequests(p);
    req.then(r => setData(r.data.data)).finally(() => setLoading(false));
  };

  const loadUsersMap = async () => {
    if (!isAdmin) return;
    try {
      const r = await usersApi.getAll(0, 100);
      const map = {};
      (r.data.data?.content || []).forEach(u => { map[u.userId] = u.name; });
      setUsersMap(map);
    } catch {}
  };

  const loadUserRoles = async () => {
    if (!user?.userId || isAdmin) return;
    try {
      const r = await orgsApi.getUserRoles(user.userId);
      const roles = r.data.data || [];
      setUserRoles(roles);
      if (roles.length > 0) {
        const first = roles[0];
        setForm(p => ({ ...p, orgId: first.orgId || '', programId: first.programId || '' }));
        if (first.orgId) {
          const pr = await orgsApi.getPrograms(first.orgId);
          setPrograms(pr.data.data || []);
        }
      }
    } catch {}
  };

  useEffect(() => { load(page); }, [page]);
  useEffect(() => { if (user?.userId) { loadUserRoles(); loadUsersMap(); } }, [user]);

  const submit = async (e) => {
    e.preventDefault(); setSaving(true); setError('');
    try {
      await cardsApi.submitRequest({
        orgId: +form.orgId, programId: +form.programId,
        requestedForUserId: user.userId, cardType: form.cardType,
        justification: form.justification, requestedLimit: +form.requestedLimit
      });
      setModal(false);
      setForm(p => ({ ...p, cardType: 'PLASTIC', justification: '', requestedLimit: '' }));
      load(0);
    } catch (err) { setError(err.response?.data?.message ?? 'Failed'); }
    finally { setSaving(false); }
  };

  const review = async (e) => {
    e.preventDefault(); setReviewSaving(true);
    try {
      await cardsApi.reviewRequest(reviewModal.requestId, reviewForm);
      setReviewModal(null); setReviewForm({ decision: 'APPROVED', remarks: '' }); load(page);
    } catch (err) { alert(err.response?.data?.message ?? 'Failed'); }
    finally { setReviewSaving(false); }
  };

  const issueCard = async (e) => {
    e.preventDefault(); setIssueSaving(true);
    try {
      await cardsApi.issueCard({ cardRequestId: issueModal.requestId, creditLimit: +issueForm.creditLimit });
      setIssueModal(null); setIssueForm({ creditLimit: '' }); load(page);
      alert('Card issued! Employee can now activate from My Cards.');
    } catch (err) { alert(err.response?.data?.message ?? 'Failed'); }
    finally { setIssueSaving(false); }
  };

  const f = k => e => setForm(p => ({ ...p, [k]: e.target.value }));
  const rf = k => e => setReviewForm(p => ({ ...p, [k]: e.target.value }));
  const myOrg = userRoles.find(r => r.orgId === +form.orgId);
  const myProgram = programs.find(p => p.programId === +form.programId);

  return (<>
    <div className="cc-page-header">
      <div>
        <div className="cc-page-title">Card Requests</div>
        <div className="cc-page-sub">{isAdmin ? 'All employee card requests' : 'Submit and track your card requests'}</div>
      </div>
      {!isAdmin && <button className="cc-btn cc-btn-primary" onClick={() => setModal(true)}>➕ New Request</button>}
    </div>

    <div className="cc-card"><div className="cc-card-body">
      {loading ? <div className="cc-spinner-center"><div className="cc-spinner" /></div>
        : !data?.content?.length ? <div className="cc-empty"><div className="cc-empty-icon">📋</div><p>No card requests found.</p></div>
        : <div className="cc-table-wrap"><table className="cc-table">
            <thead><tr>
              <th>ID</th>
              {isAdmin && <th>Employee</th>}
              <th>Type</th><th>Limit</th><th>Date</th><th>Status</th>
              {isAdmin && <th>Actions</th>}
            </tr></thead>
            <tbody>{data.content.map(r => <tr key={r.requestId}>
              <td>#{r.requestId}</td>
              {isAdmin && <td><strong>{usersMap[r.requestedForUserId] || `User #${r.requestedForUserId}`}</strong></td>}
              <td>{r.cardType}</td>
              <td>₹{parseFloat(r.requestedLimit || 0).toLocaleString()}</td>
              <td style={{ fontSize: '0.8rem', color: '#6b7280' }}>{r.requestedDate}</td>
              <td><span className={`cc-badge ${r.status?.toLowerCase()}`}>{r.status}</span></td>
              {isAdmin && <td>
                <div style={{ display: 'flex', gap: 6 }}>
                  {r.status === 'SUBMITTED' && (
                    <button className="cc-btn cc-btn-primary cc-btn-sm" onClick={() => setReviewModal(r)}>Review</button>
                  )}
                  {r.status === 'APPROVED' && (
                    <button className="cc-btn cc-btn-success cc-btn-sm" onClick={() => { setIssueModal(r); setIssueForm({ creditLimit: r.requestedLimit }); }}>Issue Card</button>
                  )}
                </div>
              </td>}
            </tr>)}</tbody>
          </table>
          {data.totalPages > 1 && <div className="cc-pagination">
            <button className="cc-page-btn" disabled={page === 0} onClick={() => setPage(p => p-1)}>‹</button>
            <span style={{ fontSize: '0.85rem', color: '#6b7280' }}>Page {page+1}/{data.totalPages}</span>
            <button className="cc-page-btn" disabled={page >= data.totalPages-1} onClick={() => setPage(p => p+1)}>›</button>
          </div>}
        </div>}
    </div></div>

    {/* Employee New Request Modal */}
    {modal && <div className="cc-modal-overlay" onClick={e => e.target === e.currentTarget && setModal(false)}>
      <div className="cc-modal">
        <div className="cc-modal-header">
          <span className="cc-modal-title">New Card Request</span>
          <button className="cc-btn cc-btn-outline cc-btn-sm" onClick={() => setModal(false)}>✕</button>
        </div>
        <form onSubmit={submit}><div className="cc-modal-body">
          {error && <div className="cc-alert cc-alert-error" style={{ marginBottom: 12 }}>{error}</div>}
          {userRoles.length === 0 && (
            <div className="cc-alert cc-alert-error" style={{ marginBottom: 12 }}>
              ⚠️ You are not assigned to any organization. Please contact Admin.
            </div>
          )}
          <div className="cc-form-group"><label className="cc-label">Organization</label>
            <input className="cc-input" value={myOrg?.orgName || (form.orgId ? `Org #${form.orgId}` : 'Not assigned')} disabled style={{ background: '#f9fafb' }} /></div>
          <div className="cc-form-group"><label className="cc-label">Program</label>
            <input className="cc-input" value={myProgram?.programName || (form.programId ? `Program #${form.programId}` : 'Not assigned')} disabled style={{ background: '#f9fafb' }} /></div>
          <div className="cc-form-group"><label className="cc-label">Requesting For</label>
            <input className="cc-input" value={user?.name || user?.email || 'You'} disabled style={{ background: '#f9fafb' }} /></div>
          <div className="cc-form-group"><label className="cc-label">Requested Limit (₹) *</label>
            <input className="cc-input" type="number" value={form.requestedLimit} onChange={f('requestedLimit')} required placeholder="e.g. 50000" /></div>
          <div className="cc-form-group"><label className="cc-label">Card Type</label>
            <select className="cc-select" value={form.cardType} onChange={f('cardType')}>
              <option>PLASTIC</option><option>VIRTUAL</option>
            </select></div>
          <div className="cc-form-group"><label className="cc-label">Justification</label>
            <textarea className="cc-textarea" value={form.justification} onChange={f('justification')} placeholder="e.g. Business travel expenses" /></div>
        </div><div className="cc-modal-footer">
          <button type="button" className="cc-btn cc-btn-outline" onClick={() => setModal(false)}>Cancel</button>
          <button type="submit" className="cc-btn cc-btn-primary" disabled={saving || userRoles.length === 0}>
            {saving ? 'Submitting…' : 'Submit Request'}
          </button>
        </div></form>
      </div></div>}

    {/* Admin Review Modal */}
    {reviewModal && <div className="cc-modal-overlay" onClick={e => e.target === e.currentTarget && setReviewModal(null)}>
      <div className="cc-modal">
        <div className="cc-modal-header">
          <span className="cc-modal-title">Review Request #{reviewModal.requestId}</span>
          <button className="cc-btn cc-btn-outline cc-btn-sm" onClick={() => setReviewModal(null)}>✕</button>
        </div>
        <div className="cc-modal-body">
          <div style={{ background: '#f9fafb', borderRadius: 8, padding: '10px 14px', marginBottom: 14, fontSize: '0.88rem' }}>
            <div><strong>Employee:</strong> {usersMap[reviewModal.requestedForUserId] || `User #${reviewModal.requestedForUserId}`}</div>
            <div><strong>Card Type:</strong> {reviewModal.cardType}</div>
            <div><strong>Requested Limit:</strong> ₹{parseFloat(reviewModal.requestedLimit || 0).toLocaleString()}</div>
            <div><strong>Justification:</strong> {reviewModal.justification || '—'}</div>
          </div>
        </div>
        <form onSubmit={review}><div className="cc-modal-body">
          <div className="cc-form-group"><label className="cc-label">Decision</label>
            <select className="cc-select" value={reviewForm.decision} onChange={rf('decision')}>
              <option value="APPROVED">APPROVED</option>
              <option value="REJECTED">REJECTED</option>
            </select></div>
          <div className="cc-form-group"><label className="cc-label">Remarks</label>
            <textarea className="cc-textarea" value={reviewForm.remarks} onChange={rf('remarks')} placeholder="Add remarks..." /></div>
        </div><div className="cc-modal-footer">
          <button type="button" className="cc-btn cc-btn-outline" onClick={() => setReviewModal(null)}>Cancel</button>
          <button type="submit" className={`cc-btn ${reviewForm.decision === 'APPROVED' ? 'cc-btn-primary' : 'cc-btn-danger'}`} disabled={reviewSaving}>
            {reviewSaving ? 'Saving…' : reviewForm.decision === 'APPROVED' ? '✅ Approve' : '❌ Reject'}
          </button>
        </div></form>
      </div></div>}

    {/* Admin Issue Card Modal */}
    {issueModal && <div className="cc-modal-overlay" onClick={e => e.target === e.currentTarget && setIssueModal(null)}>
      <div className="cc-modal">
        <div className="cc-modal-header">
          <span className="cc-modal-title">Issue Card — {usersMap[issueModal.requestedForUserId] || `User #${issueModal.requestedForUserId}`}</span>
          <button className="cc-btn cc-btn-outline cc-btn-sm" onClick={() => setIssueModal(null)}>✕</button>
        </div>
        <div className="cc-modal-body">
          <div style={{ background: '#f9fafb', borderRadius: 8, padding: '10px 14px', marginBottom: 14, fontSize: '0.88rem' }}>
            <div><strong>Employee:</strong> {usersMap[issueModal.requestedForUserId] || `User #${issueModal.requestedForUserId}`}</div>
            <div><strong>Card Type:</strong> {issueModal.cardType}</div>
            <div><strong>Requested Limit:</strong> ₹{parseFloat(issueModal.requestedLimit || 0).toLocaleString()}</div>
          </div>
        </div>
        <form onSubmit={issueCard}><div className="cc-modal-body">
          <div className="cc-form-group"><label className="cc-label">Credit Limit (₹) *</label>
            <input className="cc-input" type="number" value={issueForm.creditLimit} onChange={e => setIssueForm({ creditLimit: e.target.value })} required placeholder="e.g. 50000" /></div>
        </div><div className="cc-modal-footer">
          <button type="button" className="cc-btn cc-btn-outline" onClick={() => setIssueModal(null)}>Cancel</button>
          <button type="submit" className="cc-btn cc-btn-primary" disabled={issueSaving}>
            {issueSaving ? 'Issuing…' : '💳 Issue Card'}
          </button>
        </div></form>
      </div></div>}
  </>);
}
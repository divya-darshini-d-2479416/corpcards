import React, { useEffect, useState } from 'react';
import { txnApi, cardsApi } from '../../api';
import { useAuth } from '../../context/AuthContext';

export default function TransactionsPage() {

  // =============================================================
  // SECTION 1 — ROLE GUARDS
  // =============================================================

  const { user } = useAuth();
  const canViewAll = ['ADMIN', 'CORP_ADMIN', 'ISSUER_OPS', 'FINANCE', 'MANAGER'].includes(user?.role);
  const canUpload = !['ADMIN', 'CORP_ADMIN', 'ISSUER_OPS', 'FINANCE'].includes(user?.role);


  // =============================================================
  // SECTION 2 — STATE VARIABLES (11 total)
  // =============================================================

  const [myCards, setMyCards] = useState([]);    // employee's card accounts list
  const [cardId, setCardId] = useState('');    // currently selected card ID
  const [data, setData] = useState(null);  // paginated API response { content, totalPages }
  const [loading, setLoading] = useState(false); // true while API call is running
  const [page, setPage] = useState(0);     // current page number (0-indexed)

  const [txnModal, setTxnModal] = useState(false); // true = Add Transaction modal open
  const [txnSaving, setTxnSaving] = useState(false); // true = Add Transaction API call running

  const [receiptModal, setReceiptModal] = useState(null);  // holds full transaction object when Upload modal open
  const [receiptFile, setReceiptFile] = useState(null);  // actual File object selected by user
  const [receiptSaving, setReceiptSaving] = useState(false); // true = receipt upload API call running

  // All 7 form fields for the Add Transaction form in one object
  const [txnForm, setTxnForm] = useState({
    cardAccountId: '', txnDate: new Date().toISOString().slice(0, 10),
    amount: '', currency: 'INR', merchantName: '', merchantCountry: 'IN', mcc: ''
  });


  // =============================================================
  // SECTION 3 — PAGE LOAD
  // =============================================================

  useEffect(() => {
    if (canViewAll) {
      // Admin sees all transactions
      loadAllTxns(0);
    } else {
      // Employee sees their own card transactions
      cardsApi.getMyAccounts().then(r => {
        const cards = r.data.data?.content || [];
        setMyCards(cards);
        if (cards.length > 0) {
          const active = cards.find(c => c.status === 'ACTIVE') || cards[0];
          setCardId(String(active.cardAccountId));
          setTxnForm(p => ({ ...p, cardAccountId: String(active.cardAccountId) }));
          loadTxns(active.cardAccountId, 0);
        }
      }).catch(() => { });
    }
  }, []);


  // =============================================================
  // SECTION 4 — DATA FETCHING FUNCTIONS
  // =============================================================

  // For admins — fetches ALL transactions across all cards
  const loadAllTxns = (p = 0) => {
    setLoading(true);
    txnApi.getAll(p).then(r => setData(r.data.data)).finally(() => setLoading(false));
  };

  // For employees — fetches transactions for one specific card
  const loadTxns = (cid, p = 0) => {
    if (!cid) return;
    setLoading(true);
    txnApi.getByCard(cid, p).then(r => setData(r.data.data)).finally(() => setLoading(false));
  };


  // =============================================================
  // SECTION 5 — EVENT HANDLERS
  // =============================================================

  // Fires when employee picks a different card from the dropdown
  // Updates 4 things together: selected card, form field, page reset, reload
  const handleCardChange = (e) => {
    const val = e.target.value;
    setCardId(val);
    setTxnForm(p => ({ ...p, cardAccountId: val }));
    setPage(0);
    loadTxns(val, 0);
  };

  // Add Transaction form submit
  // Validates → calls API → closes modal → reloads transactions
  const addTransaction = async (e) => {
    e.preventDefault(); setTxnSaving(true);
    try {
      await txnApi.simulate({ ...txnForm, cardAccountId: +txnForm.cardAccountId, amount: +txnForm.amount });
      setTxnModal(false);
      setTxnForm(p => ({ ...p, amount: '', merchantName: '', merchantCountry: 'IN', mcc: '' }));
      canViewAll ? loadAllTxns(0) : loadTxns(cardId, 0);
      alert('Transaction added successfully!');
    } catch (err) { alert(err.response?.data?.message ?? 'Failed'); }
    finally { setTxnSaving(false); }
  };

  // Upload Receipt form submit
  // Note: reloads current page (not page 0) so user stays where they were
  const attachReceipt = async (e) => {
    e.preventDefault();
    if (!receiptFile) { alert('Please select a file'); return; }
    setReceiptSaving(true);
    try {
      await txnApi.uploadReceipt(receiptModal.txnId, receiptFile);
      setReceiptModal(null); setReceiptFile(null);
      canViewAll ? loadAllTxns(page) : loadTxns(cardId, page);
      alert('Receipt uploaded successfully!');
    } catch (err) { alert(err.response?.data?.message ?? 'Failed to upload receipt'); }
    finally { setReceiptSaving(false); }
  };

  // View an already-uploaded receipt
  // Downloads binary blob → creates temporary URL → opens in new tab
  const viewReceipt = async (receiptId) => {
    try {
      const res = await txnApi.downloadReceipt(receiptId);
      const url = URL.createObjectURL(new Blob([res.data], { type: res.headers['content-type'] }));
      window.open(url, '_blank');
    } catch { alert('Failed to load receipt file'); }
  };

  // Generic form field updater — tf('amount') returns an onChange handler for the amount field
  // Spread ...p keeps all other fields intact while updating only the one field
  const tf = k => e => setTxnForm(p => ({ ...p, [k]: e.target.value }));


  // =============================================================
  // SECTION 6 — RENDER
  // Five parts: Page Header, Card Selector, Transactions Table,
  //             Add Transaction Modal, Upload Receipt Modal
  // =============================================================

  return (<>

    {/* ── PART 1: PAGE HEADER ──────────────────────────────────
        Title + subtitle (changes by role)
        "Add Transaction" button only shown to employees         */}
    <div className="cc-page-header">
      <div>
        <div className="cc-page-title">Transactions</div>
        <div className="cc-page-sub">{canViewAll ? 'All employee card transactions' : 'Your card transactions'}</div>
      </div>
      {!canViewAll && <button className="cc-btn cc-btn-primary" onClick={() => setTxnModal(true)}>Add Transaction</button>}
    </div>

    {/* ── PART 2: CARD SELECTOR (Employee only) ────────────────
        Admins see all cards so they don't need this dropdown.
        Shows card reference, credit limit, and status.          */}
    {!canViewAll && <div className="cc-card" style={{ marginBottom: 18 }}><div className="cc-card-body">
      {myCards.length > 0 ? (
        <div><label className="cc-label">Select Card</label>
          <select className="cc-select" value={cardId} onChange={handleCardChange} style={{ width: 340 }}>
            {myCards.map(c => <option key={c.cardAccountId} value={c.cardAccountId}>
              {c.cardRef} — ₹{parseFloat(c.creditLimit).toLocaleString()} ({c.status})
            </option>)}
          </select>
        </div>
      ) : (
        <div className="cc-empty" style={{ padding: '8px 0' }}>
          <p>No active cards. Request and activate a card first.</p>
        </div>
      )}
    </div></div>}

    {/* ── PART 3: TRANSACTIONS TABLE ───────────────────────────
        Only renders when data is loaded (data !== null).
        Receipt column has 3 states:
          → receipt exists             = green "View" button
          → no receipt + can upload    = "Add" button
          → no receipt + cannot upload = red "Missing" label    */}
    {data && <div className="cc-card"><div className="cc-card-body">
      {!data.content?.length
        ? <div className="cc-empty"><div className="cc-empty-icon">💸</div>
          <p>No transactions found.</p>
        </div>
        : <><div className="cc-table-wrap"><table className="cc-table">
          <thead><tr>
            <th>Txn ID</th>
            {canViewAll && <th>Card</th>}
            <th>Date</th><th>Merchant</th><th>MCC</th><th>Amount</th><th>Status</th><th>Receipt</th>
          </tr></thead>
          <tbody>{data.content.map(t => <tr key={t.txnId}>
            <td><strong>#{t.txnId}</strong></td>
            {canViewAll && <td style={{ fontSize: '0.8rem', color: '#6b7280' }}>Card #{t.cardAccountId}</td>}
            <td style={{ fontSize: '0.8rem', color: '#6b7280' }}>{t.txnDate}</td>
            <td>
              <div><strong>{t.merchantName}</strong></div>
              <div style={{ fontSize: '0.75rem', color: '#9ca3af' }}>{t.merchantCountry}</div>
            </td>
            <td><span className="cc-chip">{t.mcc || '—'}</span></td>
            <td>
              <strong>₹{parseFloat(t.amount).toLocaleString()}</strong>
              <span style={{ color: '#6b7280', fontSize: '0.78rem' }}> {t.currency}</span>
            </td>
            {/* Status badge — CSS class changes color: posted=green, reversed=amber, disputed=red */}
            <td><span className={`cc-badge ${t.status?.toLowerCase()}`}>{t.status}</span></td>
            {/* Receipt column — 3 possible states */}
            <td>
              {t.receiptAttached
                ? <button className="cc-btn cc-btn-outline cc-btn-sm"
                  onClick={() => viewReceipt(t.receiptId)}
                  style={{ color: '#059669', borderColor: '#059669' }}>
                  👁 View
                </button>
                : canUpload
                  ? <button className="cc-btn cc-btn-outline cc-btn-sm"
                    onClick={() => { setReceiptModal(t); setReceiptFile(null); }}>
                    📎 Add
                  </button>
                  : <span style={{ color: '#e02424', fontSize: '0.85rem' }}>❌ Missing</span>
              }
            </td>
          </tr>)}</tbody>
        </table></div>
          {/* Pagination — only shown when more than 1 page exists */}
          {data.totalPages > 1 && <div className="cc-pagination">
            <button className="cc-page-btn" disabled={page === 0}
              onClick={() => { setPage(p => p - 1); canViewAll ? loadAllTxns(page - 1) : loadTxns(cardId, page - 1); }}>‹</button>
            <span style={{ fontSize: '0.85rem', color: '#6b7280' }}>Page {page + 1}/{data.totalPages}</span>
            <button className="cc-page-btn" disabled={page >= data.totalPages - 1}
              onClick={() => { setPage(p => p + 1); canViewAll ? loadAllTxns(page + 1) : loadTxns(cardId, page + 1); }}>›</button>
          </div>}</>}
    </div></div>}


    {/* ── PART 4: ADD TRANSACTION MODAL (Employee only) ────────
        Clicking outside the modal (on the overlay) closes it.
        e.target === e.currentTarget ensures only overlay clicks
        close it, not clicks inside the modal itself.            */}
    {txnModal && <div className="cc-modal-overlay" onClick={e => e.target === e.currentTarget && setTxnModal(false)}>
      <div className="cc-modal">
        <div className="cc-modal-header">
          <span className="cc-modal-title">➕ Add Transaction</span>
          <button className="cc-btn cc-btn-outline cc-btn-sm" onClick={() => setTxnModal(false)}>✕</button>
        </div>
        <form onSubmit={addTransaction}><div className="cc-modal-body">
          <div className="cc-form-group"><label className="cc-label">Card *</label>
            <select className="cc-select" value={txnForm.cardAccountId} onChange={tf('cardAccountId')} required>
              <option value="">Select Card</option>
              {myCards.map(c => <option key={c.cardAccountId} value={c.cardAccountId}>
                {c.cardRef} — ₹{parseFloat(c.creditLimit).toLocaleString()}
              </option>)}
            </select></div>
          <div className="cc-form-group"><label className="cc-label">Date *</label>
            <input className="cc-input" type="date" value={txnForm.txnDate} onChange={tf('txnDate')} required /></div>
          <div style={{ display: 'flex', gap: 10 }}>
            <div className="cc-form-group" style={{ flex: 2 }}><label className="cc-label">Amount *</label>
              <input className="cc-input" type="number" step="0.01" value={txnForm.amount} onChange={tf('amount')} required placeholder="e.g. 3500" /></div>
            <div className="cc-form-group" style={{ flex: 1 }}><label className="cc-label">Currency</label>
              <select className="cc-select" value={txnForm.currency} onChange={tf('currency')}>
                {['INR', 'USD', 'EUR', 'GBP'].map(c => <option key={c}>{c}</option>)}
              </select></div>
          </div>
          <div className="cc-form-group"><label className="cc-label">Merchant Name *</label>
            <input className="cc-input" value={txnForm.merchantName} onChange={tf('merchantName')} required placeholder="e.g. Hotel Taj Chennai" /></div>
          <div style={{ display: 'flex', gap: 10 }}>
            <div className="cc-form-group" style={{ flex: 1 }}><label className="cc-label">Country</label>
              <input className="cc-input" value={txnForm.merchantCountry} onChange={tf('merchantCountry')} placeholder="e.g. IN" /></div>
            <div className="cc-form-group" style={{ flex: 1 }}><label className="cc-label">MCC Code</label>
              <input className="cc-input" value={txnForm.mcc} onChange={tf('mcc')} placeholder="e.g. 7011" /></div>
          </div>
        </div><div className="cc-modal-footer">
            <button type="button" className="cc-btn cc-btn-outline" onClick={() => setTxnModal(false)}>Cancel</button>
            {/* Button disabled while saving — prevents double submission */}
            <button type="submit" className="cc-btn cc-btn-primary" disabled={txnSaving}>
              {txnSaving ? 'Adding…' : '💸 Add Transaction'}
            </button>
          </div></form>
      </div></div>}


    {/* ── PART 5: UPLOAD RECEIPT MODAL ─────────────────────────
        receiptModal holds the full transaction object so we can
        show its details (merchant, amount, date) in the summary.
        The file input is hidden — clicking the styled div above
        it programmatically triggers the file picker.            */}
    {receiptModal && <div className="cc-modal-overlay" onClick={e => e.target === e.currentTarget && setReceiptModal(null)}>
      <div className="cc-modal">
        <div className="cc-modal-header">
          <span className="cc-modal-title">📎 Upload Receipt — Txn #{receiptModal.txnId}</span>
          <button className="cc-btn cc-btn-outline cc-btn-sm" onClick={() => { setReceiptModal(null); setReceiptFile(null); }}>✕</button>
        </div>
        <form onSubmit={attachReceipt}><div className="cc-modal-body">
          {/* Transaction summary — confirms which transaction the receipt is for */}
          <div style={{ background: '#f9fafb', borderRadius: 8, padding: '12px 14px', marginBottom: 16, fontSize: '0.88rem' }}>
            <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 6 }}>
              <div><span style={{ color: '#6b7280' }}>Merchant:</span> <strong>{receiptModal.merchantName}</strong></div>
              <div><span style={{ color: '#6b7280' }}>Amount:</span> <strong>₹{parseFloat(receiptModal.amount).toLocaleString()}</strong></div>
              <div><span style={{ color: '#6b7280' }}>Date:</span> {receiptModal.txnDate}</div>
              <div><span style={{ color: '#6b7280' }}>MCC:</span> {receiptModal.mcc || '—'}</div>
            </div>
          </div>
          <div className="cc-form-group">
            <label className="cc-label">Upload Receipt File *</label>
            {/* Styled drop zone — clicking it triggers the hidden file input below */}
            {/* Background turns green when a file is selected (receiptFile !== null) */}
            <div style={{ border: '2px dashed #e5e7eb', borderRadius: 8, padding: 20, textAlign: 'center', cursor: 'pointer', background: receiptFile ? '#f0fdf4' : '#fafafa' }}
              onClick={() => document.getElementById('receipt-file-input').click()}>
              {receiptFile ? (
                // File selected — show name and size
                <div>
                  <div style={{ fontSize: '2rem', marginBottom: 6 }}>✅</div>
                  <div style={{ fontWeight: 600, color: '#059669', fontSize: '0.9rem' }}>{receiptFile.name}</div>
                  <div style={{ color: '#6b7280', fontSize: '0.78rem', marginTop: 4 }}>{(receiptFile.size / 1024).toFixed(1)} KB — Click to change</div>
                </div>
              ) : (
                // No file yet — show upload prompt
                <div>
                  <div style={{ fontSize: '2rem', marginBottom: 6 }}>📎</div>
                  <div style={{ fontWeight: 500, color: '#374151', fontSize: '0.9rem' }}>Click to select file</div>
                  <div style={{ color: '#9ca3af', fontSize: '0.78rem', marginTop: 4 }}>JPG, PNG or PDF — Max 10MB</div>
                </div>
              )}
            </div>
            {/* Hidden actual file input — triggered by clicking the styled div above */}
            <input id="receipt-file-input" type="file" accept="image/jpeg,image/png,image/jpg,.pdf"
              onChange={e => setReceiptFile(e.target.files[0])}
              style={{ display: 'none' }} required />
          </div>
        </div><div className="cc-modal-footer">
            <button type="button" className="cc-btn cc-btn-outline" onClick={() => { setReceiptModal(null); setReceiptFile(null); }}>Cancel</button>
            {/* Disabled if no file selected OR currently uploading */}
            <button type="submit" className="cc-btn cc-btn-primary" disabled={receiptSaving || !receiptFile}>
              {receiptSaving ? 'Uploading…' : '📎 Upload Receipt'}
            </button>
          </div></form>
      </div></div>}

  </>);
}
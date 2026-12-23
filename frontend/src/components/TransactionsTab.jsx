import React, { useState } from 'react';

function riskBadgeClass(level) {
  return `badge badge-${(level || 'low').toLowerCase()}`;
}

/**
 * Transaction Ingestion & AML Screening Console (FR-03, FR-04, FR-06).
 */
export default function TransactionsTab({ transactions, onScreenTransaction, onInspectTxn }) {
  const [search, setSearch] = useState('');
  const [onlySuspicious, setOnlySuspicious] = useState(false);

  const [form, setForm] = useState({
    sourceAccount: 'ACC-US-102030',
    destinationAccount: 'ACC-KY-998877',
    sourceCountry: 'US',
    destinationCountry: 'KY',
    amount: '15000',
    currency: 'USD',
    transactionType: 'WIRE_TRANSFER'
  });

  const handleSubmit = async (e) => {
    e.preventDefault();
    await onScreenTransaction({
      ...form,
      amount: parseFloat(form.amount)
    });
  };

  const filtered = transactions.filter((t) => {
    if (onlySuspicious && !t.suspicious) return false;
    if (!search.trim()) return true;
    const q = search.toLowerCase();
    return (
      t.transactionReference?.toLowerCase().includes(q) ||
      t.sourceAccount?.toLowerCase().includes(q) ||
      t.destinationAccount?.toLowerCase().includes(q) ||
      t.flagReason?.toLowerCase().includes(q)
    );
  });

  return (
    <>
      <div className="card">
        <h3 className="section-title" style={{ marginBottom: '0.85rem' }}>Screen New Transaction</h3>
        <form onSubmit={handleSubmit}>
          <div className="form-grid">
            <div>
              <label>Source Account</label>
              <input value={form.sourceAccount} onChange={(e) => setForm({ ...form, sourceAccount: e.target.value })} required />
            </div>
            <div>
              <label>Source Country (ISO)</label>
              <input value={form.sourceCountry} onChange={(e) => setForm({ ...form, sourceCountry: e.target.value })} maxLength={5} />
            </div>
            <div>
              <label>Destination Account</label>
              <input value={form.destinationAccount} onChange={(e) => setForm({ ...form, destinationAccount: e.target.value })} required />
            </div>
            <div>
              <label>Destination Country (ISO)</label>
              <input value={form.destinationCountry} onChange={(e) => setForm({ ...form, destinationCountry: e.target.value })} maxLength={5} />
            </div>
            <div>
              <label>Amount</label>
              <input type="number" step="0.01" min="0.01" value={form.amount} onChange={(e) => setForm({ ...form, amount: e.target.value })} required />
            </div>
            <div>
              <label>Currency</label>
              <input value={form.currency} onChange={(e) => setForm({ ...form, currency: e.target.value })} maxLength={6} required />
            </div>
            <div>
              <label>Transaction Type</label>
              <select value={form.transactionType} onChange={(e) => setForm({ ...form, transactionType: e.target.value })}>
                <option value="WIRE_TRANSFER">WIRE_TRANSFER</option>
                <option value="TRANSFER">TRANSFER</option>
                <option value="PAYMENT">PAYMENT</option>
                <option value="DEPOSIT">DEPOSIT</option>
                <option value="WITHDRAWAL">WITHDRAWAL</option>
                <option value="CURRENCY_EXCHANGE">CURRENCY_EXCHANGE</option>
              </select>
            </div>
          </div>
          <button className="btn" type="submit">Submit &amp; Screen Transaction</button>
        </form>
      </div>

      <div className="card">
        <div className="section-header">
          <h3 className="section-title">Monitored Transactions ({filtered.length})</h3>
          <div style={{ display: 'flex', gap: '0.6rem', alignItems: 'center', flexWrap: 'wrap' }}>
            <input
              style={{ width: 230 }}
              placeholder="Search ref, account, reason..."
              value={search}
              onChange={(e) => setSearch(e.target.value)}
            />
            <button
              type="button"
              className={`btn btn-sm ${onlySuspicious ? '' : 'btn-secondary'}`}
              onClick={() => setOnlySuspicious((v) => !v)}
            >
              {onlySuspicious ? 'Showing Flagged Only' : 'Filter: Suspicious Only'}
            </button>
          </div>
        </div>

        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Reference</th>
                <th>Route</th>
                <th>Amount</th>
                <th>Type</th>
                <th>Score</th>
                <th>Risk</th>
                <th>Status</th>
                <th>Indicators</th>
                <th>AI</th>
              </tr>
            </thead>
            <tbody>
              {filtered.map((t) => (
                <tr key={t.id}>
                  <td>{t.transactionReference}</td>
                  <td>{t.sourceAccount} ({t.sourceCountry}) → {t.destinationAccount} ({t.destinationCountry})</td>
                  <td>{t.amount} {t.currency}</td>
                  <td>{t.transactionType}</td>
                  <td>{t.riskScore}/100</td>
                  <td><span className={riskBadgeClass(t.riskLevel)}>{t.riskLevel}</span></td>
                  <td>{t.status}</td>
                  <td style={{ color: 'var(--muted)', maxWidth: 300 }}>{t.flagReason}</td>
                  <td>
                    <button className="btn btn-secondary btn-sm" onClick={() => onInspectTxn(t.transactionReference)}>
                      Explain
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </>
  );
}

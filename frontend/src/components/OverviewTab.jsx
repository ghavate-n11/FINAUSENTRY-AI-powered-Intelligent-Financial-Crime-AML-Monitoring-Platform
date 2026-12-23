import React from 'react';

function riskBadgeClass(level) {
  return `badge badge-${(level || 'low').toLowerCase()}`;
}

/**
 * Executive AML Overview Dashboard (FR-09, FR-11).
 * Displays KPIs, risk/status distribution bars, and recent transactions.
 */
export default function OverviewTab({ summary, onInspectTxn, onExportCsv }) {
  if (!summary) {
    return <div className="card">Loading monitoring summary...</div>;
  }

  const total = Math.max(summary.totalTransactions || 0, 1);

  return (
    <>
      <div className="card" style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '0.75rem' }}>
        <div>
          <div className="section-title">Compliance Reporting (FR-11)</div>
          <div className="brand-sub">Download audit-ready AML transaction and SAR case CSV reports</div>
        </div>
        <div style={{ display: 'flex', gap: '0.6rem', flexWrap: 'wrap' }}>
          <button className="btn btn-secondary btn-sm" onClick={() => onExportCsv('transactions')}>
            Export Transactions CSV
          </button>
          <button className="btn btn-sm" onClick={() => onExportCsv('cases')}>
            Export SAR Cases CSV
          </button>
        </div>
      </div>

      <div className="grid-kpis">
        <div className="card">
          <div className="kpi-label">Total Transactions</div>
          <div className="kpi-value">{summary.totalTransactions}</div>
        </div>
        <div className="card">
          <div className="kpi-label">Monitored Volume</div>
          <div className="kpi-value">${Number(summary.totalVolume || 0).toLocaleString()}</div>
        </div>
        <div className="card">
          <div className="kpi-label">Flagged Suspicious</div>
          <div className="kpi-value" style={{ color: '#f87171' }}>{summary.suspiciousTransactions}</div>
        </div>
        <div className="card">
          <div className="kpi-label">Open Alerts</div>
          <div className="kpi-value" style={{ color: '#fbbf24' }}>{summary.openAlerts}</div>
        </div>
        <div className="card">
          <div className="kpi-label">Active Cases / SARs</div>
          <div className="kpi-value">{summary.openCases} / {summary.sarRecommendations}</div>
        </div>
      </div>

      <div className="grid-two">
        <div className="card">
          <h3 className="section-title" style={{ marginBottom: '0.85rem' }}>Risk Level Distribution</h3>
          {Object.entries(summary.riskDistribution || {}).map(([level, count]) => (
            <div className="bar-row" key={level}>
              <div className="bar-label-row">
                <span>{level}</span>
                <span>{count}</span>
              </div>
              <div className="bar-track">
                <div
                  className="bar-fill"
                  style={{
                    width: `${Math.round((count / total) * 100)}%`,
                    background: level === 'CRITICAL' || level === 'HIGH'
                      ? 'var(--danger)'
                      : level === 'MEDIUM'
                        ? 'var(--warning)'
                        : 'var(--success)'
                  }}
                />
              </div>
            </div>
          ))}
        </div>

        <div className="card">
          <h3 className="section-title" style={{ marginBottom: '0.85rem' }}>Transaction Status Breakdown</h3>
          {Object.entries(summary.statusDistribution || {}).map(([status, count]) => (
            <div className="bar-row" key={status}>
              <div className="bar-label-row">
                <span>{status}</span>
                <span>{count}</span>
              </div>
              <div className="bar-track">
                <div
                  className="bar-fill"
                  style={{ width: `${Math.round((count / total) * 100)}%` }}
                />
              </div>
            </div>
          ))}
        </div>
      </div>

      <div className="card">
        <h3 className="section-title" style={{ marginBottom: '0.85rem' }}>Recent Monitored Transactions</h3>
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
                <th>AI</th>
              </tr>
            </thead>
            <tbody>
              {(summary.recentTransactions || []).map((t) => (
                <tr key={t.id}>
                  <td>{t.transactionReference}</td>
                  <td>{t.sourceAccount} ({t.sourceCountry}) → {t.destinationAccount} ({t.destinationCountry})</td>
                  <td>{t.amount} {t.currency}</td>
                  <td>{t.transactionType}</td>
                  <td>{t.riskScore}/100</td>
                  <td><span className={riskBadgeClass(t.riskLevel)}>{t.riskLevel}</span></td>
                  <td>{t.status}</td>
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

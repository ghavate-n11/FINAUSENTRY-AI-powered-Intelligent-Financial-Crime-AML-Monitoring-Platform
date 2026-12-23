import React, { useState } from 'react';

function riskBadgeClass(level) {
  return `badge badge-${(level || 'low').toLowerCase()}`;
}

/**
 * Suspicious Activity Alerts Triage Console (FR-05, FR-07).
 */
export default function AlertsTab({ alerts, onTriageAlert, onEscalateToCase }) {
  const [statusFilter, setStatusFilter] = useState('ALL');

  const filtered = alerts.filter((a) => statusFilter === 'ALL' || a.status === statusFilter);

  return (
    <div className="card">
      <div className="section-header">
        <h3 className="section-title">Suspicious Activity Alerts ({filtered.length})</h3>
        <div style={{ display: 'flex', gap: '0.4rem', flexWrap: 'wrap' }}>
          {['ALL', 'OPEN', 'UNDER_REVIEW', 'ESCALATED', 'DISMISSED'].map((st) => (
            <button
              key={st}
              className={`btn btn-sm ${statusFilter === st ? '' : 'btn-secondary'}`}
              onClick={() => setStatusFilter(st)}
            >
              {st}
            </button>
          ))}
        </div>
      </div>

      <div className="table-wrap">
        <table>
          <thead>
            <tr>
              <th>Alert Code</th>
              <th>Transaction</th>
              <th>Score</th>
              <th>Severity</th>
              <th>Status</th>
              <th>Triggered Rules</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {filtered.map((a) => (
              <tr key={a.id}>
                <td>{a.alertCode}</td>
                <td>{a.transaction?.transactionReference || '—'}</td>
                <td>{a.riskScore}/100</td>
                <td><span className={riskBadgeClass(a.severity)}>{a.severity}</span></td>
                <td>{a.status}</td>
                <td style={{ color: 'var(--muted)', maxWidth: 280 }}>{a.triggeredRules}</td>
                <td>
                  <div style={{ display: 'flex', gap: '0.4rem', flexWrap: 'wrap' }}>
                    <button className="btn btn-secondary btn-sm" onClick={() => onTriageAlert(a.id, 'UNDER_REVIEW')}>
                      Review
                    </button>
                    <button className="btn btn-sm" onClick={() => onEscalateToCase(a)}>
                      Open Case
                    </button>
                    <button className="btn btn-secondary btn-sm" onClick={() => onTriageAlert(a.id, 'DISMISSED')}>
                      Dismiss
                    </button>
                  </div>
                </td>
              </tr>
            ))}
            {filtered.length === 0 && (
              <tr>
                <td colSpan={7} style={{ color: 'var(--muted)', textAlign: 'center' }}>
                  No alerts match the selected filter.
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
}

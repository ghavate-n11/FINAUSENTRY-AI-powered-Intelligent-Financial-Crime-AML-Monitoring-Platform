import React from 'react';

/**
 * Configurable AML Monitoring Rules Panel (FR-05).
 * Administrators can toggle rules on/off at runtime.
 */
export default function RulesTab({ rules, isAdmin, onToggleRule }) {
  return (
    <div className="card">
      <div className="section-header">
        <h3 className="section-title">Configurable AML Monitoring Rules</h3>
        {!isAdmin && (
          <span className="badge badge-info">Read-Only (Sign in as Admin to modify rules)</span>
        )}
      </div>

      <div className="table-wrap">
        <table>
          <thead>
            <tr>
              <th>Code</th>
              <th>Rule Name &amp; Description</th>
              <th>Type</th>
              <th>Threshold</th>
              <th>Risk Points</th>
              <th>Status</th>
              <th>Action</th>
            </tr>
          </thead>
          <tbody>
            {rules.map((r) => (
              <tr key={r.id}>
                <td>{r.ruleCode}</td>
                <td>
                  <div style={{ fontWeight: 600 }}>{r.name}</div>
                  <div style={{ fontSize: '0.8rem', color: 'var(--muted)' }}>{r.description}</div>
                </td>
                <td>{r.ruleType}</td>
                <td>{r.thresholdAmount ? `$${Number(r.thresholdAmount).toLocaleString()}` : '—'}</td>
                <td>+{r.riskPoints}</td>
                <td>
                  <span className={`badge ${r.enabled ? 'badge-low' : 'badge-medium'}`}>
                    {r.enabled ? 'ACTIVE' : 'DISABLED'}
                  </span>
                </td>
                <td>
                  <button
                    className="btn btn-secondary btn-sm"
                    disabled={!isAdmin}
                    onClick={() => onToggleRule(r)}
                  >
                    {r.enabled ? 'Disable' : 'Enable'}
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}

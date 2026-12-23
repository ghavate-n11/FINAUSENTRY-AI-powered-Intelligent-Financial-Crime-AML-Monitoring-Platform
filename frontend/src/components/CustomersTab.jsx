import React from 'react';

function riskBadgeClass(level) {
  return `badge badge-${(level || 'low').toLowerCase()}`;
}

/**
 * Customer KYC Profiles, Financial Accounts, and Risk Assessments Tab.
 */
export default function CustomersTab({
  customers,
  accounts,
  riskAssessments,
  canFreezeAccounts,
  onUpdateAccountStatus
}) {
  return (
    <>
      <div className="card">
        <h3 className="section-title" style={{ marginBottom: '0.85rem' }}>
          Customer KYC Profiles ({customers.length})
        </h3>
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Code</th>
                <th>Name</th>
                <th>Country</th>
                <th>KYC Status</th>
                <th>PEP</th>
                <th>Risk Tier</th>
              </tr>
            </thead>
            <tbody>
              {customers.map((c) => (
                <tr key={c.id}>
                  <td>{c.customerCode}</td>
                  <td>
                    <div style={{ fontWeight: 600 }}>{c.fullName}</div>
                    <div style={{ fontSize: '0.8rem', color: 'var(--muted)' }}>{c.email}</div>
                  </td>
                  <td>{c.country}</td>
                  <td>{c.kycStatus}</td>
                  <td>
                    <span className={`badge ${c.pepFlag ? 'badge-high' : 'badge-low'}`}>
                      {c.pepFlag ? 'PEP' : 'No'}
                    </span>
                  </td>
                  <td><span className={riskBadgeClass(c.riskTier)}>{c.riskTier}</span></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      <div className="card">
        <h3 className="section-title" style={{ marginBottom: '0.85rem' }}>
          Financial Accounts ({accounts.length})
        </h3>
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Account #</th>
                <th>Customer</th>
                <th>Type</th>
                <th>Country</th>
                <th>Balance</th>
                <th>Status</th>
                <th>Controls</th>
              </tr>
            </thead>
            <tbody>
              {accounts.map((acc) => (
                <tr key={acc.id}>
                  <td>{acc.accountNumber}</td>
                  <td>{acc.customer?.fullName || '—'}</td>
                  <td>{acc.accountType}</td>
                  <td>{acc.country}</td>
                  <td>{Number(acc.balance).toLocaleString()} {acc.currency}</td>
                  <td>
                    <span className={`badge ${acc.status === 'ACTIVE' ? 'badge-low' : 'badge-high'}`}>
                      {acc.status}
                    </span>
                  </td>
                  <td>
                    <div style={{ display: 'flex', gap: '0.4rem' }}>
                      <button
                        className="btn btn-secondary btn-sm"
                        disabled={!canFreezeAccounts}
                        onClick={() => onUpdateAccountStatus(acc.id, acc.status === 'FROZEN' ? 'ACTIVE' : 'FROZEN')}
                      >
                        {acc.status === 'FROZEN' ? 'Unfreeze' : 'Freeze'}
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      <div className="card">
        <h3 className="section-title" style={{ marginBottom: '0.85rem' }}>
          Risk Assessments Log ({riskAssessments.length})
        </h3>
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Assessment #</th>
                <th>Transaction</th>
                <th>Score</th>
                <th>Level</th>
                <th>Rules Hit</th>
                <th>Recommended Action</th>
              </tr>
            </thead>
            <tbody>
              {riskAssessments.map((ra) => (
                <tr key={ra.id}>
                  <td>{ra.assessmentCode}</td>
                  <td>{ra.transaction?.transactionReference || '—'}</td>
                  <td>{ra.overallScore}/100</td>
                  <td><span className={riskBadgeClass(ra.riskLevel)}>{ra.riskLevel}</span></td>
                  <td>{ra.triggeredRuleCount}</td>
                  <td style={{ color: 'var(--muted)' }}>{ra.recommendedAction}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </>
  );
}

import React, { useState } from 'react';

function riskBadgeClass(level) {
  return `badge badge-${(level || 'low').toLowerCase()}`;
}

/**
 * AML Investigation Case & SAR Workflow Console (FR-08).
 * Analysts document findings; Compliance Officers review escalations and SARs.
 */
export default function CasesTab({ cases, onUpdateCase }) {
  const [editingCaseId, setEditingCaseId] = useState(null);
  const [findingsDraft, setFindingsDraft] = useState('');

  const startEdit = (c) => {
    setEditingCaseId(c.id);
    setFindingsDraft(c.findings || '');
  };

  const saveFindings = async (c) => {
    await onUpdateCase(c.id, { findings: findingsDraft });
    setEditingCaseId(null);
  };

  return (
    <div className="card">
      <div className="section-header">
        <h3 className="section-title">AML Investigation Cases ({cases.length})</h3>
      </div>

      <div className="table-wrap">
        <table>
          <thead>
            <tr>
              <th>Case #</th>
              <th>Title &amp; Findings</th>
              <th>Priority</th>
              <th>Status</th>
              <th>Analyst / Officer</th>
              <th>SAR</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {cases.map((c) => (
              <tr key={c.id}>
                <td>{c.caseNumber}</td>
                <td style={{ maxWidth: 340 }}>
                  <div style={{ fontWeight: 600 }}>{c.title}</div>
                  {editingCaseId === c.id ? (
                    <div style={{ marginTop: '0.5rem' }}>
                      <textarea
                        rows={3}
                        value={findingsDraft}
                        onChange={(e) => setFindingsDraft(e.target.value)}
                      />
                      <div style={{ display: 'flex', gap: '0.4rem', marginTop: '0.4rem' }}>
                        <button className="btn btn-sm" onClick={() => saveFindings(c)}>Save Notes</button>
                        <button className="btn btn-secondary btn-sm" onClick={() => setEditingCaseId(null)}>Cancel</button>
                      </div>
                    </div>
                  ) : (
                    <div style={{ color: 'var(--muted)', fontSize: '0.82rem', marginTop: '0.25rem' }}>
                      {c.findings || 'No investigation notes recorded yet.'}
                    </div>
                  )}
                </td>
                <td><span className={riskBadgeClass(c.priority)}>{c.priority}</span></td>
                <td>{c.status}</td>
                <td style={{ fontSize: '0.82rem' }}>
                  <div>Analyst: {c.assignedAnalyst || 'Unassigned'}</div>
                  <div style={{ color: 'var(--muted)' }}>Officer: {c.reviewedByOfficer || 'Pending'}</div>
                </td>
                <td>
                  <span className={`badge ${c.sarRecommendation ? 'badge-high' : 'badge-low'}`}>
                    {c.sarRecommendation ? 'RECOMMENDED' : 'No'}
                  </span>
                </td>
                <td>
                  <div style={{ display: 'flex', gap: '0.4rem', flexWrap: 'wrap' }}>
                    <button className="btn btn-secondary btn-sm" onClick={() => startEdit(c)}>
                      Edit Notes
                    </button>
                    <button
                      className="btn btn-secondary btn-sm"
                      onClick={() => onUpdateCase(c.id, { status: 'ESCALATED', sarRecommendation: true })}
                    >
                      Recommend SAR
                    </button>
                    <button
                      className="btn btn-sm"
                      onClick={() => onUpdateCase(c.id, { status: 'SAR_FILED', sarRecommendation: true })}
                    >
                      File SAR
                    </button>
                    <button
                      className="btn btn-secondary btn-sm"
                      onClick={() => onUpdateCase(c.id, { status: 'CLOSED' })}
                    >
                      Close
                    </button>
                  </div>
                </td>
              </tr>
            ))}
            {cases.length === 0 && (
              <tr>
                <td colSpan={7} style={{ color: 'var(--muted)', textAlign: 'center' }}>
                  No investigation cases opened yet. Escalate an alert from the Alerts tab.
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
}

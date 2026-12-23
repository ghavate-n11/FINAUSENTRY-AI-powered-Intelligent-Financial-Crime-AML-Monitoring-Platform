import React from 'react';

/**
 * Governance, User Role Management (FR-02), and Audit Trail (NFR Auditability).
 */
export default function AdminAuditTab({
  isAdmin,
  canViewAudit,
  users,
  auditLogs,
  onChangeUserRole,
  onToggleUserStatus
}) {
  return (
    <>
      {isAdmin && (
        <div className="card">
          <h3 className="section-title" style={{ marginBottom: '0.85rem' }}>
            User &amp; Role Management ({users.length})
          </h3>
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Username</th>
                  <th>Email</th>
                  <th>Role</th>
                  <th>Status</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {users.map((u) => (
                  <tr key={u.id}>
                    <td>{u.username}</td>
                    <td>{u.email}</td>
                    <td>
                      <select
                        value={u.role}
                        onChange={(e) => onChangeUserRole(u.id, e.target.value)}
                        style={{ width: 'auto' }}
                      >
                        <option value="ROLE_ADMIN">ROLE_ADMIN</option>
                        <option value="ROLE_FINANCIAL_ANALYST">ROLE_FINANCIAL_ANALYST</option>
                        <option value="ROLE_COMPLIANCE_OFFICER">ROLE_COMPLIANCE_OFFICER</option>
                      </select>
                    </td>
                    <td>
                      <span className={`badge ${u.active ? 'badge-low' : 'badge-high'}`}>
                        {u.active ? 'ACTIVE' : 'INACTIVE'}
                      </span>
                    </td>
                    <td>
                      <button
                        className="btn btn-secondary btn-sm"
                        onClick={() => onToggleUserStatus(u.id, !u.active)}
                      >
                        {u.active ? 'Deactivate' : 'Activate'}
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {canViewAudit && (
        <div className="card">
          <h3 className="section-title" style={{ marginBottom: '0.85rem' }}>
            Compliance Audit Trail (Latest {auditLogs.length} Events)
          </h3>
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Timestamp</th>
                  <th>Actor</th>
                  <th>Action</th>
                  <th>Entity</th>
                  <th>Details</th>
                </tr>
              </thead>
              <tbody>
                {auditLogs.map((log) => (
                  <tr key={log.id}>
                    <td style={{ whiteSpace: 'nowrap', color: 'var(--muted)' }}>
                      {log.createdAt ? new Date(log.createdAt).toLocaleString() : '—'}
                    </td>
                    <td>{log.actorUsername}</td>
                    <td><span className="badge badge-info">{log.action}</span></td>
                    <td>{log.entityType} ({log.entityId || '—'})</td>
                    <td style={{ color: 'var(--muted)' }}>{log.details}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </>
  );
}

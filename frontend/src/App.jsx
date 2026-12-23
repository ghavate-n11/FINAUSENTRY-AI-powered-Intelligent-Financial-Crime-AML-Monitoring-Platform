import React, { useEffect, useState } from 'react';
import { api, getStoredAuth, setStoredAuth } from './api/apiClient';
import LoginPanel from './components/LoginPanel';
import OverviewTab from './components/OverviewTab';
import TransactionsTab from './components/TransactionsTab';
import AlertsTab from './components/AlertsTab';
import CasesTab from './components/CasesTab';
import CustomersTab from './components/CustomersTab';
import RulesTab from './components/RulesTab';
import AdminAuditTab from './components/AdminAuditTab';
import AiAssistantPanel from './components/AiAssistantPanel';

/**
 * ============================================================================
 * FINAUSENTRY - ROOT REACT CONSOLE
 * ============================================================================
 * Coordinates authentication state, role-aware tab visibility, and live API
 * data synchronization across all FINAUSENTRY AML workflows.
 * ============================================================================
 */
export default function App() {
  const [auth, setAuth] = useState(getStoredAuth);
  const [activeTab, setActiveTab] = useState('overview');
  const [summary, setSummary] = useState(null);
  const [transactions, setTransactions] = useState([]);
  const [alerts, setAlerts] = useState([]);
  const [cases, setCases] = useState([]);
  const [customers, setCustomers] = useState([]);
  const [accounts, setAccounts] = useState([]);
  const [riskAssessments, setRiskAssessments] = useState([]);
  const [rules, setRules] = useState([]);
  const [users, setUsers] = useState([]);
  const [auditLogs, setAuditLogs] = useState([]);
  const [aiTxnRef, setAiTxnRef] = useState(null);
  const [notice, setNotice] = useState('');
  const [error, setError] = useState('');

  const isAdmin = auth?.role === 'ROLE_ADMIN';
  const canViewAudit = isAdmin || auth?.role === 'ROLE_COMPLIANCE_OFFICER';

  const loadAllData = async () => {
    if (!auth) return;
    setError('');
    try {
      const [sum, txns, alts, cas, custs, accs, risks, rls] = await Promise.all([
        api.getDashboardSummary(),
        api.getTransactions(),
        api.getAlerts(),
        api.getCases(),
        api.getCustomers(),
        api.getAccounts(),
        api.getRiskAssessments(),
        api.getRules()
      ]);
      setSummary(sum);
      setTransactions(txns);
      setAlerts(alts);
      setCases(cas);
      setCustomers(custs);
      setAccounts(accs);
      setRiskAssessments(risks);
      setRules(rls);

      if (isAdmin) {
        setUsers(await api.getUsers());
      } else {
        setUsers([]);
      }

      if (canViewAudit) {
        setAuditLogs(await api.getAuditLogs());
      } else {
        setAuditLogs([]);
      }
    } catch (err) {
      setError(err.message);
    }
  };

  useEffect(() => {
    if (auth) {
      loadAllData();
    }
  }, [auth]);

  const handleLogin = (authData) => {
    setStoredAuth(authData);
    setAuth(authData);
    setActiveTab('overview');
  };

  const handleLogout = () => {
    setStoredAuth(null);
    setAuth(null);
  };

  const handleScreenTransaction = async (txnPayload) => {
    setNotice('');
    setError('');
    try {
      const created = await api.createTransaction(txnPayload);
      setNotice(
        `Screened ${created.transactionReference} — Risk Score: ${created.riskScore}/100 (${created.riskLevel})`
      );
      await loadAllData();
    } catch (err) {
      setError(err.message);
    }
  };

  const handleTriageAlert = async (alertId, status) => {
    setNotice('');
    setError('');
    try {
      await api.updateAlertStatus(alertId, status, `Triaged by ${auth.username} -> ${status}`);
      setNotice(`Alert #${alertId} marked as ${status}`);
      await loadAllData();
    } catch (err) {
      setError(err.message);
    }
  };

  const handleEscalateToCase = async (alert) => {
    setNotice('');
    setError('');
    try {
      await api.createCase({
        title: `Investigation for ${alert.alertCode} (${alert.transaction?.transactionReference || 'TXN'})`,
        alertId: alert.id,
        assignedAnalyst: auth.username,
        priority: alert.severity,
        findings: `Triggered rules: ${alert.triggeredRules}`
      });
      setNotice(`Opened investigation case from ${alert.alertCode}`);
      await loadAllData();
      setActiveTab('cases');
    } catch (err) {
      setError(err.message);
    }
  };

  const handleUpdateCase = async (caseId, updates) => {
    setNotice('');
    setError('');
    try {
      await api.updateCase(caseId, {
        ...updates,
        reviewedByOfficer: auth.role === 'ROLE_COMPLIANCE_OFFICER' ? auth.username : updates.reviewedByOfficer
      });
      setNotice(`Case #${caseId} updated`);
      await loadAllData();
    } catch (err) {
      setError(err.message);
    }
  };

  const handleUpdateAccountStatus = async (accountId, status) => {
    setNotice('');
    setError('');
    try {
      await api.updateAccountStatus(accountId, status);
      setNotice(`Account #${accountId} status changed to ${status}`);
      await loadAllData();
    } catch (err) {
      setError(err.message);
    }
  };

  const handleToggleRule = async (rule) => {
    setNotice('');
    setError('');
    try {
      await api.updateRule(rule.id, { enabled: !rule.enabled });
      setNotice(`Rule ${rule.ruleCode} ${!rule.enabled ? 'enabled' : 'disabled'}`);
      await loadAllData();
    } catch (err) {
      setError(err.message);
    }
  };

  const handleChangeUserRole = async (userId, role) => {
    setNotice('');
    setError('');
    try {
      await api.updateUserRole(userId, role);
      setNotice(`Updated user #${userId} role to ${role}`);
      await loadAllData();
    } catch (err) {
      setError(err.message);
    }
  };

  const handleToggleUserStatus = async (userId, active) => {
    setNotice('');
    setError('');
    try {
      await api.updateUserStatus(userId, active);
      setNotice(`User #${userId} ${active ? 'activated' : 'deactivated'}`);
      await loadAllData();
    } catch (err) {
      setError(err.message);
    }
  };

  const handleExportCsv = async (type) => {
    setError('');
    try {
      await api.downloadCsvReport(type);
      setNotice(`Downloaded ${type} compliance CSV report.`);
    } catch (err) {
      setError(err.message);
    }
  };

  const handleInspectTxnWithAi = (txnReference) => {
    setAiTxnRef(txnReference);
    setActiveTab('ai');
  };

  if (!auth) {
    return <LoginPanel onLoginSuccess={handleLogin} />;
  }

  const tabs = [
    { id: 'overview', label: 'Overview' },
    { id: 'transactions', label: 'Transactions' },
    { id: 'alerts', label: `Alerts (${alerts.filter((a) => a.status === 'OPEN').length})` },
    { id: 'cases', label: `Cases (${cases.length})` },
    { id: 'customers', label: 'KYC & Risk' },
    { id: 'rules', label: 'AML Rules' },
    ...(canViewAudit ? [{ id: 'governance', label: isAdmin ? 'Users & Audit' : 'Audit Logs' }] : []),
    { id: 'ai', label: 'AI Assistant' }
  ];

  return (
    <div className="app-shell">
      <header className="topbar">
        <div>
          <div className="brand-title">FINAUSENTRY</div>
          <div className="brand-sub">Detect Financial Threats. Analyze Risk. Protect Financial Trust.</div>
        </div>
        <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem' }}>
          <span className="badge badge-info">
            {auth.username} ({auth.role.replace('ROLE_', '')})
          </span>
          <button className="btn btn-secondary btn-sm" onClick={loadAllData}>Refresh</button>
          <button className="btn btn-secondary btn-sm" onClick={handleLogout}>Sign Out</button>
        </div>
      </header>

      <nav className="nav-tabs">
        {tabs.map((t) => (
          <button
            key={t.id}
            className={`tab-btn ${activeTab === t.id ? 'active' : ''}`}
            onClick={() => setActiveTab(t.id)}
          >
            {t.label}
          </button>
        ))}
      </nav>

      <main className="main-content">
        {notice && <div className="alert-banner">{notice}</div>}
        {error && <div className="alert-banner error-banner">{error}</div>}

        {activeTab === 'overview' && (
          <OverviewTab
            summary={summary}
            onInspectTxn={handleInspectTxnWithAi}
            onExportCsv={handleExportCsv}
          />
        )}

        {activeTab === 'transactions' && (
          <TransactionsTab
            transactions={transactions}
            onScreenTransaction={handleScreenTransaction}
            onInspectTxn={handleInspectTxnWithAi}
          />
        )}

        {activeTab === 'alerts' && (
          <AlertsTab
            alerts={alerts}
            onTriageAlert={handleTriageAlert}
            onEscalateToCase={handleEscalateToCase}
          />
        )}

        {activeTab === 'cases' && (
          <CasesTab cases={cases} onUpdateCase={handleUpdateCase} />
        )}

        {activeTab === 'customers' && (
          <CustomersTab
            customers={customers}
            accounts={accounts}
            riskAssessments={riskAssessments}
            canFreezeAccounts={canViewAudit}
            onUpdateAccountStatus={handleUpdateAccountStatus}
          />
        )}

        {activeTab === 'rules' && (
          <RulesTab rules={rules} isAdmin={isAdmin} onToggleRule={handleToggleRule} />
        )}

        {activeTab === 'governance' && canViewAudit && (
          <AdminAuditTab
            isAdmin={isAdmin}
            canViewAudit={canViewAudit}
            users={users}
            auditLogs={auditLogs}
            onChangeUserRole={handleChangeUserRole}
            onToggleUserStatus={handleToggleUserStatus}
          />
        )}

        {activeTab === 'ai' && (
          <AiAssistantPanel
            initialTxnRef={aiTxnRef}
            onClearInitialTxn={() => setAiTxnRef(null)}
          />
        )}
      </main>
    </div>
  );
}

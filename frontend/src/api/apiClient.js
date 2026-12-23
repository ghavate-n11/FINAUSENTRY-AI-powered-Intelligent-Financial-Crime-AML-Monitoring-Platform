/**
 * ============================================================================
 * FINAUSENTRY - FRONTEND REST API CLIENT
 * ============================================================================
 * Centralizes all HTTP calls to the Spring Boot backend (/api/v1/*).
 * Automatically attaches the JWT Bearer token from localStorage to protected
 * requests and unwraps the standardized {@code ApiResponse<T>} payload.
 * ============================================================================
 */

const BASE_URL = '/api/v1';

export function getStoredAuth() {
  const raw = localStorage.getItem('finausentry_auth');
  if (!raw) return null;
  try {
    return JSON.parse(raw);
  } catch {
    return null;
  }
}

export function setStoredAuth(auth) {
  if (!auth) {
    localStorage.removeItem('finausentry_auth');
  } else {
    localStorage.setItem('finausentry_auth', JSON.stringify(auth));
  }
}

async function request(path, options = {}) {
  const auth = getStoredAuth();
  const headers = {
    'Content-Type': 'application/json',
    ...(options.headers || {})
  };

  if (auth && auth.token) {
    headers.Authorization = `Bearer ${auth.token}`;
  }

  const response = await fetch(`${BASE_URL}${path}`, {
    ...options,
    headers
  });

  const payload = await response.json().catch(() => ({
    success: false,
    message: `HTTP ${response.status}`
  }));

  if (!response.ok || payload.success === false) {
    throw new Error(payload.message || `Request failed (${response.status})`);
  }

  return payload.data;
}

export const api = {
  // System Health & Module Status
  getSystemStatus: () => request('/system/status'),

  // Authentication (FR-01)
  login: (username, password) =>
    request('/auth/login', {
      method: 'POST',
      body: JSON.stringify({ username, password })
    }),

  register: (payload) =>
    request('/auth/register', {
      method: 'POST',
      body: JSON.stringify(payload)
    }),

  // User Management (FR-02 - Admin only)
  getUsers: () => request('/users'),
  updateUserRole: (id, role) =>
    request(`/users/${id}/role`, {
      method: 'PATCH',
      body: JSON.stringify({ role })
    }),
  updateUserStatus: (id, active) =>
    request(`/users/${id}/status`, {
      method: 'PATCH',
      body: JSON.stringify({ active })
    }),

  // Dashboard & Analytics (FR-09, FR-11)
  getDashboardSummary: () => request('/dashboard/summary'),

  // Transactions (FR-03, FR-04, FR-06)
  getTransactions: () => request('/transactions'),
  createTransaction: (txn) =>
    request('/transactions', {
      method: 'POST',
      body: JSON.stringify(txn)
    }),

  // Monitoring Rules (FR-05)
  getRules: () => request('/rules'),
  updateRule: (id, payload) =>
    request(`/rules/${id}`, {
      method: 'PATCH',
      body: JSON.stringify(payload)
    }),

  // Alerts (FR-05, FR-07)
  getAlerts: (status = '') =>
    request(status ? `/alerts?status=${encodeURIComponent(status)}` : '/alerts'),
  updateAlertStatus: (id, status, resolutionNotes) =>
    request(`/alerts/${id}/status`, {
      method: 'PATCH',
      body: JSON.stringify({ status, resolutionNotes })
    }),

  // Investigation Cases (FR-08)
  getCases: (status = '') =>
    request(status ? `/cases?status=${encodeURIComponent(status)}` : '/cases'),
  createCase: (payload) =>
    request('/cases', {
      method: 'POST',
      body: JSON.stringify(payload)
    }),
  updateCase: (id, payload) =>
    request(`/cases/${id}`, {
      method: 'PATCH',
      body: JSON.stringify(payload)
    }),

  // Customers, Accounts & Risk Assessments
  getCustomers: () => request('/customers'),
  getAccounts: () => request('/accounts'),
  updateAccountStatus: (id, status) =>
    request(`/accounts/${id}/status`, {
      method: 'PATCH',
      body: JSON.stringify({ status })
    }),
  getRiskAssessments: () => request('/risk-assessments'),

  // Compliance Reports & CSV Export (FR-11)
  getComplianceReportSummary: () => request('/reports/summary'),
  downloadCsvReport: async (type) => {
    const auth = getStoredAuth();
    const headers = auth?.token ? { Authorization: `Bearer ${auth.token}` } : {};
    const endpoint = type === 'cases' ? '/reports/export/cases.csv' : '/reports/export/transactions.csv';
    const response = await fetch(`${BASE_URL}${endpoint}`, { headers });
    if (!response.ok) throw new Error(`Failed to export report (${response.status})`);
    const blob = await response.blob();
    const url = window.URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.download = type === 'cases' ? 'finausentry-cases-sar-report.csv' : 'finausentry-transactions-report.csv';
    document.body.appendChild(link);
    link.click();
    link.remove();
    window.URL.revokeObjectURL(url);
  },

  // AI Assistant (FR-10)
  askAi: (message, transactionReference = null) =>
    request('/ai/chat', {
      method: 'POST',
      body: JSON.stringify({ message, transactionReference })
    }),

  // Audit Logs (Admin & Compliance Officer)
  getAuditLogs: () => request('/audit')
};

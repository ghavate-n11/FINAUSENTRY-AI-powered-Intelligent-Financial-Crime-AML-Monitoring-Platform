import React, { useState } from 'react';
import { api } from '../api/apiClient';

/**
 * ============================================================================
 * FINAUSENTRY - LOGIN & REGISTRATION PANEL (FR-01)
 * ============================================================================
 * Supports both JWT sign-in and new operator registration, plus one-click
 * demo credential autofill for Admin, Financial Analyst, and Compliance Officer.
 * ============================================================================
 */
export default function LoginPanel({ onLoginSuccess }) {
  const [mode, setMode] = useState('login'); // 'login' | 'register'
  const [username, setUsername] = useState('analyst1');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('Analyst@123');
  const [role, setRole] = useState('ROLE_FINANCIAL_ANALYST');
  const [error, setError] = useState('');
  const [notice, setNotice] = useState('');
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setNotice('');
    setLoading(true);
    try {
      if (mode === 'login') {
        const authData = await api.login(username, password);
        onLoginSuccess(authData);
      } else {
        await api.register({ username, email, password, role });
        setNotice(`Account '${username}' created. You can now sign in.`);
        setMode('login');
      }
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const fillDemo = (user, pass) => {
    setMode('login');
    setUsername(user);
    setPassword(pass);
    setError('');
    setNotice('');
  };

  return (
    <div style={{ maxWidth: 460, margin: '3.5rem auto', padding: '0 1rem' }}>
      <div className="card">
        <div className="section-header" style={{ marginBottom: '0.5rem' }}>
          <h2>FINAUSENTRY</h2>
          <div style={{ display: 'flex', gap: '0.4rem' }}>
            <button
              type="button"
              className={`btn btn-sm ${mode === 'login' ? '' : 'btn-secondary'}`}
              onClick={() => { setMode('login'); setError(''); }}
            >
              Sign In
            </button>
            <button
              type="button"
              className={`btn btn-sm ${mode === 'register' ? '' : 'btn-secondary'}`}
              onClick={() => { setMode('register'); setUsername(''); setPassword(''); setError(''); }}
            >
              Register
            </button>
          </div>
        </div>
        <p className="brand-sub" style={{ marginBottom: '1.1rem' }}>
          AI-Powered Financial Crime &amp; AML Monitoring Platform
        </p>

        {notice && <div className="alert-banner">{notice}</div>}
        {error && <div className="alert-banner error-banner">{error}</div>}

        <form onSubmit={handleSubmit}>
          <div style={{ marginBottom: '0.85rem' }}>
            <label>Username</label>
            <input
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              placeholder="e.g. analyst1"
              required
            />
          </div>

          {mode === 'register' && (
            <>
              <div style={{ marginBottom: '0.85rem' }}>
                <label>Email</label>
                <input
                  type="email"
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  placeholder="operator@finausentry.io"
                  required
                />
              </div>
              <div style={{ marginBottom: '0.85rem' }}>
                <label>Role</label>
                <select value={role} onChange={(e) => setRole(e.target.value)}>
                  <option value="ROLE_FINANCIAL_ANALYST">Financial Analyst</option>
                  <option value="ROLE_COMPLIANCE_OFFICER">Compliance Officer</option>
                  <option value="ROLE_ADMIN">Administrator</option>
                </select>
              </div>
            </>
          )}

          <div style={{ marginBottom: '1rem' }}>
            <label>Password</label>
            <input
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder="Minimum 6 characters"
              required
            />
          </div>

          <button className="btn" type="submit" disabled={loading} style={{ width: '100%' }}>
            {loading ? 'Processing...' : mode === 'login' ? 'Sign In' : 'Create Account'}
          </button>
        </form>

        <div style={{ marginTop: '1.2rem', borderTop: '1px solid var(--border)', paddingTop: '0.9rem' }}>
          <div className="brand-sub" style={{ marginBottom: '0.5rem' }}>Quick Demo Credentials:</div>
          <div style={{ display: 'flex', gap: '0.5rem', flexWrap: 'wrap' }}>
            <button type="button" className="btn btn-secondary btn-sm" onClick={() => fillDemo('admin', 'Admin@123')}>
              Admin
            </button>
            <button type="button" className="btn btn-secondary btn-sm" onClick={() => fillDemo('analyst1', 'Analyst@123')}>
              Financial Analyst
            </button>
            <button type="button" className="btn btn-secondary btn-sm" onClick={() => fillDemo('officer1', 'Officer@123')}>
              Compliance Officer
            </button>
          </div>
        </div>
      </div>
    </div>
  );
}

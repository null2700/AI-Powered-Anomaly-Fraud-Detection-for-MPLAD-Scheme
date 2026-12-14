import React, { useState } from 'react';
import { api } from '../api';

export default function Login({ onLoginSuccess }) {
  const [username, setUsername] = useState('auditor');
  const [password, setPassword] = useState('auditor123');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      const data = await api.login(username, password);
      localStorage.setItem('mplad_token', data.token);
      localStorage.setItem('mplad_user', JSON.stringify(data));
      onLoginSuccess(data);
    } catch (err) {
      setError(err.message || 'Login failed. Is the Spring Boot backend running on port 8080?');
    } finally {
      setLoading(false);
    }
  };

  const fillDemo = (user, pass) => {
    setUsername(user);
    setPassword(pass);
  };

  return (
    <div className="login-wrapper">
      <h2 style={{ marginBottom: '6px' }}>MPLAD Fraud Detection</h2>
      <p style={{ fontSize: '13.5px', color: '#64748b', marginBottom: '18px' }}>
        Sign in with your Auditor or District Officer account.
      </p>

      {error && <div className="alert-box alert-error">{error}</div>}

      <form onSubmit={handleSubmit}>
        <div className="form-group">
          <label>Username</label>
          <input
            type="text"
            value={username}
            onChange={(e) => setUsername(e.target.value)}
            required
          />
        </div>

        <div className="form-group">
          <label>Password</label>
          <input
            type="password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            required
          />
        </div>

        <button type="submit" className="btn btn-primary" style={{ width: '100%' }} disabled={loading}>
          {loading ? 'Signing in...' : 'Login'}
        </button>
      </form>

      <div className="demo-box">
        <strong>Quick Demo Accounts (RBAC):</strong>
        <div className="demo-actions">
          <button type="button" className="btn btn-secondary" onClick={() => fillDemo('auditor', 'auditor123')}>
            Auditor (Full Access)
          </button>
          <button type="button" className="btn btn-secondary" onClick={() => fillDemo('officer', 'officer123')}>
            Officer (Upload &amp; View)
          </button>
        </div>
      </div>
    </div>
  );
}

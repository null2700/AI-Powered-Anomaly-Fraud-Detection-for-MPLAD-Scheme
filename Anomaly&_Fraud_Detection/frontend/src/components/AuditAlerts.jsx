import React, { useState } from 'react';
import { api } from '../api';

export default function AuditAlerts({ alerts, logs, userRole, onRefresh }) {
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');
  const [running, setRunning] = useState(false);

  const isAuditor = userRole === 'ROLE_AUDITOR';

  const handleRunAudit = async () => {
    setError('');
    setMessage('');
    setRunning(true);
    try {
      const log = await api.runAuditNow();
      setMessage(`Audit complete! Scanned ${log.totalRecordsScanned} works: ${log.duplicatesFound} duplicates, ${log.aiAnomaliesFound} AI anomalies.`);
      onRefresh();
    } catch (err) {
      setError(err.message);
    } finally {
      setRunning(false);
    }
  };

  const handleResolve = async (id) => {
    setError('');
    setMessage('');
    try {
      await api.resolveAlert(id);
      setMessage(`Alert #${id} marked as resolved.`);
      onRefresh();
    } catch (err) {
      setError(err.message);
    }
  };

  return (
    <div>
      <div className="card">
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '14px', flexWrap: 'wrap', gap: '10px' }}>
          <h2 style={{ marginBottom: 0 }}>Audit Alerts (RBAC: Auditors Can Resolve &amp; Run Audits)</h2>
          <button
            className="btn btn-primary"
            onClick={handleRunAudit}
            disabled={!isAuditor || running}
            title={isAuditor ? 'Run full duplicate + AI scan now' : 'Only ROLE_AUDITOR can trigger manual audits'}
          >
            {running ? 'Running Audit...' : 'Run Audit Now (Auditor Only)'}
          </button>
        </div>

        {!isAuditor && (
          <div className="alert-box alert-info">
            You are logged in as <strong>ROLE_OFFICER</strong>. Officers have read-only access here; only <strong>ROLE_AUDITOR</strong> can run audits or resolve alerts.
          </div>
        )}
        {message && <div className="alert-box alert-success">{message}</div>}
        {error && <div className="alert-box alert-error">{error}</div>}

        <table>
          <thead>
            <tr>
              <th>ID</th>
              <th>Type</th>
              <th>Severity</th>
              <th>Bill #</th>
              <th>Alert Message</th>
              <th>Status</th>
              <th>Action</th>
            </tr>
          </thead>
          <tbody>
            {alerts.map((a) => (
              <tr key={a.id}>
                <td>#{a.id}</td>
                <td><span className="pill pill-blue">{a.alertType}</span></td>
                <td>
                  <span className={`pill ${a.severity === 'HIGH' ? 'pill-red' : 'pill-amber'}`}>
                    {a.severity}
                  </span>
                </td>
                <td><strong>{a.work ? a.work.billNumber : '-'}</strong></td>
                <td>{a.message}</td>
                <td>
                  {a.resolved
                    ? <span className="pill pill-green">Resolved by {a.resolvedBy}</span>
                    : <span className="pill pill-red">Open</span>}
                </td>
                <td>
                  {!a.resolved && isAuditor && (
                    <button className="btn btn-success" onClick={() => handleResolve(a.id)}>
                      Resolve
                    </button>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {/* Scheduled & Manual Audit Run History */}
      <div className="card">
        <h2>Audit Run History (@Scheduled + Manual Runs)</h2>
        <table>
          <thead>
            <tr>
              <th>Run Time</th>
              <th>Triggered By</th>
              <th>Records Scanned</th>
              <th>Duplicates</th>
              <th>AI Anomalies</th>
              <th>Notes</th>
            </tr>
          </thead>
          <tbody>
            {logs.length === 0 ? (
              <tr>
                <td colSpan="6" style={{ color: '#64748b' }}>
                  No audit runs logged yet. Click &ldquo;Run Audit Now&rdquo; as an Auditor or wait for the @Scheduled job.
                </td>
              </tr>
            ) : (
              logs.map((l) => (
                <tr key={l.id}>
                  <td>{l.runTime ? l.runTime.replace('T', ' ').slice(0, 19) : '-'}</td>
                  <td><strong>{l.triggeredBy}</strong></td>
                  <td>{l.totalRecordsScanned}</td>
                  <td>{l.duplicatesFound}</td>
                  <td>{l.aiAnomaliesFound}</td>
                  <td>{l.notes}</td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
}

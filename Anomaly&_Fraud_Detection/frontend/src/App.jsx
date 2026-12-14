import React, { useEffect, useState } from 'react';
import { api } from './api';
import Login from './components/Login';
import Dashboard from './components/Dashboard';
import UploadSheet from './components/UploadSheet';
import WorksTable from './components/WorksTable';
import AuditAlerts from './components/AuditAlerts';

export default function App() {
  const [user, setUser] = useState(() => {
    const saved = localStorage.getItem('mplad_user');
    return saved ? JSON.parse(saved) : null;
  });

  const [activeTab, setActiveTab] = useState('dashboard');
  const [summary, setSummary] = useState(null);
  const [works, setWorks] = useState([]);
  const [alerts, setAlerts] = useState([]);
  const [logs, setLogs] = useState([]);
  const [aiUp, setAiUp] = useState(false);

  const loadAllData = async () => {
    try {
      const [sumData, worksData, alertsData, logsData, aiStatus] = await Promise.all([
        api.getSummary(),
        api.getWorks(),
        api.getAlerts(),
        api.getAuditLogs(),
        api.getAiStatus()
      ]);
      setSummary(sumData);
      setWorks(worksData);
      setAlerts(alertsData);
      setLogs(logsData);
      setAiUp(Boolean(aiStatus && aiStatus.aiServiceUp));
    } catch (err) {
      console.error('Error loading dashboard data:', err);
    }
  };

  useEffect(() => {
    if (user) {
      loadAllData();
    }
  }, [user]);

  const handleLogout = () => {
    localStorage.removeItem('mplad_token');
    localStorage.removeItem('mplad_user');
    setUser(null);
  };

  if (!user) {
    return <Login onLoginSuccess={setUser} />;
  }

  return (
    <div>
      <header className="topbar">
        <h1>MPLAD Scheme &mdash; AI Anomaly &amp; Fraud Detection</h1>
        <div className="topbar-right">
          <span className={`pill ${aiUp ? 'pill-green' : 'pill-red'}`}>
            Python AI: {aiUp ? 'ONLINE' : 'OFFLINE'}
          </span>
          <span className="pill pill-blue">{user.fullName} ({user.role})</span>
          <button className="btn btn-secondary" onClick={handleLogout}>Logout</button>
        </div>
      </header>

      <main className="container">
        <div className="tabs">
          <button
            className={`tab-btn ${activeTab === 'dashboard' ? 'active' : ''}`}
            onClick={() => setActiveTab('dashboard')}
          >
            Dashboard
          </button>
          <button
            className={`tab-btn ${activeTab === 'upload' ? 'active' : ''}`}
            onClick={() => setActiveTab('upload')}
          >
            Upload CSV Sheet
          </button>
          <button
            className={`tab-btn ${activeTab === 'works' ? 'active' : ''}`}
            onClick={() => setActiveTab('works')}
          >
            All Works ({works.length})
          </button>
          <button
            className={`tab-btn ${activeTab === 'alerts' ? 'active' : ''}`}
            onClick={() => setActiveTab('alerts')}
          >
            Audit Alerts ({alerts.filter(a => !a.resolved).length} Open)
          </button>
        </div>

        {activeTab === 'dashboard' && <Dashboard summary={summary} />}
        {activeTab === 'upload' && <UploadSheet onUploadDone={loadAllData} />}
        {activeTab === 'works' && <WorksTable works={works} />}
        {activeTab === 'alerts' && (
          <AuditAlerts
            alerts={alerts}
            logs={logs}
            userRole={user.role}
            onRefresh={loadAllData}
          />
        )}
      </main>
    </div>
  );
}

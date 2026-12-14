import React from 'react';

function formatMoney(amount) {
  return '₹' + Number(amount || 0).toLocaleString('en-IN');
}

export default function Dashboard({ summary }) {
  if (!summary) {
    return <div className="card">Loading dashboard summary...</div>;
  }

  return (
    <div>
      {/* Top KPI Cards */}
      <div className="kpi-grid">
        <div className="kpi-card">
          <div className="kpi-label">Total MPLAD Works</div>
          <div className="kpi-value">{summary.totalWorks}</div>
        </div>
        <div className="kpi-card ok">
          <div className="kpi-label">Total Allocated</div>
          <div className="kpi-value">{formatMoney(summary.totalAllocatedAmount)}</div>
        </div>
        <div className="kpi-card">
          <div className="kpi-label">Total Actual Spend</div>
          <div className="kpi-value">{formatMoney(summary.totalActualSpend)}</div>
        </div>
        <div className="kpi-card danger">
          <div className="kpi-label">AI Flagged Anomalies</div>
          <div className="kpi-value">{summary.totalAnomalies}</div>
        </div>
        <div className="kpi-card warn">
          <div className="kpi-label">Duplicate Bills</div>
          <div className="kpi-value">{summary.totalDuplicates}</div>
        </div>
        <div className="kpi-card danger">
          <div className="kpi-label">Open Audit Alerts</div>
          <div className="kpi-value">{summary.openAlerts}</div>
        </div>
      </div>

      {/* Constituency Spending Breakdown (Java Streams + Map) */}
      <div className="card">
        <h2>Constituency Spending Summary (Grouped by Java Streams &amp; Map)</h2>
        <table>
          <thead>
            <tr>
              <th>Constituency</th>
              <th>State</th>
              <th>Total Works</th>
              <th>Allocated Budget</th>
              <th>Actual Spend</th>
              <th>Flagged Works</th>
            </tr>
          </thead>
          <tbody>
            {(summary.constituencyBreakdown || []).map((row) => (
              <tr key={row.constituencyName}>
                <td><strong>{row.constituencyName}</strong></td>
                <td>{row.state}</td>
                <td>{row.totalWorks}</td>
                <td>{formatMoney(row.totalAllocated)}</td>
                <td>{formatMoney(row.totalSpent)}</td>
                <td>
                  {row.flaggedWorks > 0
                    ? <span className="pill pill-red">{row.flaggedWorks} Flagged</span>
                    : <span className="pill pill-green">Clean</span>}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {/* Top Risky Works (Java PriorityQueue) */}
      <div className="card">
        <h2>Top Risky / Highest-Spend Works (Ranked by Java PriorityQueue)</h2>
        <table>
          <thead>
            <tr>
              <th>Bill #</th>
              <th>Project Title</th>
              <th>Constituency</th>
              <th>Allocated vs Spend</th>
              <th>AI Score</th>
              <th>Reason / Status</th>
            </tr>
          </thead>
          <tbody>
            {(summary.topRiskyWorks || []).map((work) => (
              <tr key={work.id}>
                <td><strong>{work.billNumber}</strong></td>
                <td>{work.projectTitle}</td>
                <td>{work.constituency ? work.constituency.name : '-'}</td>
                <td>
                  {formatMoney(work.allocatedAmount)} &rarr; <strong>{formatMoney(work.actualSpend)}</strong>
                </td>
                <td>
                  <span className={`pill ${work.anomalyScore >= 0.5 ? 'pill-red' : 'pill-green'}`}>
                    {work.anomalyScore}
                  </span>
                </td>
                <td>
                  {work.duplicateFlag && <span className="pill pill-amber" style={{ marginRight: '6px' }}>DUPLICATE</span>}
                  <span style={{ fontSize: '12.5px', color: '#475569' }}>
                    {work.anomalyReason || 'Not scanned yet'}
                  </span>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}

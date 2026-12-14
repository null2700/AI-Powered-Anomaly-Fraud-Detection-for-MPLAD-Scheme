import React, { useState } from 'react';

function formatMoney(amount) {
  return '₹' + Number(amount || 0).toLocaleString('en-IN');
}

export default function WorksTable({ works }) {
  const [onlyFlagged, setOnlyFlagged] = useState(false);

  const visibleWorks = onlyFlagged
    ? works.filter((w) => w.anomalyFlag || w.duplicateFlag)
    : works;

  return (
    <div className="card">
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '14px' }}>
        <h2 style={{ marginBottom: 0 }}>MPLAD Works &amp; AI Fraud Flags ({visibleWorks.length})</h2>
        <label style={{ fontSize: '13.5px', cursor: 'pointer' }}>
          <input
            type="checkbox"
            checked={onlyFlagged}
            onChange={(e) => setOnlyFlagged(e.target.checked)}
            style={{ marginRight: '6px' }}
          />
          Show Flagged / Duplicate Only
        </label>
      </div>

      <table>
        <thead>
          <tr>
            <th>Bill #</th>
            <th>Project</th>
            <th>Constituency</th>
            <th>Vendor</th>
            <th>Allocated</th>
            <th>Actual Spend</th>
            <th>Flags</th>
            <th>AI Reason</th>
          </tr>
        </thead>
        <tbody>
          {visibleWorks.map((w) => (
            <tr key={w.id}>
              <td><strong>{w.billNumber}</strong></td>
              <td>
                <div>{w.projectTitle}</div>
                <small style={{ color: '#64748b' }}>{w.category} &bull; {w.status}</small>
              </td>
              <td>{w.constituency ? w.constituency.name : '-'}</td>
              <td>{w.vendor ? w.vendor.name : '-'}</td>
              <td>{formatMoney(w.allocatedAmount)}</td>
              <td>{formatMoney(w.actualSpend)}</td>
              <td>
                {w.anomalyFlag && <span className="pill pill-red" style={{ marginRight: '4px' }}>AI ANOMALY ({w.anomalyScore})</span>}
                {w.duplicateFlag && <span className="pill pill-amber">DUPLICATE</span>}
                {!w.anomalyFlag && !w.duplicateFlag && <span className="pill pill-green">NORMAL</span>}
              </td>
              <td style={{ fontSize: '12.5px', color: '#475569' }}>
                {w.anomalyReason || '-'}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

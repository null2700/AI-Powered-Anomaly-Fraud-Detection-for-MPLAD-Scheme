import React, { useState } from 'react';
import { api } from '../api';

export default function UploadSheet({ onUploadDone }) {
  const [file, setFile] = useState(null);
  const [uploading, setUploading] = useState(false);
  const [result, setResult] = useState(null);
  const [error, setError] = useState('');

  const handleUpload = async (e) => {
    e.preventDefault();
    if (!file) {
      setError('Please select a .csv file first.');
      return;
    }
    setError('');
    setResult(null);
    setUploading(true);
    try {
      const data = await api.uploadCsv(file);
      setResult(data);
      if (onUploadDone) onUploadDone();
    } catch (err) {
      setError(err.message);
    } finally {
      setUploading(false);
    }
  };

  return (
    <div className="card">
      <h2>Upload MPLAD Financial Sheet (.csv)</h2>
      <p style={{ fontSize: '13.5px', color: '#475569', marginBottom: '14px' }}>
        Spring Boot validates rows in parallel using <code>ExecutorService</code> threads, catches bad rows
        with <code>MalformedRecordException</code>, detects duplicate bills, and calls the Python FastAPI
        <code>IsolationForest</code> model. Try uploading <code>sample-data/mplad_works_sample.csv</code>!
      </p>

      {error && <div className="alert-box alert-error">{error}</div>}

      <form onSubmit={handleUpload} style={{ display: 'flex', gap: '12px', alignItems: 'center', flexWrap: 'wrap' }}>
        <input
          type="file"
          accept=".csv"
          onChange={(e) => setFile(e.target.files[0] || null)}
        />
        <button type="submit" className="btn btn-primary" disabled={uploading}>
          {uploading ? 'Validating & Analyzing...' : 'Upload & Run AI Check'}
        </button>
      </form>

      {result && (
        <div style={{ marginTop: '20px' }}>
          <div className="alert-box alert-success">
            <strong>Batch Processing Complete!</strong> Processed {result.totalRowsProcessed} rows &mdash;{' '}
            Saved <strong>{result.savedRows}</strong> valid works.
          </div>

          <div className="kpi-grid">
            <div className="kpi-card ok">
              <div className="kpi-label">Saved Rows</div>
              <div className="kpi-value">{result.savedRows}</div>
            </div>
            <div className="kpi-card warn">
              <div className="kpi-label">Malformed Rows</div>
              <div className="kpi-value">{result.malformedRowsCount}</div>
            </div>
            <div className="kpi-card danger">
              <div className="kpi-label">Duplicate Bills</div>
              <div className="kpi-value">{result.duplicateBillsDetected}</div>
            </div>
            <div className="kpi-card danger">
              <div className="kpi-label">AI Anomalies</div>
              <div className="kpi-value">{result.aiAnomaliesDetected}</div>
            </div>
          </div>

          {!result.aiServiceConnected && (
            <div className="alert-box alert-error">
              Note: Python AI service (port 8000) was offline during this upload, so only duplicate &amp; validation checks ran.
            </div>
          )}

          {result.errors && result.errors.length > 0 && (
            <div className="alert-box alert-error">
              <strong>Malformed Records Caught by Custom Exception:</strong>
              <ul style={{ marginLeft: '18px', marginTop: '6px' }}>
                {result.errors.map((err, idx) => (
                  <li key={idx}>{err}</li>
                ))}
              </ul>
            </div>
          )}
        </div>
      )}
    </div>
  );
}

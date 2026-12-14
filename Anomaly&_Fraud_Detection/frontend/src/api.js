// Simple API helper to talk to Spring Boot backend on http://localhost:8080

const API_BASE = 'http://localhost:8080/api';

function getAuthHeaders(isFormData = false) {
  const token = localStorage.getItem('mplad_token');
  const headers = {};
  if (!isFormData) {
    headers['Content-Type'] = 'application/json';
  }
  if (token) {
    headers['Authorization'] = `Bearer ${token}`;
  }
  return headers;
}

async function handleResponse(res) {
  const text = await res.text();
  let data = null;
  try {
    data = text ? JSON.parse(text) : null;
  } catch {
    data = { message: text };
  }

  if (!res.ok) {
    const msg = (data && data.message) ? data.message : `Request failed (${res.status})`;
    throw new Error(msg);
  }
  return data;
}

export const api = {
  login: async (username, password) => {
    const res = await fetch(`${API_BASE}/auth/login`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ username, password })
    });
    return handleResponse(res);
  },

  getSummary: async () => {
    const res = await fetch(`${API_BASE}/works/summary`, {
      headers: getAuthHeaders()
    });
    return handleResponse(res);
  },

  getWorks: async () => {
    const res = await fetch(`${API_BASE}/works`, {
      headers: getAuthHeaders()
    });
    return handleResponse(res);
  },

  getAiStatus: async () => {
    const res = await fetch(`${API_BASE}/works/ai-status`, {
      headers: getAuthHeaders()
    });
    return handleResponse(res);
  },

  uploadCsv: async (file) => {
    const formData = new FormData();
    formData.append('file', file);
    const res = await fetch(`${API_BASE}/works/upload`, {
      method: 'POST',
      headers: getAuthHeaders(true),
      body: formData
    });
    return handleResponse(res);
  },

  getAlerts: async () => {
    const res = await fetch(`${API_BASE}/audit/alerts`, {
      headers: getAuthHeaders()
    });
    return handleResponse(res);
  },

  getAuditLogs: async () => {
    const res = await fetch(`${API_BASE}/audit/logs`, {
      headers: getAuthHeaders()
    });
    return handleResponse(res);
  },

  runAuditNow: async () => {
    const res = await fetch(`${API_BASE}/audit/run`, {
      method: 'POST',
      headers: getAuthHeaders()
    });
    return handleResponse(res);
  },

  resolveAlert: async (alertId) => {
    const res = await fetch(`${API_BASE}/audit/alerts/${alertId}/resolve`, {
      method: 'PUT',
      headers: getAuthHeaders()
    });
    return handleResponse(res);
  }
};

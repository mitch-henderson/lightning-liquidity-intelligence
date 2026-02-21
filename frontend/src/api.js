const apiFetch = async (url, options = {}) => {
  const token = localStorage.getItem('token');
  const headers = { 'Content-Type': 'application/json', ...options.headers };
  if (token) headers['Authorization'] = `Bearer ${token}`;
  const res = await fetch(url, { ...options, headers });
  if (res.status === 401) {
    localStorage.removeItem('token');
    window.location.href = '/login';
    throw new Error('Unauthorized');
  }
  if (!res.ok) {
    const body = await res.json().catch(() => ({}));
    throw new Error(body.message || body.error || `Request failed (${res.status})`);
  }
  if (res.status === 204) return null;
  return res.json();
};

export const login = (email, password) =>
  apiFetch('/api/auth/login', { method: 'POST', body: JSON.stringify({ email, password }) });

export const register = (email, password, fullName, accountName) =>
  apiFetch('/api/auth/register', { method: 'POST', body: JSON.stringify({ email, password, fullName, accountName }) });

export const getNodes = () => apiFetch('/api/nodes');

export const createNode = (pubkey, name) =>
  apiFetch('/api/nodes', { method: 'POST', body: JSON.stringify({ pubkey, name }) });

export const generateToken = (nodeId) =>
  apiFetch(`/api/nodes/${nodeId}/generate-token`, { method: 'POST' });

export const getOverview = (nodeId) => apiFetch(`/api/nodes/${nodeId}/overview`);

export const getChannels = (nodeId, sortBy = 'imbalance') =>
  apiFetch(`/api/nodes/${nodeId}/channels?sortBy=${sortBy}`);

export const getOpportunities = (nodeId) => apiFetch(`/api/nodes/${nodeId}/opportunities`);

export const getAlerts = (nodeId) => apiFetch(`/api/nodes/${nodeId}/alerts`);

export const getRebalancePlans = (nodeId) => apiFetch(`/api/nodes/${nodeId}/rebalance-plans`);

export const createRebalancePlan = (nodeId) =>
  apiFetch(`/api/nodes/${nodeId}/rebalance-plans`, { method: 'POST' });

export const approvePlan = (nodeId, planId) =>
  apiFetch(`/api/nodes/${nodeId}/rebalance-plans/${planId}/approve`, { method: 'POST' });

export const executePlan = (nodeId, planId) =>
  apiFetch(`/api/nodes/${nodeId}/rebalance-plans/${planId}/execute`, { method: 'POST' });

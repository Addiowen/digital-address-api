const BASE_URL = process.env.REACT_APP_API_URL || 'http://localhost:8080';

/**
 * Central fetch wrapper.
 * - Always sends JWT (Bearer) when present.
 * - Only sends X-API-Key for tenant-scoped endpoints (/api/v1/addresses, /api/v1/addresses/*).
 *   Admin routes (/api/v1/admin/**) never receive the API key header — this prevents a
 *   stale key in localStorage from intercepting the login request or admin calls.
 */
async function request(endpoint, options = {}) {
  const token  = localStorage.getItem('admin_token');
  const apiKey = localStorage.getItem('active_api_key');

  // Only attach X-API-Key for tenant-scoped routes
  const isTenantRoute = endpoint.startsWith('/api/v1/addresses');
  
  const res = await fetch(`${BASE_URL}${endpoint}`, {
    headers: {
      'Content-Type': 'application/json',
      ...(token                      ? { Authorization: `Bearer ${token}` } : {}),
      ...(apiKey && isTenantRoute    ? { 'X-API-Key': apiKey }              : {}),
      ...options.headers,
    },
    ...options,
  });

  if (!res.ok) {
    const error = await res.json().catch(() => ({}));
    throw new Error(error?.error?.message || `HTTP ${res.status}`);
  }
  return res.json();
}

export const api = {
  login: (email, password) =>
    request('/api/v1/admin/auth/login', {
      method: 'POST',
      body: JSON.stringify({ email, password }),
    }),

  getStats: () => request('/api/v1/admin/stats'),

  listTenants: (page = 0, size = 20) =>
    request(`/api/v1/admin/tenants?page=${page}&size=${size}`),

  getTenant: (id) =>
    request(`/api/v1/admin/tenants/${id}`),

  createTenant: (data) =>
    request('/api/v1/admin/tenants', { method: 'POST', body: JSON.stringify(data) }),

  suspendTenant: (id) =>
    request(`/api/v1/admin/tenants/${id}/suspend`, { method: 'PATCH' }),

  // Admin — all addresses across all tenants (JWT, no API key)
  listAllAddresses: (tenantId = null, page = 0, size = 20) => {
    const tid = tenantId ? `&tenantId=${tenantId}` : '';
    return request(`/api/v1/admin/addresses?page=${page}&size=${size}${tid}`);
  },

  // Tenant-scoped — sends X-API-Key from localStorage
  listAddresses: (page = 0, size = 20) =>
    request(`/api/v1/addresses?page=${page}&size=${size}`),

  setActiveApiKey: (key) => {
    if (key) localStorage.setItem('active_api_key', key);
    else     localStorage.removeItem('active_api_key');
  },

  getActiveApiKey: () => localStorage.getItem('active_api_key'),
};

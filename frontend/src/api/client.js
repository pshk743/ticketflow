const API_URL = import.meta.env.VITE_API_URL || 'http://localhost:8000';

const ACCESS_KEY = 'tf_token';
const REFRESH_KEY = 'tf_refresh';

let unauthorizedHandler = null;
let refreshPromise = null;

export function setUnauthorizedHandler(handler) {
  unauthorizedHandler = handler;
}

export function getAccessToken() {
  return localStorage.getItem(ACCESS_KEY);
}

export function getRefreshToken() {
  return localStorage.getItem(REFRESH_KEY);
}

export function saveTokens({ token, refreshToken }) {
  if (token) localStorage.setItem(ACCESS_KEY, token);
  if (refreshToken) localStorage.setItem(REFRESH_KEY, refreshToken);
}

export function clearTokens() {
  localStorage.removeItem(ACCESS_KEY);
  localStorage.removeItem(REFRESH_KEY);
}

function notifyUnauthorized() {
  clearTokens();
  if (unauthorizedHandler) unauthorizedHandler();
}

async function refreshAccessToken() {
  const refreshToken = getRefreshToken();
  if (!refreshToken) {
    notifyUnauthorized();
    throw Object.assign(new Error('Сессия истекла'), { status: 401 });
  }

  const res = await fetch(`${API_URL}/api/auth/refresh`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ refreshToken }),
  });

  const text = await res.text();
  let data = null;
  if (text) {
    try {
      data = JSON.parse(text);
    } catch {
      data = text;
    }
  }

  if (!res.ok) {
    notifyUnauthorized();
    const message =
      (typeof data === 'object' && data && (data.message || data.error)) ||
      'Сессия истекла';
    throw Object.assign(new Error(message), { status: 401, data });
  }

  saveTokens({ token: data.token, refreshToken: data.refreshToken });
  return data.token;
}

function refreshOnce() {
  if (!refreshPromise) {
    refreshPromise = refreshAccessToken().finally(() => {
      refreshPromise = null;
    });
  }
  return refreshPromise;
}

async function parseBody(res) {
  const text = await res.text();
  if (!text) return null;
  try {
    return JSON.parse(text);
  } catch {
    return text;
  }
}

function toError(res, data) {
  const message =
    (typeof data === 'object' && data && (data.message || data.error)) ||
    (typeof data === 'string' && data) ||
    `HTTP ${res.status}`;
  const err = new Error(message);
  err.status = res.status;
  err.data = data;
  return err;
}

export async function api(path, { method = 'GET', body, auth = true, _retried = false } = {}) {
  const headers = { 'Content-Type': 'application/json' };
  if (auth) {
    const token = getAccessToken();
    if (token) headers.Authorization = `Bearer ${token}`;
  }

  const res = await fetch(`${API_URL}${path}`, {
    method,
    headers,
    body: body != null ? JSON.stringify(body) : undefined,
  });

  if (res.status === 401 && auth && !_retried) {
    await refreshOnce();
    return api(path, { method, body, auth, _retried: true });
  }

  const data = await parseBody(res);

  if (!res.ok) {
    if (res.status === 401 && auth) notifyUnauthorized();
    throw toError(res, data);
  }

  return data;
}

export const authApi = {
  login: (email, password) =>
    api('/api/auth/login', { method: 'POST', body: { email, password }, auth: false }),
  register: (username, email, password) =>
    api('/api/auth/register', { method: 'POST', body: { username, email, password }, auth: false }),
  refresh: (refreshToken) =>
    api('/api/auth/refresh', { method: 'POST', body: { refreshToken }, auth: false }),
};

export const userApi = {
  get: (id) => api(`/api/users/${id}`),
  update: (id, body) => api(`/api/users/${id}`, { method: 'PATCH', body }),
};

export const concertApi = {
  list: () => api('/api/concerts', { auth: false }),
  get: (id) => api(`/api/concerts/${id}`, { auth: false }),
  seats: (id) => api(`/api/concerts/${id}/seats`, { auth: false }),
};

export const ticketApi = {
  mine: () => api('/api/tickets/mine'),
  get: (id) => api(`/api/tickets/${id}`),
  reserve: (id) => api(`/api/tickets/${id}/reserve`, { method: 'POST' }),
  cancel: (id) => api(`/api/tickets/${id}/cancel`, { method: 'POST' }),
};

export const paymentApi = {
  process: (ticketId, amount, paymentMethod = 'CARD') =>
    api('/api/payments/process', {
      method: 'POST',
      body: { ticketId, amount, paymentMethod },
    }),
  history: () => api('/api/payments/history'),
};

export async function waitForTicketStatus(ticketId, { target = 'PAID', timeoutMs = 20000, intervalMs = 800 } = {}) {
  const start = Date.now();
  while (Date.now() - start < timeoutMs) {
    const ticket = await ticketApi.get(ticketId);
    if (ticket.status === target) return ticket;
    if (ticket.status === 'RESERVED' && target === 'PAID') {
      // still pending kafka
    }
    await new Promise((r) => setTimeout(r, intervalMs));
  }
  return ticketApi.get(ticketId);
}

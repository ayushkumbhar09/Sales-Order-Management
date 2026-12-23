import { API_URL } from './config.js';

const KEY = 'session';

export const session = {
  get() {
    try { return JSON.parse(sessionStorage.getItem(KEY)); } catch { return null; }
  },
  set(value) { sessionStorage.setItem(KEY, JSON.stringify(value)); },
  clear() { sessionStorage.removeItem(KEY); },
  isAdmin() { return this.get()?.role === 'ADMIN'; },
};

export class ApiError extends Error {
  constructor(message, status) { super(message); this.status = status; }
}

export async function api(path, { method = 'GET', body } = {}) {
  const headers = {};
  if (body) headers['Content-Type'] = 'application/json';
  const user = session.get();
  // Public endpoints are called without a token, so an expired one cannot break them.
  const isPublic = path === '/api/dashboard' || path === '/api/auth/login';
  if (user && !isPublic) headers.Authorization = `Bearer ${user.token}`;

  let response;
  try {
    response = await fetch(API_URL + path, { method, headers, body: body && JSON.stringify(body) });
  } catch {
    throw new ApiError('Cannot reach the server.', 0);
  }
  if (response.ok) return response.json();

  const problem = await response.json().catch(() => ({}));
  if (response.status === 401 && !isPublic) {
    session.clear();
    window.dispatchEvent(new Event('session-ended'));
  }
  const fallback = response.status === 403 ? 'Your account is not allowed to do this.' : 'The request failed.';
  throw new ApiError(problem.detail || fallback, response.status);
}

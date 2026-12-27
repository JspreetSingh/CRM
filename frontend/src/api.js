const BASE_URL =
  import.meta.env.VITE_API_BASE_URL ??
  (import.meta.env.DEV ? 'http://localhost:8080' : '');
const AUTH_KEY = 'recruit_crm_auth';

export function getStoredAuth() {
  try {
    const raw = localStorage.getItem(AUTH_KEY);
    return raw ? JSON.parse(raw) : null;
  } catch {
    return null;
  }
}

export function setStoredAuth(auth) {
  localStorage.setItem(AUTH_KEY, JSON.stringify(auth));
}

export function clearStoredAuth() {
  localStorage.removeItem(AUTH_KEY);
}

let telemetryListener = null;
export function onGatewayTelemetry(listener) {
  telemetryListener = listener;
}

export class ApiError extends Error {
  constructor(status, message, fieldErrors = null, requestId = null) {
    super(message);
    this.status = status;
    this.fieldErrors = fieldErrors;
    this.requestId = requestId;
  }
}

async function request(path, { method = 'GET', body, token } = {}) {
  const headers = { Accept: 'application/json' };
  if (body !== undefined) headers['Content-Type'] = 'application/json';
  if (token) headers['Authorization'] = `Bearer ${token}`;

  let res;
  try {
    res = await fetch(`${BASE_URL}${path}`, {
      method,
      headers,
      body: body !== undefined ? JSON.stringify(body) : undefined
    });
  } catch {
    throw new ApiError(
      0,
      `Cannot reach API Gateway at ${BASE_URL}. Make sure api-gateway (:8080) and candidate-service (:8081) are running.`
    );
  }

  const requestId = res.headers.get('X-Request-Id');
  const rateLimit = res.headers.get('X-RateLimit-Limit');
  const rateRemaining = res.headers.get('X-RateLimit-Remaining');
  if (telemetryListener && (requestId || rateLimit)) {
    telemetryListener({
      requestId,
      rateLimit: rateLimit ? Number(rateLimit) : null,
      rateRemaining: rateRemaining !== null ? Number(rateRemaining) : null,
      status: res.status,
      method,
      path: path.split('?')[0],
      updatedAt: Date.now()
    });
  }

  if (res.status === 204) return null;

  const text = await res.text();
  let data = null;
  try {
    data = text ? JSON.parse(text) : null;
  } catch {
    data = null;
  }

  if (!res.ok) {
    throw new ApiError(
      res.status,
      data?.message || `Request failed with status ${res.status}`,
      data?.fieldErrors || null,
      requestId || data?.requestId || null
    );
  }

  return data;
}

export const api = {
  login: (email, password) =>
    request('/api/v1/auth/login', { method: 'POST', body: { email, password } }),

  register: (email, password) =>
    request('/api/v1/auth/register', { method: 'POST', body: { email, password } }),

  listCandidates: (params, token) => {
    const query = new URLSearchParams();
    Object.entries(params || {}).forEach(([k, v]) => {
      if (v !== '' && v !== null && v !== undefined) {
        query.append(k, String(v));
      }
    });
    const qs = query.toString();
    return request(`/api/v1/candidates${qs ? `?${qs}` : ''}`, { token });
  },

  getCandidate: (id, token) =>
    request(`/api/v1/candidates/${id}`, { token }),

  createCandidate: (payload, token) =>
    request('/api/v1/candidates', { method: 'POST', body: payload, token }),

  updateCandidate: (id, payload, token) =>
    request(`/api/v1/candidates/${id}`, { method: 'PUT', body: payload, token }),

  deleteCandidate: (id, token) =>
    request(`/api/v1/candidates/${id}`, { method: 'DELETE', token }),

  withdrawCandidate: (id, token) =>
    request(`/api/v1/candidates/${id}/withdraw`, { method: 'POST', token }),

  listSkills: (token) =>
    request('/api/v1/skills', { token }),

  listUsers: (token) =>
    request('/api/v1/users', { token }),

  updateUserRole: (id, role, token) =>
    request(`/api/v1/users/${id}/role`, { method: 'PUT', body: { role }, token })
};

export const CANDIDATE_STATUSES = [
  'NEW',
  'SCREENING',
  'INTERVIEW',
  'OFFERED',
  'HIRED',
  'REJECTED',
  'WITHDRAWN'
];

export const USER_ROLES = ['ADMIN', 'ENTERPRISE', 'CANDIDATE'];

export const CANDIDATE_SOURCES = [
  'PORTAL',
  'LINKEDIN',
  'REFERRAL',
  'AGENCY',
  'DIRECT'
];

export const SKILL_PROFICIENCIES = ['BEGINNER', 'INTERMEDIATE', 'EXPERT'];

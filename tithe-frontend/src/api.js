import axios from 'axios';

const api = axios.create({ baseURL: import.meta.env.VITE_API_URL || 'http://localhost:8080/api' });

api.interceptors.request.use((cfg) => {
  const token = localStorage.getItem('token');
  if (token) cfg.headers.Authorization = `Bearer ${token}`;
  return cfg;
});

// Expired / invalid token -> back to login (but not for a failed login attempt itself)
api.interceptors.response.use(
  (r) => r,
  (err) => {
    if (err.response?.status === 401 && !err.config.url.includes('/auth/login')) {
      localStorage.removeItem('token');
      localStorage.removeItem('user');
      window.location.href = '/login';
    }
    return Promise.reject(err);
  }
);

/** Turns an axios error into { code, fields } using the back end's error format. */
export function errorInfo(err) {
  const d = err.response?.data;
  if (!err.response) return { code: 'NETWORK_ERROR', fields: {} };
  return { code: d?.code || 'UNKNOWN', fields: d?.fieldErrors || {} };
}

export default api;

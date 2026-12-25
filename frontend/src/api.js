import axios from 'axios';

const api = axios.create({
  baseURL: import.meta.env.VITE_API_URL || 'http://localhost:8080',
});

// Attach the login token to every request.
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

// If the token is missing or expired, send the person back to the login page.
api.interceptors.response.use(
  (response) => response,
  (error) => {
    const url = error.config?.url || '';
    const isLoginCall = url.includes('/api/auth/login') || url.includes('/api/auth/signup');
    if (error.response?.status === 401 && !isLoginCall) {
      localStorage.removeItem('token');
      localStorage.removeItem('user');
      if (window.location.pathname !== '/login') window.location.assign('/login');
    }
    return Promise.reject(error);
  }
);

export function errorMessage(error) {
  if (error.response?.data?.message) return error.response.data.message;
  if (!error.response) return 'Cannot reach the server. Check that the backend is running.';
  if (error.response.status === 403) return 'You do not have permission to do that.';
  return 'Something went wrong. Please try again.';
}

export default api;

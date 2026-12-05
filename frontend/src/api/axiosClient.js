import axios from 'axios';

export const BACKEND_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080';

const client = axios.create({
  baseURL: BACKEND_URL,
  withCredentials: true,   // send the JSESSIONID session cookie
  withXSRFToken: true,     // copy the XSRF-TOKEN cookie into the X-XSRF-TOKEN header (needed for POST/PUT/DELETE)
});

// Session expired while using the app -> back to login. (/api/auth/me is expected to 401 when logged out.)
client.interceptors.response.use(
  (response) => response,
  (error) => {
    const status = error.response?.status;
    const url = error.config?.url || '';
    if (status === 401 && !url.includes('/api/auth/me')) {
      window.location.assign('/login?error=session_expired');
    }
    return Promise.reject(error);
  }
);

export default client;

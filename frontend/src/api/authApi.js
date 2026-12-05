import client, { BACKEND_URL } from './axiosClient';

export const getCurrentUser = () => client.get('/api/auth/me').then((r) => r.data);
export const logoutRequest = () => client.post('/api/auth/logout');
export const googleLoginUrl = `${BACKEND_URL}/oauth2/authorization/google`;

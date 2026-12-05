import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// Port must match FRONTEND_URL on the backend (default http://localhost:5173) because of CORS + OAuth redirect.
export default defineConfig({
  plugins: [react()],
  server: { port: 5173, strictPort: true },
});

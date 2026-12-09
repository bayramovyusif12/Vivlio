import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// The backend has no CORS config, so dev (and preview) proxy /api to it.
const proxy = { '/api': process.env.VITE_API_TARGET || 'http://localhost:8080' };
export default defineConfig({ plugins: [react()], server: { proxy }, preview: { proxy } });

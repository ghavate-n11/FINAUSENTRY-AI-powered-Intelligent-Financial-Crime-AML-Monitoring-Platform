import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// Proxy API calls to the Spring Boot backend running on port 8080
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  }
});

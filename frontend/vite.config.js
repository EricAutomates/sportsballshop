import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";

// Dev-only convenience: when running `npm run dev` locally against a stack
// started with `docker compose up`, Nginx is already listening on :80 and
// doing all the /api/* routing to the right microservice. We just forward
// to it so the Vite dev server behaves the same as the built app.
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      "/api": {
        target: "http://localhost:80",
        changeOrigin: true,
      },
    },
  },
});

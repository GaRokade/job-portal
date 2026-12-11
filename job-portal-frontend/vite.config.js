import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";
import tailwindcss from "@tailwindcss/vite";

export default defineConfig({
  plugins: [react(), tailwindcss()],
  // strictPort: fail instead of silently moving to 5174, which CORS would then reject
  server: { port: 5173, strictPort: true },
});
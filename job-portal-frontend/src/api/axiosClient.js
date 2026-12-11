import axios from "axios";
import { clearSession, readSession, SESSION_EXPIRED_EVENT } from "../utils/session";

const axiosClient = axios.create({
  baseURL: import.meta.env.VITE_API_URL,
  timeout: 15000,
});

// Runs before every request: attach the JWT if we have one
axiosClient.interceptors.request.use((config) => {
  const session = readSession();
  if (session) {
    config.headers.Authorization = `Bearer ${session.accessToken}`;
  }
  return config;
});

// Runs on every response: a 401 from a protected URL means the token is missing, expired or tampered with
axiosClient.interceptors.response.use(
  (response) => response,
  (error) => {
    const status = error.response?.status;
    const url = error.config?.url ?? "";
    if (status === 401 && !url.startsWith("/auth/")) {   // a wrong password on /auth/login is not a logout
      clearSession();
      window.dispatchEvent(new Event(SESSION_EXPIRED_EVENT));
    }
    return Promise.reject(error);
  }
);

export default axiosClient;
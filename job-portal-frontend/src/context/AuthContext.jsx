import { createContext, useCallback, useContext, useEffect, useMemo, useState } from "react";
import * as authApi from "../api/authApi";
import { clearSession, readSession, SESSION_EXPIRED_EVENT, writeSession } from "../utils/session";

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  // the function form runs once, at start: restores a still-valid session after a page refresh
  const [session, setSession] = useState(() => readSession());

  const login = useCallback(async (email, password) => {
    const data = await authApi.login(email, password);
    const newSession = {
      accessToken: data.accessToken,
      expiresAt: Date.now() + data.expiresInSeconds * 1000,
      user: data.user,
    };
    writeSession(newSession);
    setSession(newSession);
    return data.user;
  }, []);

  const logout = useCallback(() => {
    clearSession();
    setSession(null);
  }, []);

  // the Axios interceptor fires this event when the server answers 401
  useEffect(() => {
    window.addEventListener(SESSION_EXPIRED_EVENT, logout);
    return () => window.removeEventListener(SESSION_EXPIRED_EVENT, logout);
  }, [logout]);

  const value = useMemo(
    () => ({ user: session?.user ?? null, isAuthenticated: Boolean(session), login, logout }),
    [session, login, logout]
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error("useAuth must be used inside <AuthProvider>");
  }
  return context;
}
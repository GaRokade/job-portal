const KEY = "jobportal.session";
export const SESSION_EXPIRED_EVENT = "jobportal:session-expired";

/** Returns { accessToken, expiresAt, user } or null. An expired or corrupt session is removed. */
export function readSession() {
  try {
    const raw = localStorage.getItem(KEY);
    if (!raw) return null;
    const session = JSON.parse(raw);
    if (!session.accessToken || !session.expiresAt || Date.now() >= session.expiresAt) {
      localStorage.removeItem(KEY);
      return null;
    }
    return session;
  } catch {
    localStorage.removeItem(KEY);
    return null;
  }
}

export function writeSession(session) {
  localStorage.setItem(KEY, JSON.stringify(session));
}

export function clearSession() {
  localStorage.removeItem(KEY);
}
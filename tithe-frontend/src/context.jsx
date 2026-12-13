import { createContext, useCallback, useContext, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { errorInfo } from './api';

// ---------- notifications (success / error toasts) ----------
const NotifyCtx = createContext(() => {});
let toastTimer;

export function NotifyProvider({ children }) {
  const [toast, setToast] = useState(null);
  const notify = useCallback((type, msg) => {
    setToast({ type, msg });
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => setToast(null), 4500);
  }, []);
  return (
    <NotifyCtx.Provider value={notify}>
      {children}
      {toast && (
        <div className={`toast ${toast.type}`} role="alert" onClick={() => setToast(null)}>
          {toast.msg}
        </div>
      )}
    </NotifyCtx.Provider>
  );
}
export const useNotify = () => useContext(NotifyCtx);

/** Returns a handler: shows a translated error toast and returns the server's field errors (codes). */
export function useApiErrors() {
  const { t } = useTranslation();
  const notify = useNotify();
  return (err) => {
    const { code, fields } = errorInfo(err);
    notify('error', t(`codes.${code}`, { defaultValue: t('codes.UNKNOWN') }));
    return fields;
  };
}

// ---------- authentication ----------
const AuthCtx = createContext(null);

export function AuthProvider({ children }) {
  const { i18n } = useTranslation();
  const [user, setUser] = useState(() => {
    try { return JSON.parse(localStorage.getItem('user') || 'null'); } catch { return null; }
  });

  const login = (data) => {
    localStorage.setItem('token', data.token);
    localStorage.setItem('user', JSON.stringify(data));
    setUser(data);
    if (data.language) i18n.changeLanguage(data.language);
  };
  const logout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    setUser(null);
  };
  return <AuthCtx.Provider value={{ user, login, logout }}>{children}</AuthCtx.Provider>;
}
export const useAuth = () => useContext(AuthCtx);

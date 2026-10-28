import { createContext, useContext, useEffect, useMemo, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { clearTokens, saveTokens, setUnauthorizedHandler } from '../api/client';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const navigate = useNavigate();
  const [user, setUser] = useState(() => {
    const raw = localStorage.getItem('tf_user');
    return raw ? JSON.parse(raw) : null;
  });

  const logout = () => {
    clearTokens();
    localStorage.removeItem('tf_user');
    setUser(null);
  };

  const login = (loginResponse) => {
    saveTokens({
      token: loginResponse.token,
      refreshToken: loginResponse.refreshToken,
    });
    const next = {
      userId: loginResponse.userId,
      username: loginResponse.username,
    };
    localStorage.setItem('tf_user', JSON.stringify(next));
    setUser(next);
  };

  const updateProfile = (partial) => {
    setUser((prev) => {
      if (!prev) return prev;
      const next = { ...prev, ...partial };
      localStorage.setItem('tf_user', JSON.stringify(next));
      return next;
    });
  };

  useEffect(() => {
    setUnauthorizedHandler(() => {
      localStorage.removeItem('tf_user');
      setUser(null);
      navigate('/login', {
        replace: true,
        state: { reason: 'session', from: window.location.pathname },
      });
    });
    return () => setUnauthorizedHandler(null);
  }, [navigate]);

  const value = useMemo(
    () => ({ user, login, logout, updateProfile, isAuthed: !!user }),
    [user],
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth outside AuthProvider');
  return ctx;
}

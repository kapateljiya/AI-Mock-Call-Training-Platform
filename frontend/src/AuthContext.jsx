import { createContext, useCallback, useContext, useEffect, useState } from 'react';
import api from './api';

const AuthContext = createContext(null);

export const homePathFor = (role) =>
  role === 'ADMIN' ? '/admin' : role === 'TRAINER' ? '/trainer' : '/trainee';

function readStoredUser() {
  try {
    return localStorage.getItem('token') ? JSON.parse(localStorage.getItem('user')) : null;
  } catch {
    return null;
  }
}

export function AuthProvider({ children }) {
  const [user, setUser] = useState(readStoredUser);
  const [ready, setReady] = useState(false);

  const saveSession = (data) => {
    localStorage.setItem('token', data.token);
    localStorage.setItem('user', JSON.stringify(data.user));
    setUser(data.user);
    return data.user;
  };

  // Re-reads the signed-in user from the server (role or organization may have changed).
  const refreshUser = useCallback(async () => {
    const { data } = await api.get('/api/auth/me');
    localStorage.setItem('user', JSON.stringify(data));
    setUser(data);
    return data;
  }, []);

  useEffect(() => {
    if (!localStorage.getItem('token')) {
      setUser(null);
      setReady(true);
      return;
    }
    refreshUser()
      .catch(() => {})
      .finally(() => setReady(true));
  }, [refreshUser]);

  const login = async (email, password) =>
    saveSession((await api.post('/api/auth/login', { email, password })).data);

  const signup = async (name, email, password) =>
    saveSession((await api.post('/api/auth/signup', { name, email, password })).data);

  const logout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    setUser(null);
  };

  if (!ready) return <div className="boot">Loading…</div>;

  return (
    <AuthContext.Provider value={{ user, login, signup, logout, refreshUser }}>
      {children}
    </AuthContext.Provider>
  );
}

export const useAuth = () => useContext(AuthContext);

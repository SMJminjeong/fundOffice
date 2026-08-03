import { createContext, useContext, useState, type ReactNode } from 'react';
import { api } from '../api/client';
import type { LoginResponse } from '../api/types';

interface AuthState {
  token: string | null;
  operatorName: string | null;
  roleCode: string | null;
}

interface AuthContextValue extends AuthState {
  login: (loginId: string, password: string) => Promise<void>;
  logout: () => void;
}

const AuthContext = createContext<AuthContextValue | null>(null);

function loadState(): AuthState {
  return {
    token: localStorage.getItem('token'),
    operatorName: localStorage.getItem('operatorName'),
    roleCode: localStorage.getItem('roleCode'),
  };
}

export function AuthProvider({ children }: { children: ReactNode }) {
  const [state, setState] = useState<AuthState>(loadState);

  async function login(loginId: string, password: string) {
    const res = await api.post<LoginResponse>('/api/auth/login', { loginId, password });
    localStorage.setItem('token', res.token);
    localStorage.setItem('operatorName', res.operatorName);
    localStorage.setItem('roleCode', res.roleCode);
    setState({ token: res.token, operatorName: res.operatorName, roleCode: res.roleCode });
  }

  function logout() {
    localStorage.removeItem('token');
    localStorage.removeItem('operatorName');
    localStorage.removeItem('roleCode');
    setState({ token: null, operatorName: null, roleCode: null });
  }

  return (
    <AuthContext.Provider value={{ ...state, login, logout }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used within AuthProvider');
  return ctx;
}

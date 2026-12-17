import { createContext, useContext, useState, type ReactNode } from 'react';
import { loginUser, registerUser } from '../api/auth';
import type { AuthUser, LoginRequest, RegisterRequest } from '../api/types';

interface AuthContextValue {
  user: AuthUser | null;
  token: string | null;
  isAuthenticated: boolean;
  login: (payload: LoginRequest) => Promise<void>;
  register: (payload: RegisterRequest) => Promise<void>;
  logout: () => void;
}

const AuthContext = createContext<AuthContextValue | undefined>(undefined);

const TOKEN_KEY = 'nexus_access_token';
const USER_KEY = 'nexus_user';

export function AuthProvider({ children }: { children: ReactNode }) {
  const [token, setToken] = useState<string | null>(() => localStorage.getItem(TOKEN_KEY));
  const [user, setUser] = useState<AuthUser | null>(() => {
    const saved = localStorage.getItem(USER_KEY);
    return saved ? (JSON.parse(saved) as AuthUser) : null;
  });

  const persistAuth = (accessToken: string, authUser: AuthUser) => {
    localStorage.setItem(TOKEN_KEY, accessToken);
    localStorage.setItem(USER_KEY, JSON.stringify(authUser));
    setToken(accessToken);
    setUser(authUser);
  };

  const login = async (payload: LoginRequest) => {
    const res = await loginUser(payload);
    persistAuth(res.accessToken, {
      email: res.email || payload.email,
      fullName: res.fullName || payload.email.split('@')[0],
    });
  };

  const register = async (payload: RegisterRequest) => {
    const res = await registerUser(payload);
    persistAuth(res.accessToken, {
      email: res.email || payload.email,
      fullName: res.fullName || payload.fullName,
    });
  };

  const logout = () => {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(USER_KEY);
    setToken(null);
    setUser(null);
  };

  return (
    <AuthContext.Provider
      value={{
        user,
        token,
        isAuthenticated: Boolean(token),
        login,
        register,
        logout,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used inside AuthProvider');
  return ctx;
}

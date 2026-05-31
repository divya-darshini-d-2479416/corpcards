// Authentication context to manage user state and provide login/logout functions across the app
import React, { createContext, useContext, useState, useCallback } from 'react';
import { authApi } from '../api';

const AuthContext = createContext(null); //createContext initializes a new context object for authentication, which will hold user info and auth functions

export const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(() => {
    try {
      return JSON.parse(localStorage.getItem('cc_user'));
    }
    catch {
      return null;
    }
  });

  const login = useCallback(async (email, password) => {
    const res = await authApi.login({ email, password });
    const { data } = res.data; //destructure to get the actual user data from the response
    localStorage.setItem('cc_token', data.accessToken);
    localStorage.setItem('cc_user', JSON.stringify(data));
    setUser(data);
    return data;
  }, []);

  const logout = useCallback(() => {
    localStorage.removeItem('cc_token');
    localStorage.removeItem('cc_user');
    setUser(null);
    window.location.href = '/login';
  }, []);

  const hasRole = useCallback((...roles) => {
    return user && roles.some(r => r === user.role);
  }, [user]); //[user] dependency ensures this function updates if user info changes

  return (
    <AuthContext.Provider value={{ user, login, logout, hasRole, isLoggedIn: !!user }}>
      {children}
    </AuthContext.Provider>
  );
};

export const useAuth = () => {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used within AuthProvider');
  return ctx;
};

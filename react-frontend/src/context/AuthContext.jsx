// src/context/AuthContext.jsx
import React, { createContext, useState, useCallback, useEffect } from 'react';
import { authAPI } from '../services/api';

export const AuthContext = createContext();

export const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(() => {
    const stored = localStorage.getItem('user');
    return stored ? JSON.parse(stored) : null;
  });

  const [token, setToken] = useState(localStorage.getItem('jwtToken'));
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  /**
   * Register new user
   */
  const register = useCallback(async (userData) => {
    setLoading(true);
    setError(null);
    try {
      const response = await authAPI.register(userData);
      if (response.data?.data) {
        return response.data.data;
      }
      throw new Error('Registration failed');
    } catch (err) {
      const message = err.response?.data?.message || err.message || 'Registration failed';
      setError(message);
      throw err;
    } finally {
      setLoading(false);
    }
  }, []);

  /**
   * Login user
   */
  const login = useCallback(async (email, password) => {
    setLoading(true);
    setError(null);
    try {
      const response = await authAPI.login(email, password);
      const { accessToken, refreshToken, user: userData } = response.data.data;
      
      // Store tokens and user
      localStorage.setItem('jwtToken', accessToken);
      localStorage.setItem('refreshToken', refreshToken);
      localStorage.setItem('user', JSON.stringify(userData));
      
      setToken(accessToken);
      setUser(userData);
      
      return userData;
    } catch (err) {
      const message = err.response?.data?.message || 'Login failed';
      setError(message);
      throw err;
    } finally {
      setLoading(false);
    }
  }, []);

  /**
   * Logout user
   */
  const logout = useCallback(async () => {
    setLoading(true);
    try {
      // Call logout API
      await authAPI.logout();
    } catch (err) {
      console.error('Logout API error:', err);
    }
    
    // Clear local state
    localStorage.removeItem('jwtToken');
    localStorage.removeItem('refreshToken');
    localStorage.removeItem('user');
    
    setToken(null);
    setUser(null);
    setError(null);
    setLoading(false);
  }, []);

  /**
   * Refresh token
   */
  const refreshAuthToken = useCallback(async () => {
    try {
      const refreshToken = localStorage.getItem('refreshToken');
      if (!refreshToken) {
        throw new Error('No refresh token available');
      }
      
      const response = await authAPI.refreshToken(refreshToken);
      const newAccessToken = response.data.data.accessToken;
      
      localStorage.setItem('jwtToken', newAccessToken);
      setToken(newAccessToken);
      
      return newAccessToken;
    } catch (err) {
      // If refresh fails, logout user
      await logout();
      throw err;
    }
  }, [logout]);

  /**
   * Update user profile
   */
  const updateProfile = useCallback(async (userData) => {
    try {
      const updatedUser = { ...user, ...userData };
      localStorage.setItem('user', JSON.stringify(updatedUser));
      setUser(updatedUser);
      return updatedUser;
    } catch (err) {
      setError('Failed to update profile');
      throw err;
    }
  }, [user]);

  /**
   * Clear error
   */
  const clearError = useCallback(() => {
    setError(null);
  }, []);

  /**
   * Check if user is authenticated
   */
  const isAuthenticated = !!token && !!user;

  /**
   * Check if user has specific role
   */
  const hasRole = useCallback((role) => {
    if (!user) return false;
    if (Array.isArray(role)) {
      return role.includes(user.role);
    }
    return user.role === role;
  }, [user]);

  /**
   * Setup token refresh interval
   */
  useEffect(() => {
    if (!token) return;

    // Refresh token every 45 minutes (token expires in 1 hour)
    const refreshInterval = setInterval(() => {
      refreshAuthToken().catch(() => {
        // Silently catch refresh errors
      });
    }, 45 * 60 * 1000);

    return () => clearInterval(refreshInterval);
  }, [token, refreshAuthToken]);

  const value = {
    user,
    token,
    loading,
    error,
    isAuthenticated,
    register,
    login,
    logout,
    refreshAuthToken,
    updateProfile,
    clearError,
    hasRole,
  };

  return (
    <AuthContext.Provider value={value}>
      {children}
    </AuthContext.Provider>
  );
};

export default AuthContext;

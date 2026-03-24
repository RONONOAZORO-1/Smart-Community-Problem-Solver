// src/components/Auth/LoginForm.jsx
import React from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { useForm, useAuth } from '../../hooks';
import { Mail, Lock, AlertCircle } from 'lucide-react';
import './AuthForm.css';

const LoginForm = () => {
  const navigate = useNavigate();
  const { login, error: authError } = useAuth();

  const { values, errors, handleChange, handleBlur, handleSubmit, isSubmitting } = useForm(
    { email: '', password: '' },
    async (values) => {
      try {
        await login(values.email, values.password);
        navigate('/dashboard');
      } catch (err) {
        // Error is handled by useAuth hook
      }
    }
  );

  return (
    <div className="auth-container">
      <div className="auth-card">
        <h1>Login</h1>
        <p className="auth-subtitle">Welcome back to Smart Community Problem Solver</p>

        {authError && (
          <div className="alert alert-error">
            <AlertCircle size={20} />
            {authError}
          </div>
        )}

        <form onSubmit={handleSubmit} className="auth-form">
          <div className="form-group">
            <label htmlFor="email">Email Address</label>
            <div className="input-group">
              <Mail size={18} className="input-icon" />
              <input
                type="email"
                id="email"
                name="email"
                value={values.email}
                onChange={handleChange}
                onBlur={handleBlur}
                placeholder="your@email.com"
                required
              />
            </div>
            {errors.email && <span className="error">{errors.email}</span>}
          </div>

          <div className="form-group">
            <label htmlFor="password">Password</label>
            <div className="input-group">
              <Lock size={18} className="input-icon" />
              <input
                type="password"
                id="password"
                name="password"
                value={values.password}
                onChange={handleChange}
                onBlur={handleBlur}
                placeholder="••••••••"
                required
              />
            </div>
            {errors.password && <span className="error">{errors.password}</span>}
          </div>

          <button type="submit" disabled={isSubmitting} className="btn-primary btn-full">
            {isSubmitting ? 'Logging in...' : 'Login'}
          </button>
        </form>

        <div className="auth-footer">
          <p>Don't have an account? <Link to="/register">Sign up here</Link></p>
          <p><Link to="/forgot-password">Forgot password?</Link></p>
        </div>
      </div>
    </div>
  );
};

export default LoginForm;

// ============= RegisterForm Component =============
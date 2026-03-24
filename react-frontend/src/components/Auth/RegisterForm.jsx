// src/components/Auth/RegisterForm.jsx
import React from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { useForm, useAuth } from '../../hooks';
import { User, Mail, Lock, Phone, MapPin, AlertCircle } from 'lucide-react';
import './AuthForm.css';

const RegisterForm = () => {
  const navigate = useNavigate();
  const { register, error: authError } = useAuth();

  const { values, errors, handleChange, handleBlur, handleSubmit, isSubmitting } = useForm(
    {
      fullName: '',
      email: '',
      password: '',
      confirmPassword: '',
      phone: '',
      address: '',
    },
    async (values) => {
      if (values.password !== values.confirmPassword) {
        throw new Error('Passwords do not match');
      }

      try {
        await register({
          fullName: values.fullName,
          email: values.email,
          password: values.password,
          phone: values.phone,
          address: values.address,
        });
        alert('Registration successful! Please login.');
        navigate('/login');
      } catch (err) {
        // Error is handled by useAuth hook
      }
    }
  );

  return (
    <div className="auth-container">
      <div className="auth-card">
        <h1>Create Account</h1>
        <p className="auth-subtitle">Join our community to report and solve problems</p>

        {(authError || errors.submit) && (
          <div className="alert alert-error">
            <AlertCircle size={20} />
            {authError || errors.submit}
          </div>
        )}

        <form onSubmit={handleSubmit} className="auth-form">
          <div className="form-group">
            <label htmlFor="fullName">Full Name</label>
            <div className="input-group">
              <User size={18} className="input-icon" />
              <input
                type="text"
                id="fullName"
                name="fullName"
                value={values.fullName}
                onChange={handleChange}
                onBlur={handleBlur}
                placeholder="John Doe"
                required
              />
            </div>
          </div>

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
                placeholder="Minimum 8 characters"
                required
              />
            </div>
          </div>

          <div className="form-group">
            <label htmlFor="confirmPassword">Confirm Password</label>
            <div className="input-group">
              <Lock size={18} className="input-icon" />
              <input
                type="password"
                id="confirmPassword"
                name="confirmPassword"
                value={values.confirmPassword}
                onChange={handleChange}
                onBlur={handleBlur}
                placeholder="Confirm your password"
                required
              />
            </div>
          </div>

          <div className="form-group">
            <label htmlFor="phone">Phone (Optional)</label>
            <div className="input-group">
              <Phone size={18} className="input-icon" />
              <input
                type="tel"
                id="phone"
                name="phone"
                value={values.phone}
                onChange={handleChange}
                onBlur={handleBlur}
                placeholder="+91-9999999999"
              />
            </div>
          </div>

          <div className="form-group">
            <label htmlFor="address">Address (Optional)</label>
            <div className="input-group">
              <MapPin size={18} className="input-icon" />
              <input
                type="text"
                id="address"
                name="address"
                value={values.address}
                onChange={handleChange}
                onBlur={handleBlur}
                placeholder="Your address"
              />
            </div>
          </div>

          <button type="submit" disabled={isSubmitting} className="btn-primary btn-full">
            {isSubmitting ? 'Creating Account...' : 'Create Account'}
          </button>
        </form>

        <div className="auth-footer">
          <p>Already have an account? <Link to="/login">Login here</Link></p>
        </div>
      </div>
    </div>
  );
};

export default RegisterForm;

// ============= ProtectedRoute Component =============
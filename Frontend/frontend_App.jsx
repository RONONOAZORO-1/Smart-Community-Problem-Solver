// src/App.jsx
import React from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext';
import ProtectedRoute from './components/Auth/ProtectedRoute';

// Pages & Components
import HomePage from './pages/HomePage';
import LoginForm from './components/Auth/LoginForm';
import RegisterForm from './components/Auth/RegisterForm';
import ProblemList from './components/Problem/ProblemList';
import ProblemDetail from './components/Problem/ProblemDetail';
import CreateProblem from './components/Problem/CreateProblem';
import DashboardPage from './pages/DashboardPage';
import VolunteerPage from './pages/VolunteerPage';
import LeaderboardPage from './pages/LeaderboardPage';
import AdminDashboard from './pages/AdminDashboard';
import Navbar from './components/Common/Navbar';
import Footer from './components/Common/Footer';
import NotFoundPage from './pages/NotFoundPage';

import './App.css';

const App = () => {
  return (
    <Router>
      <AuthProvider>
        <div className="app">
          <Navbar />
          
          <main className="app-main">
            <Routes>
              {/* Public Routes */}
              <Route path="/" element={<HomePage />} />
              <Route path="/login" element={<LoginForm />} />
              <Route path="/register" element={<RegisterForm />} />
              
              {/* Problem Routes */}
              <Route path="/problems" element={<ProblemList />} />
              <Route path="/problems/:id" element={<ProblemDetail />} />
              <Route 
                path="/problems/create" 
                element={
                  <ProtectedRoute>
                    <CreateProblem />
                  </ProtectedRoute>
                } 
              />
              
              {/* User Routes */}
              <Route 
                path="/dashboard" 
                element={
                  <ProtectedRoute>
                    <DashboardPage />
                  </ProtectedRoute>
                } 
              />
              
              {/* Volunteer Routes */}
              <Route 
                path="/volunteer" 
                element={
                  <ProtectedRoute>
                    <VolunteerPage />
                  </ProtectedRoute>
                } 
              />
              
              {/* Admin Routes */}
              <Route 
                path="/admin" 
                element={
                  <ProtectedRoute requiredRole="ADMIN">
                    <AdminDashboard />
                  </ProtectedRoute>
                } 
              />
              
              {/* Leaderboard */}
              <Route path="/leaderboard" element={<LeaderboardPage />} />
              
              {/* 404 */}
              <Route path="*" element={<NotFoundPage />} />
            </Routes>
          </main>
          
          <Footer />
        </div>
      </AuthProvider>
    </Router>
  );
};

export default App;

// ============= App.css =============
.app {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  background-color: #f5f5f5;
}

.app-main {
  flex: 1;
  padding: 20px;
  max-width: 1400px;
  width: 100%;
  margin: 0 auto;
}

@media (max-width: 768px) {
  .app-main {
    padding: 10px;
  }
}

/* Global Styles */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

html, body, #root {
  height: 100%;
}

body {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', 'Roboto', 'Oxygen',
    'Ubuntu', 'Cantarell', 'Fira Sans', 'Droid Sans', 'Helvetica Neue',
    sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  background-color: #f5f5f5;
  color: #333;
}

h1, h2, h3, h4, h5, h6 {
  margin-bottom: 10px;
  font-weight: 600;
  color: #222;
}

p {
  line-height: 1.6;
  color: #666;
}

a {
  color: #667eea;
  text-decoration: none;
  transition: color 0.3s;
}

a:hover {
  color: #764ba2;
}

button {
  font-family: inherit;
  cursor: pointer;
  border: none;
  outline: none;
  transition: all 0.3s;
}

input, textarea, select {
  font-family: inherit;
  font-size: 14px;
}

/* Utilities */
.loading {
  text-align: center;
  padding: 40px;
  font-size: 18px;
  color: #999;
}

.loading-spinner {
  text-align: center;
  padding: 40px;
  color: #999;
}

.loading-spinner::after {
  content: '';
  display: inline-block;
  width: 20px;
  height: 20px;
  border: 3px solid #f3f3f3;
  border-top: 3px solid #667eea;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.alert {
  padding: 15px;
  border-radius: 8px;
  margin-bottom: 20px;
  font-size: 14px;
}

.alert-success {
  background-color: #E8F5E9;
  color: #2E7D32;
  border: 1px solid #4CAF50;
}

.alert-error {
  background-color: #FFEBEE;
  color: #C62828;
  border: 1px solid #EF5350;
}

.alert-info {
  background-color: #E3F2FD;
  color: #1565C0;
  border: 1px solid #42A5F5;
}

.alert-warning {
  background-color: #FFF3E0;
  color: #E65100;
  border: 1px solid #FFB74D;
}

.no-data {
  text-align: center;
  padding: 40px;
  color: #999;
  font-size: 16px;
}

/* Responsive */
@media (max-width: 1200px) {
  .app-main {
    max-width: 100%;
    padding: 15px;
  }
}

@media (max-width: 768px) {
  h1 {
    font-size: 24px;
  }

  h2 {
    font-size: 20px;
  }

  .app-main {
    padding: 10px;
  }
}

@media (max-width: 480px) {
  h1 {
    font-size: 20px;
  }

  h2 {
    font-size: 18px;
  }

  .app-main {
    padding: 8px;
  }
}

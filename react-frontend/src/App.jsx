// src/App.jsx
import React from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext';

// Pages & Components
import HomePage from './pages/HomePage';
import { LoginForm, RegisterForm, ProtectedRoute } from './components/Auth';
import { ProblemList, ProblemDetail, CreateProblem } from './components/Problem';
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



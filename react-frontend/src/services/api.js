// src/services/api.js
import axios from 'axios';

const API_BASE_URL = import.meta.env?.VITE_API_URL || 'http://localhost:8080/api';

// Create axios instance
const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
  timeout: 10000,
});

// Request interceptor - Add token to headers
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('jwtToken');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// Response interceptor - Handle errors
api.interceptors.response.use(
  (response) => response,
  (error) => {
    // Handle 401 - Token expired or invalid
    if (error.response?.status === 401) {
      localStorage.removeItem('jwtToken');
      localStorage.removeItem('user');
      window.location.href = '/login';
    }
    
    // Handle 403 - Forbidden
    if (error.response?.status === 403) {
      console.error('Access forbidden');
    }
    
    return Promise.reject(error);
  }
);

export default api;

// ============= Auth API =============
export const authAPI = {
  register: (userData) => api.post('/auth/register', userData),
  login: (email, password) => api.post('/auth/login', { email, password }),
  logout: () => api.post('/auth/logout'),
  refreshToken: (refreshToken) => api.post('/auth/refresh-token', { refreshToken }),
  verifyToken: (token) => api.get('/auth/verify-token', {
    headers: { Authorization: `Bearer ${token}` }
  }),
};

// ============= User API =============
export const userAPI = {
  getProfile: (userId) => api.get(`/users/${userId}`),
  updateProfile: (userId, userData) => api.put(`/users/${userId}`, userData),
  uploadProfilePhoto: (userId, formData) => api.put(`/users/${userId}`, formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  }),
  getLeaderboard: (page = 0, size = 10) => api.get(`/users/leaderboard?page=${page}&size=${size}`),
  changePassword: (userId, oldPassword, newPassword) => api.post(`/users/${userId}/change-password`, {
    oldPassword,
    newPassword
  }),
  getUserBadges: (userId) => api.get(`/users/${userId}/badges`),
};

// ============= Problem API =============
export const problemAPI = {
  createProblem: (formData) => api.post('/problems', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  }),
  
  getAllProblems: (page = 0, size = 10, filters = {}) => {
    const params = new URLSearchParams({
      page,
      size,
      ...filters
    });
    return api.get(`/problems?${params.toString()}`);
  },
  
  getProblemById: (id) => api.get(`/problems/${id}`),
  
  searchProblems: (keyword, page = 0, size = 10) => 
    api.get(`/problems/search?keyword=${keyword}&page=${page}&size=${size}`),
  
  getNearbyProblems: (latitude, longitude, radius = 10, page = 0, size = 10) =>
    api.get(`/problems/search/nearby?latitude=${latitude}&longitude=${longitude}&radius=${radius}&page=${page}&size=${size}`),
  
  filterProblems: (filters, page = 0, size = 10) => {
    const params = new URLSearchParams({ page, size, ...filters });
    return api.get(`/problems?${params.toString()}`);
  },
  
  updateProblemStatus: (id, status) => api.put(`/problems/${id}/status`, { status }),
  
  rejectProblem: (id, reason) => api.put(`/problems/${id}/reject`, { reason }),
  
  deleteProblem: (id) => api.delete(`/problems/${id}`),
  
  getProblemStats: () => api.get('/problems/stats'),
};

// ============= Volunteer API =============
export const volunteerAPI = {
  registerAsVolunteer: (volunteerData) => api.post('/volunteers/register', volunteerData),
  
  getVolunteerProfile: (volunteerId) => api.get(`/volunteers/${volunteerId}`),
  
  updateVolunteerProfile: (volunteerId, data) => api.put(`/volunteers/${volunteerId}`, data),
  
  getAvailableProblems: (page = 0, size = 10) =>
    api.get(`/volunteers/available-problems?page=${page}&size=${size}`),
  
  acceptProblem: (problemId) => api.post(`/volunteers/accept/${problemId}`),
  
  rejectAssignment: (assignmentId, reason) =>
    api.put(`/volunteers/assignments/${assignmentId}/reject`, { reason }),
  
  startWork: (assignmentId) => api.put(`/volunteers/assignments/${assignmentId}/start`),
  
  completeWork: (assignmentId, formData) =>
    api.put(`/volunteers/assignments/${assignmentId}/complete`, formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    }),
  
  getMyAssignments: (status, page = 0, size = 10) =>
    api.get(`/volunteers/my-assignments?status=${status}&page=${page}&size=${size}`),
  
  getVolunteerStats: (volunteerId) => api.get(`/volunteers/${volunteerId}/stats`),
  
  getTopVolunteers: (page = 0, size = 10) =>
    api.get(`/volunteers/leaderboard?page=${page}&size=${size}`),
};

// ============= Review API =============
export const reviewAPI = {
  submitReview: (reviewData) => api.post('/reviews', reviewData),
  
  getProblemReviews: (problemId) => api.get(`/reviews/problem/${problemId}`),
  
  getVolunteerReviews: (volunteerId) => api.get(`/reviews/volunteer/${volunteerId}`),
};

// ============= Notification API =============
export const notificationAPI = {
  getNotifications: (page = 0, size = 20, isRead = false) =>
    api.get(`/notifications?page=${page}&size=${size}&isRead=${isRead}`),
  
  markAsRead: (notificationId) => api.put(`/notifications/${notificationId}/read`),
  
  markAllAsRead: () => api.put('/notifications/mark-all-read'),
  
  deleteNotification: (notificationId) => api.delete(`/notifications/${notificationId}`),
  
  getUnreadCount: () => api.get('/notifications/unread-count'),
};

// ============= Admin API =============
export const adminAPI = {
  getDashboardAnalytics: (startDate, endDate) =>
    api.get(`/admin/analytics/dashboard?startDate=${startDate}&endDate=${endDate}`),
  
  getHeatmapData: (category, status) =>
    api.get(`/admin/analytics/heatmap?category=${category}&status=${status}`),
  
  getReports: (page = 0, size = 10) =>
    api.get(`/admin/analytics/reports?page=${page}&size=${size}`),
  
  generateReport: (reportType, startDate, endDate) =>
    api.post('/admin/analytics/generate-report', { reportType, startDate, endDate }),
  
  getUserManagement: (page = 0, size = 10) =>
    api.get(`/admin/users?page=${page}&size=${size}`),
  
  promoteUser: (userId, role) => api.put(`/admin/users/${userId}/promote`, { role }),
  
  deactivateUser: (userId) => api.put(`/admin/users/${userId}/deactivate`),
};

// ============= Badge API =============
export const badgeAPI = {
  getAllBadges: () => api.get('/badges'),
  
  getUserBadges: (userId) => api.get(`/users/${userId}/badges`),
  
  checkBadgeEligibility: (userId) => api.get(`/badges/eligibility/${userId}`),
};

// ============= Error Handler =============
export const handleApiError = (error) => {
  if (error.response?.data?.message) {
    return error.response.data.message;
  }
  if (error.message) {
    return error.message;
  }
  return 'An error occurred. Please try again.';
};

// ============= Request/Response Types =============
export const ApiStatus = {
  IDLE: 'idle',
  LOADING: 'loading',
  SUCCESS: 'success',
  ERROR: 'error',
};

import axios from 'axios';

const API_BASE_URL = 'http://localhost:8080/api';

const apiClient = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  }
});

// Add JWT token to requests
apiClient.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
}, (error) => {
  return Promise.reject(error);
});

// Auth APIs
export const authAPI = {
  register: (data) => apiClient.post('/auth/register', data),
  login: (data) => apiClient.post('/auth/login', data),
  validate: () => apiClient.get('/auth/validate'),
};

// Student APIs
export const studentAPI = {
  getProfile: (studentId) => apiClient.get(`/students/${studentId}/profile`),
  updateProfile: (studentId, data) => apiClient.put(`/students/${studentId}/profile`, data),
  getRecommendations: (studentId) => apiClient.get(`/students/${studentId}/recommendations`),
  generateRecommendations: (studentId) => apiClient.post(`/students/${studentId}/generate-recommendations`),
  updateRecommendationStatus: (studentId, recId, status) => 
    apiClient.patch(`/students/${studentId}/recommendations/${recId}/status?status=${status}`),
};

// Skill APIs
export const skillAPI = {
  addSkill: (studentId, data) => apiClient.post(`/skills/student/${studentId}`, data),
  getSkills: (studentId) => apiClient.get(`/skills/student/${studentId}`),
  updateSkill: (skillId, data) => apiClient.put(`/skills/${skillId}`, data),
  deleteSkill: (skillId) => apiClient.delete(`/skills/${skillId}`),
};

export default apiClient;

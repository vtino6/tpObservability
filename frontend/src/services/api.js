import axios from 'axios';
import { context, propagation, trace } from '@opentelemetry/api';

const API_BASE_URL = 'http://localhost:8080/api';

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// inject trace context into http headers
api.interceptors.request.use(
  (config) => {
    const activeSpan = trace.getActiveSpan();
    if (activeSpan) {
      const activeContext = trace.setSpan(context.active(), activeSpan);
      const headers = {};
      propagation.inject(activeContext, headers);
      
      // Merge with existing headers
      config.headers = {
        ...config.headers,
        ...headers,
      };
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// Users API
export const usersAPI = {
  getAll: () => api.get('/users'),
  getById: (id) => api.get(`/users/${id}`),
  create: (user) => api.post('/users', user),
};

// Products API
export const productsAPI = {
  getAll: () => api.get('/products'),
  getById: (id) => api.get(`/products/${id}`),
  create: (product) => api.post('/products', product),
  update: (id, product) => api.put(`/products/${id}`, product),
  delete: (id) => api.delete(`/products/${id}`),
};

// Profiles API
export const profilesAPI = {
  getAll: () => api.get('/profiles'),
  getById: (id) => api.get(`/profiles/${id}`),
  generate: () => api.post('/profiles/generate'),
};

export default api;


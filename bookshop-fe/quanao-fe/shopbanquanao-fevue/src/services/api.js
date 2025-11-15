import axios from 'axios';
import { useAuthStore } from '@/stores/authStore'; // Import Pinia

// Lấy URL từ file .env
const baseURL = import.meta.env.VITE_API_URL;

const apiClient = axios.create({
  baseURL: baseURL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Interceptor: Tự động gắn token vào MỌI request
apiClient.interceptors.request.use(
  (config) => {
    // Phải gọi useAuthStore() BÊN TRONG interceptor
    const authStore = useAuthStore();
    const token = authStore.token;

    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

export default apiClient;
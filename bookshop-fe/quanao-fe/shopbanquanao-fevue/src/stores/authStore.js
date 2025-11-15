import { defineStore } from 'pinia';
import apiClient from '@/services/api.js';
import router from '@/router';

export const useAuthStore = defineStore('auth', {
  state: () => ({
    token: localStorage.getItem('token') || sessionStorage.getItem('token') || null,
    user: localStorage.getItem('user') || sessionStorage.getItem('user') || null,
    role: localStorage.getItem('role') || sessionStorage.getItem('role') || null,
  }),

  getters: {
    isAuthenticated: (state) => !!state.token,
    isAdmin: (state) => state.role === 'ADMIN',
  },

  actions: {
    // 1. ĐĂNG NHẬP
    async login(credentials, rememberMe = false) {
      try {
        const response = await apiClient.post('/api/auth/login', credentials);
        const { token, username, role } = response.data;

        this.token = token;
        this.user = username;
        this.role = role;

        if (rememberMe) {
          localStorage.setItem('token', token);
          localStorage.setItem('user', username);
          localStorage.setItem('role', role);
        } else {
          sessionStorage.setItem('token', token);
          sessionStorage.setItem('user', username);
          sessionStorage.setItem('role', role);
        }

        if (role === 'ADMIN') router.push('/admin/dashboard');
        else router.push('/');

      } catch (error) {
        console.error('Login failed:', error);
        throw error;
      }
    },

    // 2. ĐĂNG KÝ
    async register(registerData) {
      try {
        await apiClient.post('/api/auth/register', registerData);
      } catch (error) {
        throw error;
      }
    },

    // 3. QUÊN MẬT KHẨU - BƯỚC 1: Gửi OTP
    async forgotPassword(email) {
      try {
        const res = await apiClient.post('/api/auth/forgot-password', { email });
        return res.data;
      } catch (error) {
        throw error;
      }
    },

    // 4. QUÊN MẬT KHẨU - BƯỚC 2: Reset Pass
    async resetPassword(data) {
      // data = { email, otp, newPassword }
      try {
        const res = await apiClient.post('/api/auth/reset-password', data);
        return res.data;
      } catch (error) {
        throw error;
      }
    },

    // 5. ĐĂNG XUẤT
    logout() {
      this.token = null;
      this.user = null;
      this.role = null;
      localStorage.clear();
      sessionStorage.clear();
      router.push('/login');
    },
  },
});
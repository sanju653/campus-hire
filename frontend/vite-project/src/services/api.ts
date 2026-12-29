import axios from "axios";
import type { AxiosError, InternalAxiosRequestConfig } from "axios";import useAuthStore from "../store/authStore";

// Extend Axios config to track whether a request has already been retried
interface RetryableRequestConfig extends InternalAxiosRequestConfig {
  _retry?: boolean;
}

const api = axios.create({
  baseURL: import.meta.env.VITE_API_URL || "http://localhost:8080/api/v1",
  headers: {
    "Content-Type": "application/json",
  },
});

// ===============================
// 1. REQUEST INTERCEPTOR
// ===============================


api.interceptors.request.use((config) => {
  const token = useAuthStore.getState().accessToken;
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});
// ===============================
// 2. RESPONSE INTERCEPTOR
// ===============================
api.interceptors.response.use(
  (response) => response,

  async (error: AxiosError) => {
    const originalRequest = error.config as RetryableRequestConfig | undefined;

    // If 401 Unauthorized and we haven't retried this request yet
    if (
      error.response?.status === 401 &&
      originalRequest &&
      !originalRequest._retry
    ) {
      originalRequest._retry = true;

      try {
        const refreshToken = useAuthStore.getState().refreshToken;

        if (!refreshToken) {
          useAuthStore.getState().logout();
          return Promise.reject(error);
        }

        // Call CampusHire's refresh-token endpoint using plain axios (not `api`)
        const baseUrl =
          import.meta.env.VITE_API_URL || "http://localhost:8080/api/v1";

        const res = await axios.post(`${baseUrl}/auth/refresh-token`, {
          refreshToken,
        });

        // Backend wraps AuthResponse inside ApiResponse<AuthResponse> -> res.data.data.token
        const newAccessToken: string = res.data.data.token;

        // Save new access token in Zustand + storage
        useAuthStore.getState().setAccessToken(newAccessToken);

        // Retry the original failed request with the new token
        originalRequest.headers.Authorization = `Bearer ${newAccessToken}`;
        return api(originalRequest);
      } catch (refreshError) {
        // Refresh token is also expired or invalid -> force logout
        useAuthStore.getState().logout();
        return Promise.reject(refreshError);
      }
    }

    return Promise.reject(error);
  }
);

export default api;
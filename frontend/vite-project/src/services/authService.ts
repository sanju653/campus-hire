import api from "./api";

export interface LoginRequest {
  email: string;
  password: string;
}

export interface RegisterRequest {
  firstName: string;
  lastName: string;
  email: string;
  password: string;
  phone?: string;
  role?: "STUDENT" | "RECRUITER" | "TPO_ADMIN";
}

export interface AuthResponse {
  token: string;
  tokenType: string;
  userId: number;
  email: string;
  firstName: string;
  lastName: string;
  role: string;
  refreshToken: string;
  emailVerified?: boolean;
  accountStatus?: string;
}

interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
  timestamp: string;
}

export const login = async (data: LoginRequest): Promise<AuthResponse> => {
  const response = await api.post<ApiResponse<AuthResponse>>("/auth/login", data);
  return response.data.data;
};

export const signup = async (data: RegisterRequest): Promise<AuthResponse> => {
  const response = await api.post<ApiResponse<AuthResponse>>("/auth/register", data);
  return response.data.data;
};

export const refreshAccessToken = async (
  refreshToken: string
): Promise<AuthResponse> => {
  const response = await api.post<ApiResponse<AuthResponse>>(
    "/auth/refresh-token",
    { refreshToken }
  );
  return response.data.data;
};

export const logout = async (userId: number): Promise<void> => {
  await api.post(`/auth/logout/${userId}`);
};

export const forgotPassword = async (email: string): Promise<string> => {
  const response = await api.post<ApiResponse<string>>("/auth/forgot-password", {
    email,
  });
  return response.data.message;
};

export const resetPassword = async (
  token: string,
  newPassword: string
): Promise<string> => {
  const response = await api.post<ApiResponse<string>>("/auth/reset-password", {
    token,
    newPassword,
  });
  return response.data.message;
};

export const verifyEmail = async (token: string): Promise<string> => {
  const response = await api.get<ApiResponse<string>>("/auth/verify-email", {
    params: { token },
  });
  return response.data.message;
};

export const resendVerification = async (email: string): Promise<string> => {
  const response = await api.post<ApiResponse<string>>(
    "/auth/resend-verification",
    { email }
  );
  return response.data.message;
};

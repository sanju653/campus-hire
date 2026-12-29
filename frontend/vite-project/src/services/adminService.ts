import api from "./api";

export type AccountStatus = "ACTIVE" | "SUSPENDED" | "DEACTIVATED";

export interface AdminUser {
  id: number;
  email: string;
  firstName: string;
  lastName: string;
  phone?: string;
  role: string;
  emailVerified: boolean;
  accountStatus: AccountStatus;
  createdAt: string;
}

interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
  timestamp: string;
}

export const getAllUsers = async (): Promise<AdminUser[]> => {
  const response = await api.get<ApiResponse<AdminUser[]>>("/admin/users");
  return response.data.data;
};

export const updateAccountStatus = async (
  userId: number,
  status: AccountStatus
): Promise<AdminUser> => {
  const response = await api.patch<ApiResponse<AdminUser>>(
    `/admin/users/${userId}/status`,
    { status }
  );
  return response.data.data;
};

export const updateUserRole = async (
  userId: number,
  role: string
): Promise<AdminUser> => {
  const response = await api.patch<ApiResponse<AdminUser>>(
    `/admin/users/${userId}/role?role=${encodeURIComponent(role)}`
  );
  return response.data.data;
};

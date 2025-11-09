import client from '@/api/client';
import { ApiResponse } from '@/types/common';
import { AuthResponse, User } from '@/types/user';

interface LoginPayload {
  username: string;
  password: string;
}

interface RegisterPayload {
  username: string;
  password: string;
  realName: string;
  email?: string;
}

export const authApi = {
  login(payload: LoginPayload) {
    return client.post<ApiResponse<AuthResponse>>('/auth/login', payload);
  },
  register(payload: RegisterPayload) {
    return client.post<ApiResponse<AuthResponse>>('/auth/register', payload);
  },
  getCurrentUser() {
    return client.get<ApiResponse<User>>('/auth/current');
  },
};

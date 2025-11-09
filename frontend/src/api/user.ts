import client from '@/api/client';
import { ApiResponse, PaginatedData } from '@/types/common';
import { UserSummary } from '@/types/user';

export interface UserQuery {
  page?: number;
  size?: number;
  keyword?: string;
}

export const userApi = {
  /**
   * 查询用户列表
   */
  list(params: UserQuery) {
    return client.get<ApiResponse<PaginatedData<UserSummary>>>('/users', { params });
  },

  /**
   * 查询用户详情
   */
  detail(id: number) {
    return client.get<ApiResponse<UserSummary>>(`/users/${id}`);
  },
};


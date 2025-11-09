import { useQuery } from '@tanstack/react-query';
import { userApi, UserQuery } from '@/api/user';
import { PaginatedData } from '@/types/common';
import { UserSummary } from '@/types/user';

export const USERS_QUERY_KEY = 'users';

/**
 * 查询用户列表
 */
export const useUserList = (params: UserQuery) =>
  useQuery({
    queryKey: [USERS_QUERY_KEY, params],
    queryFn: async () => {
      const response = await userApi.list(params);
      const data = response.data.data as PaginatedData<UserSummary>;
      // 调试：检查返回的数据
      if (process.env.NODE_ENV === 'development') {
        console.log('用户列表API响应:', {
          response,
          data,
          items: data?.items,
          itemsLength: data?.items?.length,
        });
      }
      return data;
    },
  });


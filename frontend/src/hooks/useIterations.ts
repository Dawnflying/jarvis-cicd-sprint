import { useQuery } from '@tanstack/react-query';

import { iterationApi, IterationQuery } from '@/api/iteration';
import { Iteration } from '@/types/iteration';
import { PaginatedData } from '@/types/common';

export const ITERATIONS_QUERY_KEY = 'iterations';

export const useIterationList = (params: IterationQuery) =>
  useQuery({
    queryKey: [ITERATIONS_QUERY_KEY, params],
    queryFn: async () => {
      const response = await iterationApi.list(params);
      return response.data.data as PaginatedData<Iteration>;
    },
    keepPreviousData: true,
  });

export const useIterationDetail = (id?: number) =>
  useQuery({
    queryKey: [ITERATIONS_QUERY_KEY, id],
    enabled: Boolean(id),
    queryFn: async () => {
      if (!id) throw new Error('迭代ID缺失');
      const response = await iterationApi.detail(id);
      return response.data.data;
    },
  });

import { useQuery } from '@tanstack/react-query';

import { developmentTaskApi, DevelopmentTaskQuery } from '@/api/developmentTask';
import { PaginatedData } from '@/types/common';
import { DevelopmentTask } from '@/types/developmentTask';

export const DEVELOPMENT_TASKS_QUERY_KEY = 'development-tasks';

export const useDevelopmentTaskList = (params: DevelopmentTaskQuery) =>
  useQuery({
    queryKey: [DEVELOPMENT_TASKS_QUERY_KEY, params],
    queryFn: async () => {
      const response = await developmentTaskApi.list(params);
      return response.data.data as PaginatedData<DevelopmentTask>;
    },
    keepPreviousData: true,
  });

export const useDevelopmentTaskDetail = (id?: number) =>
  useQuery({
    queryKey: [DEVELOPMENT_TASKS_QUERY_KEY, id],
    enabled: Boolean(id),
    queryFn: async () => {
      if (!id) throw new Error('任务ID缺失');
      const response = await developmentTaskApi.detail(id);
      return response.data.data;
    },
  });


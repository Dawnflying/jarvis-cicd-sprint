import { useQuery } from '@tanstack/react-query';
import { statisticsApi, StatisticsQuery, TaskStatistics, AssigneeWorkloadStatistics, RequirementGanttData } from '@/api/statistics';

export const STATISTICS_QUERY_KEY = 'statistics';

/**
 * 查询任务统计
 */
export const useTaskStatistics = (params?: StatisticsQuery) =>
  useQuery({
    queryKey: [STATISTICS_QUERY_KEY, 'tasks', params],
    queryFn: async () => {
      const response = await statisticsApi.getTaskStatistics(params);
      return response.data.data;
    },
  });

/**
 * 查询执行人负载统计
 */
export const useAssigneeWorkloadStatistics = (params?: StatisticsQuery) =>
  useQuery({
    queryKey: [STATISTICS_QUERY_KEY, 'assignee-workload', params],
    queryFn: async () => {
      const response = await statisticsApi.getAssigneeWorkloadStatistics(params);
      return response.data.data;
    },
  });

/**
 * 查询需求甘特图数据
 */
export const useRequirementGanttData = (params?: StatisticsQuery) =>
  useQuery({
    queryKey: [STATISTICS_QUERY_KEY, 'requirements-gantt', params],
    queryFn: async () => {
      const response = await statisticsApi.getRequirementGanttData(params);
      return response.data.data;
    },
  });


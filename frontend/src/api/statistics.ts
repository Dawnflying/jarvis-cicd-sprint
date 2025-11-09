import client from '@/api/client';
import { ApiResponse } from '@/types/common';

export interface TaskStatistics {
  total: number;
  pending: number;
  assigned: number;
  inProgress: number;
  blocked: number;
  completed: number;
  cancelled: number;
  typeStatistics: TypeStatistic[];
}

export interface TypeStatistic {
  type: string;
  count: number;
}

export interface AssigneeWorkloadStatistics {
  workloads: AssigneeWorkload[];
}

export interface AssigneeWorkload {
  assigneeId: number;
  assigneeName: string;
  totalTasks: number;
  pendingTasks: number;
  assignedTasks: number;
  inProgressTasks: number;
  completedTasks: number;
  totalEstimatedHours: number;
}

export interface RequirementGanttData {
  items: RequirementGanttItem[];
}

export interface RequirementGanttItem {
  id: number;
  reqNumber: string;
  title: string;
  status: string;
  priority: string;
  startDate: string | null;
  endDate: string | null;
}

export interface StatisticsQuery {
  iterationId?: number;
}

export const statisticsApi = {
  /**
   * 获取任务统计
   */
  getTaskStatistics(params?: StatisticsQuery) {
    return client.get<ApiResponse<TaskStatistics>>('/statistics/tasks', { params });
  },

  /**
   * 获取执行人负载统计
   */
  getAssigneeWorkloadStatistics(params?: StatisticsQuery) {
    return client.get<ApiResponse<AssigneeWorkloadStatistics>>('/statistics/assignee-workload', { params });
  },

  /**
   * 获取需求甘特图数据
   */
  getRequirementGanttData(params?: StatisticsQuery) {
    return client.get<ApiResponse<RequirementGanttData>>('/statistics/requirements-gantt', { params });
  },
};


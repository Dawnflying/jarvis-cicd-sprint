import client from '@/api/client';
import { ApiResponse } from '@/types/common';
import { WorkSubtask, WorkSubtaskStatus } from '@/types/workTask';

export interface CreateWorkSubtaskRequest {
  title: string;
  description?: string;
  assigneeId?: number;
  estimatedDuration?: number;
  plannedStartTime?: string;
  plannedEndTime?: string;
}

export interface UpdateWorkSubtaskRequest {
  title?: string;
  description?: string;
  assigneeId?: number;
  estimatedDuration?: number;
  plannedStartTime?: string;
  plannedEndTime?: string;
}

export interface AssignWorkSubtaskRequest {
  assigneeId: number;
}

export const workSubtaskApi = {
  /**
   * 查询任务的子任务列表
   */
  list(taskId: number) {
    return client.get<ApiResponse<WorkSubtask[]>>(`/work-subtasks/work-tasks/${taskId}/subtasks`);
  },

  /**
   * 查询子任务详情
   */
  detail(id: number) {
    return client.get<ApiResponse<WorkSubtask>>(`/work-subtasks/${id}`);
  },

  /**
   * 创建子任务
   */
  create(taskId: number, data: CreateWorkSubtaskRequest) {
    return client.post<ApiResponse<WorkSubtask>>(`/work-subtasks/work-tasks/${taskId}/subtasks`, data);
  },

  /**
   * 更新子任务
   */
  update(id: number, data: UpdateWorkSubtaskRequest) {
    return client.put<ApiResponse<WorkSubtask>>(`/work-subtasks/${id}`, data);
  },

  /**
   * 分配子任务
   */
  assign(id: number, data: AssignWorkSubtaskRequest) {
    return client.put<ApiResponse<WorkSubtask>>(`/work-subtasks/${id}/assign`, data);
  },

  /**
   * 开始子任务
   */
  start(id: number) {
    return client.put<ApiResponse<WorkSubtask>>(`/work-subtasks/${id}/start`);
  },

  /**
   * 完成子任务
   */
  complete(id: number) {
    return client.put<ApiResponse<WorkSubtask>>(`/work-subtasks/${id}/complete`);
  },

  /**
   * 取消子任务
   */
  cancel(id: number) {
    return client.put<ApiResponse<WorkSubtask>>(`/work-subtasks/${id}/cancel`);
  },
};


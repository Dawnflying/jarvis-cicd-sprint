import client from '@/api/client';
import { ApiResponse, PaginatedData, RequirementPriority } from '@/types/common';
import {
  WorkTask,
  WorkTaskQuery,
  WorkTaskStatus,
  TaskType,
  WorkflowDAGData,
  WorkTaskDAGData,
} from '@/types/workTask';

export interface CreateWorkTaskRequest {
  iterationId: number;
  taskType: TaskType;
  title: string;
  description?: string;
  priority?: RequirementPriority;
  assigneeId?: number;
  estimatedDuration?: number;
  relatedRequirementId?: number;
  relatedReviewId?: number;
}

export interface UpdateWorkTaskRequest {
  title?: string;
  description?: string;
  priority?: RequirementPriority;
  estimatedDuration?: number;
  relatedRequirementId?: number;
  relatedReviewId?: number;
  plannedEndTime?: string; // ISO格式的日期时间字符串
}

export interface AssignWorkTaskRequest {
  assigneeId: number;
}

export const workTaskApi = {
  /**
   * 查询工作任务列表
   */
  list(params: WorkTaskQuery) {
    return client.get<ApiResponse<PaginatedData<WorkTask>>>('/work-tasks', { params });
  },

  /**
   * 查询工作任务详情
   */
  detail(id: number) {
    return client.get<ApiResponse<WorkTask>>(`/work-tasks/${id}`);
  },

  /**
   * 获取任务的DAG数据
   */
  getTaskDAG(id: number) {
    return client.get<ApiResponse<WorkTaskDAGData>>(`/work-tasks/${id}/dag`);
  },

  /**
   * 创建工作任务
   */
  create(data: CreateWorkTaskRequest) {
    return client.post<ApiResponse<WorkTask>>('/work-tasks', data);
  },

  /**
   * 更新工作任务
   */
  update(id: number, data: UpdateWorkTaskRequest) {
    return client.put<ApiResponse<WorkTask>>(`/work-tasks/${id}`, data);
  },

  /**
   * 分配任务
   */
  assign(id: number, data: AssignWorkTaskRequest) {
    return client.put<ApiResponse<WorkTask>>(`/work-tasks/${id}/assign`, data);
  },

  /**
   * 开始任务
   */
  start(id: number) {
    return client.put<ApiResponse<WorkTask>>(`/work-tasks/${id}/start`);
  },

  /**
   * 完成任务
   */
  complete(id: number) {
    return client.put<ApiResponse<WorkTask>>(`/work-tasks/${id}/complete`);
  },

  /**
   * 取消任务
   */
  cancel(id: number) {
    return client.put<ApiResponse<WorkTask>>(`/work-tasks/${id}/cancel`);
  },
};


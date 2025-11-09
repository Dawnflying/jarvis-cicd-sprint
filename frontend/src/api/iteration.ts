import client from '@/api/client';
import { ApiResponse, PaginatedData } from '@/types/common';
import { Iteration, IterationDetail } from '@/types/iteration';
import { WorkTask, WorkflowDAGData } from '@/types/workTask';

export interface IterationQuery {
  status?: string;
  year?: number;
  page?: number;
  size?: number;
}

export interface CreateIterationRequest {
  iterationName: string;
  startDate: string;
  endDate: string;
  week1ReleaseDate?: string;
  week2ReleaseDate?: string;
  ownerId?: number;
  description?: string;
  goals?: string;
}

export interface UpdateIterationRequest extends CreateIterationRequest {}

export const iterationApi = {
  list(params: IterationQuery) {
    return client.get<ApiResponse<PaginatedData<Iteration>>>('/iterations', {
      params,
    });
  },
  create(data: CreateIterationRequest) {
    return client.post<ApiResponse<Iteration>>('/iterations', data);
  },
  update(id: number, data: UpdateIterationRequest) {
    return client.put<ApiResponse<Iteration>>(`/iterations/${id}`, data);
  },
  detail(id: number) {
    return client.get<ApiResponse<IterationDetail>>(`/iterations/${id}`);
  },
  updateStatus(id: number, status: string, comment?: string) {
    return client.put<ApiResponse<IterationDetail>>(`/iterations/${id}/status`, {
      status,
      comment,
    });
  },

  /**
   * 生成工作任务流
   */
  generateWorkflow(id: number) {
    return client.put<ApiResponse<WorkTask[]>>(`/iterations/${id}/generate-workflow`);
  },

  /**
   * 获取迭代的工作流DAG图
   */
  getWorkflowDAG(id: number) {
    return client.get<ApiResponse<WorkflowDAGData>>(`/iterations/${id}/workflow-dag`);
  },

  /**
   * 添加需求到迭代
   */
  addRequirement(id: number, requirementId: number) {
    return client.post<ApiResponse<Iteration>>(`/iterations/${id}/requirements`, {
      requirementId,
    });
  },

  /**
   * 从迭代移除需求
   */
  removeRequirement(id: number, requirementId: number) {
    return client.delete<ApiResponse<Iteration>>(`/iterations/${id}/requirements/${requirementId}`);
  },
};

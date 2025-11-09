import client from '@/api/client';
import { ApiResponse, PaginatedData, RequirementPriority } from '@/types/common';
import { DevelopmentTask, DevelopmentTaskStatus, AssigneeType } from '@/types/developmentTask';

export interface DevelopmentTaskQuery {
  requirementId?: number;
  architectId?: number;
  assigneeId?: number;
  status?: DevelopmentTaskStatus;
  page?: number;
  size?: number;
}

export interface CreateDevelopmentTaskRequest {
  requirementId: number;
  title: string;
  description?: string;
  priority?: RequirementPriority;
  architectId?: number;
  estimatedWorkload?: number;
  technicalDesignUrl?: string;
  startDate?: string;
  endDate?: string;
}

export interface UpdateDevelopmentTaskRequest {
  title: string;
  description?: string;
  priority?: RequirementPriority;
  estimatedWorkload?: number;
  technicalDesignUrl?: string;
  startDate?: string;
  endDate?: string;
}

export interface AssignTaskRequest {
  assigneeId: number;
  assigneeType: AssigneeType;
}

export interface LinkReviewRequest {
  reviewId: number;
}

export const developmentTaskApi = {
  list(params: DevelopmentTaskQuery) {
    return client.get<ApiResponse<PaginatedData<DevelopmentTask>>>('/development-tasks', {
      params,
    });
  },
  create(data: CreateDevelopmentTaskRequest) {
    return client.post<ApiResponse<DevelopmentTask>>('/development-tasks', data);
  },
  update(id: number, data: UpdateDevelopmentTaskRequest) {
    return client.put<ApiResponse<DevelopmentTask>>(`/development-tasks/${id}`, data);
  },
  detail(id: number) {
    return client.get<ApiResponse<DevelopmentTask>>(`/development-tasks/${id}`);
  },
  assign(id: number, data: AssignTaskRequest) {
    return client.put<ApiResponse<DevelopmentTask>>(`/development-tasks/${id}/assign`, data);
  },
  start(id: number) {
    return client.put<ApiResponse<DevelopmentTask>>(`/development-tasks/${id}/start`);
  },
  complete(id: number) {
    return client.put<ApiResponse<DevelopmentTask>>(`/development-tasks/${id}/complete`);
  },
  linkReview(id: number, data: LinkReviewRequest) {
    return client.put<ApiResponse<DevelopmentTask>>(`/development-tasks/${id}/link-review`, data);
  },
};


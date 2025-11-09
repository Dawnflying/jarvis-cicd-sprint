import client from '@/api/client';
import { ApiResponse, PaginatedData, RequirementPriority, RequirementType } from '@/types/common';
import { Requirement, RequirementStatus, WorkflowType } from '@/types/requirement';

export interface RequirementQuery {
  iterationId?: number;
  status?: RequirementStatus;
  type?: RequirementType;
  priority?: RequirementPriority;
  workflowType?: WorkflowType;
  productManagerId?: number;
  devLeaderId?: number;
  keyword?: string;
  page?: number;
  size?: number;
}

export interface CreateRequirementRequest {
  title: string;
  description?: string;
  type?: RequirementType;
  priority?: RequirementPriority;
  workflowType?: WorkflowType;
  iterationId?: number;
  creatorId?: number;
  architectId?: number;
  productManagerId?: number;
  devLeaderId?: number;
  testerId?: number;
  estimatedWorkload?: number;
  prdUrl?: string;
  acceptanceCriteria?: string;
  businessValue?: string;
  technicalComplexity?: string;
  parentId?: number;
}

export interface UpdateRequirementRequest extends Omit<CreateRequirementRequest, 'creatorId'> {}

export const requirementApi = {
  list(params: RequirementQuery) {
    return client.get<ApiResponse<PaginatedData<Requirement>>>('/requirements', {
      params,
    });
  },
  create(data: CreateRequirementRequest) {
    return client.post<ApiResponse<Requirement>>('/requirements', data);
  },
  update(id: number, data: UpdateRequirementRequest) {
    return client.put<ApiResponse<Requirement>>(`/requirements/${id}`, data);
  },
  detail(id: number) {
    return client.get<ApiResponse<Requirement>>(`/requirements/${id}`);
  },
  updateStatus(id: number, status: RequirementStatus, comment?: string) {
    return client.put<ApiResponse<Requirement>>(`/requirements/${id}/status`, {
      status,
      comment,
    });
  },
};

import client from '@/api/client';
import { ApiResponse, PaginatedData } from '@/types/common';

export interface ReleaseItem {
  id: number;
  releaseName: string;
  releaseType: 'week1' | 'week2';
  plannedDate: string;
  actualDate?: string;
  status: 'planning' | 'ready' | 'releasing' | 'completed' | 'rollback';
  releaseManager?: {
    id: number;
    realName: string;
  };
  itemsCount?: number;
}

interface ReleaseQuery {
  iterationId?: number;
  releaseType?: string;
  status?: string;
  page?: number;
  size?: number;
}

export interface CreateReleasePlanRequest {
  iterationId?: number;
  releaseName: string;
  releaseType: 'week1' | 'week2';
  plannedDate?: string;
  releaseWindowStart?: string;
  releaseWindowEnd?: string;
  releaseManagerId?: number;
  reviewId?: number;
  environment?: string;
  releaseNotes?: string;
  rollbackPlan?: string;
  riskAssessment?: string;
  version?: string;
  buildNumber?: string;
}

export interface UpdateReleasePlanRequest extends CreateReleasePlanRequest {}

export const releaseApi = {
  list(params: ReleaseQuery) {
    return client.get<ApiResponse<PaginatedData<ReleaseItem>>>('/release-plans', {
      params,
    });
  },
  create(data: CreateReleasePlanRequest) {
    return client.post<ApiResponse<ReleaseItem>>('/release-plans', data);
  },
  update(id: number, data: UpdateReleasePlanRequest) {
    return client.put<ApiResponse<ReleaseItem>>(`/release-plans/${id}`, data);
  },
  detail(id: number) {
    return client.get<ApiResponse<ReleaseItem>>(`/release-plans/${id}`);
  },
};

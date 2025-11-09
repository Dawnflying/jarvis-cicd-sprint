import client from '@/api/client';
import { ApiResponse, PaginatedData } from '@/types/common';
import { Iteration, IterationDetail } from '@/types/iteration';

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

export const iterationApi = {
  list(params: IterationQuery) {
    return client.get<ApiResponse<PaginatedData<Iteration>>>('/iterations', {
      params,
    });
  },
  create(data: CreateIterationRequest) {
    return client.post<ApiResponse<Iteration>>('/iterations', data);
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
};

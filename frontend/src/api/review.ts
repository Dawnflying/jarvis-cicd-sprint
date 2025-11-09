import client from '@/api/client';
import { ApiResponse, PaginatedData } from '@/types/common';
import { Review } from '@/types/review';

interface ReviewQuery {
  reviewType?: string;
  status?: string;
  participantId?: number;
  startDate?: string;
  endDate?: string;
  page?: number;
  size?: number;
}

export interface CreateReviewRequest {
  reviewType: string;
  reviewName: string;
  relatedType: string;
  relatedId: number;
  initiatorId?: number;
  scheduledDate?: string;
  meetingRoom?: string;
  meetingUrl?: string;
  participants?: Array<{
    userId: number;
    role: string;
    isRequired?: boolean;
  }>;
}

export interface UpdateReviewRequest extends CreateReviewRequest {}

export const reviewApi = {
  list(params: ReviewQuery) {
    return client.get<ApiResponse<PaginatedData<Review>>>('/reviews', {
      params,
    });
  },
  create(data: CreateReviewRequest) {
    return client.post<ApiResponse<Review>>('/reviews', data);
  },
  update(id: number, data: UpdateReviewRequest) {
    return client.put<ApiResponse<Review>>(`/reviews/${id}`, data);
  },
  detail(id: number) {
    return client.get<ApiResponse<Review>>(`/reviews/${id}`);
  },
};

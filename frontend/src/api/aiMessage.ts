import client from '@/api/client';
import { ApiResponse } from '@/types/common';

export interface AiMessage {
  id: number;
  userId: number;
  messageType: string;
  title?: string;
  content: string;
  relatedType?: string;
  relatedId?: number;
  linkUrl?: string;
  isRead: boolean;
  readAt?: string;
  createdAt: string;
}

export const aiMessageApi = {
  /**
   * 获取未读消息
   */
  getUnreadMessages: async () => {
    const response = await client.get<ApiResponse<AiMessage[]>>('/ai/messages/unread');
    return response.data.data;
  },

  /**
   * 获取最近消息
   */
  getRecentMessages: async (limit: number = 20) => {
    const response = await client.get<ApiResponse<AiMessage[]>>('/ai/messages/recent', {
      params: { limit },
    });
    return response.data.data;
  },

  /**
   * 标记消息为已读
   */
  markAsRead: async (id: number) => {
    const response = await client.put<ApiResponse<void>>(`/ai/messages/${id}/read`);
    return response.data.data;
  },

  /**
   * 标记所有消息为已读
   */
  markAllAsRead: async () => {
    const response = await client.put<ApiResponse<void>>('/ai/messages/read-all');
    return response.data.data;
  },
};


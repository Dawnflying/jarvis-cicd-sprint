import { apiClient } from './client';

export interface AiChatRequest {
  question: string;
  sessionId?: string;
}

export interface AiChatResponse {
  answer: string;
  timestamp: string;
  suggestions: string[];
}

export interface CommonQuestion {
  question: string;
  category: string;
}

export const aiApi = {
  /**
   * AI问答
   */
  chat: async (request: AiChatRequest): Promise<AiChatResponse> => {
    const response = await apiClient.post('/ai/chat', request);
    return response.data.data;
  },

  /**
   * 获取常见问题
   */
  getCommonQuestions: async (): Promise<CommonQuestion[]> => {
    const response = await apiClient.get('/ai/common-questions');
    return response.data.data;
  },
};

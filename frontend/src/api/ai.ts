import apiClient from './client';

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
   * AI流式问答
   */
  chatStream: async (
    request: AiChatRequest,
    onMessage: (content: string) => void,
    onError?: (error: Error) => void,
    onComplete?: () => void
  ): Promise<void> => {
    try {
      // 从authStore获取token
      const { useAuthStore } = await import('@/store/authStore');
      const token = useAuthStore.getState().token || '';
      
      const baseUrl = import.meta.env.VITE_API_BASE_URL || '/api';
      const response = await fetch(`${baseUrl}/ai/chat/stream`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'Authorization': token ? `Bearer ${token}` : '',
        },
        body: JSON.stringify(request),
      });

      if (!response.ok) {
        throw new Error(`HTTP error! status: ${response.status}`);
      }

      const reader = response.body?.getReader();
      const decoder = new TextDecoder();

      if (!reader) {
        throw new Error('No reader available');
      }

      let buffer = '';

      while (true) {
        const { done, value } = await reader.read();
        if (done) break;

        buffer += decoder.decode(value, { stream: true });
        const lines = buffer.split('\n');
        buffer = lines.pop() || '';

        for (const line of lines) {
          if (line.startsWith('data: ')) {
            const data = line.substring(6);
            if (data === '[DONE]') {
              onComplete?.();
              return;
            }
            if (data.trim()) {
              onMessage(data);
            }
          }
        }
      }

      onComplete?.();
    } catch (error) {
      onError?.(error as Error);
    }
  },

  /**
   * 获取常见问题
   */
  getCommonQuestions: async (): Promise<CommonQuestion[]> => {
    const response = await apiClient.get('/ai/common-questions');
    return response.data.data;
  },
};

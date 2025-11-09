import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { aiMessageApi, AiMessage } from '@/api/aiMessage';

export const AI_MESSAGES_QUERY_KEY = 'ai-messages';

/**
 * 获取未读消息
 */
export const useUnreadAiMessages = () => {
  return useQuery({
    queryKey: [AI_MESSAGES_QUERY_KEY, 'unread'],
    queryFn: () => aiMessageApi.getUnreadMessages(),
    refetchInterval: 30000, // 每30秒轮询一次
  });
};

/**
 * 获取最近消息
 */
export const useRecentAiMessages = (limit: number = 20) => {
  return useQuery({
    queryKey: [AI_MESSAGES_QUERY_KEY, 'recent', limit],
    queryFn: () => aiMessageApi.getRecentMessages(limit),
  });
};

/**
 * 标记消息为已读
 */
export const useMarkAiMessageAsRead = () => {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (id: number) => aiMessageApi.markAsRead(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: [AI_MESSAGES_QUERY_KEY] });
    },
  });
};

/**
 * 标记所有消息为已读
 */
export const useMarkAllAiMessagesAsRead = () => {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: () => aiMessageApi.markAllAsRead(),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: [AI_MESSAGES_QUERY_KEY] });
    },
  });
};


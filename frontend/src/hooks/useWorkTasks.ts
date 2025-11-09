import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';

import { workTaskApi, WorkTaskQuery } from '@/api/workTask';
import { workSubtaskApi } from '@/api/workSubtask';
import { PaginatedData } from '@/types/common';
import { WorkTask, WorkSubtask, WorkflowDAGData, WorkTaskDAGData } from '@/types/workTask';

export const WORK_TASKS_QUERY_KEY = 'work-tasks';
export const WORK_SUBTASKS_QUERY_KEY = 'work-subtasks';

/**
 * 查询工作任务列表
 */
export const useWorkTaskList = (params: WorkTaskQuery) =>
  useQuery({
    queryKey: [WORK_TASKS_QUERY_KEY, params],
    queryFn: async () => {
      const response = await workTaskApi.list(params);
      return response.data.data as PaginatedData<WorkTask>;
    },
    keepPreviousData: true,
  });

/**
 * 查询工作任务详情
 */
export const useWorkTaskDetail = (id?: number) =>
  useQuery({
    queryKey: [WORK_TASKS_QUERY_KEY, id],
    enabled: Boolean(id),
    queryFn: async () => {
      if (!id) throw new Error('工作任务ID缺失');
      const response = await workTaskApi.detail(id);
      return response.data.data;
    },
  });

/**
 * 查询任务的DAG数据
 */
export const useWorkTaskDAG = (id?: number) =>
  useQuery({
    queryKey: [WORK_TASKS_QUERY_KEY, id, 'dag'],
    enabled: Boolean(id),
    queryFn: async () => {
      if (!id) throw new Error('工作任务ID缺失');
      const response = await workTaskApi.getTaskDAG(id);
      return response.data.data as WorkTaskDAGData;
    },
  });

/**
 * 创建工作任务
 */
export const useCreateWorkTask = () => {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: workTaskApi.create,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: [WORK_TASKS_QUERY_KEY] });
    },
  });
};

/**
 * 更新工作任务
 */
export const useUpdateWorkTask = () => {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: ({ id, data }: { id: number; data: Parameters<typeof workTaskApi.update>[1] }) =>
      workTaskApi.update(id, data),
    onSuccess: (_, variables) => {
      queryClient.invalidateQueries({ queryKey: [WORK_TASKS_QUERY_KEY] });
      queryClient.invalidateQueries({ queryKey: [WORK_TASKS_QUERY_KEY, variables.id] });
    },
  });
};

/**
 * 分配任务
 */
export const useAssignWorkTask = () => {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: ({ id, data }: { id: number; data: Parameters<typeof workTaskApi.assign>[1] }) =>
      workTaskApi.assign(id, data),
    onSuccess: (_, variables) => {
      queryClient.invalidateQueries({ queryKey: [WORK_TASKS_QUERY_KEY] });
      queryClient.invalidateQueries({ queryKey: [WORK_TASKS_QUERY_KEY, variables.id] });
    },
  });
};

/**
 * 开始任务
 */
export const useStartWorkTask = () => {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: workTaskApi.start,
    onSuccess: (_, id) => {
      queryClient.invalidateQueries({ queryKey: [WORK_TASKS_QUERY_KEY] });
      queryClient.invalidateQueries({ queryKey: [WORK_TASKS_QUERY_KEY, id] });
    },
  });
};

/**
 * 完成任务
 */
export const useCompleteWorkTask = () => {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: workTaskApi.complete,
    onSuccess: (_, id) => {
      queryClient.invalidateQueries({ queryKey: [WORK_TASKS_QUERY_KEY] });
      queryClient.invalidateQueries({ queryKey: [WORK_TASKS_QUERY_KEY, id] });
    },
  });
};

/**
 * 取消任务
 */
export const useCancelWorkTask = () => {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: workTaskApi.cancel,
    onSuccess: (_, id) => {
      queryClient.invalidateQueries({ queryKey: [WORK_TASKS_QUERY_KEY] });
      queryClient.invalidateQueries({ queryKey: [WORK_TASKS_QUERY_KEY, id] });
    },
  });
};

/**
 * 查询子任务列表
 */
export const useWorkSubtaskList = (taskId?: number) =>
  useQuery({
    queryKey: [WORK_SUBTASKS_QUERY_KEY, taskId],
    enabled: Boolean(taskId),
    queryFn: async () => {
      if (!taskId) throw new Error('工作任务ID缺失');
      const response = await workSubtaskApi.list(taskId);
      return response.data.data as WorkSubtask[];
    },
  });

/**
 * 查询子任务详情
 */
export const useWorkSubtaskDetail = (id?: number) =>
  useQuery({
    queryKey: [WORK_SUBTASKS_QUERY_KEY, id],
    enabled: Boolean(id),
    queryFn: async () => {
      if (!id) throw new Error('子任务ID缺失');
      const response = await workSubtaskApi.detail(id);
      return response.data.data;
    },
  });

/**
 * 创建子任务
 */
export const useCreateWorkSubtask = () => {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: ({ taskId, data }: { taskId: number; data: Parameters<typeof workSubtaskApi.create>[1] }) =>
      workSubtaskApi.create(taskId, data),
    onSuccess: (_, variables) => {
      queryClient.invalidateQueries({ queryKey: [WORK_SUBTASKS_QUERY_KEY, variables.taskId] });
      queryClient.invalidateQueries({ queryKey: [WORK_TASKS_QUERY_KEY] });
    },
  });
};

/**
 * 更新子任务
 */
export const useUpdateWorkSubtask = () => {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: ({ id, data }: { id: number; data: Parameters<typeof workSubtaskApi.update>[1] }) =>
      workSubtaskApi.update(id, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: [WORK_SUBTASKS_QUERY_KEY] });
    },
  });
};

/**
 * 分配子任务
 */
export const useAssignWorkSubtask = () => {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: ({ id, data }: { id: number; data: Parameters<typeof workSubtaskApi.assign>[1] }) =>
      workSubtaskApi.assign(id, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: [WORK_SUBTASKS_QUERY_KEY] });
    },
  });
};

/**
 * 开始子任务
 */
export const useStartWorkSubtask = () => {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: workSubtaskApi.start,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: [WORK_SUBTASKS_QUERY_KEY] });
    },
  });
};

/**
 * 完成子任务
 */
export const useCompleteWorkSubtask = () => {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: workSubtaskApi.complete,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: [WORK_SUBTASKS_QUERY_KEY] });
      queryClient.invalidateQueries({ queryKey: [WORK_TASKS_QUERY_KEY] });
    },
  });
};

/**
 * 取消子任务
 */
export const useCancelWorkSubtask = () => {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: workSubtaskApi.cancel,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: [WORK_SUBTASKS_QUERY_KEY] });
    },
  });
};


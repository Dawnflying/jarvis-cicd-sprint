import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';

import { iterationApi, IterationQuery, UpdateIterationRequest } from '@/api/iteration';
import { Iteration } from '@/types/iteration';
import { PaginatedData } from '@/types/common';
import { WorkflowDAGData } from '@/types/workTask';

export const ITERATIONS_QUERY_KEY = 'iterations';

export const useIterationList = (params: IterationQuery) =>
  useQuery({
    queryKey: [ITERATIONS_QUERY_KEY, params],
    queryFn: async () => {
      const response = await iterationApi.list(params);
      return response.data.data as PaginatedData<Iteration>;
    },
    keepPreviousData: true,
  });

export const useIterationDetail = (id?: number) =>
  useQuery({
    queryKey: [ITERATIONS_QUERY_KEY, id],
    enabled: Boolean(id),
    queryFn: async () => {
      if (!id) throw new Error('迭代ID缺失');
      const response = await iterationApi.detail(id);
      return response.data.data;
    },
  });

/**
 * 查询迭代的工作流DAG图
 */
export const useWorkflowDAG = (iterationId?: number) =>
  useQuery({
    queryKey: [ITERATIONS_QUERY_KEY, iterationId, 'workflow-dag'],
    enabled: Boolean(iterationId),
    queryFn: async () => {
      if (!iterationId) throw new Error('迭代ID缺失');
      const response = await iterationApi.getWorkflowDAG(iterationId);
      return response.data.data as WorkflowDAGData;
    },
  });

/**
 * 生成工作任务流
 */
export const useGenerateWorkflow = () => {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: iterationApi.generateWorkflow,
    onSuccess: (_, iterationId) => {
      queryClient.invalidateQueries({ queryKey: [ITERATIONS_QUERY_KEY, iterationId] });
      queryClient.invalidateQueries({ queryKey: [ITERATIONS_QUERY_KEY, iterationId, 'workflow-dag'] });
      queryClient.invalidateQueries({ queryKey: ['work-tasks'] });
    },
  });
};

/**
 * 添加需求到迭代
 */
export const useAddRequirementToIteration = () => {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: ({ iterationId, requirementId }: { iterationId: number; requirementId: number }) =>
      iterationApi.addRequirement(iterationId, requirementId),
    onSuccess: (_, variables) => {
      queryClient.invalidateQueries({ queryKey: [ITERATIONS_QUERY_KEY, variables.iterationId] });
      queryClient.invalidateQueries({ queryKey: ['requirements'] });
    },
  });
};

/**
 * 从迭代移除需求
 */
export const useRemoveRequirementFromIteration = () => {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: ({ iterationId, requirementId }: { iterationId: number; requirementId: number }) =>
      iterationApi.removeRequirement(iterationId, requirementId),
    onSuccess: (_, variables) => {
      queryClient.invalidateQueries({ queryKey: [ITERATIONS_QUERY_KEY, variables.iterationId] });
      queryClient.invalidateQueries({ queryKey: ['requirements'] });
    },
  });
};

/**
 * 更新迭代
 */
export const useUpdateIteration = () => {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: ({ id, data }: { id: number; data: UpdateIterationRequest }) =>
      iterationApi.update(id, data),
    onSuccess: (_, variables) => {
      queryClient.invalidateQueries({ queryKey: [ITERATIONS_QUERY_KEY, variables.id] });
      queryClient.invalidateQueries({ queryKey: [ITERATIONS_QUERY_KEY] });
    },
  });
};

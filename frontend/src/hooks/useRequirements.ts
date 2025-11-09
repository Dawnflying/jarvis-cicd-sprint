import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';

import { requirementApi, RequirementQuery, UpdateRequirementRequest } from '@/api/requirement';
import { PaginatedData } from '@/types/common';
import { Requirement } from '@/types/requirement';

export const REQUIREMENTS_QUERY_KEY = 'requirements';

export const useRequirementList = (params: RequirementQuery) =>
  useQuery({
    queryKey: [REQUIREMENTS_QUERY_KEY, params],
    queryFn: async () => {
      const response = await requirementApi.list(params);
      return response.data.data as PaginatedData<Requirement>;
    },
    keepPreviousData: true,
  });

export const useRequirementDetail = (id?: number) =>
  useQuery({
    queryKey: [REQUIREMENTS_QUERY_KEY, id],
    enabled: Boolean(id),
    queryFn: async () => {
      if (!id) throw new Error('需求ID缺失');
      const response = await requirementApi.detail(id);
      return response.data.data;
    },
  });

/**
 * 更新需求
 */
export const useUpdateRequirement = () => {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: ({ id, data }: { id: number; data: UpdateRequirementRequest }) =>
      requirementApi.update(id, data),
    onSuccess: (_, variables) => {
      queryClient.invalidateQueries({ queryKey: [REQUIREMENTS_QUERY_KEY, variables.id] });
      queryClient.invalidateQueries({ queryKey: [REQUIREMENTS_QUERY_KEY] });
    },
  });
};

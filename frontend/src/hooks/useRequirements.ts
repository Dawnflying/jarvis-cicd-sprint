import { useQuery } from '@tanstack/react-query';

import { requirementApi, RequirementQuery } from '@/api/requirement';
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

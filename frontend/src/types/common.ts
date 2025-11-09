export interface ApiResponse<T> {
  code: number;
  message: string;
  data: T;
  timestamp: number;
}

export interface Pagination {
  page: number;
  size: number;
  total: number;
  totalPages: number;
}

export interface PaginatedData<T> {
  items: T[];
  pagination: Pagination;
}

export type RequirementPriority = 'P0' | 'P1' | 'P2' | 'P3';
export type RequirementType = 'feature' | 'hotfix' | 'small_feature';

export type IterationStatus = 'planning' | 'active' | 'released' | 'retrospective';

export interface OptionItem<T extends string | number = string> {
  label: string;
  value: T;
}

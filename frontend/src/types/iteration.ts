import { UserSummary } from '@/types/user';
import { IterationStatus } from '@/types/common';
import { Requirement } from '@/types/requirement';

export interface IterationStatistics {
  totalRequirements: number;
  completedRequirements: number;
  progress: number;
}

export interface Iteration {
  id: number;
  iterationNumber: string;
  iterationName: string;
  startDate: string;
  endDate: string;
  week1ReleaseDate?: string;
  week2ReleaseDate?: string;
  status: IterationStatus;
  owner?: UserSummary;
  description?: string;
  goals?: string;
  statistics?: IterationStatistics;
}

export interface IterationDetail extends Iteration {
  requirements?: Requirement[];
}

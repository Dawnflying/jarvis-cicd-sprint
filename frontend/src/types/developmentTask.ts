import { RequirementPriority } from '@/types/common';
import { UserSummary } from '@/types/user';

export type DevelopmentTaskStatus =
  | 'pending' // 待分配
  | 'assigned' // 已分配
  | 'in_progress' // 进行中
  | 'testing' // 测试中
  | 'completed' // 已完成
  | 'closed'; // 已关闭

export type AssigneeType = 'dev_leader' | 'developer';

export interface DevelopmentTask {
  id: number;
  taskNumber: string;
  requirementId: number;
  requirementTitle?: string;
  title: string;
  description?: string;
  status: DevelopmentTaskStatus;
  priority: RequirementPriority;
  architectId: number;
  architect?: UserSummary;
  assigneeId?: number;
  assignee?: UserSummary;
  assigneeType?: AssigneeType;
  estimatedWorkload?: number;
  actualWorkload?: number;
  technicalDesignUrl?: string;
  codeBranchId?: number;
  reviewId?: number;
  startDate?: string;
  endDate?: string;
  completedAt?: string;
  createdAt?: string;
  updatedAt?: string;
}


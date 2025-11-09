import { RequirementPriority, RequirementType } from '@/types/common';
import { UserSummary } from '@/types/user';

// 简化后的核心状态
export type RequirementStatus =
  | 'draft'
  | 'quick_review' // 快速通道评审
  | 'reviewing' // 标准通道评审中
  | 'approved' // 已通过
  | 'rejected' // 已驳回
  | 'designing' // 设计中（标准通道）
  | 'design_reviewing' // 设计评审中
  | 'design_approved' // 设计已通过
  | 'developing' // 开发中
  | 'testing' // 测试中
  | 'pending_release' // 待发布
  | 'released' // 已发布
  | 'closed'; // 已关闭

// 子状态（用于详细状态描述）
export type RequirementSubStatus =
  | 'ui_designing'
  | 'outline_designing'
  | 'tech_designing'
  | 'test_analyzing'
  | null;

// 流程类型
export type WorkflowType = 'fast_track' | 'standard_track';

export interface Requirement {
  id: number;
  reqNumber: string;
  title: string;
  description?: string;
  type: RequirementType;
  priority: RequirementPriority;
  workflowType?: WorkflowType;
  status: RequirementStatus;
  subStatus?: RequirementSubStatus;
  iterationId?: number;
  iterationName?: string;
  creator?: UserSummary;
  productManager?: UserSummary;
  devLeader?: UserSummary;
  tester?: UserSummary;
  architect?: UserSummary;
  estimatedWorkload?: number;
  actualWorkload?: number;
  prdUrl?: string;
  acceptanceCriteria?: string;
  businessValue?: 'high' | 'medium' | 'low';
  technicalComplexity?: 'high' | 'medium' | 'low';
  tags?: string[];
  autoTransitionEnabled?: boolean;
  createdAt?: string;
  updatedAt?: string;
}

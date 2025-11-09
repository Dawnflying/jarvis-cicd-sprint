import { RequirementPriority, RequirementType } from '@/types/common';
import { UserSummary } from '@/types/user';

export type RequirementStatus =
  | 'draft'
  | 'pending_review'
  | 'reviewing'
  | 'approved'
  | 'rejected'
  | 'ui_designing'
  | 'ui_design_reviewing'
  | 'ui_design_approved'
  | 'outline_designing'
  | 'outline_design_reviewing'
  | 'outline_design_approved'
  | 'tech_designing'
  | 'tech_design_reviewing'
  | 'tech_design_approved'
  | 'developing'
  | 'test_analyzing'
  | 'test_analysis_reviewing'
  | 'test_analysis_approved'
  | 'testing'
  | 'pending_release'
  | 'released'
  | 'closed';

export interface Requirement {
  id: number;
  reqNumber: string;
  title: string;
  description?: string;
  type: RequirementType;
  priority: RequirementPriority;
  status: RequirementStatus;
  iterationId?: number;
  iterationName?: string;
  creator?: UserSummary;
  productManager?: UserSummary;
  devLeader?: UserSummary;
  tester?: UserSummary;
  estimatedWorkload?: number;
  actualWorkload?: number;
  prdUrl?: string;
  acceptanceCriteria?: string;
  businessValue?: 'high' | 'medium' | 'low';
  technicalComplexity?: 'high' | 'medium' | 'low';
  tags?: string[];
  createdAt?: string;
  updatedAt?: string;
}

import { UserSummary } from '@/types/user';

export type ReviewType =
  | 'requirement'
  | 'ui'
  | 'outline_design'
  | 'tech_design'
  | 'test'
  | 'release';

export type ReviewStatus =
  | 'pending'
  | 'scheduled'
  | 'in_progress'
  | 'approved'
  | 'rejected'
  | 'revision';

export interface ReviewParticipant {
  user: UserSummary;
  role: 'reviewer' | 'approver' | 'observer' | 'presenter';
  vote?: 'approve' | 'reject' | 'abstain' | 'conditional';
  comment?: string;
  isRequired?: boolean;
}

export interface Review {
  id: number;
  reviewNumber: string;
  reviewType: ReviewType;
  reviewName: string;
  relatedType: 'requirement' | 'design' | 'test_plan' | 'release_plan' | 'development_task';
  relatedId: number;
  status: ReviewStatus;
  scheduledDate?: string;
  meetingUrl?: string;
  initiator?: UserSummary;
  participants: ReviewParticipant[];
}

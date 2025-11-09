import { RequirementPriority, RequirementType } from '@/types/common';
import { RequirementStatus, RequirementSubStatus, WorkflowType } from '@/types/requirement';
import { WorkTaskStatus, TaskType } from '@/types/workTask';

export const REQUIREMENT_TYPE_OPTIONS: Record<RequirementType, string> = {
  feature: '主功能',
  hotfix: '紧急修复',
  small_feature: '小功能',
};

export const REQUIREMENT_PRIORITY_OPTIONS: Record<RequirementPriority, string> = {
  P0: 'P0 - 致命',
  P1: 'P1 - 高',
  P2: 'P2 - 中',
  P3: 'P3 - 低',
};

export const WORKFLOW_TYPE_OPTIONS: Record<WorkflowType, string> = {
  fast_track: '快速通道',
  standard_track: '标准通道',
};

// 简化后的状态选项
export const REQUIREMENT_STATUS_OPTIONS: Record<RequirementStatus, string> = {
  draft: '草稿',
  quick_review: '快速评审',
  reviewing: '评审中',
  approved: '已通过',
  rejected: '已驳回',
  designing: '设计中',
  design_reviewing: '设计评审中',
  design_approved: '设计已通过',
  developing: '开发中',
  testing: '测试中',
  pending_release: '待发布',
  released: '已发布',
  closed: '已关闭',
};

// 子状态选项
export const REQUIREMENT_SUB_STATUS_OPTIONS: Record<RequirementSubStatus, string> = {
  ui_designing: 'UI设计中',
  outline_designing: '概要设计中',
  tech_designing: '技术设计中',
  test_analyzing: '测试分析中',
  null: '',
};

// 获取状态的显示文本（包含子状态）
export const getRequirementStatusText = (status: RequirementStatus, subStatus?: RequirementSubStatus): string => {
  const statusText = REQUIREMENT_STATUS_OPTIONS[status];
  if (subStatus && subStatus !== 'null' && REQUIREMENT_SUB_STATUS_OPTIONS[subStatus]) {
    return `${statusText} (${REQUIREMENT_SUB_STATUS_OPTIONS[subStatus]})`;
  }
  return statusText;
};

// 工作任务状态选项
export const TASK_STATUS_OPTIONS: Record<WorkTaskStatus, string> = {
  pending: '待分配',
  assigned: '已分配',
  in_progress: '进行中',
  blocked: '阻塞中',
  completed: '已完成',
  cancelled: '已取消',
};

// 工作任务类型选项
export const TASK_TYPE_OPTIONS: Record<TaskType, string> = {
  interaction_review: '交互评审',
  ui_review: 'UI评审',
  outline_design_review: '概要设计评审',
  detailed_tech_review: '详细技术评审',
  test_analysis_review: '测试分析评审',
  development_task: '开发任务',
  integration_task: '联调任务',
  test_submission_task: '提测任务',
  testing_task: '测试任务',
  release_review_task: '发布评审任务',
  release_task: '发布任务',
};

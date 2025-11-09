import { RequirementPriority, RequirementType } from '@/types/common';
import { RequirementStatus } from '@/types/requirement';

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

export const REQUIREMENT_STATUS_OPTIONS: Record<RequirementStatus, string> = {
  draft: '草稿',
  pending_review: '待评审',
  reviewing: '评审中',
  approved: '已通过',
  rejected: '已驳回',
  ui_designing: 'UI设计中',
  ui_design_reviewing: 'UI设计评审',
  ui_design_approved: 'UI已通过',
  outline_designing: '概要设计中',
  outline_design_reviewing: '概要设计评审',
  outline_design_approved: '概要设计通过',
  tech_designing: '技术设计中',
  tech_design_reviewing: '技术设计评审',
  tech_design_approved: '技术设计通过',
  developing: '开发中',
  test_analyzing: '测试分析中',
  test_analysis_reviewing: '测试评审',
  test_analysis_approved: '测试分析通过',
  testing: '测试执行中',
  pending_release: '待发布',
  released: '已发布',
  closed: '已关闭',
};

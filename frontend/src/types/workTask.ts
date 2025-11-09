import { RequirementPriority } from '@/types/common';
import { UserSummary } from '@/types/user';

/**
 * 工作任务类型
 */
export type TaskType =
  | 'interaction_review' // 交互评审
  | 'ui_review' // UI评审
  | 'outline_design_review' // 概要设计评审
  | 'detailed_tech_review' // 详细技术评审
  | 'test_analysis_review' // 测试分析评审
  | 'development_task' // 开发任务
  | 'integration_task' // 联调任务
  | 'test_submission_task' // 提测任务
  | 'testing_task' // 测试任务
  | 'release_review_task' // 发布评审任务
  | 'release_task'; // 发布任务

/**
 * 工作任务状态
 */
export type WorkTaskStatus =
  | 'pending' // 待分配
  | 'assigned' // 已分配
  | 'in_progress' // 进行中
  | 'blocked' // 阻塞中
  | 'completed' // 已完成
  | 'cancelled'; // 已取消

/**
 * 工作任务
 */
export interface WorkTask {
  id: number;
  taskNumber: string;
  iterationId: number;
  taskType: TaskType;
  title: string;
  description?: string;
  status: WorkTaskStatus;
  assigneeId?: number;
  assignee?: UserSummary;
  plannedStartTime?: string;
  plannedEndTime?: string;
  actualStartTime?: string;
  actualEndTime?: string;
  estimatedDuration?: number;
  priority: RequirementPriority;
  relatedRequirementId?: number;
  relatedReviewId?: number;
  notificationSent?: boolean;
  dependencyTaskIds?: number[];
  createdAt?: string;
  updatedAt?: string;
}

/**
 * 子任务状态
 */
export type WorkSubtaskStatus =
  | 'pending' // 待分配
  | 'assigned' // 已分配
  | 'in_progress' // 进行中
  | 'completed' // 已完成
  | 'cancelled'; // 已取消

/**
 * 子任务
 */
export interface WorkSubtask {
  id: number;
  subtaskNumber: string;
  workTaskId: number;
  title: string;
  description?: string;
  status: WorkSubtaskStatus;
  assigneeId?: number;
  assignee?: UserSummary;
  assigneeName?: string; // 后端返回的执行人名称
  plannedStartTime?: string;
  plannedEndTime?: string;
  actualStartTime?: string;
  actualEndTime?: string;
  estimatedDuration?: number;
  createdAt?: string;
  updatedAt?: string;
}

/**
 * DAG节点数据
 */
export interface DAGNode {
  id: number;
  taskNumber: string;
  taskType: TaskType;
  title: string;
  status: WorkTaskStatus;
  assigneeId?: number;
  assignee?: UserSummary;
  plannedStartTime?: string;
  plannedEndTime?: string;
  subtasks?: WorkSubtask[]; // 子任务列表
}

/**
 * DAG边数据
 */
export interface DAGEdge {
  id: string;
  source: number;
  target: number;
  dependencyType: string;
}

/**
 * 工作流DAG数据
 */
export interface WorkflowDAGData {
  nodes: DAGNode[];
  edges: DAGEdge[];
}

/**
 * 任务DAG数据
 */
export interface WorkTaskDAGData {
  task: WorkTask;
  dependencyTasks: WorkTask[];
  dependentTasks: WorkTask[];
}

/**
 * 工作任务查询参数
 */
export interface WorkTaskQuery {
  iterationId?: number;
  taskType?: TaskType;
  status?: WorkTaskStatus;
  assigneeId?: number;
  page?: number;
  size?: number;
}


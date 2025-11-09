import { useMemo, useCallback, useState, useEffect } from 'react';
import { Card, Tag, Empty, Dropdown, Modal, Form, Select, DatePicker, message, Button, List, Badge, Input, InputNumber, Table, Space, Collapse } from 'antd';
import type { MenuProps } from 'antd';
import type { ColumnsType } from 'antd/es/table';
import { UserOutlined, PlusOutlined, CheckCircleOutlined, ClockCircleOutlined, AppstoreOutlined, UnorderedListOutlined, DownOutlined, RightOutlined } from '@ant-design/icons';
import {
  ReactFlow,
  Node,
  Edge,
  Background,
  Controls,
  MiniMap,
  useNodesState,
  useEdgesState,
  ConnectionMode,
  Position,
  MarkerType,
  Handle,
} from '@xyflow/react';
import '@xyflow/react/dist/style.css';
import dagre from 'dagre';
import { WorkflowDAGData, DAGNode, DAGEdge, WorkTaskStatus, TaskType, WorkSubtask } from '@/types/workTask';
import { formatDateTime } from '@/utils/format';
import { TASK_TYPE_OPTIONS, TASK_STATUS_OPTIONS } from '@/utils/constants';
import { useAssignWorkTask, useUpdateWorkTask, useCreateWorkSubtask, useAssignWorkSubtask, useUpdateWorkSubtask, useStartWorkTask, useCompleteWorkTask } from '@/hooks/useWorkTasks';
import { useUserList } from '@/hooks/useUsers';
import { useQueryClient } from '@tanstack/react-query';
import dayjs from 'dayjs';

/**
 * 任务状态颜色映射
 */
const STATUS_COLORS: Record<WorkTaskStatus, string> = {
  pending: '#d9d9d9',
  assigned: '#1890ff',
  in_progress: '#52c41a',
  blocked: '#ff4d4f',
  completed: '#52c41a',
  cancelled: '#d9d9d9',
};

/**
 * 任务类型颜色映射
 */
const TASK_TYPE_COLORS: Record<TaskType, string> = {
  interaction_review: '#722ed1',
  ui_review: '#eb2f96',
  outline_design_review: '#13c2c2',
  detailed_tech_review: '#1890ff',
  test_analysis_review: '#fa8c16',
  development_task: '#52c41a',
  integration_task: '#faad14',
  test_submission_task: '#2f54eb',
  testing_task: '#f5222d',
  release_review_task: '#a0d911',
  release_task: '#52c41a',
};

interface WorkflowDAGProps {
  data?: WorkflowDAGData;
  loading?: boolean;
  onNodeClick?: (nodeId: number) => void;
  onRefresh?: () => void;
}

interface TaskNodeProps {
  data: DAGNode & {
    onAssign?: (nodeId: number) => void;
    onSetDeadline?: (nodeId: number) => void;
    onCreateSubtask?: (nodeId: number) => void;
    onAssignSubtask?: (subtaskId: number, taskId: number) => void;
    onSetSubtaskDeadline?: (subtaskId: number, taskId: number) => void;
    onStart?: (nodeId: number) => void;
    onComplete?: (nodeId: number) => void;
    canStart?: boolean;
    canComplete?: boolean;
    allNodes?: DAGNode[];
    allEdges?: DAGEdge[];
    subtasks?: WorkSubtask[];
    onRefresh?: () => void;
  };
}

/**
 * 自定义任务节点组件 - 支持右键菜单、执行人显示、子任务列表
 */
const TaskNode: React.FC<TaskNodeProps> = ({ data }) => {
  const [expanded, setExpanded] = useState(false);
  // 已完成节点使用绿色边框
  const borderColor = data.status === 'completed' ? '#52c41a' : (STATUS_COLORS[data.status] || '#d9d9d9');
  const statusColor = STATUS_COLORS[data.status] || '#d9d9d9';
  const typeColor = TASK_TYPE_COLORS[data.taskType] || '#1890ff';
  const subtasks = data.subtasks || [];
  const completedSubtasks = subtasks.filter(s => s.status === 'completed').length;
  const totalSubtasks = subtasks.length;

  const menuItems: MenuProps['items'] = [
    {
      key: 'assign',
      label: '分配执行人',
      onClick: () => data.onAssign?.(data.id),
      disabled: data.status === 'completed',
    },
    {
      key: 'deadline',
      label: '设置截止日期',
      onClick: () => data.onSetDeadline?.(data.id),
      disabled: data.status === 'completed',
    },
    {
      key: 'createSubtask',
      label: '创建子任务',
      onClick: () => data.onCreateSubtask?.(data.id),
      disabled: data.status === 'completed',
    },
    {
      type: 'divider',
    },
    {
      key: 'start',
      label: '开始任务',
      onClick: () => data.onStart?.(data.id),
      disabled: !data.canStart || data.status === 'completed' || data.status === 'in_progress',
    },
    {
      key: 'complete',
      label: '完成任务',
      onClick: () => data.onComplete?.(data.id),
      disabled: !data.canComplete || data.status !== 'in_progress',
    },
  ];

  return (
    <Dropdown menu={{ items: menuItems }} trigger={['contextMenu']}>
      <div
        style={{
          background: '#fff',
          border: `2px solid ${borderColor}`,
          borderRadius: 8,
          padding: 12,
          minWidth: 250,
          maxWidth: 300,
          boxShadow: '0 2px 8px rgba(0,0,0,0.1)',
          cursor: 'default',
          position: 'relative',
          opacity: data.status === 'completed' ? 0.9 : 1,
        }}
        onMouseEnter={(e) => {
          e.currentTarget.style.boxShadow = '0 4px 12px rgba(0,0,0,0.15)';
        }}
        onMouseLeave={(e) => {
          e.currentTarget.style.boxShadow = '0 2px 8px rgba(0,0,0,0.1)';
        }}
      >
        {/* 源连接点（右侧，用于输出） */}
        <Handle
          type="source"
          position={Position.Right}
          id="source"
          style={{
            background: '#1890ff',
            width: 10,
            height: 10,
            border: '2px solid #fff',
          }}
        />

        {/* 目标连接点（左侧，用于输入） */}
        <Handle
          type="target"
          position={Position.Left}
          id="target"
          style={{
            background: '#1890ff',
            width: 10,
            height: 10,
            border: '2px solid #fff',
          }}
        />

        <div style={{ display: 'flex', alignItems: 'center', gap: 8, marginBottom: 8 }}>
          <Tag color={statusColor} style={{ margin: 0 }}>
            {TASK_STATUS_OPTIONS[data.status]}
          </Tag>
          <Tag color={typeColor} style={{ margin: 0 }}>
            {TASK_TYPE_OPTIONS[data.taskType]}
          </Tag>
        </div>
        <div style={{ fontWeight: 500, marginBottom: 4, fontSize: 14 }}>{data.title}</div>
        <div style={{ fontSize: 11, color: '#999', marginBottom: 4 }}>{data.taskNumber}</div>

        {/* 执行人显示 */}
        {data.assignee && (
          <div style={{ fontSize: 11, color: '#666', marginBottom: 4, display: 'flex', alignItems: 'center', gap: 4 }}>
            <UserOutlined />
            <span>{data.assignee.realName || data.assignee.username}</span>
          </div>
        )}

        {data.plannedStartTime && data.plannedEndTime && (
          <div style={{ fontSize: 11, color: '#999', marginBottom: 4 }}>
            {formatDateTime(data.plannedStartTime)} ~ {formatDateTime(data.plannedEndTime)}
          </div>
        )}

        {/* 子任务列表 */}
        {totalSubtasks > 0 && (
          <div style={{ marginTop: 8, borderTop: '1px solid #f0f0f0', paddingTop: 8 }}>
            <div
              style={{
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'space-between',
                cursor: 'pointer',
                fontSize: 12,
                color: '#666',
                marginBottom: 8,
              }}
              onClick={() => setExpanded(!expanded)}
            >
              <span>
                子任务 ({completedSubtasks}/{totalSubtasks})
              </span>
              <Badge
                count={totalSubtasks - completedSubtasks}
                style={{ backgroundColor: totalSubtasks === completedSubtasks ? '#52c41a' : '#faad14' }}
              />
            </div>
            {expanded && (
              <div style={{ display: 'flex', flexDirection: 'column', gap: 8 }}>
                {subtasks.map((subtask) => (
                  <Dropdown
                    key={subtask.id}
                    menu={{
                      items: [
                        {
                          key: 'assign',
                          label: '分配执行人',
                          onClick: () => data.onAssignSubtask?.(subtask.id, data.id),
                        },
                        {
                          key: 'deadline',
                          label: '设置截止日期',
                          onClick: () => data.onSetSubtaskDeadline?.(subtask.id, data.id),
                        },
                      ],
                    }}
                    trigger={['contextMenu']}
                  >
                    <div
                      style={{
                        background: '#f9f9f9',
                        border: `1px solid ${subtask.status === 'completed' ? '#52c41a' : '#d9d9d9'}`,
                        borderRadius: 4,
                        padding: 8,
                        fontSize: 11,
                        cursor: 'default',
                        position: 'relative',
                      }}
                      onMouseEnter={(e) => {
                        e.currentTarget.style.background = '#f0f0f0';
                      }}
                      onMouseLeave={(e) => {
                        e.currentTarget.style.background = '#f9f9f9';
                      }}
                    >
                      <div style={{ display: 'flex', alignItems: 'center', gap: 4, marginBottom: 4 }}>
                        {subtask.status === 'completed' ? (
                          <CheckCircleOutlined style={{ color: '#52c41a' }} />
                        ) : (
                          <ClockCircleOutlined style={{ color: '#faad14' }} />
                        )}
                        <span style={{ fontWeight: 500, flex: 1 }}>{subtask.title}</span>
                        <Tag
                          color={
                            subtask.status === 'completed'
                              ? 'success'
                              : subtask.status === 'in_progress'
                              ? 'processing'
                              : 'default'
                          }
                        >
                          {subtask.status === 'completed'
                            ? '已完成'
                            : subtask.status === 'in_progress'
                            ? '进行中'
                            : subtask.status === 'assigned'
                            ? '已分配'
                            : '待分配'}
                        </Tag>
                      </div>
                      {subtask.assignee && (
                        <div style={{ fontSize: 10, color: '#999', marginBottom: 2 }}>
                          <UserOutlined style={{ marginRight: 4 }} />
                          {subtask.assignee.realName || subtask.assignee.username}
                        </div>
                      )}
                      {subtask.plannedEndTime && (
                        <div style={{ fontSize: 10, color: '#999' }}>
                          截止: {formatDateTime(subtask.plannedEndTime)}
                        </div>
                      )}
                    </div>
                  </Dropdown>
                ))}
              </div>
            )}
          </div>
        )}
      </div>
    </Dropdown>
  );
};

const nodeTypes = {
  task: TaskNode,
};

/**
 * 使用dagre进行层次布局
 */
function getLayoutedElements(nodes: Node[], edges: Edge[], direction: 'TB' | 'LR' = 'TB') {
  const dagreGraph = new dagre.graphlib.Graph();
  dagreGraph.setDefaultEdgeLabel(() => ({}));
  // 增加节点间距和层级间距，使连接线更清晰
  dagreGraph.setGraph({
    rankdir: direction,
    nodesep: 80,  // 节点之间的最小间距
    ranksep: 150, // 层级之间的间距
    edgesep: 10,  // 边之间的间距
  });

  nodes.forEach((node) => {
    // 根据节点是否有子任务调整高度
    const nodeData = node.data as unknown as DAGNode & { subtasks?: WorkSubtask[] };
    const hasSubtasks = nodeData.subtasks && nodeData.subtasks.length > 0;
    const baseHeight = 120;
    const subtaskHeight = hasSubtasks ? 60 : 0; // 子任务区域高度
    dagreGraph.setNode(node.id, { width: 250, height: baseHeight + subtaskHeight });
  });

  // 添加边到图中（用于布局计算）
  if (edges && edges.length > 0) {
    edges.forEach((edge) => {
      // 确保边的source和target都在图中
      if (dagreGraph.hasNode(edge.source) && dagreGraph.hasNode(edge.target)) {
        dagreGraph.setEdge(edge.source, edge.target);
      }
    });
  }

  // 如果没有边，dagre会自动将节点排列成一行
  // 这确保了即使没有依赖关系，节点也能正确显示

  dagre.layout(dagreGraph);

  const layoutedNodes = nodes.map((node) => {
    const nodeWithPosition = dagreGraph.node(node.id);
    return {
      ...node,
      position: {
        x: nodeWithPosition.x - 110, // 减去节点宽度的一半
        y: nodeWithPosition.y - 60, // 减去节点高度的一半
      },
    };
  });

  return { nodes: layoutedNodes, edges };
}

/**
 * 工作流DAG图组件 - 使用react-flow实现真正的图形化展示，支持DAG图和列表视图切换
 */
const WorkflowDAG: React.FC<WorkflowDAGProps> = ({ data, loading, onNodeClick, onRefresh }) => {
  const queryClient = useQueryClient();
  const assignMutation = useAssignWorkTask();
  const updateMutation = useUpdateWorkTask();
  const { data: userListData, isLoading: userListLoading } = useUserList({ page: 1, size: 100 });
  const [viewMode, setViewMode] = useState<'dag' | 'list'>('list');
  const [expandedRowKeys, setExpandedRowKeys] = useState<React.Key[]>([]);

  // 调试：检查用户列表数据
  if (process.env.NODE_ENV === 'development') {
    console.log('用户列表数据:', {
      userListData,
      items: userListData?.items,
      itemsLength: userListData?.items?.length,
      loading: userListLoading,
    });
  }
  const [assignModalVisible, setAssignModalVisible] = useState(false);
  const [deadlineModalVisible, setDeadlineModalVisible] = useState(false);
  const [subtaskModalVisible, setSubtaskModalVisible] = useState(false);
  const [subtaskAssignModalVisible, setSubtaskAssignModalVisible] = useState(false);
  const [subtaskDeadlineModalVisible, setSubtaskDeadlineModalVisible] = useState(false);
  const [selectedTaskId, setSelectedTaskId] = useState<number | null>(null);
  const [selectedSubtaskId, setSelectedSubtaskId] = useState<number | null>(null);
  const [assignForm] = Form.useForm();
  const [deadlineForm] = Form.useForm();
  const [subtaskForm] = Form.useForm();
  const [subtaskAssignForm] = Form.useForm();
  const [subtaskDeadlineForm] = Form.useForm();
  const createSubtaskMutation = useCreateWorkSubtask();
  const assignSubtaskMutation = useAssignWorkSubtask();
  const updateSubtaskMutation = useUpdateWorkSubtask();
  const startTaskMutation = useStartWorkTask();
  const completeTaskMutation = useCompleteWorkTask();

  // 检查前序节点是否都已完成
  const checkDependenciesCompleted = useCallback((taskId: number): boolean => {
    if (!data?.edges || !data?.nodes) return true; // 没有依赖关系，可以执行

    // 找到所有依赖此任务的边（即此任务依赖的其他任务）
    const dependencies = data.edges.filter(edge => edge.target === taskId);
    if (dependencies.length === 0) return true; // 第一个节点，没有依赖，可以执行

    // 检查所有依赖任务是否都已完成
    return dependencies.every(edge => {
      const depNode = data.nodes.find(n => n.id === edge.source);
      return depNode?.status === 'completed';
    });
  }, [data]);

  // 获取前一个节点的截止日期
  const getPreviousNodeDeadline = useCallback((taskId: number): string | null => {
    if (!data?.edges || !data?.nodes) return null;

    // 找到所有依赖此任务的边（即此任务依赖的其他任务）
    const dependencies = data.edges.filter(edge => edge.target === taskId);
    if (dependencies.length === 0) return null; // 第一个节点，没有依赖

    // 找到所有依赖任务中最大的截止日期
    let maxDeadline: string | null = null;
    dependencies.forEach(edge => {
      const depNode = data.nodes.find(n => n.id === edge.source);
      if (depNode?.plannedEndTime) {
        if (!maxDeadline || depNode.plannedEndTime > maxDeadline) {
          maxDeadline = depNode.plannedEndTime;
        }
      }
    });

    return maxDeadline;
  }, [data]);

  // 处理分配执行人
  const handleAssign = useCallback((taskId: number) => {
    setSelectedTaskId(taskId);
    const task = data?.nodes.find(n => n.id === taskId);
    assignForm.setFieldsValue({ assigneeId: task?.assigneeId });
    setAssignModalVisible(true);
  }, [data, assignForm]);

  // 处理设置截止日期
  const handleSetDeadline = useCallback((taskId: number) => {
    setSelectedTaskId(taskId);
    const task = data?.nodes.find(n => n.id === taskId);
    const previousDeadline = getPreviousNodeDeadline(taskId);
    deadlineForm.setFieldsValue({
      plannedEndTime: task?.plannedEndTime ? dayjs(task.plannedEndTime) : null,
    });
    setDeadlineModalVisible(true);
  }, [data, deadlineForm, getPreviousNodeDeadline]);

  // 处理创建子任务
  const handleCreateSubtask = useCallback((taskId: number) => {
    setSelectedTaskId(taskId);
    subtaskForm.resetFields();
    setSubtaskModalVisible(true);
  }, [subtaskForm]);

  // 提交创建子任务
  const handleSubtaskSubmit = useCallback(async () => {
    if (!selectedTaskId) return;
    try {
      const values = await subtaskForm.validateFields();
      await createSubtaskMutation.mutateAsync({
        taskId: selectedTaskId,
        data: {
          title: values.title,
          description: values.description,
          assigneeId: values.assigneeId,
          estimatedDuration: values.estimatedDuration,
        },
      });
      message.success('创建子任务成功');
      setSubtaskModalVisible(false);
      onRefresh?.();
    } catch (error) {
      message.error('创建子任务失败');
    }
  }, [selectedTaskId, subtaskForm, createSubtaskMutation, onRefresh]);

  // 处理分配子任务执行人
  const handleAssignSubtask = useCallback((subtaskId: number, taskId: number) => {
    setSelectedSubtaskId(subtaskId);
    setSelectedTaskId(taskId);
    const task = data?.nodes.find(n => n.id === taskId);
    const subtask = task?.subtasks?.find(s => s.id === subtaskId);
    subtaskAssignForm.setFieldsValue({ assigneeId: subtask?.assigneeId });
    setSubtaskAssignModalVisible(true);
  }, [data, subtaskAssignForm]);

  // 处理设置子任务截止日期
  const handleSetSubtaskDeadline = useCallback((subtaskId: number, taskId: number) => {
    setSelectedSubtaskId(subtaskId);
    setSelectedTaskId(taskId);
    const task = data?.nodes.find(n => n.id === taskId);
    const subtask = task?.subtasks?.find(s => s.id === subtaskId);
    subtaskDeadlineForm.setFieldsValue({
      plannedEndTime: subtask?.plannedEndTime ? dayjs(subtask.plannedEndTime) : null,
    });
    setSubtaskDeadlineModalVisible(true);
  }, [data, subtaskDeadlineForm]);

  // 处理开始任务
  const handleStartTask = useCallback(async (taskId: number) => {
    if (!checkDependenciesCompleted(taskId)) {
      message.warning('前序节点未完成，无法开始此任务');
      return;
    }
    try {
      await startTaskMutation.mutateAsync(taskId);
      message.success('任务已开始');
      onRefresh?.();
    } catch (error: any) {
      message.error(error.response?.data?.message || error.message || '开始任务失败');
    }
  }, [checkDependenciesCompleted, startTaskMutation, onRefresh]);

  // 处理完成任务
  const handleCompleteTask = useCallback(async (taskId: number) => {
    if (!checkDependenciesCompleted(taskId)) {
      message.warning('前序节点未完成，无法完成此任务');
      return;
    }
    const task = data?.nodes.find(n => n.id === taskId);
    // 检查所有子任务是否都已完成
    if (task?.subtasks && task.subtasks.length > 0) {
      const allSubtasksCompleted = task.subtasks.every(st => st.status === 'completed');
      if (!allSubtasksCompleted) {
        message.warning('所有子任务完成后才能完成此任务');
        return;
      }
    }
    try {
      await completeTaskMutation.mutateAsync(taskId);
      message.success('任务已完成');
      onRefresh?.();
    } catch (error: any) {
      message.error(error.response?.data?.message || error.message || '完成任务失败');
    }
  }, [checkDependenciesCompleted, completeTaskMutation, data, onRefresh]);

  // 提交分配子任务执行人
  const handleSubtaskAssignSubmit = useCallback(async () => {
    if (!selectedSubtaskId) return;
    try {
      const values = await subtaskAssignForm.validateFields();
      await assignSubtaskMutation.mutateAsync({
        id: selectedSubtaskId,
        data: { assigneeId: values.assigneeId },
      });
      message.success('分配执行人成功');
      setSubtaskAssignModalVisible(false);
      onRefresh?.();
    } catch (error) {
      message.error('分配执行人失败');
    }
  }, [selectedSubtaskId, subtaskAssignForm, assignSubtaskMutation, onRefresh]);

  // 提交设置子任务截止日期
  const handleSubtaskDeadlineSubmit = useCallback(async () => {
    if (!selectedSubtaskId || !selectedTaskId) return;
    try {
      const values = await subtaskDeadlineForm.validateFields();
      const task = data?.nodes.find(n => n.id === selectedTaskId);

      // 验证子任务截止日期不能晚于父任务截止日期
      if (task?.plannedEndTime && values.plannedEndTime) {
        const parentDeadline = dayjs(task.plannedEndTime);
        const subtaskDeadline = dayjs(values.plannedEndTime);
        if (subtaskDeadline.isAfter(parentDeadline)) {
          message.error(`子任务截止日期不能晚于父任务截止日期（${formatDateTime(task.plannedEndTime)}）`);
          return;
        }
      }

      await updateSubtaskMutation.mutateAsync({
        id: selectedSubtaskId,
        data: {
          plannedEndTime: values.plannedEndTime ? values.plannedEndTime.toISOString() : undefined,
        },
      });
      message.success('设置截止日期成功');
      setSubtaskDeadlineModalVisible(false);
      onRefresh?.();
    } catch (error) {
      message.error('设置截止日期失败');
    }
  }, [selectedSubtaskId, selectedTaskId, subtaskDeadlineForm, updateSubtaskMutation, data, onRefresh]);

  // 提交分配执行人
  const handleAssignSubmit = useCallback(async () => {
    if (!selectedTaskId) return;
    try {
      const values = await assignForm.validateFields();
      await assignMutation.mutateAsync({
        id: selectedTaskId,
        data: { assigneeId: values.assigneeId },
      });
      message.success('分配执行人成功');
      setAssignModalVisible(false);
      onRefresh?.();
    } catch (error) {
      message.error('分配执行人失败');
    }
  }, [selectedTaskId, assignForm, assignMutation, onRefresh]);

  // 提交设置截止日期
  const handleDeadlineSubmit = useCallback(async () => {
    if (!selectedTaskId) return;
    try {
      const values = await deadlineForm.validateFields();
      const previousDeadline = getPreviousNodeDeadline(selectedTaskId);

      // 验证截止日期必须晚于前一个节点（如果不是第一个节点）
      if (previousDeadline && values.plannedEndTime) {
        const previousDate = dayjs(previousDeadline);
        const selectedDate = dayjs(values.plannedEndTime);
        if (selectedDate.isBefore(previousDate) || selectedDate.isSame(previousDate)) {
          message.error(`截止日期必须晚于前一个节点的截止日期（${formatDateTime(previousDeadline)}）`);
          return;
        }
      }

      await updateMutation.mutateAsync({
        id: selectedTaskId,
        data: {
          plannedEndTime: values.plannedEndTime ? values.plannedEndTime.toISOString() : undefined,
        },
      });
      message.success('设置截止日期成功');
      setDeadlineModalVisible(false);
      onRefresh?.();
    } catch (error) {
      message.error('设置截止日期失败');
    }
  }, [selectedTaskId, deadlineForm, updateMutation, getPreviousNodeDeadline, onRefresh]);

  // 将DAG数据转换为react-flow格式
  const { initialNodes, initialEdges } = useMemo(() => {
    if (!data || !data.nodes || data.nodes.length === 0) {
      return { initialNodes: [], initialEdges: [] };
    }

    // 创建节点ID映射，确保所有节点ID都是字符串格式
    const nodeIdMap = new Map<number, string>();
    data.nodes.forEach((node) => {
      nodeIdMap.set(node.id, node.id.toString());
    });

    const nodes: Node[] = data.nodes.map((dagNode) => {
      // 转换子任务数据格式
      const subtasks = dagNode.subtasks?.map(subtask => ({
        ...subtask,
        assignee: subtask.assignee || (subtask.assigneeId && {
          id: subtask.assigneeId,
          realName: (subtask as any).assigneeName || '',
          username: (subtask as any).assigneeName || '',
        }),
      })) || [];

      // 检查前序节点是否都已完成
      const canStart = checkDependenciesCompleted(dagNode.id);
      const canComplete = canStart && (dagNode.status === 'in_progress' || dagNode.status === 'assigned');

      return {
        id: nodeIdMap.get(dagNode.id)!,
        type: 'task',
        position: { x: 0, y: 0 }, // 临时位置，稍后通过布局算法设置
        data: {
          ...dagNode,
          assignee: dagNode.assignee || (dagNode.assigneeId && {
            id: dagNode.assigneeId,
            realName: (dagNode as any).assigneeName || '',
            username: (dagNode as any).assigneeName || '',
          }),
          subtasks,
          onAssign: handleAssign,
          onSetDeadline: handleSetDeadline,
          onCreateSubtask: handleCreateSubtask,
          onAssignSubtask: handleAssignSubtask,
          onSetSubtaskDeadline: handleSetSubtaskDeadline,
          onStart: handleStartTask,
          onComplete: handleCompleteTask,
          canStart,
          canComplete,
          allNodes: data.nodes,
          allEdges: data.edges,
          onRefresh,
        },
        sourcePosition: Position.Right,
        targetPosition: Position.Left,
      };
    });

    // 构建边数据，确保source和target都在节点列表中
    const edges: Edge[] = [];
    if (data.edges && data.edges.length > 0) {
      data.edges.forEach((dagEdge) => {
        const sourceId = nodeIdMap.get(dagEdge.source);
        const targetId = nodeIdMap.get(dagEdge.target);

        // 只有当source和target都存在时才创建边
        if (sourceId && targetId) {
          // 根据依赖类型设置不同的颜色和样式
          const isFinishToStart = dagEdge.dependencyType === 'finish_to_start';
          const edgeColor = isFinishToStart ? '#1890ff' : '#52c41a';

          edges.push({
            id: dagEdge.id || `edge_${sourceId}_${targetId}`,
            source: sourceId,
            target: targetId,
            sourceHandle: 'source', // 明确指定source handle
            targetHandle: 'target', // 明确指定target handle
            type: 'smoothstep',
            animated: false,
            markerEnd: {
              type: MarkerType.ArrowClosed,
              width: 20,
              height: 20,
              color: edgeColor,
            },
            style: {
              stroke: edgeColor,
              strokeWidth: 3,
            },
            label: isFinishToStart ? '完成→开始' : dagEdge.dependencyType || '依赖',
            labelStyle: {
              fill: edgeColor,
              fontWeight: 600,
              fontSize: 12,
            },
            labelBgStyle: {
              fill: '#fff',
              fillOpacity: 0.8,
            },
          });
        }
      });
    }

    // 应用布局算法（即使没有边也要布局节点）
    const layouted = getLayoutedElements(nodes, edges, 'LR');
    return { initialNodes: layouted.nodes, initialEdges: layouted.edges };
  }, [data, handleAssign, handleSetDeadline, handleCreateSubtask, handleAssignSubtask, handleSetSubtaskDeadline, handleStartTask, handleCompleteTask, checkDependenciesCompleted, onRefresh]);

  const [nodes, setNodes, onNodesChange] = useNodesState(initialNodes);
  const [edges, setEdges, onEdgesChange] = useEdgesState(initialEdges);

  // 当数据变化时更新节点和边
  useEffect(() => {
    if (initialNodes.length > 0) {
      setNodes(initialNodes);
      setEdges(initialEdges);
    }
  }, [initialNodes, initialEdges, setNodes, setEdges]);

  const handleEdgeMouseEnter = useCallback((_event: React.MouseEvent, edge: Edge) => {
    // 鼠标悬停时高亮连接线
    setEdges((eds) =>
      eds.map((e) => {
        if (e.id === edge.id) {
          return {
            ...e,
            style: {
              ...e.style,
              strokeWidth: 5,
              opacity: 1,
            },
          };
        }
        return e;
      }),
    );
  }, [setEdges]);

  const handleEdgeMouseLeave = useCallback((_event: React.MouseEvent, edge: Edge) => {
    // 鼠标离开时恢复连接线样式
    setEdges((eds) =>
      eds.map((e) => {
        if (e.id === edge.id) {
          return {
            ...e,
            style: {
              ...e.style,
              strokeWidth: 3,
              opacity: 1,
            },
          };
        }
        return e;
      }),
    );
  }, [setEdges]);

  // 列表视图的列定义
  const listColumns: ColumnsType<DAGNode> = [
    {
      title: '任务编号',
      dataIndex: 'taskNumber',
      key: 'taskNumber',
      width: 120,
    },
    {
      title: '任务类型',
      dataIndex: 'taskType',
      key: 'taskType',
      width: 150,
      render: (type: TaskType) => (
        <Tag color={TASK_TYPE_COLORS[type] || '#1890ff'}>
          {TASK_TYPE_OPTIONS[type] || type}
        </Tag>
      ),
    },
    {
      title: '标题',
      dataIndex: 'title',
      key: 'title',
      ellipsis: true,
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      width: 100,
      render: (status: WorkTaskStatus) => (
        <Tag color={STATUS_COLORS[status] || '#d9d9d9'}>
          {TASK_STATUS_OPTIONS[status] || status}
        </Tag>
      ),
    },
    {
      title: '执行人',
      dataIndex: 'assigneeName',
      key: 'assigneeName',
      width: 120,
      render: (name: string, record: DAGNode) => (
        <span>{name || record.assignee?.realName || record.assignee?.username || '-'}</span>
      ),
    },
    {
      title: '计划开始时间',
      dataIndex: 'plannedStartTime',
      key: 'plannedStartTime',
      width: 160,
      render: (time: string) => (time ? formatDateTime(time) : '-'),
    },
    {
      title: '计划结束时间',
      dataIndex: 'plannedEndTime',
      key: 'plannedEndTime',
      width: 160,
      render: (time: string) => (time ? formatDateTime(time) : '-'),
    },
    {
      title: '子任务',
      key: 'subtasks',
      width: 100,
      render: (_: any, record: DAGNode) => {
        const subtasks = record.subtasks || [];
        const completed = subtasks.filter(s => s.status === 'completed').length;
        return (
          <Badge
            count={subtasks.length > 0 ? `${completed}/${subtasks.length}` : 0}
            style={{ backgroundColor: subtasks.length === completed ? '#52c41a' : '#faad14' }}
          />
        );
      },
    },
    {
      title: '操作',
      key: 'action',
      width: 200,
      fixed: 'right',
      render: (_: any, record: DAGNode) => {
        const hasSubtasks = record.subtasks && record.subtasks.length > 0;
        const isExpanded = expandedRowKeys.includes(record.id);
        return (
          <Space>
            {hasSubtasks && (
              <Button
                type="link"
                size="small"
                icon={isExpanded ? <DownOutlined /> : <RightOutlined />}
                onClick={() => {
                  if (isExpanded) {
                    setExpandedRowKeys(expandedRowKeys.filter(key => key !== record.id));
                  } else {
                    setExpandedRowKeys([...expandedRowKeys, record.id]);
                  }
                }}
              >
                {isExpanded ? '收起' : '展开'}子任务
              </Button>
            )}
            <Button
              type="link"
              size="small"
              onClick={() => onNodeClick?.(record.id)}
            >
              查看详情
            </Button>
            <Dropdown
              menu={{
                items: [
                  {
                    key: 'assign',
                    label: '分配执行人',
                    onClick: () => handleAssign(record.id),
                  },
                  {
                    key: 'deadline',
                    label: '设置截止日期',
                    onClick: () => handleSetDeadline(record.id),
                  },
                  {
                    key: 'createSubtask',
                    label: '创建子任务',
                    onClick: () => handleCreateSubtask(record.id),
                    disabled: record.status === 'completed',
                  },
                  {
                    type: 'divider',
                  },
                  {
                    key: 'start',
                    label: '开始任务',
                    onClick: () => handleStartTask(record.id),
                    disabled: !checkDependenciesCompleted(record.id) || record.status === 'completed' || record.status === 'in_progress',
                  },
                  {
                    key: 'complete',
                    label: '完成任务',
                    onClick: () => handleCompleteTask(record.id),
                    disabled: !checkDependenciesCompleted(record.id) || record.status !== 'in_progress',
                  },
                ],
              }}
              trigger={['click']}
            >
              <Button type="link" size="small">
                更多
              </Button>
            </Dropdown>
          </Space>
        );
      },
    },
  ];

  // 列表视图数据
  const listData = useMemo(() => {
    if (!data?.nodes) return [];
    return data.nodes.map((node) => ({
      ...node,
      key: node.id,
    }));
  }, [data]);

  if (loading) {
    return <Card loading={loading} />;
  }

  if (!data || !data.nodes || data.nodes.length === 0) {
    return (
      <Card>
        <Empty description="暂无工作流数据" />
      </Card>
    );
  }

  // 调试信息：检查边数据
  if (process.env.NODE_ENV === 'development') {
    console.log('DAG数据:', {
      节点数: data.nodes?.length || 0,
      边数: data.edges?.length || 0,
      节点IDs: data.nodes?.map((n) => n.id),
      边信息: data.edges?.map((e) => `${e.source} -> ${e.target}`),
    });
  }

  return (
    <Card
      title="工作任务流"
      style={{ marginTop: 16 }}
      extra={
        <Space>
          {/* 暂时隐藏DAG图切换按钮 */}
          {/* <Button
            type={viewMode === 'dag' ? 'primary' : 'default'}
            icon={<AppstoreOutlined />}
            onClick={() => setViewMode('dag')}
          >
            DAG图
          </Button> */}
          <Button
            type={viewMode === 'list' ? 'primary' : 'default'}
            icon={<UnorderedListOutlined />}
            onClick={() => setViewMode('list')}
          >
            列表
          </Button>
        </Space>
      }
    >
      {/* 暂时隐藏DAG图显示，只显示列表 */}
      {/* {viewMode === 'dag' ? (
        <div style={{ width: '100%', height: '600px', border: '1px solid #d9d9d9', borderRadius: 4 }}>
          <ReactFlow
            nodes={nodes}
            edges={edges}
            onNodesChange={onNodesChange}
            onEdgesChange={onEdgesChange}
            onEdgeMouseEnter={handleEdgeMouseEnter}
            onEdgeMouseLeave={handleEdgeMouseLeave}
            nodeTypes={nodeTypes}
            connectionMode={ConnectionMode.Loose}
            fitView
            attributionPosition="bottom-left"
            defaultEdgeOptions={{
              type: 'smoothstep',
              animated: false,
              style: {
                strokeWidth: 3,
              },
            }}
          >
            <Background color="#f0f0f0" gap={16} />
            <Controls />
            <MiniMap
              nodeColor={(node) => {
                const nodeData = node.data as unknown as DAGNode & { onClick?: () => void };
                const status = nodeData.status;
                return STATUS_COLORS[status] || '#d9d9d9';
              }}
              maskColor="rgba(0, 0, 0, 0.1)"
            />
          </ReactFlow>
        </div>
      ) : ( */}
        <Table
          columns={listColumns}
          dataSource={listData}
          pagination={false}
          scroll={{ x: 1200 }}
          size="middle"
          expandable={{
            expandedRowKeys,
            onExpandedRowsChange: (keys) => {
              setExpandedRowKeys([...keys]);
            },
            expandedRowRender: (record: DAGNode) => {
              const subtasks = record.subtasks || [];
              if (subtasks.length === 0) {
                return <div style={{ padding: '16px', color: '#999' }}>暂无子任务</div>;
              }

              // 子任务表格列定义
              const subtaskColumns: ColumnsType<WorkSubtask> = [
                {
                  title: '标题',
                  dataIndex: 'title',
                  key: 'title',
                  ellipsis: true,
                },
                {
                  title: '状态',
                  dataIndex: 'status',
                  key: 'status',
                  width: 100,
                  render: (status: string) => (
                    <Tag
                      color={
                        status === 'completed'
                          ? 'success'
                          : status === 'in_progress'
                          ? 'processing'
                          : status === 'assigned'
                          ? 'default'
                          : 'default'
                      }
                    >
                      {status === 'completed'
                        ? '已完成'
                        : status === 'in_progress'
                        ? '进行中'
                        : status === 'assigned'
                        ? '已分配'
                        : '待分配'}
                    </Tag>
                  ),
                },
                {
                  title: '执行人',
                  dataIndex: 'assigneeName',
                  key: 'assigneeName',
                  width: 120,
                  render: (name: string, subtask: WorkSubtask) => (
                    <span>{name || subtask.assignee?.realName || subtask.assignee?.username || '-'}</span>
                  ),
                },
                {
                  title: '计划开始时间',
                  dataIndex: 'plannedStartTime',
                  key: 'plannedStartTime',
                  width: 160,
                  render: (time: string) => (time ? formatDateTime(time) : '-'),
                },
                {
                  title: '计划结束时间',
                  dataIndex: 'plannedEndTime',
                  key: 'plannedEndTime',
                  width: 160,
                  render: (time: string) => (time ? formatDateTime(time) : '-'),
                },
                {
                  title: '操作',
                  key: 'action',
                  width: 150,
                  fixed: 'right',
                  render: (_: any, subtask: WorkSubtask) => (
                    <Space>
                      <Dropdown
                        menu={{
                          items: [
                            {
                              key: 'assign',
                              label: '分配执行人',
                              onClick: () => handleAssignSubtask(subtask.id, record.id),
                            },
                            {
                              key: 'deadline',
                              label: '设置截止日期',
                              onClick: () => handleSetSubtaskDeadline(subtask.id, record.id),
                            },
                          ],
                        }}
                        trigger={['click']}
                      >
                        <Button type="link" size="small">
                          操作
                        </Button>
                      </Dropdown>
                    </Space>
                  ),
                },
              ];

              return (
                <div style={{ padding: '16px', background: '#fafafa' }}>
                  <div style={{ marginBottom: '12px', fontWeight: 500 }}>子任务列表 ({subtasks.length})</div>
                  <Table
                    columns={subtaskColumns}
                    dataSource={subtasks.map((st) => ({ ...st, key: st.id }))}
                    pagination={false}
                    size="small"
                    scroll={{ x: 800 }}
                  />
                </div>
              );
            },
            rowExpandable: (record: DAGNode) => {
              return Boolean(record.subtasks && record.subtasks.length > 0);
            },
          }}
        />
      {/* )} */}

      {/* 分配执行人Modal */}
      <Modal
        title="分配执行人"
        open={assignModalVisible}
        onOk={handleAssignSubmit}
        onCancel={() => setAssignModalVisible(false)}
        confirmLoading={assignMutation.isPending}
      >
        <Form form={assignForm} layout="vertical">
          <Form.Item
            name="assigneeId"
            label="执行人"
            rules={[{ required: true, message: '请选择执行人' }]}
          >
            <Select
              placeholder="请选择执行人"
              showSearch
              optionFilterProp="children"
              loading={userListLoading}
              notFoundContent={userListLoading ? '加载中...' : '暂无用户'}
              filterOption={(input, option) => {
                const label = option?.label;
                if (typeof label === 'string') {
                  return label.toLowerCase().includes(input.toLowerCase());
                }
                return false;
              }}
            >
              {userListData?.items && userListData.items.length > 0 ? (
                userListData.items.map((user) => (
                  <Select.Option key={user.id} value={user.id} label={user.realName}>
                    {user.realName} ({user.username})
                  </Select.Option>
                ))
              ) : (
                <Select.Option disabled value="">
                  {userListLoading ? '加载中...' : '暂无用户'}
                </Select.Option>
              )}
            </Select>
          </Form.Item>
        </Form>
      </Modal>

      {/* 设置截止日期Modal */}
      <Modal
        title="设置截止日期"
        open={deadlineModalVisible}
        onOk={handleDeadlineSubmit}
        onCancel={() => setDeadlineModalVisible(false)}
        confirmLoading={updateMutation.isPending}
      >
        <Form form={deadlineForm} layout="vertical">
          <Form.Item
            name="plannedEndTime"
            label="截止日期"
            rules={[{ required: true, message: '请选择截止日期' }]}
            help={
              selectedTaskId && getPreviousNodeDeadline(selectedTaskId)
                ? `必须晚于前一个节点的截止日期：${formatDateTime(getPreviousNodeDeadline(selectedTaskId)!)}`
                : '第一个节点，无限制'
            }
          >
            <DatePicker
              showTime
              format="YYYY-MM-DD HH:mm"
              style={{ width: '100%' }}
              disabledDate={(current) => {
                if (!current) return false;
                const previousDeadline = selectedTaskId ? getPreviousNodeDeadline(selectedTaskId) : null;
                if (previousDeadline) {
                  return current.isBefore(dayjs(previousDeadline));
                }
                return false;
              }}
            />
          </Form.Item>
        </Form>
      </Modal>
      {/* 创建子任务Modal */}
      <Modal
        title="创建子任务"
        open={subtaskModalVisible}
        onOk={handleSubtaskSubmit}
        onCancel={() => setSubtaskModalVisible(false)}
        confirmLoading={createSubtaskMutation.isPending}
      >
        <Form form={subtaskForm} layout="vertical">
          <Form.Item
            name="title"
            label="子任务标题"
            rules={[{ required: true, message: '请输入子任务标题' }]}
          >
            <Input placeholder="请输入子任务标题" />
          </Form.Item>
          <Form.Item name="description" label="描述">
            <Input.TextArea rows={3} placeholder="请输入子任务描述" />
          </Form.Item>
          <Form.Item name="assigneeId" label="执行人">
            <Select
              placeholder="请选择执行人"
              showSearch
              allowClear
              optionFilterProp="children"
              loading={userListLoading}
              filterOption={(input, option) => {
                const label = option?.label;
                if (typeof label === 'string') {
                  return label.toLowerCase().includes(input.toLowerCase());
                }
                return false;
              }}
            >
              {userListData?.items && userListData.items.length > 0 ? (
                userListData.items.map((user) => (
                  <Select.Option key={user.id} value={user.id} label={user.realName}>
                    {user.realName} ({user.username})
                  </Select.Option>
                ))
              ) : (
                <Select.Option disabled value="">
                  {userListLoading ? '加载中...' : '暂无用户'}
                </Select.Option>
              )}
            </Select>
          </Form.Item>
          <Form.Item name="estimatedDuration" label="预计工时（小时）">
            <InputNumber min={0} placeholder="请输入预计工时" style={{ width: '100%' }} />
          </Form.Item>
        </Form>
      </Modal>

      {/* 分配子任务执行人Modal */}
      <Modal
        title="分配子任务执行人"
        open={subtaskAssignModalVisible}
        onOk={handleSubtaskAssignSubmit}
        onCancel={() => {
          setSubtaskAssignModalVisible(false);
          setSelectedSubtaskId(null);
          setSelectedTaskId(null);
        }}
        confirmLoading={assignSubtaskMutation.isPending}
      >
        <Form form={subtaskAssignForm} layout="vertical">
          <Form.Item
            name="assigneeId"
            label="执行人"
            rules={[{ required: true, message: '请选择执行人' }]}
          >
            <Select
              placeholder="请选择执行人"
              showSearch
              optionFilterProp="children"
              loading={userListLoading}
              notFoundContent={userListLoading ? '加载中...' : '暂无用户'}
              filterOption={(input, option) => {
                const label = option?.label;
                if (typeof label === 'string') {
                  return label.toLowerCase().includes(input.toLowerCase());
                }
                return false;
              }}
            >
              {userListData?.items && userListData.items.length > 0 ? (
                userListData.items.map((user) => (
                  <Select.Option key={user.id} value={user.id} label={user.realName}>
                    {user.realName} ({user.username})
                  </Select.Option>
                ))
              ) : (
                <Select.Option disabled value="">
                  {userListLoading ? '加载中...' : '暂无用户'}
                </Select.Option>
              )}
            </Select>
          </Form.Item>
        </Form>
      </Modal>

      {/* 设置子任务截止日期Modal */}
      <Modal
        title="设置子任务截止日期"
        open={subtaskDeadlineModalVisible}
        onOk={handleSubtaskDeadlineSubmit}
        onCancel={() => {
          setSubtaskDeadlineModalVisible(false);
          setSelectedSubtaskId(null);
          setSelectedTaskId(null);
        }}
        confirmLoading={updateSubtaskMutation.isPending}
      >
        <Form form={subtaskDeadlineForm} layout="vertical">
          <Form.Item
            name="plannedEndTime"
            label="截止日期"
            rules={[{ required: true, message: '请选择截止日期' }]}
            help={
              selectedTaskId && data?.nodes.find(n => n.id === selectedTaskId)?.plannedEndTime
                ? `不能晚于父任务截止日期：${formatDateTime(data.nodes.find(n => n.id === selectedTaskId)!.plannedEndTime!)}`
                : '请选择截止日期'
            }
          >
            <DatePicker
              showTime
              format="YYYY-MM-DD HH:mm"
              style={{ width: '100%' }}
              disabledDate={(current) => {
                if (!current) return false;
                const task = selectedTaskId ? data?.nodes.find(n => n.id === selectedTaskId) : null;
                if (task?.plannedEndTime) {
                  return current.isAfter(dayjs(task.plannedEndTime));
                }
                return false;
              }}
              disabledTime={(current) => {
                if (!current) return {};
                const task = selectedTaskId ? data?.nodes.find(n => n.id === selectedTaskId) : null;
                if (task?.plannedEndTime) {
                  const parentDeadline = dayjs(task.plannedEndTime);
                  if (current.isSame(parentDeadline, 'day')) {
                    return {
                      disabledHours: () => {
                        const hours = [];
                        for (let i = parentDeadline.hour() + 1; i < 24; i++) {
                          hours.push(i);
                        }
                        return hours;
                      },
                      disabledMinutes: (selectedHour: number) => {
                        if (selectedHour === parentDeadline.hour()) {
                          const minutes = [];
                          for (let i = parentDeadline.minute() + 1; i < 60; i++) {
                            minutes.push(i);
                          }
                          return minutes;
                        }
                        return [];
                      },
                    };
                  }
                }
                return {};
              }}
            />
          </Form.Item>
        </Form>
      </Modal>
    </Card>
  );
};

export default WorkflowDAG;

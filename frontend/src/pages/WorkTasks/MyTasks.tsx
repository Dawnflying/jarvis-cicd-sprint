import { useState, useMemo } from 'react';
import { Card, Table, Tag, Space, Select, Typography, Button, message } from 'antd';
import type { ColumnsType } from 'antd/es/table';
import { useNavigate } from 'react-router-dom';
import { ReloadOutlined, PlayCircleOutlined, CheckCircleOutlined } from '@ant-design/icons';
import { useQueryClient } from '@tanstack/react-query';

import { useWorkTaskList } from '@/hooks/useWorkTasks';
import { WorkTask, WorkTaskStatus } from '@/types/workTask';
import { formatDateTime } from '@/utils/format';
import { TASK_STATUS_OPTIONS, TASK_TYPE_OPTIONS } from '@/utils/constants';
import { useStartWorkTask, useCompleteWorkTask } from '@/hooks/useWorkTasks';

/**
 * 我的任务页面
 * 显示分配给当前用户的任务
 */
const MyTasksPage = () => {
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const [filters, setFilters] = useState({ page: 1, size: 20, status: undefined as WorkTaskStatus | undefined });
  const { data, isLoading, refetch } = useWorkTaskList(filters);
  const startMutation = useStartWorkTask();
  const completeMutation = useCompleteWorkTask();

  // TODO: 从用户状态中获取当前用户ID
  // const currentUserId = useAuthStore((state) => state.user?.id);
  // 暂时使用固定值，后续需要从认证状态中获取
  const currentUserId = 1; // 临时值

  // 过滤出分配给当前用户的任务
  const myTasks = useMemo(() => {
    if (!data?.items) return [];
    return data.items.filter((task) => task.assigneeId === currentUserId);
  }, [data, currentUserId]);

  const handleStartTask = async (id: number) => {
    try {
      await startMutation.mutateAsync(id);
      message.success('任务已开始');
    } catch (error: any) {
      message.error(error.response?.data?.message || error.message || '开始任务失败');
    }
  };

  const handleCompleteTask = async (id: number) => {
    try {
      await completeMutation.mutateAsync(id);
      message.success('任务已完成');
    } catch (error: any) {
      message.error(error.response?.data?.message || error.message || '完成任务失败');
    }
  };

  const columns: ColumnsType<WorkTask> = useMemo(
    () => [
      {
        title: '任务编号',
        dataIndex: 'taskNumber',
        key: 'taskNumber',
        width: 160,
        fixed: 'left',
      },
      {
        title: '标题',
        dataIndex: 'title',
        key: 'title',
        width: 300,
        ellipsis: true,
        fixed: 'left',
        render: (value: string, record) => (
          <Typography.Link onClick={() => navigate(`/work-tasks/${record.id}`)}>{value}</Typography.Link>
        ),
      },
      {
        title: '任务类型',
        dataIndex: 'taskType',
        key: 'taskType',
        width: 140,
        render: (value: string) => TASK_TYPE_OPTIONS[value as keyof typeof TASK_TYPE_OPTIONS] || value,
      },
      {
        title: '状态',
        dataIndex: 'status',
        key: 'status',
        width: 120,
        render: (value: WorkTaskStatus) => {
          const colors: Record<WorkTaskStatus, string> = {
            pending: 'default',
            assigned: 'blue',
            in_progress: 'processing',
            blocked: 'red',
            completed: 'success',
            cancelled: 'default',
          };
          return <Tag color={colors[value] || 'default'}>{TASK_STATUS_OPTIONS[value]}</Tag>;
        },
      },
      {
        title: '计划开始时间',
        dataIndex: 'plannedStartTime',
        key: 'plannedStartTime',
        width: 160,
        render: (value: string) => formatDateTime(value),
      },
      {
        title: '计划结束时间',
        dataIndex: 'plannedEndTime',
        key: 'plannedEndTime',
        width: 160,
        render: (value: string) => formatDateTime(value),
      },
      {
        title: '预估时长',
        dataIndex: 'estimatedDuration',
        key: 'estimatedDuration',
        width: 100,
        render: (value: number) => (value ? `${value} 小时` : '-'),
      },
      {
        title: '操作',
        key: 'actions',
        width: 200,
        fixed: 'right',
        render: (_, record) => (
          <Space>
            <Typography.Link onClick={() => navigate(`/work-tasks/${record.id}`)}>查看</Typography.Link>
            {(record.status === 'assigned' || record.status === 'pending') && (
              <Typography.Link onClick={() => handleStartTask(record.id)}>
                <PlayCircleOutlined /> 开始
              </Typography.Link>
            )}
            {record.status === 'in_progress' && (
              <Typography.Link onClick={() => handleCompleteTask(record.id)}>
                <CheckCircleOutlined /> 完成
              </Typography.Link>
            )}
          </Space>
        ),
      },
    ],
    [navigate, handleStartTask, handleCompleteTask],
  );

  return (
    <Card
      title="我的任务"
      extra={
        <Space>
          <Select
            allowClear
            placeholder="筛选状态"
            style={{ width: 150 }}
            options={Object.entries(TASK_STATUS_OPTIONS).map(([value, label]) => ({ label, value }))}
            onChange={(value) => setFilters((prev) => ({ ...prev, status: value, page: 1 }))}
          />
          <Button icon={<ReloadOutlined />} onClick={() => refetch()}>
            刷新
          </Button>
        </Space>
      }
    >
      <Table<WorkTask>
        rowKey="id"
        loading={isLoading}
        columns={columns}
        dataSource={myTasks}
        scroll={{ x: 1400 }}
        pagination={{
          current: filters.page,
          pageSize: filters.size,
          total: myTasks.length,
          showSizeChanger: true,
          showQuickJumper: true,
          showTotal: (total) => `共 ${total} 条`,
          pageSizeOptions: ['10', '20', '50', '100'],
          onChange: (page, size) => setFilters((prev) => ({ ...prev, page, size })),
        }}
      />
    </Card>
  );
};

export default MyTasksPage;


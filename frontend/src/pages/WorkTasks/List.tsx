import { useState, useMemo } from 'react';
import {
  Card,
  Table,
  Tag,
  Space,
  Select,
  Input,
  Typography,
  Button,
  Modal,
  Form,
  InputNumber,
  Row,
  Col,
  Tooltip,
  message,
} from 'antd';
import type { ColumnsType } from 'antd/es/table';
import { useNavigate } from 'react-router-dom';
import {
  PlusOutlined,
  ReloadOutlined,
  EditOutlined,
  PlayCircleOutlined,
  CheckCircleOutlined,
  UserAddOutlined,
  CloseCircleOutlined,
} from '@ant-design/icons';
import debounce from 'lodash.debounce';
import { useQueryClient } from '@tanstack/react-query';

import {
  workTaskApi,
  CreateWorkTaskRequest,
  UpdateWorkTaskRequest,
  AssignWorkTaskRequest,
} from '@/api/workTask';
import { WorkTask, WorkTaskStatus, TaskType } from '@/types/workTask';
import { REQUIREMENT_PRIORITY_OPTIONS, TASK_STATUS_OPTIONS, TASK_TYPE_OPTIONS } from '@/utils/constants';
import { formatDateTime } from '@/utils/format';
import {
  useWorkTaskList,
  useCreateWorkTask,
  useUpdateWorkTask,
  useAssignWorkTask,
  useStartWorkTask,
  useCompleteWorkTask,
  useCancelWorkTask,
} from '@/hooks/useWorkTasks';
import { useUserList } from '@/hooks/useUsers';

const WorkTaskListPage = () => {
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const [filters, setFilters] = useState({ page: 1, size: 20 });
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [isAssignModalOpen, setIsAssignModalOpen] = useState(false);
  const [editingId, setEditingId] = useState<number | null>(null);
  const [assigningTaskId, setAssigningTaskId] = useState<number | null>(null);
  const [form] = Form.useForm();
  const [assignForm] = Form.useForm();
  const { data, isLoading, refetch } = useWorkTaskList(filters);
  const { data: userListData } = useUserList({ page: 1, size: 100 });
  const createMutation = useCreateWorkTask();
  const updateMutation = useUpdateWorkTask();
  const assignMutation = useAssignWorkTask();
  const startMutation = useStartWorkTask();
  const completeMutation = useCompleteWorkTask();
  const cancelMutation = useCancelWorkTask();

  const handleCreate = async () => {
    try {
      const values = await form.validateFields();
      const request: CreateWorkTaskRequest | UpdateWorkTaskRequest = {
        iterationId: values.iterationId,
        taskType: values.taskType,
        title: values.title,
        description: values.description,
        priority: values.priority,
        assigneeId: values.assigneeId,
        estimatedDuration: values.estimatedDuration,
        relatedRequirementId: values.relatedRequirementId,
        relatedReviewId: values.relatedReviewId,
      };
      if (editingId) {
        await updateMutation.mutateAsync({ id: editingId, data: request });
        message.success('更新成功');
      } else {
        await createMutation.mutateAsync(request);
        message.success('创建成功');
      }
      setIsModalOpen(false);
      form.resetFields();
      setEditingId(null);
    } catch (error: any) {
      message.error(error.response?.data?.message || error.message || (editingId ? '更新失败' : '创建失败'));
    }
  };

  const handleEdit = (record: WorkTask) => {
    setEditingId(record.id);
    form.setFieldsValue({
      iterationId: record.iterationId,
      taskType: record.taskType,
      title: record.title,
      description: record.description,
      priority: record.priority,
      assigneeId: record.assigneeId,
      estimatedDuration: record.estimatedDuration,
      relatedRequirementId: record.relatedRequirementId,
      relatedReviewId: record.relatedReviewId,
    });
    setIsModalOpen(true);
  };

  const handleAssign = async () => {
    try {
      const values = await assignForm.validateFields();
      if (!assigningTaskId) return;
      await assignMutation.mutateAsync({ id: assigningTaskId, data: values });
      message.success('任务分配成功');
      setIsAssignModalOpen(false);
      assignForm.resetFields();
      setAssigningTaskId(null);
    } catch (error: any) {
      message.error(error.response?.data?.message || error.message || '任务分配失败');
    }
  };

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

  const handleCancelTask = async (id: number) => {
    try {
      await cancelMutation.mutateAsync(id);
      message.success('任务已取消');
    } catch (error: any) {
      message.error(error.response?.data?.message || error.message || '取消任务失败');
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
          <Tooltip title={value}>
            <Typography.Link onClick={() => navigate(`/work-tasks/${record.id}`)}>{value}</Typography.Link>
          </Tooltip>
        ),
      },
      {
        title: '任务类型',
        dataIndex: 'taskType',
        key: 'taskType',
        width: 140,
        render: (value: TaskType) => TASK_TYPE_OPTIONS[value] || value,
        filters: Object.entries(TASK_TYPE_OPTIONS).map(([value, label]) => ({ text: label, value })),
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
        filters: Object.entries(TASK_STATUS_OPTIONS).map(([value, label]) => ({ text: label, value })),
      },
      {
        title: '优先级',
        dataIndex: 'priority',
        key: 'priority',
        width: 100,
        render: (value: keyof typeof REQUIREMENT_PRIORITY_OPTIONS) => (
          <Tag color={value === 'P0' ? 'red' : value === 'P1' ? 'orange' : 'default'}>
            {REQUIREMENT_PRIORITY_OPTIONS[value]}
          </Tag>
        ),
        filters: Object.entries(REQUIREMENT_PRIORITY_OPTIONS).map(([value, label]) => ({ text: label, value })),
      },
      {
        title: '执行人',
        dataIndex: ['assignee', 'realName'],
        key: 'assignee',
        width: 100,
        render: (value: string) => value ?? '-',
      },
      {
        title: '计划开始时间',
        dataIndex: 'plannedStartTime',
        key: 'plannedStartTime',
        width: 160,
        render: (value: string) => formatDateTime(value),
        sorter: true,
      },
      {
        title: '计划结束时间',
        dataIndex: 'plannedEndTime',
        key: 'plannedEndTime',
        width: 160,
        render: (value: string) => formatDateTime(value),
        sorter: true,
      },
      {
        title: '预估时长',
        dataIndex: 'estimatedDuration',
        key: 'estimatedDuration',
        width: 100,
        render: (value: number) => (value ? `${value} 小时` : '-'),
      },
      {
        title: '创建时间',
        dataIndex: 'createdAt',
        key: 'createdAt',
        width: 160,
        render: (value: string) => formatDateTime(value),
        sorter: true,
      },
      {
        title: '操作',
        key: 'actions',
        width: 250,
        fixed: 'right',
        render: (_, record) => (
          <Space>
            <Typography.Link onClick={() => navigate(`/work-tasks/${record.id}`)}>查看</Typography.Link>
            <Typography.Link onClick={() => handleEdit(record)}>
              <EditOutlined /> 编辑
            </Typography.Link>
            {record.status === 'pending' && (
              <Typography.Link
                onClick={() => {
                  setAssigningTaskId(record.id);
                  setIsAssignModalOpen(true);
                }}
              >
                <UserAddOutlined /> 分配
              </Typography.Link>
            )}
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
            {record.status !== 'completed' && record.status !== 'cancelled' && (
              <Typography.Link onClick={() => handleCancelTask(record.id)}>
                <CloseCircleOutlined /> 取消
              </Typography.Link>
            )}
          </Space>
        ),
      },
    ],
    [navigate, handleEdit, handleStartTask, handleCompleteTask, handleCancelTask],
  );

  const handleFilterChange = (key: string, value: unknown) => {
    setFilters((prev) => ({ ...prev, [key]: value ?? undefined, page: 1 }));
  };

  const debouncedKeyword = useMemo(
    () =>
      debounce((value: string) => {
        handleFilterChange('keyword', value);
      }, 300),
    [],
  );

  return (
    <>
      <Card
        title="研发任务列表"
        extra={
          <Space wrap>
            <Input.Search
              placeholder="搜索任务标题或编号"
              allowClear
              style={{ width: 240 }}
              onSearch={(value) => handleFilterChange('keyword', value)}
              onChange={(event) => debouncedKeyword(event.target.value)}
            />
            <Select
              allowClear
              placeholder="筛选迭代"
              style={{ width: 150 }}
              onChange={(value) => handleFilterChange('iterationId', value)}
            />
            <Select
              allowClear
              placeholder="筛选任务类型"
              style={{ width: 150 }}
              options={Object.entries(TASK_TYPE_OPTIONS).map(([value, label]) => ({ label, value }))}
              onChange={(value) => handleFilterChange('taskType', value)}
            />
            <Select
              allowClear
              placeholder="筛选状态"
              style={{ width: 150 }}
              options={Object.entries(TASK_STATUS_OPTIONS).map(([value, label]) => ({ label, value }))}
              onChange={(value) => handleFilterChange('status', value)}
            />
            <Button icon={<ReloadOutlined />} onClick={() => refetch()}>
              刷新
            </Button>
            <Button type="primary" icon={<PlusOutlined />} onClick={() => setIsModalOpen(true)}>
              新建任务
            </Button>
          </Space>
        }
      >
        <Table<WorkTask>
          rowKey="id"
          loading={isLoading}
          columns={columns}
          dataSource={data?.items ?? []}
          scroll={{ x: 1800 }}
          pagination={{
            current: filters.page,
            pageSize: filters.size,
            total: data?.pagination?.total ?? 0,
            showSizeChanger: true,
            showQuickJumper: true,
            showTotal: (total) => `共 ${total} 条`,
            pageSizeOptions: ['10', '20', '50', '100'],
            onChange: (page, size) => setFilters((prev) => ({ ...prev, page, size })),
          }}
        />
      </Card>

      <Modal
        title={editingId ? '编辑研发任务' : '新建研发任务'}
        open={isModalOpen}
        onOk={handleCreate}
        onCancel={() => {
          setIsModalOpen(false);
          form.resetFields();
          setEditingId(null);
        }}
        width={700}
        okText={editingId ? '更新' : '创建'}
        cancelText="取消"
      >
        <Form form={form} layout="vertical">
          <Form.Item name="iterationId" label="迭代ID" rules={[{ required: true, message: '请输入迭代ID' }]}>
            <InputNumber style={{ width: '100%' }} placeholder="请输入迭代ID" />
          </Form.Item>
          <Form.Item name="taskType" label="任务类型" rules={[{ required: true, message: '请选择任务类型' }]}>
            <Select
              placeholder="请选择任务类型"
              options={Object.entries(TASK_TYPE_OPTIONS).map(([value, label]) => ({ label, value }))}
            />
          </Form.Item>
          <Form.Item name="title" label="任务标题" rules={[{ required: true, message: '请输入任务标题' }]}>
            <Input placeholder="请输入任务标题" />
          </Form.Item>
          <Form.Item name="description" label="任务描述">
            <Input.TextArea rows={4} placeholder="请输入任务详细描述" />
          </Form.Item>
          <Row gutter={16}>
            <Col span={12}>
              <Form.Item name="priority" label="优先级">
                <Select
                  placeholder="请选择优先级"
                  options={Object.entries(REQUIREMENT_PRIORITY_OPTIONS).map(([value, label]) => ({
                    label,
                    value,
                  }))}
                />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item name="assigneeId" label="执行人">
                <Select
                  placeholder="请选择执行人"
                  showSearch
                  allowClear
                  optionFilterProp="children"
                  filterOption={(input, option) =>
                    (option?.label ?? '').toLowerCase().includes(input.toLowerCase())
                  }
                >
                  {userListData?.data?.map((user) => (
                    <Select.Option key={user.id} value={user.id} label={user.realName}>
                      {user.realName} ({user.username})
                    </Select.Option>
                  ))}
                </Select>
              </Form.Item>
            </Col>
          </Row>
          <Form.Item name="estimatedDuration" label="预估时长（小时）">
            <InputNumber min={0} step={1} style={{ width: '100%' }} placeholder="请输入预估时长" />
          </Form.Item>
          <Row gutter={16}>
            <Col span={12}>
              <Form.Item name="relatedRequirementId" label="关联需求ID">
                <InputNumber style={{ width: '100%' }} placeholder="请输入关联需求ID" />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item name="relatedReviewId" label="关联评审ID">
                <InputNumber style={{ width: '100%' }} placeholder="请输入关联评审ID" />
              </Form.Item>
            </Col>
          </Row>
        </Form>
      </Modal>

      <Modal
        title="分配研发任务"
        open={isAssignModalOpen}
        onOk={handleAssign}
        onCancel={() => {
          setIsAssignModalOpen(false);
          assignForm.resetFields();
          setAssigningTaskId(null);
        }}
        width={500}
        okText="分配"
        cancelText="取消"
      >
        <Form form={assignForm} layout="vertical">
          <Form.Item name="assigneeId" label="执行人" rules={[{ required: true, message: '请选择执行人' }]}>
            <Select
              placeholder="请选择执行人"
              showSearch
              optionFilterProp="children"
              filterOption={(input, option) =>
                (option?.label ?? '').toLowerCase().includes(input.toLowerCase())
              }
            >
              {userListData?.data?.map((user) => (
                <Select.Option key={user.id} value={user.id} label={user.realName}>
                  {user.realName} ({user.username})
                </Select.Option>
              ))}
            </Select>
          </Form.Item>
        </Form>
      </Modal>
    </>
  );
};

export default WorkTaskListPage;


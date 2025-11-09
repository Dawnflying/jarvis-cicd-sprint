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
  DatePicker,
  Tooltip,
  message,
} from 'antd';
import type { ColumnsType } from 'antd/es/table';
import { useNavigate } from 'react-router-dom';
import {
  PlusOutlined,
  ReloadOutlined,
  FilterOutlined,
  EditOutlined,
  PlayCircleOutlined,
  CheckCircleOutlined,
  UserAddOutlined,
} from '@ant-design/icons';
import debounce from 'lodash.debounce';
import { useQueryClient } from '@tanstack/react-query';
import dayjs from 'dayjs';

import { developmentTaskApi, CreateDevelopmentTaskRequest, UpdateDevelopmentTaskRequest, AssignTaskRequest } from '@/api/developmentTask';
import { DevelopmentTask, DevelopmentTaskStatus, AssigneeType } from '@/types/developmentTask';
import { REQUIREMENT_PRIORITY_OPTIONS } from '@/utils/constants';
import { formatDate } from '@/utils/format';
import { useDevelopmentTaskList } from '@/hooks/useDevelopmentTasks';
import { useUserList } from '@/hooks/useUsers';

const TASK_STATUS_OPTIONS: Record<DevelopmentTaskStatus, string> = {
  pending: '待分配',
  assigned: '已分配',
  in_progress: '进行中',
  testing: '测试中',
  completed: '已完成',
  closed: '已关闭',
};

const ASSIGNEE_TYPE_OPTIONS: Record<AssigneeType, string> = {
  dev_leader: '研发经理',
  developer: '研发人员',
};

const DevelopmentTaskListPage = () => {
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const [filters, setFilters] = useState({ page: 1, size: 20 });
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [isAssignModalOpen, setIsAssignModalOpen] = useState(false);
  const [editingId, setEditingId] = useState<number | null>(null);
  const [assigningTaskId, setAssigningTaskId] = useState<number | null>(null);
  const [form] = Form.useForm();
  const [assignForm] = Form.useForm();
  const { data, isLoading, refetch } = useDevelopmentTaskList(filters);
  const { data: userListData } = useUserList({ page: 1, size: 100 });

  const handleCreate = async () => {
    try {
      const values = await form.validateFields();
      const request: CreateDevelopmentTaskRequest | UpdateDevelopmentTaskRequest = {
        requirementId: values.requirementId,
        title: values.title,
        description: values.description,
        priority: values.priority,
        estimatedWorkload: values.estimatedWorkload,
        technicalDesignUrl: values.technicalDesignUrl,
        startDate: values.startDate ? dayjs(values.startDate).format('YYYY-MM-DD') : undefined,
        endDate: values.endDate ? dayjs(values.endDate).format('YYYY-MM-DD') : undefined,
      };
      if (editingId) {
        await developmentTaskApi.update(editingId, request);
        message.success('更新成功');
      } else {
        await developmentTaskApi.create(request);
        message.success('创建成功');
      }
      setIsModalOpen(false);
      form.resetFields();
      setEditingId(null);
      queryClient.invalidateQueries({ queryKey: ['development-tasks'] });
    } catch (error: any) {
      message.error(error.response?.data?.message || error.message || editingId ? '更新失败' : '创建失败');
    }
  };

  const handleEdit = (record: DevelopmentTask) => {
    setEditingId(record.id);
    form.setFieldsValue({
      requirementId: record.requirementId,
      title: record.title,
      description: record.description,
      priority: record.priority,
      estimatedWorkload: record.estimatedWorkload,
      technicalDesignUrl: record.technicalDesignUrl,
      startDate: record.startDate ? dayjs(record.startDate) : undefined,
      endDate: record.endDate ? dayjs(record.endDate) : undefined,
    });
    setIsModalOpen(true);
  };

  const handleAssign = (record: DevelopmentTask) => {
    setAssigningTaskId(record.id);
    assignForm.resetFields();
    setIsAssignModalOpen(true);
  };

  const handleAssignSubmit = async () => {
    try {
      const values = await assignForm.validateFields();
      const request: AssignTaskRequest = {
        assigneeId: values.assigneeId,
        assigneeType: values.assigneeType,
      };
      await developmentTaskApi.assign(assigningTaskId!, request);
      message.success('分配成功');
      setIsAssignModalOpen(false);
      assignForm.resetFields();
      setAssigningTaskId(null);
      queryClient.invalidateQueries({ queryKey: ['development-tasks'] });
    } catch (error: any) {
      message.error(error.response?.data?.message || error.message || '分配失败');
    }
  };

  const handleStart = async (id: number) => {
    try {
      await developmentTaskApi.start(id);
      message.success('任务已开始');
      queryClient.invalidateQueries({ queryKey: ['development-tasks'] });
    } catch (error: any) {
      message.error(error.response?.data?.message || error.message || '操作失败');
    }
  };

  const handleComplete = async (id: number) => {
    try {
      await developmentTaskApi.complete(id);
      message.success('任务已完成');
      queryClient.invalidateQueries({ queryKey: ['development-tasks'] });
    } catch (error: any) {
      message.error(error.response?.data?.message || error.message || '操作失败');
    }
  };

  const columns: ColumnsType<DevelopmentTask> = useMemo(
    () => [
      {
        title: '任务编号',
        dataIndex: 'taskNumber',
        key: 'taskNumber',
        width: 140,
        fixed: 'left',
      },
      {
        title: '标题',
        dataIndex: 'title',
        key: 'title',
        width: 260,
        ellipsis: true,
        fixed: 'left',
        render: (value: string, record) => (
          <Tooltip title={value}>
            <Typography.Link onClick={() => navigate(`/development-tasks/${record.id}`)}>
              {value}
            </Typography.Link>
          </Tooltip>
        ),
      },
      {
        title: '需求',
        dataIndex: 'requirementTitle',
        key: 'requirementTitle',
        width: 200,
        ellipsis: true,
        render: (value: string, record) => (
          <Typography.Link onClick={() => navigate(`/requirements/${record.requirementId}`)}>
            {value || `需求 #${record.requirementId}`}
          </Typography.Link>
        ),
      },
      {
        title: '状态',
        dataIndex: 'status',
        key: 'status',
        width: 100,
        render: (value: DevelopmentTaskStatus) => {
          const colors: Record<string, string> = {
            pending: 'default',
            assigned: 'orange',
            in_progress: 'processing',
            testing: 'cyan',
            completed: 'success',
            closed: 'default',
          };
          return <Tag color={colors[value] || 'default'}>{TASK_STATUS_OPTIONS[value]}</Tag>;
        },
        filters: Object.entries(TASK_STATUS_OPTIONS).map(([value, label]) => ({
          text: label,
          value,
        })),
      },
      {
        title: '优先级',
        dataIndex: 'priority',
        key: 'priority',
        width: 100,
        render: (value: string) => (
          <Tag color={value === 'P0' ? 'red' : value === 'P1' ? 'orange' : 'default'}>
            {REQUIREMENT_PRIORITY_OPTIONS[value as keyof typeof REQUIREMENT_PRIORITY_OPTIONS]}
          </Tag>
        ),
      },
      {
        title: '架构师',
        dataIndex: ['architect', 'realName'],
        key: 'architect',
        width: 100,
        render: (value: string) => value ?? '-',
      },
      {
        title: '分配人',
        dataIndex: ['assignee', 'realName'],
        key: 'assignee',
        width: 120,
        render: (value: string, record: DevelopmentTask) => {
          if (!value) return <Typography.Text type="secondary">未分配</Typography.Text>;
          return (
            <Space>
              <span>{value}</span>
              {record.assigneeType && (
                <Tag size="small">{ASSIGNEE_TYPE_OPTIONS[record.assigneeType]}</Tag>
              )}
            </Space>
          );
        },
      },
      {
        title: '预估工作量',
        dataIndex: 'estimatedWorkload',
        key: 'estimatedWorkload',
        width: 110,
        render: (value: number) => (value ? `${value} 人天` : '-'),
      },
      {
        title: '创建时间',
        dataIndex: 'createdAt',
        key: 'createdAt',
        width: 160,
        render: (value: string) => formatDate(value),
      },
      {
        title: '操作',
        key: 'actions',
        width: 200,
        fixed: 'right',
        render: (_, record) => (
          <Space>
            <Typography.Link onClick={() => navigate(`/development-tasks/${record.id}`)}>查看</Typography.Link>
            <Typography.Link onClick={() => handleEdit(record)}>
              <EditOutlined /> 编辑
            </Typography.Link>
            {record.status === 'pending' && (
              <Typography.Link onClick={() => handleAssign(record)}>
                <UserAddOutlined /> 分配
              </Typography.Link>
            )}
            {(record.status === 'assigned' || record.status === 'pending') && (
              <Typography.Link onClick={() => handleStart(record.id)}>
                <PlayCircleOutlined /> 开始
              </Typography.Link>
            )}
            {(record.status === 'in_progress' || record.status === 'testing') && (
              <Typography.Link onClick={() => handleComplete(record.id)}>
                <CheckCircleOutlined /> 完成
              </Typography.Link>
            )}
          </Space>
        ),
      },
    ],
    [navigate, handleEdit, handleAssign, handleStart, handleComplete],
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
        title="研发子任务列表"
        extra={
          <Space wrap>
            <Input.Search
              placeholder="搜索任务标题或编号"
              allowClear
              style={{ width: 240 }}
              onSearch={(value) => handleFilterChange('keyword', value)}
              onChange={(event) => debouncedKeyword(event.target.value)}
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
        <Table<DevelopmentTask>
          rowKey="id"
          loading={isLoading}
          columns={columns}
          dataSource={data?.items ?? []}
          scroll={{ x: 1400 }}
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
        title={editingId ? '编辑研发子任务' : '新建研发子任务'}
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
          <Form.Item
            name="requirementId"
            label="需求ID"
            rules={[{ required: true, message: '请输入需求ID' }]}
          >
            <InputNumber
              style={{ width: '100%' }}
              placeholder="请输入需求ID（后续可改为需求选择器）"
            />
          </Form.Item>

          <Form.Item
            name="title"
            label="任务标题"
            rules={[{ required: true, message: '请输入任务标题' }]}
          >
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
              <Form.Item name="estimatedWorkload" label="预估工作量（人天）">
                <InputNumber
                  min={0}
                  step={0.5}
                  style={{ width: '100%' }}
                  placeholder="请输入预估工作量"
                />
              </Form.Item>
            </Col>
          </Row>

          <Form.Item name="technicalDesignUrl" label="技术设计文档链接">
            <Input placeholder="请输入技术设计文档链接" />
          </Form.Item>

          <Row gutter={16}>
            <Col span={12}>
              <Form.Item name="startDate" label="开始日期">
                <DatePicker style={{ width: '100%' }} />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item name="endDate" label="结束日期">
                <DatePicker style={{ width: '100%' }} />
              </Form.Item>
            </Col>
          </Row>
        </Form>
      </Modal>

      <Modal
        title="分配任务"
        open={isAssignModalOpen}
        onOk={handleAssignSubmit}
        onCancel={() => {
          setIsAssignModalOpen(false);
          assignForm.resetFields();
          setAssigningTaskId(null);
        }}
        okText="分配"
        cancelText="取消"
      >
        <Form form={assignForm} layout="vertical">
          <Form.Item
            name="assigneeId"
            label="分配人"
            rules={[{ required: true, message: '请选择分配人' }]}
          >
            <Select
              placeholder="请选择分配人"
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

          <Form.Item
            name="assigneeType"
            label="分配类型"
            rules={[{ required: true, message: '请选择分配类型' }]}
          >
            <Select
              placeholder="请选择分配类型"
              options={Object.entries(ASSIGNEE_TYPE_OPTIONS).map(([value, label]) => ({
                label,
                value,
              }))}
            />
          </Form.Item>
        </Form>
      </Modal>
    </>
  );
};

export default DevelopmentTaskListPage;


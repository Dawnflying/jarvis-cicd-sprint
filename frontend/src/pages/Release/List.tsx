import { useState, useMemo } from 'react';
import { Card, Table, Tag, Button, Modal, Form, Input, DatePicker, Select, message, Space, Typography, Tabs } from 'antd';
import type { ColumnsType } from 'antd/es/table';
import { PlusOutlined, EditOutlined } from '@ant-design/icons';
import { useQuery, useQueryClient } from '@tanstack/react-query';
import { useNavigate } from 'react-router-dom';
import dayjs from 'dayjs';

import { releaseApi, ReleaseItem, CreateReleasePlanRequest, UpdateReleasePlanRequest } from '@/api/release';
import { formatDate, formatDateTime } from '@/utils/format';
import { useWorkTaskList } from '@/hooks/useWorkTasks';
import { WorkTask, TaskType } from '@/types/workTask';
import { TASK_TYPE_OPTIONS, TASK_STATUS_OPTIONS } from '@/utils/constants';

const releaseTypeOptions = [
  { label: '第一周发布', value: 'week1' },
  { label: '第二周发布', value: 'week2' },
];

const environmentOptions = [
  { label: '生产环境', value: 'production' },
  { label: '预发布环境', value: 'staging' },
];

const ReleaseListPage = () => {
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [editingId, setEditingId] = useState<number | null>(null);
  const [activeTab, setActiveTab] = useState<'plans' | 'tasks'>('plans');
  const [form] = Form.useForm();
  
  // 发布计划列表
  const { data, isLoading } = useQuery({
    queryKey: ['release-plans'],
    queryFn: async () => {
      const response = await releaseApi.list({ page: 1, size: 20 });
      return response.data.data;
    },
  });

  // 发布类任务列表
  const releaseTaskTypes: TaskType[] = ['release_review_task', 'release_task'];
  const { data: releaseTasksData, isLoading: releaseTasksLoading } = useWorkTaskList({
    page: 1,
    size: 100,
  });
  
  const releaseTasks = useMemo(() => {
    if (!releaseTasksData?.items) return [];
    return releaseTasksData.items.filter((task) => releaseTaskTypes.includes(task.taskType));
  }, [releaseTasksData]);

  const handleCreate = async () => {
    try {
      const values = await form.validateFields();
      const request: CreateReleasePlanRequest | UpdateReleasePlanRequest = {
        iterationId: values.iterationId,
        releaseName: values.releaseName,
        releaseType: values.releaseType,
        plannedDate: values.plannedDate?.format('YYYY-MM-DD'),
        releaseManagerId: values.releaseManagerId,
        environment: values.environment,
        releaseNotes: values.releaseNotes,
        rollbackPlan: values.rollbackPlan,
        riskAssessment: values.riskAssessment,
        version: values.version,
        buildNumber: values.buildNumber,
      };
      if (editingId) {
        await releaseApi.update(editingId, request);
        message.success('更新成功');
      } else {
        await releaseApi.create(request);
        message.success('创建成功');
      }
      setIsModalOpen(false);
      form.resetFields();
      setEditingId(null);
      queryClient.invalidateQueries({ queryKey: ['release-plans'] });
    } catch (error: any) {
      message.error(error.response?.data?.message || error.message || editingId ? '更新失败' : '创建失败');
    }
  };

  const handleEdit = (record: ReleaseItem) => {
    setEditingId(record.id);
    form.setFieldsValue({
      iterationId: record.iterationId,
      releaseName: record.releaseName,
      releaseType: record.releaseType,
      plannedDate: record.plannedDate ? dayjs(record.plannedDate) : null,
      releaseManagerId: record.releaseManager?.id,
      environment: record.environment,
      releaseNotes: record.releaseNotes,
      rollbackPlan: record.rollbackPlan,
      riskAssessment: record.riskAssessment,
      version: record.version,
      buildNumber: record.buildNumber,
    });
    setIsModalOpen(true);
  };

  const releaseTaskColumns: ColumnsType<WorkTask> = [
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
        <Tag color="green">{TASK_TYPE_OPTIONS[type] || type}</Tag>
      ),
    },
    {
      title: '标题',
      dataIndex: 'title',
      key: 'title',
      ellipsis: true,
      render: (value: string, record) => (
        <Typography.Link onClick={() => navigate(`/work-tasks/${record.id}`)}>
          {value}
        </Typography.Link>
      ),
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      width: 100,
      render: (status: string) => (
        <Tag>{TASK_STATUS_OPTIONS[status as keyof typeof TASK_STATUS_OPTIONS] || status}</Tag>
      ),
    },
    {
      title: '执行人',
      dataIndex: ['assignee', 'realName'],
      key: 'assignee',
      width: 120,
      render: (value: string) => value ?? '-',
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
  ];

  const columns: ColumnsType<ReleaseItem> = [
    {
      title: '发布名称',
      dataIndex: 'releaseName',
      key: 'releaseName',
      render: (value: string, record) => (
        <Typography.Link onClick={() => navigate(`/releases/${record.id}`)}>
          {value}
        </Typography.Link>
      ),
    },
    {
      title: '类型',
      dataIndex: 'releaseType',
      key: 'releaseType',
      render: (value: string) => <Tag color={value === 'week1' ? 'orange' : 'blue'}>{value.toUpperCase()}</Tag>,
    },
    {
      title: '计划发布日期',
      dataIndex: 'plannedDate',
      key: 'plannedDate',
      render: (value: string) => formatDate(value),
    },
    {
      title: '实际发布日期',
      dataIndex: 'actualDate',
      key: 'actualDate',
      render: (value: string) => formatDate(value),
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (value: string) => <Tag>{value}</Tag>,
    },
    {
      title: '发布负责人',
      dataIndex: ['releaseManager', 'realName'],
      key: 'releaseManager',
      render: (value: string) => value ?? '-',
    },
    {
      title: '操作',
      key: 'actions',
      render: (_, record) => (
        <Space>
          <Typography.Link onClick={() => handleEdit(record)}>
            <EditOutlined /> 编辑
          </Typography.Link>
        </Space>
      ),
    },
  ];

  return (
    <>
      <Card
        title="发布管理"
        extra={
          <Button type="primary" icon={<PlusOutlined />} onClick={() => setIsModalOpen(true)}>
            新建发布计划
          </Button>
        }
      >
        <Tabs
          activeKey={activeTab}
          onChange={(key) => setActiveTab(key as 'plans' | 'tasks')}
          items={[
            {
              key: 'plans',
              label: '发布计划',
              children: (
                <Table<ReleaseItem>
                  rowKey="id"
                  loading={isLoading}
                  columns={columns}
                  dataSource={data?.items ?? []}
                  pagination={false}
                />
              ),
            },
            {
              key: 'tasks',
              label: '发布任务',
              children: (
                <Table<WorkTask>
                  rowKey="id"
                  loading={releaseTasksLoading}
                  columns={releaseTaskColumns}
                  dataSource={releaseTasks}
                  pagination={false}
                />
              ),
            },
          ]}
        />
      </Card>

      <Modal
        title={editingId ? '编辑发布计划' : '新建发布计划'}
        open={isModalOpen}
        onOk={handleCreate}
        onCancel={() => {
          setIsModalOpen(false);
          form.resetFields();
          setEditingId(null);
        }}
        width={700}
      >
        <Form form={form} layout="vertical">
          <Form.Item name="releaseName" label="发布名称" rules={[{ required: true, message: '请输入发布名称' }]}>
            <Input placeholder="请输入发布名称" />
          </Form.Item>
          <Form.Item name="releaseType" label="发布类型" rules={[{ required: true, message: '请选择发布类型' }]}>
            <Select placeholder="请选择发布类型" options={releaseTypeOptions} />
          </Form.Item>
          <Form.Item name="plannedDate" label="计划发布日期" rules={[{ required: true, message: '请选择计划发布日期' }]}>
            <DatePicker style={{ width: '100%' }} />
          </Form.Item>
          <Form.Item name="iterationId" label="迭代ID">
            <Input type="number" placeholder="请输入迭代ID" />
          </Form.Item>
          <Form.Item name="environment" label="环境">
            <Select placeholder="请选择环境" options={environmentOptions} defaultValue="production" />
          </Form.Item>
          <Form.Item name="version" label="版本号">
            <Input placeholder="请输入版本号" />
          </Form.Item>
          <Form.Item name="buildNumber" label="构建号">
            <Input placeholder="请输入构建号" />
          </Form.Item>
          <Form.Item name="releaseNotes" label="发布说明">
            <Input.TextArea rows={3} placeholder="请输入发布说明" />
          </Form.Item>
          <Form.Item name="rollbackPlan" label="回滚方案">
            <Input.TextArea rows={3} placeholder="请输入回滚方案" />
          </Form.Item>
          <Form.Item name="riskAssessment" label="风险评估">
            <Input.TextArea rows={3} placeholder="请输入风险评估" />
          </Form.Item>
        </Form>
      </Modal>
    </>
  );
};

export default ReleaseListPage;

import { useState, useMemo } from 'react';
import { Card, Table, Tag, Button, Modal, Form, Input, DatePicker, Select, Space, message, Typography, Tabs } from 'antd';
import type { ColumnsType } from 'antd/es/table';
import { PlusOutlined, EditOutlined } from '@ant-design/icons';
import { useQuery, useQueryClient } from '@tanstack/react-query';
import { useNavigate } from 'react-router-dom';
import dayjs from 'dayjs';

import { reviewApi, CreateReviewRequest, UpdateReviewRequest } from '@/api/review';
import { Review } from '@/types/review';
import { formatDateTime } from '@/utils/format';
import { useWorkTaskList } from '@/hooks/useWorkTasks';
import { WorkTask, TaskType } from '@/types/workTask';
import { TASK_TYPE_OPTIONS, TASK_STATUS_OPTIONS } from '@/utils/constants';

const reviewTypeOptions = [
  { label: '需求评审', value: 'requirement' },
  { label: 'UI评审', value: 'ui' },
  { label: '概要设计评审', value: 'outline_design' },
  { label: '技术设计评审', value: 'tech_design' },
  { label: '测试分析评审', value: 'test' },
  { label: '发布方案评审', value: 'release' },
];

const relatedTypeOptions = [
  { label: '需求', value: 'requirement' },
  { label: '设计', value: 'design' },
  { label: '测试计划', value: 'test_plan' },
  { label: '发布计划', value: 'release_plan' },
  { label: '研发子任务', value: 'development_task' },
];

const roleOptions = [
  { label: '评审人', value: 'reviewer' },
  { label: '批准人', value: 'approver' },
  { label: '观察者', value: 'observer' },
  { label: '汇报人', value: 'presenter' },
];

const ReviewListPage = () => {
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [editingId, setEditingId] = useState<number | null>(null);
  const [activeTab, setActiveTab] = useState<'reviews' | 'tasks'>('reviews');
  const [form] = Form.useForm();
  
  // 评审列表
  const { data, isLoading } = useQuery({
    queryKey: ['reviews'],
    queryFn: async () => {
      const response = await reviewApi.list({ page: 1, size: 50 });
      return response.data.data;
    },
  });

  // 评审类任务列表
  const reviewTaskTypes: TaskType[] = [
    'interaction_review',
    'ui_review',
    'outline_design_review',
    'detailed_tech_review',
    'test_analysis_review',
  ];
  const { data: reviewTasksData, isLoading: reviewTasksLoading } = useWorkTaskList({
    page: 1,
    size: 100,
  });
  
  const reviewTasks = useMemo(() => {
    if (!reviewTasksData?.items) return [];
    return reviewTasksData.items.filter((task) => reviewTaskTypes.includes(task.taskType));
  }, [reviewTasksData]);

  const handleCreate = async () => {
    try {
      const values = await form.validateFields();
      const request: CreateReviewRequest | UpdateReviewRequest = {
        reviewType: values.reviewType,
        reviewName: values.reviewName,
        relatedType: values.relatedType,
        relatedId: values.relatedId,
        initiatorId: values.initiatorId,
        scheduledDate: values.scheduledDate?.format('YYYY-MM-DD'),
        meetingRoom: values.meetingRoom,
        meetingUrl: values.meetingUrl,
        participants: values.participants,
      };
      if (editingId) {
        await reviewApi.update(editingId, request);
        message.success('更新成功');
      } else {
        await reviewApi.create(request);
        message.success('创建成功');
      }
      setIsModalOpen(false);
      form.resetFields();
      setEditingId(null);
      queryClient.invalidateQueries({ queryKey: ['reviews'] });
    } catch (error: any) {
      message.error(error.response?.data?.message || error.message || editingId ? '更新失败' : '创建失败');
    }
  };

  const handleEdit = (record: Review) => {
    setEditingId(record.id);
    form.setFieldsValue({
      reviewType: record.reviewType,
      reviewName: record.reviewName,
      relatedType: record.relatedType,
      relatedId: record.relatedId,
      initiatorId: record.initiatorId,
      scheduledDate: record.scheduledDate ? dayjs(record.scheduledDate) : null,
      meetingRoom: record.meetingRoom,
      meetingUrl: record.meetingUrl,
      participants: record.participants?.map((p) => ({
        userId: p.userId,
        role: p.role,
        isRequired: p.isRequired,
      })),
    });
    setIsModalOpen(true);
  };

  const reviewTaskColumns: ColumnsType<WorkTask> = [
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
        <Tag color="blue">{TASK_TYPE_OPTIONS[type] || type}</Tag>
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

  const columns: ColumnsType<Review> = [
    {
      title: '评审名称',
      dataIndex: 'reviewName',
      key: 'reviewName',
      render: (value: string, record) => (
        <Typography.Link onClick={() => navigate(`/reviews/${record.id}`)}>
          {value}
        </Typography.Link>
      ),
    },
    { title: '类型', dataIndex: 'reviewType', key: 'reviewType' },
    {
      title: '计划时间',
      dataIndex: 'scheduledDate',
      key: 'scheduledDate',
      render: (value: string) => formatDateTime(value),
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (value: string) => <Tag>{value}</Tag>,
    },
    {
      title: '发起人',
      dataIndex: ['initiator', 'realName'],
      key: 'initiator',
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
        title="评审管理"
        extra={
          <Button type="primary" icon={<PlusOutlined />} onClick={() => setIsModalOpen(true)}>
            新建评审
          </Button>
        }
      >
        <Tabs
          activeKey={activeTab}
          onChange={(key) => setActiveTab(key as 'reviews' | 'tasks')}
          items={[
            {
              key: 'reviews',
              label: '评审列表',
              children: (
                <Table<Review>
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
              label: '评审任务',
              children: (
                <Table<WorkTask>
                  rowKey="id"
                  loading={reviewTasksLoading}
                  columns={reviewTaskColumns}
                  dataSource={reviewTasks}
                  pagination={false}
                />
              ),
            },
          ]}
        />
      </Card>

      <Modal
        title={editingId ? '编辑评审' : '新建评审'}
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
          <Form.Item name="reviewType" label="评审类型" rules={[{ required: true, message: '请选择评审类型' }]}>
            <Select placeholder="请选择评审类型" options={reviewTypeOptions} />
          </Form.Item>
          <Form.Item name="reviewName" label="评审名称" rules={[{ required: true, message: '请输入评审名称' }]}>
            <Input placeholder="请输入评审名称" />
          </Form.Item>
          <Form.Item name="relatedType" label="关联类型" rules={[{ required: true, message: '请选择关联类型' }]}>
            <Select placeholder="请选择关联类型" options={relatedTypeOptions} />
          </Form.Item>
          <Form.Item name="relatedId" label="关联ID" rules={[{ required: true, message: '请输入关联ID' }]}>
            <Input type="number" placeholder="请输入关联ID" />
          </Form.Item>
          <Form.Item name="scheduledDate" label="计划时间">
            <DatePicker showTime style={{ width: '100%' }} />
          </Form.Item>
          <Form.Item name="meetingRoom" label="会议室">
            <Input placeholder="请输入会议室" />
          </Form.Item>
          <Form.Item name="meetingUrl" label="会议链接">
            <Input placeholder="请输入会议链接" />
          </Form.Item>
        </Form>
      </Modal>
    </>
  );
};

export default ReviewListPage;

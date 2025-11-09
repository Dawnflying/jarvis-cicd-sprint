import { useState } from 'react';
import { Card, Table, Tag, Button, Modal, Form, Input, DatePicker, Select, Space, message } from 'antd';
import type { ColumnsType } from 'antd/es/table';
import { PlusOutlined } from '@ant-design/icons';
import { useQuery, useQueryClient } from '@tanstack/react-query';

import { reviewApi, CreateReviewRequest } from '@/api/review';
import { Review } from '@/types/review';
import { formatDateTime } from '@/utils/format';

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
];

const roleOptions = [
  { label: '评审人', value: 'reviewer' },
  { label: '批准人', value: 'approver' },
  { label: '观察者', value: 'observer' },
  { label: '汇报人', value: 'presenter' },
];

const ReviewListPage = () => {
  const queryClient = useQueryClient();
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [form] = Form.useForm();
  const { data, isLoading } = useQuery({
    queryKey: ['reviews'],
    queryFn: async () => {
      const response = await reviewApi.list({ page: 1, size: 50 });
      return response.data.data;
    },
  });

  const handleCreate = async () => {
    try {
      const values = await form.validateFields();
      const request: CreateReviewRequest = {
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
      await reviewApi.create(request);
      message.success('创建成功');
      setIsModalOpen(false);
      form.resetFields();
      queryClient.invalidateQueries({ queryKey: ['reviews'] });
    } catch (error: any) {
      message.error(error.response?.data?.message || error.message || '创建失败');
    }
  };

  const columns: ColumnsType<Review> = [
    { title: '评审名称', dataIndex: 'reviewName', key: 'reviewName' },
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
  ];

  return (
    <>
      <Card
        title="评审列表"
        extra={
          <Button type="primary" icon={<PlusOutlined />} onClick={() => setIsModalOpen(true)}>
            新建评审
          </Button>
        }
      >
        <Table<Review>
          rowKey="id"
          loading={isLoading}
          columns={columns}
          dataSource={data?.items ?? []}
          pagination={false}
        />
      </Card>

      <Modal
        title="新建评审"
        open={isModalOpen}
        onOk={handleCreate}
        onCancel={() => {
          setIsModalOpen(false);
          form.resetFields();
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

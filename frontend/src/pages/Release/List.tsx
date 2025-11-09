import { useState } from 'react';
import { Card, Table, Tag, Button, Modal, Form, Input, DatePicker, Select, message } from 'antd';
import type { ColumnsType } from 'antd/es/table';
import { PlusOutlined } from '@ant-design/icons';
import { useQuery, useQueryClient } from '@tanstack/react-query';

import { releaseApi, ReleaseItem, CreateReleasePlanRequest } from '@/api/release';
import { formatDate } from '@/utils/format';

const releaseTypeOptions = [
  { label: '第一周发布', value: 'week1' },
  { label: '第二周发布', value: 'week2' },
];

const environmentOptions = [
  { label: '生产环境', value: 'production' },
  { label: '预发布环境', value: 'staging' },
];

const ReleaseListPage = () => {
  const queryClient = useQueryClient();
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [form] = Form.useForm();
  const { data, isLoading } = useQuery({
    queryKey: ['release-plans'],
    queryFn: async () => {
      const response = await releaseApi.list({ page: 1, size: 20 });
      return response.data.data;
    },
  });

  const handleCreate = async () => {
    try {
      const values = await form.validateFields();
      const request: CreateReleasePlanRequest = {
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
      await releaseApi.create(request);
      message.success('创建成功');
      setIsModalOpen(false);
      form.resetFields();
      queryClient.invalidateQueries({ queryKey: ['release-plans'] });
    } catch (error: any) {
      message.error(error.response?.data?.message || error.message || '创建失败');
    }
  };

  const columns: ColumnsType<ReleaseItem> = [
    { title: '发布名称', dataIndex: 'releaseName', key: 'releaseName' },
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
  ];

  return (
    <>
      <Card
        title="发布计划"
        extra={
          <Button type="primary" icon={<PlusOutlined />} onClick={() => setIsModalOpen(true)}>
            新建发布计划
          </Button>
        }
      >
        <Table<ReleaseItem>
          rowKey="id"
          loading={isLoading}
          columns={columns}
          dataSource={data?.items ?? []}
          pagination={false}
        />
      </Card>

      <Modal
        title="新建发布计划"
        open={isModalOpen}
        onOk={handleCreate}
        onCancel={() => {
          setIsModalOpen(false);
          form.resetFields();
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

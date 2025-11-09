import { useMemo, useState } from 'react';
import { Card, Table, Tag, Space, Select, Input, Typography, Button, Modal, Form, InputNumber } from 'antd';
import type { ColumnsType } from 'antd/es/table';
import { useNavigate } from 'react-router-dom';
import { PlusOutlined } from '@ant-design/icons';
import debounce from 'lodash.debounce';
import { useQueryClient } from '@tanstack/react-query';
import { message } from 'antd';

import { useRequirementList } from '@/hooks/useRequirements';
import { requirementApi, CreateRequirementRequest } from '@/api/requirement';
import { Requirement } from '@/types/requirement';
import {
  REQUIREMENT_PRIORITY_OPTIONS,
  REQUIREMENT_STATUS_OPTIONS,
  REQUIREMENT_TYPE_OPTIONS,
} from '@/utils/constants';
import { formatDate } from '@/utils/format';

const RequirementListPage = () => {
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const [filters, setFilters] = useState({ page: 1, size: 20 });
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [form] = Form.useForm();
  const { data, isLoading } = useRequirementList(filters);

  const handleCreate = async () => {
    try {
      const values = await form.validateFields();
      const request: CreateRequirementRequest = {
        title: values.title,
        description: values.description,
        type: values.type,
        priority: values.priority,
        iterationId: values.iterationId,
        productManagerId: values.productManagerId,
        devLeaderId: values.devLeaderId,
        testerId: values.testerId,
        estimatedWorkload: values.estimatedWorkload,
        prdUrl: values.prdUrl,
        acceptanceCriteria: values.acceptanceCriteria,
        businessValue: values.businessValue,
        technicalComplexity: values.technicalComplexity,
      };
      await requirementApi.create(request);
      message.success('创建成功');
      setIsModalOpen(false);
      form.resetFields();
      queryClient.invalidateQueries({ queryKey: ['requirements'] });
    } catch (error: any) {
      message.error(error.response?.data?.message || error.message || '创建失败');
    }
  };

  const columns: ColumnsType<Requirement> = useMemo(
    () => [
      { title: '需求编号', dataIndex: 'reqNumber', key: 'reqNumber', width: 140 },
      {
        title: '标题',
        dataIndex: 'title',
        key: 'title',
        width: 260,
        render: (value: string, record) => (
          <Typography.Link onClick={() => navigate(`/requirements/${record.id}`)}>{value}</Typography.Link>
        ),
      },
      {
        title: '类型',
        dataIndex: 'type',
        key: 'type',
        render: (value: keyof typeof REQUIREMENT_TYPE_OPTIONS) => (
          <Tag color="blue">{REQUIREMENT_TYPE_OPTIONS[value]}</Tag>
        ),
      },
      {
        title: '优先级',
        dataIndex: 'priority',
        key: 'priority',
        render: (value: keyof typeof REQUIREMENT_PRIORITY_OPTIONS) => (
          <Tag color={value === 'P0' ? 'red' : value === 'P1' ? 'orange' : 'default'}>
            {REQUIREMENT_PRIORITY_OPTIONS[value]}
          </Tag>
        ),
      },
      {
        title: '状态',
        dataIndex: 'status',
        key: 'status',
        render: (value: keyof typeof REQUIREMENT_STATUS_OPTIONS) => (
          <Tag>{REQUIREMENT_STATUS_OPTIONS[value]}</Tag>
        ),
      },
      {
        title: '产品经理',
        dataIndex: ['productManager', 'realName'],
        key: 'productManager',
        render: (value: string) => value ?? '-',
      },
      {
        title: '创建时间',
        dataIndex: 'createdAt',
        key: 'createdAt',
        render: (value: string) => formatDate(value),
      },
    ],
    [navigate],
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
        title="需求列表"
        extra={
          <Space>
            <Input.Search
              placeholder="搜索需求"
              allowClear
              onSearch={(value) => handleFilterChange('keyword', value)}
              onChange={(event) => debouncedKeyword(event.target.value)}
            />
            <Select
              allowClear
              placeholder="类型"
              style={{ width: 140 }}
              options={Object.entries(REQUIREMENT_TYPE_OPTIONS).map(([value, label]) => ({ label, value }))}
              onChange={(value) => handleFilterChange('type', value)}
            />
            <Select
              allowClear
              placeholder="状态"
              style={{ width: 160 }}
              options={Object.entries(REQUIREMENT_STATUS_OPTIONS).map(([value, label]) => ({ label, value }))}
              onChange={(value) => handleFilterChange('status', value)}
            />
            <Select
              allowClear
              placeholder="优先级"
              style={{ width: 140 }}
              options={Object.entries(REQUIREMENT_PRIORITY_OPTIONS).map(([value, label]) => ({ label, value }))}
              onChange={(value) => handleFilterChange('priority', value)}
            />
            <Button type="primary" icon={<PlusOutlined />} onClick={() => setIsModalOpen(true)}>
              新建需求
            </Button>
          </Space>
        }
      >
        <Table<Requirement>
          rowKey="id"
          loading={isLoading}
          columns={columns}
          dataSource={data?.items ?? []}
          pagination={{
            current: filters.page,
            pageSize: filters.size,
            total: data?.pagination?.total ?? 0,
            onChange: (page, size) => setFilters((prev) => ({ ...prev, page, size })),
          }}
        />
      </Card>

      <Modal
        title="新建需求"
        open={isModalOpen}
        onOk={handleCreate}
        onCancel={() => {
          setIsModalOpen(false);
          form.resetFields();
        }}
        width={700}
      >
        <Form form={form} layout="vertical">
          <Form.Item name="title" label="标题" rules={[{ required: true, message: '请输入标题' }]}>
            <Input placeholder="请输入标题" />
          </Form.Item>
          <Form.Item name="description" label="描述">
            <Input.TextArea rows={3} placeholder="请输入描述" />
          </Form.Item>
          <Form.Item name="type" label="类型">
            <Select placeholder="请选择类型" options={Object.entries(REQUIREMENT_TYPE_OPTIONS).map(([value, label]) => ({ label, value }))} />
          </Form.Item>
          <Form.Item name="priority" label="优先级">
            <Select placeholder="请选择优先级" options={Object.entries(REQUIREMENT_PRIORITY_OPTIONS).map(([value, label]) => ({ label, value }))} />
          </Form.Item>
          <Form.Item name="estimatedWorkload" label="预估工作量（人天）">
            <InputNumber min={0} style={{ width: '100%' }} placeholder="请输入预估工作量" />
          </Form.Item>
          <Form.Item name="prdUrl" label="PRD文档链接">
            <Input placeholder="请输入PRD文档链接" />
          </Form.Item>
          <Form.Item name="acceptanceCriteria" label="验收标准">
            <Input.TextArea rows={3} placeholder="请输入验收标准" />
          </Form.Item>
        </Form>
      </Modal>
    </>
  );
};

export default RequirementListPage;

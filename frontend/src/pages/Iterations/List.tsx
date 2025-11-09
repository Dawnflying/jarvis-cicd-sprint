import { useMemo, useState } from 'react';
import { Card, Table, Tag, Space, Select, Typography, Button, Modal, Form, Input, DatePicker, message } from 'antd';
import type { ColumnsType } from 'antd/es/table';
import { useNavigate } from 'react-router-dom';
import { PlusOutlined, EditOutlined } from '@ant-design/icons';
import { useQueryClient } from '@tanstack/react-query';
import dayjs from 'dayjs';

import { useIterationList } from '@/hooks/useIterations';
import { iterationApi, CreateIterationRequest } from '@/api/iteration';
import { Iteration } from '@/types/iteration';
import { PaginatedData } from '@/types/common';
import { formatDate } from '@/utils/format';

const statusOptions = [
  { label: '全部', value: undefined },
  { label: '规划中', value: 'planning' },
  { label: '进行中', value: 'active' },
  { label: '已发布', value: 'released' },
  { label: '已复盘', value: 'retrospective' },
];

const IterationListPage = () => {
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const [status, setStatus] = useState<string | undefined>(undefined);
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [editingId, setEditingId] = useState<number | null>(null);
  const [form] = Form.useForm();
  const { data, isLoading } = useIterationList({ status, page: 1, size: 20 });
  const paginatedData = data as PaginatedData<Iteration> | undefined;

  const handleCreate = async () => {
    try {
      const values = await form.validateFields();
      const request: CreateIterationRequest = {
        iterationName: values.iterationName,
        startDate: values.startDate.format('YYYY-MM-DD'),
        endDate: values.endDate.format('YYYY-MM-DD'),
        week1ReleaseDate: values.week1ReleaseDate?.format('YYYY-MM-DD'),
        week2ReleaseDate: values.week2ReleaseDate?.format('YYYY-MM-DD'),
        ownerId: values.ownerId,
        description: values.description,
        goals: values.goals,
      };
      if (editingId) {
        await iterationApi.update(editingId, request);
        message.success('更新成功');
      } else {
        await iterationApi.create(request);
        message.success('创建成功');
      }
      setIsModalOpen(false);
      form.resetFields();
      setEditingId(null);
      queryClient.invalidateQueries({ queryKey: ['iterations'] });
    } catch (error: any) {
      message.error(error.response?.data?.message || error.message || editingId ? '更新失败' : '创建失败');
    }
  };

  const handleEdit = (record: Iteration) => {
    setEditingId(record.id);
    form.setFieldsValue({
      iterationName: record.iterationName,
      startDate: record.startDate ? dayjs(record.startDate) : null,
      endDate: record.endDate ? dayjs(record.endDate) : null,
      week1ReleaseDate: record.week1ReleaseDate ? dayjs(record.week1ReleaseDate) : null,
      week2ReleaseDate: record.week2ReleaseDate ? dayjs(record.week2ReleaseDate) : null,
      ownerId: record.owner?.id,
      description: record.description,
      goals: record.goals,
    });
    setIsModalOpen(true);
  };

  const columns: ColumnsType<Iteration> = useMemo(
    () => [
      {
        title: '迭代编号',
        dataIndex: 'iterationNumber',
        key: 'iterationNumber',
        width: 160,
      },
      {
        title: '迭代名称',
        dataIndex: 'iterationName',
        key: 'iterationName',
        render: (value: string, record) => (
          <Typography.Link onClick={() => navigate(`/iterations/${record.id}`)}>
            {value}
          </Typography.Link>
        ),
      },
      {
        title: '时间范围',
        key: 'dateRange',
        render: (_, record) => `${formatDate(record.startDate)} ~ ${formatDate(record.endDate)}`,
      },
      {
        title: 'Week1 发布',
        dataIndex: 'week1ReleaseDate',
        key: 'week1ReleaseDate',
        render: (value: string) => formatDate(value),
      },
      {
        title: 'Week2 发布',
        dataIndex: 'week2ReleaseDate',
        key: 'week2ReleaseDate',
        render: (value: string) => formatDate(value),
      },
      {
        title: '负责人',
        dataIndex: ['owner', 'realName'],
        key: 'owner',
        render: (value: string) => value ?? '-',
      },
      {
        title: '状态',
        dataIndex: 'status',
        key: 'status',
        render: (value: string) => {
          const colorMap: Record<string, string> = {
            planning: 'default',
            active: 'processing',
            released: 'success',
            retrospective: 'warning',
          };
          const textMap: Record<string, string> = {
            planning: '规划中',
            active: '进行中',
            released: '已发布',
            retrospective: '已复盘',
          };
          return <Tag color={colorMap[value] ?? 'default'}>{textMap[value] ?? value}</Tag>;
        },
      },
      {
        title: '操作',
        key: 'actions',
        render: (_, record) => (
          <Space>
            <Typography.Link onClick={() => navigate(`/iterations/${record.id}`)}>查看详情</Typography.Link>
            <Typography.Link onClick={() => handleEdit(record)}>
              <EditOutlined /> 编辑
            </Typography.Link>
          </Space>
        ),
      },
    ],
    [navigate, handleEdit],
  );

  return (
    <>
      <Card
        title="迭代管理"
        extra={
          <Space>
            <span>状态筛选：</span>
            <Select
              style={{ width: 160 }}
              value={status}
              onChange={(value) => setStatus(value)}
              options={statusOptions}
              allowClear
              placeholder="请选择状态"
            />
            <Button type="primary" icon={<PlusOutlined />} onClick={() => setIsModalOpen(true)}>
              新建迭代
            </Button>
          </Space>
        }
      >
        <Table<Iteration>
          rowKey="id"
          loading={isLoading}
          columns={columns}
          dataSource={paginatedData?.items ?? []}
          pagination={{
            current: 1,
            pageSize: paginatedData?.pagination?.size ?? 20,
            total: paginatedData?.pagination?.total ?? 0,
            onChange: (page, size) => {
              // TODO: integrate pagination controls
              console.info('pagination change', page, size);
            },
          }}
        />
      </Card>

      <Modal
        title={editingId ? '编辑迭代' : '新建迭代'}
        open={isModalOpen}
        onOk={handleCreate}
        onCancel={() => {
          setIsModalOpen(false);
          form.resetFields();
          setEditingId(null);
        }}
        width={600}
      >
        <Form form={form} layout="vertical">
          {editingId && (
            <Form.Item label="迭代编号">
              <Input value={paginatedData?.items?.find((item) => item.id === editingId)?.iterationNumber} disabled />
            </Form.Item>
          )}
          {!editingId && (
            <Form.Item label="迭代编号">
              <Input value="自动生成" disabled style={{ color: '#999' }} />
            </Form.Item>
          )}
          <Form.Item name="iterationName" label="迭代名称" rules={[{ required: true, message: '请输入迭代名称' }]}>
            <Input placeholder="请输入迭代名称" />
          </Form.Item>
          <Form.Item name="startDate" label="开始日期" rules={[{ required: true, message: '请选择开始日期' }]}>
            <DatePicker style={{ width: '100%' }} />
          </Form.Item>
          <Form.Item name="endDate" label="结束日期" rules={[{ required: true, message: '请选择结束日期' }]}>
            <DatePicker style={{ width: '100%' }} />
          </Form.Item>
          <Form.Item name="week1ReleaseDate" label="Week1 发布日期">
            <DatePicker style={{ width: '100%' }} />
          </Form.Item>
          <Form.Item name="week2ReleaseDate" label="Week2 发布日期">
            <DatePicker style={{ width: '100%' }} />
          </Form.Item>
          <Form.Item name="description" label="描述">
            <Input.TextArea rows={3} placeholder="请输入描述" />
          </Form.Item>
          <Form.Item name="goals" label="目标">
            <Input.TextArea rows={3} placeholder="请输入目标" />
          </Form.Item>
        </Form>
      </Modal>
    </>
  );
};

export default IterationListPage;

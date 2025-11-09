import { useMemo, useState } from 'react';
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
} from 'antd';
import type { ColumnsType } from 'antd/es/table';
import { useNavigate } from 'react-router-dom';
import {
  PlusOutlined,
  ReloadOutlined,
  FilterOutlined,
  ExportOutlined,
  SearchOutlined,
  EditOutlined,
} from '@ant-design/icons';
import debounce from 'lodash.debounce';
import { useQueryClient } from '@tanstack/react-query';
import { message } from 'antd';
import dayjs from 'dayjs';

import { useRequirementList } from '@/hooks/useRequirements';
import { requirementApi, CreateRequirementRequest, UpdateRequirementRequest } from '@/api/requirement';
import { Requirement } from '@/types/requirement';
import {
  REQUIREMENT_PRIORITY_OPTIONS,
  REQUIREMENT_STATUS_OPTIONS,
  REQUIREMENT_TYPE_OPTIONS,
  WORKFLOW_TYPE_OPTIONS,
  getRequirementStatusText,
} from '@/utils/constants';
import { formatDate } from '@/utils/format';

const RequirementListPage = () => {
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const [filters, setFilters] = useState({ page: 1, size: 20 });
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [editingId, setEditingId] = useState<number | null>(null);
  const [showAdvancedFilters, setShowAdvancedFilters] = useState(false);
  const [form] = Form.useForm();
  const { data, isLoading, refetch } = useRequirementList(filters);

  const handleCreate = async () => {
    try {
      const values = await form.validateFields();
      const request: CreateRequirementRequest | UpdateRequirementRequest = {
        title: values.title,
        description: values.description,
        type: values.type,
        priority: values.priority,
        workflowType: values.workflowType,
        iterationId: values.iterationId,
        productManagerId: values.productManagerId,
        architectId: values.architectId,
        devLeaderId: values.devLeaderId,
        testerId: values.testerId,
        estimatedWorkload: values.estimatedWorkload,
        prdUrl: values.prdUrl,
        acceptanceCriteria: values.acceptanceCriteria,
        businessValue: values.businessValue,
        technicalComplexity: values.technicalComplexity,
      };
      if (editingId) {
        await requirementApi.update(editingId, request);
        message.success('更新成功');
      } else {
        await requirementApi.create(request);
        message.success('创建成功');
      }
      setIsModalOpen(false);
      form.resetFields();
      setEditingId(null);
      queryClient.invalidateQueries({ queryKey: ['requirements'] });
    } catch (error: any) {
      message.error(error.response?.data?.message || error.message || editingId ? '更新失败' : '创建失败');
    }
  };

  const handleEdit = (record: Requirement) => {
    setEditingId(record.id);
    form.setFieldsValue({
      title: record.title,
      description: record.description,
      type: record.type,
      priority: record.priority,
      workflowType: record.workflowType || 'standard_track',
      iterationId: record.iterationId,
      productManagerId: record.productManagerId,
      architectId: record.architectId,
      devLeaderId: record.devLeaderId,
      testerId: record.testerId,
      estimatedWorkload: record.estimatedWorkload,
      prdUrl: record.prdUrl,
      acceptanceCriteria: record.acceptanceCriteria,
      businessValue: record.businessValue,
      technicalComplexity: record.technicalComplexity,
    });
    setIsModalOpen(true);
  };

  const handleExport = () => {
    message.info('导出功能开发中...');
  };

  const columns: ColumnsType<Requirement> = useMemo(
    () => [
      {
        title: '需求编号',
        dataIndex: 'reqNumber',
        key: 'reqNumber',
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
            <Typography.Link onClick={() => navigate(`/requirements/${record.id}`)}>
              {value}
            </Typography.Link>
          </Tooltip>
        ),
      },
      {
        title: '类型',
        dataIndex: 'type',
        key: 'type',
        width: 120,
        render: (value: keyof typeof REQUIREMENT_TYPE_OPTIONS) => {
          const colors: Record<string, string> = {
            feature: 'blue',
            hotfix: 'red',
            small_feature: 'green',
          };
          return <Tag color={colors[value] || 'default'}>{REQUIREMENT_TYPE_OPTIONS[value]}</Tag>;
        },
        filters: Object.entries(REQUIREMENT_TYPE_OPTIONS).map(([value, label]) => ({
          text: label,
          value,
        })),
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
        sorter: true,
        filters: Object.entries(REQUIREMENT_PRIORITY_OPTIONS).map(([value, label]) => ({
          text: label,
          value,
        })),
      },
      {
        title: '流程类型',
        dataIndex: 'workflowType',
        key: 'workflowType',
        width: 100,
        render: (value: string) => {
          if (!value) return '-';
          const colors: Record<string, string> = {
            fast_track: 'red',
            standard_track: 'blue',
          };
          return (
            <Tag color={colors[value] || 'default'}>
              {WORKFLOW_TYPE_OPTIONS[value as keyof typeof WORKFLOW_TYPE_OPTIONS]}
            </Tag>
          );
        },
        filters: Object.entries(WORKFLOW_TYPE_OPTIONS).map(([value, label]) => ({
          text: label,
          value,
        })),
      },
      {
        title: '状态',
        dataIndex: 'status',
        key: 'status',
        width: 140,
        render: (value: keyof typeof REQUIREMENT_STATUS_OPTIONS, record: Requirement) => {
          const colors: Record<string, string> = {
            draft: 'default',
            quick_review: 'orange',
            reviewing: 'processing',
            approved: 'success',
            designing: 'purple',
            design_reviewing: 'processing',
            design_approved: 'success',
            developing: 'blue',
            testing: 'cyan',
            pending_release: 'gold',
            released: 'green',
            closed: 'default',
            rejected: 'red',
          };
          const statusText = getRequirementStatusText(value, record.subStatus);
          return <Tag color={colors[value] || 'default'}>{statusText}</Tag>;
        },
        filters: Object.entries(REQUIREMENT_STATUS_OPTIONS).map(([value, label]) => ({
          text: label,
          value,
        })),
      },
      {
        title: '迭代',
        dataIndex: 'iterationName',
        key: 'iterationName',
        width: 140,
        ellipsis: true,
        render: (value: string) => value || <Typography.Text type="secondary">未分配</Typography.Text>,
      },
      {
        title: '产品经理',
        dataIndex: ['productManager', 'realName'],
        key: 'productManager',
        width: 100,
        render: (value: string) => value ?? '-',
      },
      {
        title: '开发负责人',
        dataIndex: ['devLeader', 'realName'],
        key: 'devLeader',
        width: 100,
        render: (value: string) => value ?? '-',
      },
      {
        title: '预估工作量',
        dataIndex: 'estimatedWorkload',
        key: 'estimatedWorkload',
        width: 110,
        sorter: true,
        render: (value: number) => (value ? `${value} 人天` : '-'),
      },
      {
        title: '创建时间',
        dataIndex: 'createdAt',
        key: 'createdAt',
        width: 160,
        sorter: true,
        render: (value: string) => formatDate(value),
      },
      {
        title: '操作',
        key: 'actions',
        width: 150,
        fixed: 'right',
        render: (_, record) => (
          <Space>
            <Typography.Link onClick={() => navigate(`/requirements/${record.id}`)}>查看</Typography.Link>
            <Typography.Link onClick={() => handleEdit(record)}>
              <EditOutlined /> 编辑
            </Typography.Link>
          </Space>
        ),
      },
    ],
    [navigate, handleEdit],
  );

  const handleFilterChange = (key: string, value: unknown) => {
    setFilters((prev) => ({ ...prev, [key]: value ?? undefined, page: 1 }));
  };

  const handleClearFilters = () => {
    setFilters({ page: 1, size: 20 });
    setShowAdvancedFilters(false);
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
        title={
          <Space>
            <SearchOutlined />
            需求列表
          </Space>
        }
        extra={
          <Space wrap>
            <Input.Search
              placeholder="搜索需求标题或编号"
              allowClear
              style={{ width: 240 }}
              onSearch={(value) => handleFilterChange('keyword', value)}
              onChange={(event) => debouncedKeyword(event.target.value)}
            />
            <Button
              icon={<FilterOutlined />}
              onClick={() => setShowAdvancedFilters(!showAdvancedFilters)}
            >
              {showAdvancedFilters ? '收起筛选' : '高级筛选'}
            </Button>
            <Button icon={<ReloadOutlined />} onClick={() => refetch()}>
              刷新
            </Button>
            <Button icon={<ExportOutlined />} onClick={handleExport}>
              导出
            </Button>
            <Button type="primary" icon={<PlusOutlined />} onClick={() => setIsModalOpen(true)}>
              新建需求
            </Button>
          </Space>
        }
      >
        {/* 高级筛选面板 */}
        {showAdvancedFilters && (
          <Card
            size="small"
            style={{ marginBottom: 16, background: '#fafafa' }}
            bodyStyle={{ padding: '16px' }}
          >
            <Row gutter={[16, 16]}>
              <Col xs={24} sm={12} md={6}>
                <Select
                  allowClear
                  placeholder="选择流程类型"
                  style={{ width: '100%' }}
                  options={Object.entries(WORKFLOW_TYPE_OPTIONS).map(([value, label]) => ({
                    label,
                    value,
                  }))}
                  onChange={(value) => handleFilterChange('workflowType', value)}
                />
              </Col>
              <Col xs={24} sm={12} md={6}>
                <Select
                  allowClear
                  placeholder="选择类型"
                  style={{ width: '100%' }}
                  options={Object.entries(REQUIREMENT_TYPE_OPTIONS).map(([value, label]) => ({
                    label,
                    value,
                  }))}
                  onChange={(value) => handleFilterChange('type', value)}
                />
              </Col>
              <Col xs={24} sm={12} md={6}>
                <Select
                  allowClear
                  placeholder="选择状态"
                  style={{ width: '100%' }}
                  options={Object.entries(REQUIREMENT_STATUS_OPTIONS).map(([value, label]) => ({
                    label,
                    value,
                  }))}
                  onChange={(value) => handleFilterChange('status', value)}
                />
              </Col>
              <Col xs={24} sm={12} md={6}>
                <Select
                  allowClear
                  placeholder="选择优先级"
                  style={{ width: '100%' }}
                  options={Object.entries(REQUIREMENT_PRIORITY_OPTIONS).map(([value, label]) => ({
                    label,
                    value,
                  }))}
                  onChange={(value) => handleFilterChange('priority', value)}
                />
              </Col>
              <Col xs={24} sm={12} md={6}>
                <Button block onClick={handleClearFilters}>
                  清除筛选
                </Button>
              </Col>
            </Row>
          </Card>
        )}

        <Table<Requirement>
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
        title={editingId ? '编辑需求' : '新建需求'}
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
            name="title"
            label="需求标题"
            rules={[{ required: true, message: '请输入需求标题' }]}
          >
            <Input placeholder="请输入需求标题" />
          </Form.Item>

          <Form.Item name="description" label="需求描述">
            <Input.TextArea rows={4} placeholder="请输入需求详细描述" />
          </Form.Item>

          <Row gutter={16}>
            <Col span={12}>
              <Form.Item
                name="type"
                label="需求类型"
                rules={[{ required: true, message: '请选择需求类型' }]}
              >
                <Select
                  placeholder="请选择需求类型"
                  options={Object.entries(REQUIREMENT_TYPE_OPTIONS).map(([value, label]) => ({
                    label,
                    value,
                  }))}
                />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item
                name="priority"
                label="优先级"
                rules={[{ required: true, message: '请选择优先级' }]}
              >
                <Select
                  placeholder="请选择优先级"
                  options={Object.entries(REQUIREMENT_PRIORITY_OPTIONS).map(([value, label]) => ({
                    label,
                    value,
                  }))}
                />
              </Form.Item>
            </Col>
          </Row>

          <Form.Item name="workflowType" label="流程类型" tooltip="快速通道适用于小功能、热修复、紧急需求；标准通道适用于主功能、复杂需求">
            <Select
              placeholder="请选择流程类型（留空将根据类型和优先级自动判断）"
              allowClear
              options={Object.entries(WORKFLOW_TYPE_OPTIONS).map(([value, label]) => ({
                label,
                value,
              }))}
            />
          </Form.Item>

          <Form.Item name="architectId" label="架构师" tooltip="指定需求的架构师">
            <InputNumber
              style={{ width: '100%' }}
              placeholder="请输入架构师ID（后续可改为用户选择器）"
            />
          </Form.Item>

          <Form.Item name="estimatedWorkload" label="预估工作量（人天）">
            <InputNumber
              min={0}
              step={0.5}
              style={{ width: '100%' }}
              placeholder="请输入预估工作量"
            />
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

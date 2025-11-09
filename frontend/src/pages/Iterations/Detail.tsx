import { useParams } from 'react-router-dom';
import {
  Card,
  Descriptions,
  Statistic,
  Row,
  Col,
  List,
  Tag,
  Skeleton,
  Empty,
  Button,
  Space,
  message,
  Modal,
  Table,
  Typography,
  Form,
  Input,
  DatePicker,
  Select,
  App,
} from 'antd';
import { ThunderboltOutlined, PlusOutlined, DeleteOutlined, EditOutlined, SaveOutlined, CloseOutlined } from '@ant-design/icons';
import { useState, useMemo } from 'react';
import { useQueryClient } from '@tanstack/react-query';
import dayjs from 'dayjs';

import {
  useIterationDetail,
  useWorkflowDAG,
  useGenerateWorkflow,
  useAddRequirementToIteration,
  useRemoveRequirementFromIteration,
  useUpdateIteration,
} from '@/hooks/useIterations';
import { useRequirementList } from '@/hooks/useRequirements';
import { useUserList } from '@/hooks/useUsers';
import WorkflowDAG from '@/components/WorkflowDAG';
import { formatDate } from '@/utils/format';
import { REQUIREMENT_PRIORITY_OPTIONS, REQUIREMENT_STATUS_OPTIONS } from '@/utils/constants';
import { Requirement } from '@/types/requirement';
import type { ColumnsType } from 'antd/es/table';

const IterationDetailPage = () => {
  const { id } = useParams();
  const iterationId = id ? Number(id) : undefined;
  const { data, isLoading } = useIterationDetail(iterationId);
  const queryClient = useQueryClient();
  const { data: workflowDAG, isLoading: dagLoading } = useWorkflowDAG(iterationId);
  const generateWorkflowMutation = useGenerateWorkflow();
  const addRequirementMutation = useAddRequirementToIteration();
  const removeRequirementMutation = useRemoveRequirementFromIteration();
  const updateIterationMutation = useUpdateIteration();
  const { data: userListData } = useUserList({ page: 1, size: 100 });
  const { message } = App.useApp();

  const [isAddRequirementModalOpen, setIsAddRequirementModalOpen] = useState(false);
  const [selectedRequirementIds, setSelectedRequirementIds] = useState<number[]>([]);
  const [isEditing, setIsEditing] = useState(false);
  const [form] = Form.useForm();
  const [requirementSearchParams, setRequirementSearchParams] = useState({
    page: 1,
    size: 20,
    iterationId: undefined as number | undefined, // 排除已关联到其他迭代的需求
  });

  const { data: requirementListData, isLoading: requirementListLoading } = useRequirementList(requirementSearchParams);

  // 获取已关联的需求ID列表
  const linkedRequirementIds = useMemo(() => {
    return data?.requirements?.map((req) => req.id) || [];
  }, [data?.requirements]);

  const handleGenerateWorkflow = async () => {
    if (!iterationId) return;
    try {
      await generateWorkflowMutation.mutateAsync(iterationId);
      message.success('工作任务流生成成功');
    } catch (error: any) {
      message.error(error.response?.data?.message || error.message || '生成工作任务流失败');
    }
  };

  const handleAddRequirements = async () => {
    if (!iterationId || selectedRequirementIds.length === 0) {
      message.warning('请至少选择一个需求');
      return;
    }

    try {
      // 逐个添加需求
      for (const requirementId of selectedRequirementIds) {
        await addRequirementMutation.mutateAsync({ iterationId, requirementId });
      }
      message.success(`成功添加 ${selectedRequirementIds.length} 个需求`);
      setIsAddRequirementModalOpen(false);
      setSelectedRequirementIds([]);
    } catch (error: any) {
      message.error(error.response?.data?.message || error.message || '添加需求失败');
    }
  };

  const handleRemoveRequirement = async (requirementId: number) => {
    if (!iterationId) return;
    try {
      await removeRequirementMutation.mutateAsync({ iterationId, requirementId });
      message.success('移除需求成功');
    } catch (error: any) {
      message.error(error.response?.data?.message || error.message || '移除需求失败');
    }
  };

  const handleEdit = () => {
    if (!data) return;
    form.setFieldsValue({
      iterationName: data.iterationName,
      startDate: data.startDate ? dayjs(data.startDate) : null,
      endDate: data.endDate ? dayjs(data.endDate) : null,
      week1ReleaseDate: data.week1ReleaseDate ? dayjs(data.week1ReleaseDate) : null,
      week2ReleaseDate: data.week2ReleaseDate ? dayjs(data.week2ReleaseDate) : null,
      ownerId: data.owner?.id,
      description: data.description,
      goals: data.goals,
    });
    setIsEditing(true);
  };

  const handleCancel = () => {
    setIsEditing(false);
    form.resetFields();
  };

  const handleSave = async () => {
    if (!iterationId) return;
    try {
      const values = await form.validateFields();
      await updateIterationMutation.mutateAsync({
        id: iterationId,
        data: {
          iterationName: values.iterationName,
          startDate: values.startDate ? values.startDate.format('YYYY-MM-DD') : undefined,
          endDate: values.endDate ? values.endDate.format('YYYY-MM-DD') : undefined,
          week1ReleaseDate: values.week1ReleaseDate ? values.week1ReleaseDate.format('YYYY-MM-DD') : undefined,
          week2ReleaseDate: values.week2ReleaseDate ? values.week2ReleaseDate.format('YYYY-MM-DD') : undefined,
          ownerId: values.ownerId,
          description: values.description,
          goals: values.goals,
        },
      });
      message.success('更新成功');
      setIsEditing(false);
    } catch (error: any) {
      message.error(error.response?.data?.message || error.message || '更新失败');
    }
  };

  const requirementColumns: ColumnsType<Requirement> = useMemo(
    () => [
      {
        title: '需求编号',
        dataIndex: 'reqNumber',
        key: 'reqNumber',
        width: 150,
      },
      {
        title: '标题',
        dataIndex: 'title',
        key: 'title',
        ellipsis: true,
      },
      {
        title: '状态',
        dataIndex: 'status',
        key: 'status',
        width: 120,
        render: (value: string) => (
          <Tag color="processing">{REQUIREMENT_STATUS_OPTIONS[value as keyof typeof REQUIREMENT_STATUS_OPTIONS]}</Tag>
        ),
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
    ],
    [],
  );

  if (isLoading) {
    return <Skeleton active paragraph={{ rows: 6 }} />;
  }

  if (!data) {
    return <Empty description="未找到迭代信息" />;
  }

  return (
    <Row gutter={[16, 16]}>
      <Col span={24}>
        <Card
          title={data.iterationName}
          extra={
            <Space>
              {!isEditing ? (
                <Button type="primary" icon={<EditOutlined />} onClick={handleEdit}>
                  编辑
                </Button>
              ) : (
                <Space>
                  <Button icon={<CloseOutlined />} onClick={handleCancel}>
                    取消
                  </Button>
                  <Button
                    type="primary"
                    icon={<SaveOutlined />}
                    onClick={handleSave}
                    loading={updateIterationMutation.isPending}
                  >
                    保存
                  </Button>
                </Space>
              )}
              <Button
                type="primary"
                icon={<ThunderboltOutlined />}
                onClick={handleGenerateWorkflow}
                loading={generateWorkflowMutation.isPending}
              >
                生成工作任务流
              </Button>
            </Space>
          }
        >
          {!isEditing ? (
            <Descriptions column={3} bordered size="middle">
              <Descriptions.Item label="迭代编号">{data.iterationNumber}</Descriptions.Item>
              <Descriptions.Item label="时间范围">
                {formatDate(data.startDate)} ~ {formatDate(data.endDate)}
              </Descriptions.Item>
              <Descriptions.Item label="状态">
                <Tag color={data.status === 'active' ? 'processing' : 'default'}>{data.status}</Tag>
              </Descriptions.Item>
              <Descriptions.Item label="Week1 发布">{formatDate(data.week1ReleaseDate)}</Descriptions.Item>
              <Descriptions.Item label="Week2 发布">{formatDate(data.week2ReleaseDate)}</Descriptions.Item>
              <Descriptions.Item label="负责人">{data.owner?.realName ?? '-'}</Descriptions.Item>
              <Descriptions.Item label="目标" span={3}>
                {data.goals ?? '未设置'}
              </Descriptions.Item>
              <Descriptions.Item label="描述" span={3}>
                {data.description ?? '未填写'}
              </Descriptions.Item>
            </Descriptions>
          ) : (
            <Form form={form} layout="vertical">
              <Row gutter={16}>
                <Col span={8}>
                  <Form.Item
                    name="iterationName"
                    label="迭代名称"
                    rules={[{ required: true, message: '请输入迭代名称' }]}
                  >
                    <Input placeholder="请输入迭代名称" />
                  </Form.Item>
                </Col>
                <Col span={8}>
                  <Form.Item
                    name="startDate"
                    label="开始日期"
                    rules={[{ required: true, message: '请选择开始日期' }]}
                  >
                    <DatePicker style={{ width: '100%' }} format="YYYY-MM-DD" />
                  </Form.Item>
                </Col>
                <Col span={8}>
                  <Form.Item
                    name="endDate"
                    label="结束日期"
                    rules={[{ required: true, message: '请选择结束日期' }]}
                  >
                    <DatePicker style={{ width: '100%' }} format="YYYY-MM-DD" />
                  </Form.Item>
                </Col>
                <Col span={8}>
                  <Form.Item name="week1ReleaseDate" label="Week1 发布日期">
                    <DatePicker style={{ width: '100%' }} format="YYYY-MM-DD" />
                  </Form.Item>
                </Col>
                <Col span={8}>
                  <Form.Item name="week2ReleaseDate" label="Week2 发布日期">
                    <DatePicker style={{ width: '100%' }} format="YYYY-MM-DD" />
                  </Form.Item>
                </Col>
                <Col span={8}>
                  <Form.Item name="ownerId" label="负责人">
                    <Select
                      placeholder="请选择负责人"
                      allowClear
                      showSearch
                      optionFilterProp="children"
                      filterOption={(input, option) => {
                        const label = option?.label;
                        if (typeof label === 'string') {
                          return label.toLowerCase().includes(input.toLowerCase());
                        }
                        return false;
                      }}
                    >
                      {userListData?.items?.map((user) => (
                        <Select.Option
                          key={user.id}
                          value={user.id}
                          label={user.realName || user.username}
                        >
                          {user.realName || user.username} ({user.username})
                        </Select.Option>
                      ))}
                    </Select>
                  </Form.Item>
                </Col>
                <Col span={24}>
                  <Form.Item name="goals" label="目标">
                    <Input.TextArea rows={3} placeholder="请输入迭代目标" />
                  </Form.Item>
                </Col>
                <Col span={24}>
                  <Form.Item name="description" label="描述">
                    <Input.TextArea rows={4} placeholder="请输入迭代描述" />
                  </Form.Item>
                </Col>
              </Row>
            </Form>
          )}
        </Card>
      </Col>

      <Col span={24}>
        <Row gutter={[16, 16]}>
          <Col span={8}>
            <Card bordered={false}>
              <Statistic title="需求总数" value={data.statistics?.totalRequirements ?? 0} />
            </Card>
          </Col>
          <Col span={8}>
            <Card bordered={false}>
              <Statistic title="已完成" value={data.statistics?.completedRequirements ?? 0} />
            </Card>
          </Col>
          <Col span={8}>
            <Card bordered={false}>
              <Statistic
                title="完成率"
                value={Math.round((data.statistics?.progress ?? 0) * 100)}
                suffix="%"
              />
            </Card>
          </Col>
        </Row>
      </Col>

      <Col span={24}>
        <Card
          title="关联需求列表"
          bordered={false}
          extra={
            <Button
              type="primary"
              icon={<PlusOutlined />}
              onClick={() => setIsAddRequirementModalOpen(true)}
            >
              添加需求
            </Button>
          }
        >
          <List
            dataSource={data.requirements ?? []}
            locale={{ emptyText: '暂无关联需求' }}
            renderItem={(item) => (
              <List.Item
                actions={[
                  <Button
                    key="remove"
                    type="link"
                    danger
                    icon={<DeleteOutlined />}
                    onClick={() => handleRemoveRequirement(item.id)}
                  >
                    移除
                  </Button>,
                ]}
              >
                <List.Item.Meta
                  title={
                    <Typography.Link href={`/requirements/${item.id}`}>{item.title}</Typography.Link>
                  }
                  description={`编号：${item.reqNumber} ｜ 创建时间：${formatDate(item.createdAt)}`}
                />
                <div>
                  <Tag color="processing">{REQUIREMENT_STATUS_OPTIONS[item.status]}</Tag>
                  <Tag color="blue">{REQUIREMENT_PRIORITY_OPTIONS[item.priority]}</Tag>
                </div>
              </List.Item>
            )}
          />
        </Card>
      </Col>

      {workflowDAG && (
        <Col span={24}>
          <WorkflowDAG
            data={workflowDAG}
            loading={dagLoading}
            onRefresh={() => {
              // 刷新DAG数据
              queryClient.invalidateQueries({ queryKey: ['iterations', iterationId, 'workflow-dag'] });
            }}
          />
        </Col>
      )}

      <Modal
        title="添加需求到迭代"
        open={isAddRequirementModalOpen}
        onOk={handleAddRequirements}
        onCancel={() => {
          setIsAddRequirementModalOpen(false);
          setSelectedRequirementIds([]);
        }}
        width={800}
        okText="添加"
        cancelText="取消"
        okButtonProps={{ loading: addRequirementMutation.isPending }}
      >
        <Table<Requirement>
          rowKey="id"
          loading={requirementListLoading}
          columns={requirementColumns}
          dataSource={
            requirementListData
              ? (requirementListData as any).items?.filter((req: Requirement) => !linkedRequirementIds.includes(req.id)) || []
              : []
          }
          rowSelection={{
            selectedRowKeys: selectedRequirementIds,
            onChange: (selectedRowKeys) => {
              setSelectedRequirementIds(selectedRowKeys as number[]);
            },
          }}
          pagination={{
            current: requirementSearchParams.page,
            pageSize: requirementSearchParams.size,
            total: requirementListData ? ((requirementListData as any).pagination?.total ?? 0) : 0,
            showSizeChanger: true,
            showQuickJumper: true,
            showTotal: (total) => `共 ${total} 条`,
            pageSizeOptions: ['10', '20', '50', '100'],
            onChange: (page, size) =>
              setRequirementSearchParams((prev) => ({ ...prev, page, size })),
          }}
        />
      </Modal>
    </Row>
  );
};

export default IterationDetailPage;

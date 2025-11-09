import { useState } from 'react';
import { useParams } from 'react-router-dom';
import {
  Card,
  Descriptions,
  Tag,
  Typography,
  Row,
  Col,
  Skeleton,
  Empty,
  Space,
  Button,
  Form,
  Input,
  Select,
  InputNumber,
  App,
} from 'antd';
import { EditOutlined, SaveOutlined, CloseOutlined } from '@ant-design/icons';

import { useRequirementDetail, useUpdateRequirement } from '@/hooks/useRequirements';
import { useUserList } from '@/hooks/useUsers';
import { useIterationList } from '@/hooks/useIterations';
import {
  REQUIREMENT_PRIORITY_OPTIONS,
  REQUIREMENT_STATUS_OPTIONS,
  REQUIREMENT_TYPE_OPTIONS,
  WORKFLOW_TYPE_OPTIONS,
} from '@/utils/constants';
import { formatDate } from '@/utils/format';

const RequirementDetailPage = () => {
  const { id } = useParams();
  const requirementId = id ? Number(id) : undefined;
  const { data, isLoading } = useRequirementDetail(requirementId);
  const updateRequirementMutation = useUpdateRequirement();
  const { data: userListData } = useUserList({ page: 1, size: 100 });
  const { data: iterationListData } = useIterationList({ page: 1, size: 100 });
  const [isEditing, setIsEditing] = useState(false);
  const [form] = Form.useForm();
  const { message } = App.useApp();

  if (isLoading) {
    return <Skeleton active paragraph={{ rows: 8 }} />;
  }

  if (!data) {
    return <Empty description="未找到需求信息" />;
  }

  // 初始化表单数据
  const handleEdit = () => {
    form.setFieldsValue({
      title: data.title,
      description: data.description,
      type: data.type,
      priority: data.priority,
      workflowType: data.workflowType,
      iterationId: data.iterationId,
      productManagerId: data.productManager?.id,
      devLeaderId: data.devLeader?.id,
      testerId: data.tester?.id,
      architectId: data.architect?.id,
      estimatedWorkload: data.estimatedWorkload,
      prdUrl: data.prdUrl,
      acceptanceCriteria: data.acceptanceCriteria,
      businessValue: data.businessValue,
      technicalComplexity: data.technicalComplexity,
    });
    setIsEditing(true);
  };

  const handleCancel = () => {
    setIsEditing(false);
    form.resetFields();
  };

  const handleSave = async () => {
    try {
      const values = await form.validateFields();
      await updateRequirementMutation.mutateAsync({
        id: requirementId!,
        data: values,
      });
      message.success('更新成功');
      setIsEditing(false);
    } catch (error) {
      message.error('更新失败');
    }
  };

  return (
    <Row gutter={[16, 16]}>
      <Col span={24}>
        <Card
          title={data.title}
          extra={
            !isEditing ? (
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
                  loading={updateRequirementMutation.isPending}
                >
                  保存
                </Button>
              </Space>
            )
          }
        >
          {!isEditing ? (
            <>
              <Space size="middle" style={{ marginBottom: 24 }}>
                <Tag color="blue">{REQUIREMENT_TYPE_OPTIONS[data.type]}</Tag>
                <Tag
                  color={
                    data.priority === 'P0' ? 'red' : data.priority === 'P1' ? 'orange' : 'gold'
                  }
                >
                  {REQUIREMENT_PRIORITY_OPTIONS[data.priority]}
                </Tag>
                <Tag>{REQUIREMENT_STATUS_OPTIONS[data.status]}</Tag>
                {data.workflowType && (
                  <Tag>{WORKFLOW_TYPE_OPTIONS[data.workflowType]}</Tag>
                )}
              </Space>
              <Descriptions column={3} bordered size="middle">
                <Descriptions.Item label="需求编号">{data.reqNumber}</Descriptions.Item>
                <Descriptions.Item label="所属迭代">
                  {data.iterationName ?? '未分配'}
                </Descriptions.Item>
                <Descriptions.Item label="创建时间">{formatDate(data.createdAt)}</Descriptions.Item>
                <Descriptions.Item label="产品经理">
                  {data.productManager?.realName ?? '-'}
                </Descriptions.Item>
                <Descriptions.Item label="开发负责人">
                  {data.devLeader?.realName ?? '-'}
                </Descriptions.Item>
                <Descriptions.Item label="测试负责人">{data.tester?.realName ?? '-'}</Descriptions.Item>
                <Descriptions.Item label="架构师">{data.architect?.realName ?? '-'}</Descriptions.Item>
                <Descriptions.Item label="预估工作量">
                  {data.estimatedWorkload ?? '-'} 人天
                </Descriptions.Item>
                <Descriptions.Item label="实际工作量">
                  {data.actualWorkload ?? '-'} 人天
                </Descriptions.Item>
                <Descriptions.Item label="PRD 链接" span={3}>
                  {data.prdUrl ? (
                    <Typography.Link href={data.prdUrl} target="_blank" rel="noreferrer">
                      查看文档
                    </Typography.Link>
                  ) : (
                    '未提供'
                  )}
                </Descriptions.Item>
                <Descriptions.Item label="业务价值" span={3}>
                  {data.businessValue ?? '-'}
                </Descriptions.Item>
                <Descriptions.Item label="技术复杂度" span={3}>
                  {data.technicalComplexity ?? '-'}
                </Descriptions.Item>
                <Descriptions.Item label="需求描述" span={3}>
                  {data.description ?? '未填写'}
                </Descriptions.Item>
                <Descriptions.Item label="验收标准" span={3}>
                  <Typography.Paragraph>{data.acceptanceCriteria ?? '未填写'}</Typography.Paragraph>
                </Descriptions.Item>
              </Descriptions>
            </>
          ) : (
            <Form form={form} layout="vertical">
              <Row gutter={16}>
                <Col span={8}>
                  <Form.Item
                    name="title"
                    label="标题"
                    rules={[{ required: true, message: '请输入标题' }]}
                  >
                    <Input placeholder="请输入标题" />
                  </Form.Item>
                </Col>
                <Col span={8}>
                  <Form.Item name="type" label="类型">
                    <Select placeholder="请选择类型">
                      {Object.entries(REQUIREMENT_TYPE_OPTIONS).map(([key, value]) => (
                        <Select.Option key={key} value={key}>
                          {value}
                        </Select.Option>
                      ))}
                    </Select>
                  </Form.Item>
                </Col>
                <Col span={8}>
                  <Form.Item name="priority" label="优先级">
                    <Select placeholder="请选择优先级">
                      {Object.entries(REQUIREMENT_PRIORITY_OPTIONS).map(([key, value]) => (
                        <Select.Option key={key} value={key}>
                          {value}
                        </Select.Option>
                      ))}
                    </Select>
                  </Form.Item>
                </Col>
                <Col span={8}>
                  <Form.Item name="workflowType" label="流程类型">
                    <Select placeholder="请选择流程类型">
                      {Object.entries(WORKFLOW_TYPE_OPTIONS).map(([key, value]) => (
                        <Select.Option key={key} value={key}>
                          {value}
                        </Select.Option>
                      ))}
                    </Select>
                  </Form.Item>
                </Col>
                <Col span={8}>
                  <Form.Item name="iterationId" label="所属迭代">
                    <Select placeholder="请选择迭代" allowClear showSearch>
                      {iterationListData?.items?.map((iteration) => (
                        <Select.Option key={iteration.id} value={iteration.id}>
                          {iteration.iterationName} ({iteration.iterationNumber})
                        </Select.Option>
                      ))}
                    </Select>
                  </Form.Item>
                </Col>
                <Col span={8}>
                  <Form.Item name="estimatedWorkload" label="预估工作量（人天）">
                    <InputNumber min={0} placeholder="请输入预估工作量" style={{ width: '100%' }} />
                  </Form.Item>
                </Col>
                <Col span={8}>
                  <Form.Item name="productManagerId" label="产品经理">
                    <Select
                      placeholder="请选择产品经理"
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
                <Col span={8}>
                  <Form.Item name="devLeaderId" label="开发负责人">
                    <Select
                      placeholder="请选择开发负责人"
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
                <Col span={8}>
                  <Form.Item name="testerId" label="测试负责人">
                    <Select
                      placeholder="请选择测试负责人"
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
                <Col span={8}>
                  <Form.Item name="architectId" label="架构师">
                    <Select
                      placeholder="请选择架构师"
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
                  <Form.Item name="description" label="需求描述">
                    <Input.TextArea rows={4} placeholder="请输入需求描述" />
                  </Form.Item>
                </Col>
                <Col span={24}>
                  <Form.Item name="acceptanceCriteria" label="验收标准">
                    <Input.TextArea rows={4} placeholder="请输入验收标准" />
                  </Form.Item>
                </Col>
                <Col span={12}>
                  <Form.Item name="prdUrl" label="PRD 链接">
                    <Input placeholder="请输入PRD链接" />
                  </Form.Item>
                </Col>
                <Col span={6}>
                  <Form.Item name="businessValue" label="业务价值">
                    <Select placeholder="请选择业务价值">
                      <Select.Option value="high">高</Select.Option>
                      <Select.Option value="medium">中</Select.Option>
                      <Select.Option value="low">低</Select.Option>
                    </Select>
                  </Form.Item>
                </Col>
                <Col span={6}>
                  <Form.Item name="technicalComplexity" label="技术复杂度">
                    <Select placeholder="请选择技术复杂度">
                      <Select.Option value="high">高</Select.Option>
                      <Select.Option value="medium">中</Select.Option>
                      <Select.Option value="low">低</Select.Option>
                    </Select>
                  </Form.Item>
                </Col>
              </Row>
            </Form>
          )}
        </Card>
      </Col>
    </Row>
  );
};

export default RequirementDetailPage;

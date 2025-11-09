import { useParams } from 'react-router-dom';
import { Card, Descriptions, Tag, Typography, Row, Col, Skeleton, Empty, Space } from 'antd';

import { useRequirementDetail } from '@/hooks/useRequirements';
import { REQUIREMENT_PRIORITY_OPTIONS, REQUIREMENT_STATUS_OPTIONS, REQUIREMENT_TYPE_OPTIONS } from '@/utils/constants';
import { formatDate } from '@/utils/format';

const RequirementDetailPage = () => {
  const { id } = useParams();
  const requirementId = id ? Number(id) : undefined;
  const { data, isLoading } = useRequirementDetail(requirementId);

  if (isLoading) {
    return <Skeleton active paragraph={{ rows: 8 }} />;
  }

  if (!data) {
    return <Empty description="未找到需求信息" />;
  }

  return (
    <Row gutter={[16, 16]}>
      <Col span={24}>
        <Card title={data.title}>
          <Space size="middle">
            <Tag color="blue">{REQUIREMENT_TYPE_OPTIONS[data.type]}</Tag>
            <Tag color={data.priority === 'P0' ? 'red' : data.priority === 'P1' ? 'orange' : 'gold'}>
              {REQUIREMENT_PRIORITY_OPTIONS[data.priority]}
            </Tag>
            <Tag>{REQUIREMENT_STATUS_OPTIONS[data.status]}</Tag>
          </Space>
          <Descriptions column={3} bordered size="middle" style={{ marginTop: 24 }}>
            <Descriptions.Item label="需求编号">{data.reqNumber}</Descriptions.Item>
            <Descriptions.Item label="所属迭代">{data.iterationName ?? '未分配'}</Descriptions.Item>
            <Descriptions.Item label="创建时间">{formatDate(data.createdAt)}</Descriptions.Item>
            <Descriptions.Item label="产品经理">{data.productManager?.realName ?? '-'}</Descriptions.Item>
            <Descriptions.Item label="开发负责人">{data.devLeader?.realName ?? '-'}</Descriptions.Item>
            <Descriptions.Item label="测试负责人">{data.tester?.realName ?? '-'}</Descriptions.Item>
            <Descriptions.Item label="预估工作量">{data.estimatedWorkload ?? '-'} 人天</Descriptions.Item>
            <Descriptions.Item label="实际工作量">{data.actualWorkload ?? '-'} 人天</Descriptions.Item>
            <Descriptions.Item label="PRD 链接">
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
        </Card>
      </Col>
    </Row>
  );
};

export default RequirementDetailPage;

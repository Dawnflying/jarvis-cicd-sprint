import { useParams } from 'react-router-dom';
import { Card, Descriptions, Statistic, Row, Col, List, Tag, Skeleton, Empty } from 'antd';

import { useIterationDetail } from '@/hooks/useIterations';
import { formatDate } from '@/utils/format';
import { REQUIREMENT_PRIORITY_OPTIONS, REQUIREMENT_STATUS_OPTIONS } from '@/utils/constants';

const IterationDetailPage = () => {
  const { id } = useParams();
  const iterationId = id ? Number(id) : undefined;
  const { data, isLoading } = useIterationDetail(iterationId);

  if (isLoading) {
    return <Skeleton active paragraph={{ rows: 6 }} />;
  }

  if (!data) {
    return <Empty description="未找到迭代信息" />;
  }

  return (
    <Row gutter={[16, 16]}>
      <Col span={24}>
        <Card title={data.iterationName}>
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
        <Card title="关联需求列表" bordered={false}>
          <List
            dataSource={data.requirements ?? []}
            locale={{ emptyText: '暂无关联需求' }}
            renderItem={(item) => (
              <List.Item>
                <List.Item.Meta
                  title={item.title}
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
    </Row>
  );
};

export default IterationDetailPage;

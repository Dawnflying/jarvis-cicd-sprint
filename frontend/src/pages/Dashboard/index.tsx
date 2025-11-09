import { Card, Col, Row, Statistic, List, Tag, Typography, Skeleton } from 'antd';
import { useMemo } from 'react';

import { useIterationList } from '@/hooks/useIterations';
import { useRequirementList } from '@/hooks/useRequirements';
import { formatDate } from '@/utils/format';
import { REQUIREMENT_PRIORITY_OPTIONS, REQUIREMENT_STATUS_OPTIONS } from '@/utils/constants';

const DashboardPage = () => {
  const { data: activeIterations, isLoading: loadingIterations } = useIterationList({
    status: 'active',
    page: 1,
    size: 10,
  });

  const { data: myRequirements, isLoading: loadingRequirements } = useRequirementList({
    page: 1,
    size: 10,
  });

  const summary = useMemo(() => {
    const totalIterations = activeIterations?.items?.length ?? 0;
    const totalRequirements = myRequirements?.items?.length ?? 0;
    const completedRequirements = myRequirements?.items?.filter((item) => item.status === 'released')?.length ?? 0;
    return {
      totalIterations,
      totalRequirements,
      completedRequirements,
    };
  }, [activeIterations, myRequirements]);

  return (
    <Row gutter={[16, 16]}>
      <Col span={8}>
        <Card
          bordered={false}
          style={{
            borderRadius: '12px',
            boxShadow: '0 2px 8px rgba(0, 0, 0, 0.06)',
            transition: 'all 0.3s ease',
          }}
          onMouseEnter={(e) => {
            e.currentTarget.style.boxShadow = '0 4px 16px rgba(102, 126, 234, 0.2)';
            e.currentTarget.style.transform = 'translateY(-4px)';
          }}
          onMouseLeave={(e) => {
            e.currentTarget.style.boxShadow = '0 2px 8px rgba(0, 0, 0, 0.06)';
            e.currentTarget.style.transform = 'translateY(0)';
          }}
        >
          <Statistic
            title="进行中迭代"
            value={summary.totalIterations}
            prefix="📊"
            valueStyle={{ color: '#667eea', fontSize: '28px', fontWeight: 600 }}
          />
        </Card>
      </Col>
      <Col span={8}>
        <Card
          bordered={false}
          style={{
            borderRadius: '12px',
            boxShadow: '0 2px 8px rgba(0, 0, 0, 0.06)',
            transition: 'all 0.3s ease',
          }}
          onMouseEnter={(e) => {
            e.currentTarget.style.boxShadow = '0 4px 16px rgba(102, 126, 234, 0.2)';
            e.currentTarget.style.transform = 'translateY(-4px)';
          }}
          onMouseLeave={(e) => {
            e.currentTarget.style.boxShadow = '0 2px 8px rgba(0, 0, 0, 0.06)';
            e.currentTarget.style.transform = 'translateY(0)';
          }}
        >
          <Statistic
            title="关联需求"
            value={summary.totalRequirements}
            prefix="📝"
            valueStyle={{ color: '#764ba2', fontSize: '28px', fontWeight: 600 }}
          />
        </Card>
      </Col>
      <Col span={8}>
        <Card
          bordered={false}
          style={{
            borderRadius: '12px',
            boxShadow: '0 2px 8px rgba(0, 0, 0, 0.06)',
            transition: 'all 0.3s ease',
          }}
          onMouseEnter={(e) => {
            e.currentTarget.style.boxShadow = '0 4px 16px rgba(102, 126, 234, 0.2)';
            e.currentTarget.style.transform = 'translateY(-4px)';
          }}
          onMouseLeave={(e) => {
            e.currentTarget.style.boxShadow = '0 2px 8px rgba(0, 0, 0, 0.06)';
            e.currentTarget.style.transform = 'translateY(0)';
          }}
        >
          <Statistic
            title="已发布需求"
            value={summary.completedRequirements}
            prefix="✨"
            valueStyle={{ color: '#f5576c', fontSize: '28px', fontWeight: 600 }}
          />
        </Card>
      </Col>

      <Col span={12}>
        <Card title="进行中迭代" bordered={false}>
          {loadingIterations ? (
            <Skeleton active />
          ) : (
            <List
              dataSource={activeIterations?.items ?? []}
              locale={{ emptyText: '暂无迭代' }}
              renderItem={(item) => (
                <List.Item>
                  <List.Item.Meta
                    title={item.iterationName}
                    description={`周期：${formatDate(item.startDate)} ~ ${formatDate(item.endDate)}`}
                  />
                  <Typography.Text type="secondary">负责人：{item.owner?.realName ?? '-'}</Typography.Text>
                </List.Item>
              )}
            />
          )}
        </Card>
      </Col>

      <Col span={12}>
        <Card title="我的需求" bordered={false}>
          {loadingRequirements ? (
            <Skeleton active />
          ) : (
            <List
              dataSource={myRequirements?.items ?? []}
              locale={{ emptyText: '暂无需求' }}
              renderItem={(item) => (
                <List.Item>
                  <List.Item.Meta
                    title={item.title}
                    description={`迭代：${item.iterationName ?? '未分配'} ｜ 创建：${formatDate(item.createdAt)}`}
                  />
                  <div style={{ textAlign: 'right' }}>
                    <Tag color="processing">{REQUIREMENT_STATUS_OPTIONS[item.status]}</Tag>
                    <Tag color="blue">{REQUIREMENT_PRIORITY_OPTIONS[item.priority]}</Tag>
                  </div>
                </List.Item>
              )}
            />
          )}
        </Card>
      </Col>
    </Row>
  );
};

export default DashboardPage;

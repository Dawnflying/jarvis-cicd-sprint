import { Card, Col, Row, Statistic, List, Tag, Typography, Skeleton, Progress, Space, Button } from 'antd';
import { useMemo } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  CheckCircleOutlined,
  ClockCircleOutlined,
  RocketOutlined,
  FireOutlined,
  TeamOutlined,
  BarChartOutlined,
} from '@ant-design/icons';

import { useIterationList } from '@/hooks/useIterations';
import { useRequirementList } from '@/hooks/useRequirements';
import { formatDate } from '@/utils/format';
import { REQUIREMENT_PRIORITY_OPTIONS, REQUIREMENT_STATUS_OPTIONS } from '@/utils/constants';

const DashboardPage = () => {
  const navigate = useNavigate();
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
    const completedRequirements =
      myRequirements?.items?.filter((item) => item.status === 'released')?.length ?? 0;
    const inProgressRequirements =
      myRequirements?.items?.filter((item) =>
        ['developing', 'testing', 'code_review'].includes(item.status)
      )?.length ?? 0;
    const pendingRequirements =
      myRequirements?.items?.filter((item) => ['draft', 'pending_review', 'approved'].includes(item.status))
        ?.length ?? 0;

    const completionRate =
      totalRequirements > 0 ? Math.round((completedRequirements / totalRequirements) * 100) : 0;

    return {
      totalIterations,
      totalRequirements,
      completedRequirements,
      inProgressRequirements,
      pendingRequirements,
      completionRate,
    };
  }, [activeIterations, myRequirements]);

  const urgentRequirements = useMemo(() => {
    return myRequirements?.items?.filter((item) => item.priority === 'P0' || item.priority === 'P1') ?? [];
  }, [myRequirements]);

  return (
    <div style={{ padding: '0 16px' }}>
      {/* 顶部统计卡片 */}
      <Row gutter={[16, 16]} style={{ marginBottom: 16 }}>
        <Col xs={24} sm={12} lg={6}>
          <Card bordered={false} hoverable>
            <Statistic
              title="进行中迭代"
              value={summary.totalIterations}
              prefix={<RocketOutlined style={{ color: '#1890ff' }} />}
              valueStyle={{ color: '#1890ff' }}
            />
          </Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card bordered={false} hoverable>
            <Statistic
              title="关联需求"
              value={summary.totalRequirements}
              prefix={<TeamOutlined style={{ color: '#52c41a' }} />}
              valueStyle={{ color: '#52c41a' }}
            />
          </Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card bordered={false} hoverable>
            <Statistic
              title="已发布需求"
              value={summary.completedRequirements}
              prefix={<CheckCircleOutlined style={{ color: '#52c41a' }} />}
              valueStyle={{ color: '#52c41a' }}
            />
          </Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card bordered={false} hoverable>
            <Statistic
              title="进行中需求"
              value={summary.inProgressRequirements}
              prefix={<ClockCircleOutlined style={{ color: '#faad14' }} />}
              valueStyle={{ color: '#faad14' }}
            />
          </Card>
        </Col>
      </Row>

      {/* 完成进度 */}
      <Row gutter={[16, 16]} style={{ marginBottom: 16 }}>
        <Col span={24}>
          <Card bordered={false} title="需求完成进度">
            <Row gutter={16}>
              <Col xs={24} md={16}>
                <Progress
                  percent={summary.completionRate}
                  strokeColor={{
                    '0%': '#108ee9',
                    '100%': '#87d068',
                  }}
                  style={{ marginBottom: 8 }}
                />
                <Space size="large">
                  <span>
                    <Tag color="success">已完成：{summary.completedRequirements}</Tag>
                  </span>
                  <span>
                    <Tag color="processing">进行中：{summary.inProgressRequirements}</Tag>
                  </span>
                  <span>
                    <Tag color="default">待处理：{summary.pendingRequirements}</Tag>
                  </span>
                </Space>
              </Col>
              <Col xs={24} md={8} style={{ textAlign: 'right' }}>
                <Button
                  type="primary"
                  icon={<BarChartOutlined />}
                  onClick={() => navigate('/statistics')}
                >
                  查看详细统计
                </Button>
              </Col>
            </Row>
          </Card>
        </Col>
      </Row>

      <Row gutter={[16, 16]}>
        {/* 进行中迭代 */}
        <Col xs={24} lg={12}>
          <Card
            title={
              <Space>
                <RocketOutlined />
                进行中迭代
              </Space>
            }
            bordered={false}
            extra={
              <Button type="link" onClick={() => navigate('/iterations')}>
                查看全部
              </Button>
            }
          >
            {loadingIterations ? (
              <Skeleton active />
            ) : (
              <List
                dataSource={activeIterations?.items ?? []}
                locale={{ emptyText: '暂无进行中的迭代' }}
                renderItem={(item) => (
                  <List.Item
                    style={{ cursor: 'pointer' }}
                    onClick={() => navigate(`/iterations/${item.id}`)}
                  >
                    <List.Item.Meta
                      title={
                        <Space>
                          <Typography.Text strong>{item.iterationName}</Typography.Text>
                          <Tag color="blue">{item.status === 'active' ? '进行中' : item.status}</Tag>
                        </Space>
                      }
                      description={
                        <Space direction="vertical" size={4}>
                          <span>周期：{formatDate(item.startDate)} ~ {formatDate(item.endDate)}</span>
                          <span>负责人：{item.owner?.realName ?? '-'}</span>
                        </Space>
                      }
                    />
                  </List.Item>
                )}
              />
            )}
          </Card>
        </Col>

        {/* 紧急需求 */}
        <Col xs={24} lg={12}>
          <Card
            title={
              <Space>
                <FireOutlined style={{ color: '#ff4d4f' }} />
                <span>紧急需求（P0/P1）</span>
              </Space>
            }
            bordered={false}
            extra={
              <Button type="link" onClick={() => navigate('/requirements')}>
                查看全部
              </Button>
            }
          >
            {loadingRequirements ? (
              <Skeleton active />
            ) : (
              <List
                dataSource={urgentRequirements.slice(0, 5)}
                locale={{ emptyText: '暂无紧急需求' }}
                renderItem={(item) => (
                  <List.Item
                    style={{ cursor: 'pointer' }}
                    onClick={() => navigate(`/requirements/${item.id}`)}
                  >
                    <List.Item.Meta
                      title={
                        <Space>
                          <Typography.Text>{item.title}</Typography.Text>
                        </Space>
                      }
                      description={`迭代：${item.iterationName ?? '未分配'} ｜ 创建：${formatDate(item.createdAt)}`}
                    />
                    <div style={{ textAlign: 'right' }}>
                      <Space direction="vertical" size={4}>
                        <Tag color="processing">{REQUIREMENT_STATUS_OPTIONS[item.status]}</Tag>
                        <Tag color={item.priority === 'P0' ? 'red' : 'orange'}>
                          {REQUIREMENT_PRIORITY_OPTIONS[item.priority]}
                        </Tag>
                      </Space>
                    </div>
                  </List.Item>
                )}
              />
            )}
          </Card>
        </Col>

        {/* 我的需求 */}
        <Col span={24}>
          <Card
            title={
              <Space>
                <TeamOutlined />
                我的需求
              </Space>
            }
            bordered={false}
            extra={
              <Button type="link" onClick={() => navigate('/requirements')}>
                查看全部
              </Button>
            }
          >
            {loadingRequirements ? (
              <Skeleton active />
            ) : (
              <List
                dataSource={myRequirements?.items ?? []}
                locale={{ emptyText: '暂无需求' }}
                renderItem={(item) => (
                  <List.Item
                    style={{ cursor: 'pointer' }}
                    onClick={() => navigate(`/requirements/${item.id}`)}
                  >
                    <List.Item.Meta
                      title={
                        <Space>
                          <Typography.Text>{item.title}</Typography.Text>
                          <Typography.Text type="secondary" style={{ fontSize: 12 }}>
                            {item.reqNumber}
                          </Typography.Text>
                        </Space>
                      }
                      description={`迭代：${item.iterationName ?? '未分配'} ｜ 创建：${formatDate(item.createdAt)}`}
                    />
                    <div style={{ textAlign: 'right' }}>
                      <Space>
                        <Tag color="processing">{REQUIREMENT_STATUS_OPTIONS[item.status]}</Tag>
                        <Tag color={item.priority === 'P0' ? 'red' : item.priority === 'P1' ? 'orange' : 'default'}>
                          {REQUIREMENT_PRIORITY_OPTIONS[item.priority]}
                        </Tag>
                      </Space>
                    </div>
                  </List.Item>
                )}
              />
            )}
          </Card>
        </Col>
      </Row>
    </div>
  );
};

export default DashboardPage;

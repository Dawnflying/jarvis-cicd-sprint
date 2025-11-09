import { Card, Row, Col, Statistic } from 'antd';

const StatisticsPage = () => (
  <Row gutter={[16, 16]}>
    <Col span={8}>
      <Card>
        <Statistic title="迭代完成率" value={82} suffix="%" />
      </Card>
    </Col>
    <Col span={8}>
      <Card>
        <Statistic title="发布成功率" value={96} suffix="%" />
      </Card>
    </Col>
    <Col span={8}>
      <Card>
        <Statistic title="缺陷关闭率" value={88} suffix="%" />
      </Card>
    </Col>
  </Row>
);

export default StatisticsPage;

import { useState } from 'react';
import { Card, Row, Col, Statistic, Select, Spin, Empty, Table } from 'antd';
import type { ColumnsType } from 'antd/es/table';
import ReactECharts from 'echarts-for-react';
import { useTaskStatistics, useAssigneeWorkloadStatistics, useRequirementGanttData } from '@/hooks/useStatistics';
import { useIterationList } from '@/hooks/useIterations';
import { TASK_STATUS_OPTIONS, TASK_TYPE_OPTIONS } from '@/utils/constants';
import { REQUIREMENT_STATUS_OPTIONS, REQUIREMENT_PRIORITY_OPTIONS } from '@/utils/constants';
import dayjs from 'dayjs';
import type { AssigneeWorkload } from '@/api/statistics';

const StatisticsPage = () => {
  const [selectedIterationId, setSelectedIterationId] = useState<number | undefined>(undefined);
  
  const { data: iterations } = useIterationList({ page: 1, size: 100 });
  const { data: taskStatistics, isLoading: taskStatsLoading } = useTaskStatistics({ iterationId: selectedIterationId });
  const { data: workloadStatistics, isLoading: workloadLoading } = useAssigneeWorkloadStatistics({ iterationId: selectedIterationId });
  const { data: ganttData, isLoading: ganttLoading } = useRequirementGanttData({ iterationId: selectedIterationId });

  // 任务状态饼图数据
  const taskStatusPieData = taskStatistics
    ? [
        { type: TASK_STATUS_OPTIONS.pending || '待分配', value: taskStatistics.pending },
        { type: TASK_STATUS_OPTIONS.assigned || '已分配', value: taskStatistics.assigned },
        { type: TASK_STATUS_OPTIONS.in_progress || '进行中', value: taskStatistics.inProgress },
        { type: TASK_STATUS_OPTIONS.blocked || '阻塞中', value: taskStatistics.blocked },
        { type: TASK_STATUS_OPTIONS.completed || '已完成', value: taskStatistics.completed },
        { type: TASK_STATUS_OPTIONS.cancelled || '已取消', value: taskStatistics.cancelled },
      ].filter(item => item.value > 0)
    : [];

  // 任务类型柱状图数据
  const taskTypeColumnData = taskStatistics?.typeStatistics.map(item => ({
    type: TASK_TYPE_OPTIONS[item.type as keyof typeof TASK_TYPE_OPTIONS] || item.type,
    count: item.count,
  })) || [];

  // 执行人负载柱状图数据
  const workloadColumnData = workloadStatistics?.workloads.map(item => ({
    name: item.assigneeName,
    total: item.totalTasks,
    pending: item.pendingTasks,
    assigned: item.assignedTasks,
    inProgress: item.inProgressTasks,
    completed: item.completedTasks,
    hours: item.totalEstimatedHours,
  })) || [];

  // 需求甘特图配置
  const ganttOption = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow',
      },
      formatter: (params: any) => {
        if (Array.isArray(params)) {
          const param = params[0];
          const item = ganttData?.items[param.dataIndex];
          if (item && param.value > 0) {
            const start = item.startDate ? dayjs(item.startDate).format('YYYY-MM-DD') : '';
            const end = item.endDate ? dayjs(item.endDate).format('YYYY-MM-DD') : '';
            return `${item.reqNumber}: ${item.title}<br/>${start} ~ ${end}<br/>${param.value}天`;
          }
        }
        return '';
      },
    },
    grid: {
      left: '15%',
      right: '4%',
      bottom: '10%',
      top: '10%',
      containLabel: false,
    },
    xAxis: {
      type: 'value',
      name: '天数',
      min: 0,
    },
    yAxis: {
      type: 'category',
      data: ganttData?.items.map(item => `${item.reqNumber}: ${item.title}`) || [],
      axisLabel: {
        formatter: (value: string) => {
          if (value.length > 30) {
            return value.substring(0, 30) + '...';
          }
          return value;
        },
      },
    },
    series: [
      {
        name: '需求周期',
        type: 'bar',
        data: ganttData?.items.map((item) => {
          if (!item.startDate || !item.endDate) return 0;
          const start = dayjs(item.startDate);
          const end = dayjs(item.endDate);
          const days = Math.max(1, end.diff(start, 'day'));
          return days;
        }) || [],
        itemStyle: (params: any) => {
          const item = ganttData?.items[params.dataIndex];
          if (!item) return { color: '#d9d9d9' };
          return {
            color: item.status === 'released' ? '#52c41a' : 
                   item.status === 'developing' ? '#1890ff' :
                   item.status === 'testing' ? '#faad14' : 
                   item.status === 'designing' ? '#722ed1' : '#d9d9d9',
          };
        },
        label: {
          show: true,
          position: 'right',
          formatter: (params: any) => {
            const item = ganttData?.items[params.dataIndex];
            if (item && params.value > 0) {
              return `${params.value}天`;
            }
            return '';
          },
        },
      },
    ],
  };

  return (
    <div style={{ padding: '16px' }}>
      <Card style={{ marginBottom: 16 }}>
        <Row gutter={16} align="middle">
          <Col span={6}>
            <Select
              placeholder="选择迭代（可选）"
              style={{ width: '100%' }}
              allowClear
              showSearch
              optionFilterProp="children"
              value={selectedIterationId}
              onChange={(value) => setSelectedIterationId(value)}
            >
              {iterations?.items?.map((iteration) => (
                <Select.Option key={iteration.id} value={iteration.id}>
                  {iteration.iterationName} ({iteration.iterationNumber})
                </Select.Option>
              ))}
            </Select>
          </Col>
          <Col span={18}>
            <div style={{ textAlign: 'right', color: '#999' }}>
              {selectedIterationId ? '当前筛选：已选择迭代' : '当前筛选：全部数据'}
            </div>
          </Col>
        </Row>
      </Card>

      {/* 任务统计 */}
      <Card title="任务统计" style={{ marginBottom: 16 }}>
        {taskStatsLoading ? (
          <div style={{ textAlign: 'center', padding: '40px' }}>
            <Spin size="large" />
          </div>
        ) : taskStatistics ? (
  <Row gutter={[16, 16]}>
            <Col xs={24} sm={12} lg={6}>
              <Card>
                <Statistic title="总任务数" value={taskStatistics.total} />
              </Card>
            </Col>
            <Col xs={24} sm={12} lg={6}>
              <Card>
                <Statistic title="待分配" value={taskStatistics.pending} valueStyle={{ color: '#d9d9d9' }} />
              </Card>
            </Col>
            <Col xs={24} sm={12} lg={6}>
              <Card>
                <Statistic title="已分配" value={taskStatistics.assigned} valueStyle={{ color: '#1890ff' }} />
              </Card>
            </Col>
            <Col xs={24} sm={12} lg={6}>
              <Card>
                <Statistic title="进行中" value={taskStatistics.inProgress} valueStyle={{ color: '#52c41a' }} />
              </Card>
            </Col>
            <Col xs={24} sm={12} lg={6}>
              <Card>
                <Statistic title="阻塞中" value={taskStatistics.blocked} valueStyle={{ color: '#ff4d4f' }} />
              </Card>
            </Col>
            <Col xs={24} sm={12} lg={6}>
      <Card>
                <Statistic title="已完成" value={taskStatistics.completed} valueStyle={{ color: '#52c41a' }} />
      </Card>
    </Col>
            <Col xs={24} sm={12} lg={6}>
      <Card>
                <Statistic title="已取消" value={taskStatistics.cancelled} valueStyle={{ color: '#d9d9d9' }} />
      </Card>
    </Col>
            <Col xs={24} sm={12} lg={6}>
      <Card>
                <Statistic
                  title="完成率"
                  value={taskStatistics.total > 0 ? Math.round((taskStatistics.completed / taskStatistics.total) * 100) : 0}
                  suffix="%"
                  valueStyle={{ color: '#52c41a' }}
                />
              </Card>
            </Col>
            <Col span={12}>
              <Card title="任务状态分布" style={{ height: 400 }}>
                {taskStatusPieData.length > 0 ? (
                  <ReactECharts
                    option={{
                      tooltip: {
                        trigger: 'item',
                        formatter: '{a} <br/>{b}: {c} ({d}%)',
                      },
                      legend: {
                        orient: 'vertical',
                        left: 'left',
                      },
                      series: [
                        {
                          name: '任务状态',
                          type: 'pie',
                          radius: ['40%', '70%'],
                          avoidLabelOverlap: false,
                          itemStyle: {
                            borderRadius: 10,
                            borderColor: '#fff',
                            borderWidth: 2,
                          },
                          label: {
                            show: true,
                            formatter: '{b}: {c}\n({d}%)',
                          },
                          emphasis: {
                            label: {
                              show: true,
                              fontSize: 16,
                              fontWeight: 'bold',
                            },
                          },
                          data: taskStatusPieData,
                        },
                      ],
                    }}
                    style={{ height: '100%' }}
                  />
                ) : (
                  <Empty description="暂无数据" />
                )}
              </Card>
            </Col>
            <Col span={12}>
              <Card title="任务类型分布" style={{ height: 400 }}>
                {taskTypeColumnData.length > 0 ? (
                  <ReactECharts
                    option={{
                      tooltip: {
                        trigger: 'axis',
                        axisPointer: {
                          type: 'shadow',
                        },
                      },
                      grid: {
                        left: '3%',
                        right: '4%',
                        bottom: '3%',
                        containLabel: true,
                      },
                      xAxis: {
                        type: 'category',
                        data: taskTypeColumnData.map(item => item.type),
                        axisLabel: {
                          rotate: 45,
                        },
                      },
                      yAxis: {
                        type: 'value',
                        name: '数量',
                      },
                      series: [
                        {
                          name: '任务数量',
                          type: 'bar',
                          data: taskTypeColumnData.map(item => item.count),
                          itemStyle: {
                            color: '#1890ff',
                          },
                          label: {
                            show: true,
                            position: 'top',
                          },
                        },
                      ],
                    }}
                    style={{ height: '100%' }}
                  />
                ) : (
                  <Empty description="暂无数据" />
                )}
      </Card>
    </Col>
  </Row>
        ) : (
          <Empty description="暂无数据" />
        )}
      </Card>

      {/* 执行人负载统计 */}
      <Card title="执行人负载统计" style={{ marginBottom: 16 }}>
        {workloadLoading ? (
          <div style={{ textAlign: 'center', padding: '40px' }}>
            <Spin size="large" />
          </div>
        ) : workloadStatistics && workloadStatistics.workloads.length > 0 ? (
          <>
            <ReactECharts
              option={{
                tooltip: {
                  trigger: 'axis',
                  axisPointer: {
                    type: 'shadow',
                  },
                },
                legend: {
                  data: ['总任务数', '待分配', '已分配', '进行中', '已完成'],
                  top: 10,
                },
                grid: {
                  left: '3%',
                  right: '4%',
                  bottom: '3%',
                  containLabel: true,
                },
                xAxis: {
                  type: 'category',
                  data: workloadColumnData.map(item => item.name),
                  axisLabel: {
                    rotate: 45,
                  },
                },
                yAxis: {
                  type: 'value',
                  name: '任务数',
                },
                series: [
                  {
                    name: '总任务数',
                    type: 'bar',
                    data: workloadColumnData.map(item => item.total),
                    itemStyle: { color: '#1890ff' },
                  },
                  {
                    name: '待分配',
                    type: 'bar',
                    stack: 'status',
                    data: workloadColumnData.map(item => item.pending),
                    itemStyle: { color: '#d9d9d9' },
                  },
                  {
                    name: '已分配',
                    type: 'bar',
                    stack: 'status',
                    data: workloadColumnData.map(item => item.assigned),
                    itemStyle: { color: '#1890ff' },
                  },
                  {
                    name: '进行中',
                    type: 'bar',
                    stack: 'status',
                    data: workloadColumnData.map(item => item.inProgress),
                    itemStyle: { color: '#52c41a' },
                  },
                  {
                    name: '已完成',
                    type: 'bar',
                    stack: 'status',
                    data: workloadColumnData.map(item => item.completed),
                    itemStyle: { color: '#52c41a' },
                  },
                ],
              }}
              style={{ height: '400px', marginBottom: 16 }}
            />
            <Table<AssigneeWorkload>
              columns={[
                { title: '执行人', dataIndex: 'assigneeName', key: 'assigneeName' },
                { title: '总任务数', dataIndex: 'totalTasks', key: 'totalTasks' },
                { title: '待分配', dataIndex: 'pendingTasks', key: 'pendingTasks' },
                { title: '已分配', dataIndex: 'assignedTasks', key: 'assignedTasks' },
                { title: '进行中', dataIndex: 'inProgressTasks', key: 'inProgressTasks' },
                { title: '已完成', dataIndex: 'completedTasks', key: 'completedTasks' },
                { title: '预计工时（小时）', dataIndex: 'totalEstimatedHours', key: 'totalEstimatedHours' },
              ]}
              dataSource={workloadStatistics.workloads}
              rowKey="assigneeId"
              pagination={false}
            />
          </>
        ) : (
          <Empty description="暂无数据" />
        )}
      </Card>

      {/* 需求甘特图 */}
      <Card title="需求甘特图" style={{ marginBottom: 16 }}>
        {ganttLoading ? (
          <div style={{ textAlign: 'center', padding: '40px' }}>
            <Spin size="large" />
          </div>
        ) : ganttData && ganttData.items.length > 0 ? (
          <ReactECharts option={ganttOption} style={{ height: '600px' }} />
        ) : (
          <Empty description="暂无数据" />
        )}
      </Card>
    </div>
  );
};

export default StatisticsPage;

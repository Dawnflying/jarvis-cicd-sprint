import { useParams, useNavigate } from 'react-router-dom';
import {
  Card,
  Descriptions,
  Tag,
  Space,
  Button,
  Skeleton,
  Empty,
  Tabs,
  List,
  Typography,
  message,
  Modal,
  Form,
  InputNumber,
} from 'antd';
import {
  EditOutlined,
  PlayCircleOutlined,
  CheckCircleOutlined,
  UserAddOutlined,
  CloseCircleOutlined,
  ArrowLeftOutlined,
} from '@ant-design/icons';
import { useState } from 'react';

import {
  useWorkTaskDetail,
  useWorkTaskDAG,
  useWorkSubtaskList,
  useAssignWorkTask,
  useStartWorkTask,
  useCompleteWorkTask,
  useCancelWorkTask,
} from '@/hooks/useWorkTasks';
import { formatDateTime } from '@/utils/format';
import { REQUIREMENT_PRIORITY_OPTIONS, TASK_STATUS_OPTIONS, TASK_TYPE_OPTIONS } from '@/utils/constants';
import { WorkSubtask } from '@/types/workTask';

const WorkTaskDetailPage = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const taskId = id ? Number(id) : undefined;
  const { data: task, isLoading: taskLoading } = useWorkTaskDetail(taskId);
  const { data: dagData, isLoading: dagLoading } = useWorkTaskDAG(taskId);
  const { data: subtasks, isLoading: subtasksLoading } = useWorkSubtaskList(taskId);

  const assignMutation = useAssignWorkTask();
  const startMutation = useStartWorkTask();
  const completeMutation = useCompleteWorkTask();
  const cancelMutation = useCancelWorkTask();

  const [isAssignModalOpen, setIsAssignModalOpen] = useState(false);
  const [assignForm] = Form.useForm();

  const handleAssign = async () => {
    try {
      const values = await assignForm.validateFields();
      if (!taskId) return;
      await assignMutation.mutateAsync({ id: taskId, data: values });
      message.success('任务分配成功');
      setIsAssignModalOpen(false);
      assignForm.resetFields();
    } catch (error: any) {
      message.error(error.response?.data?.message || error.message || '任务分配失败');
    }
  };

  if (taskLoading) {
    return <Skeleton active paragraph={{ rows: 6 }} />;
  }

  if (!task) {
    return <Empty description="未找到任务信息" />;
  }

  const handleStart = async () => {
    if (!taskId) return;
    try {
      await startMutation.mutateAsync(taskId);
      message.success('任务已开始');
    } catch (error: any) {
      message.error(error.response?.data?.message || error.message || '开始任务失败');
    }
  };

  const handleComplete = async () => {
    if (!taskId) return;
    try {
      await completeMutation.mutateAsync(taskId);
      message.success('任务已完成');
    } catch (error: any) {
      message.error(error.response?.data?.message || error.message || '完成任务失败');
    }
  };

  const handleCancel = async () => {
    if (!taskId) return;
    try {
      await cancelMutation.mutateAsync(taskId);
      message.success('任务已取消');
    } catch (error: any) {
      message.error(error.response?.data?.message || error.message || '取消任务失败');
    }
  };

  const tabItems = [
    {
      key: 'detail',
      label: '任务详情',
      children: (
        <Descriptions column={2} bordered size="middle">
          <Descriptions.Item label="任务编号">{task.taskNumber}</Descriptions.Item>
          <Descriptions.Item label="任务类型">{TASK_TYPE_OPTIONS[task.taskType]}</Descriptions.Item>
          <Descriptions.Item label="状态">
            <Tag color={task.status === 'blocked' ? 'red' : task.status === 'completed' ? 'green' : 'blue'}>
              {TASK_STATUS_OPTIONS[task.status]}
            </Tag>
          </Descriptions.Item>
          <Descriptions.Item label="优先级">
            <Tag color={task.priority === 'P0' ? 'red' : task.priority === 'P1' ? 'orange' : 'default'}>
              {REQUIREMENT_PRIORITY_OPTIONS[task.priority]}
            </Tag>
          </Descriptions.Item>
          <Descriptions.Item label="执行人">{task.assignee?.realName ?? '-'}</Descriptions.Item>
          <Descriptions.Item label="预估时长">
            {task.estimatedDuration ? `${task.estimatedDuration} 小时` : '-'}
          </Descriptions.Item>
          <Descriptions.Item label="计划开始时间">{formatDateTime(task.plannedStartTime)}</Descriptions.Item>
          <Descriptions.Item label="计划结束时间">{formatDateTime(task.plannedEndTime)}</Descriptions.Item>
          <Descriptions.Item label="实际开始时间">{formatDateTime(task.actualStartTime)}</Descriptions.Item>
          <Descriptions.Item label="实际结束时间">{formatDateTime(task.actualEndTime)}</Descriptions.Item>
          <Descriptions.Item label="关联需求ID">{task.relatedRequirementId ?? '-'}</Descriptions.Item>
          <Descriptions.Item label="关联评审ID">{task.relatedReviewId ?? '-'}</Descriptions.Item>
          <Descriptions.Item label="描述" span={2}>
            {task.description ?? '未填写'}
          </Descriptions.Item>
        </Descriptions>
      ),
    },
    {
      key: 'dependencies',
      label: '依赖关系',
      children: (
        <div>
          {dagData?.dependencyTasks && dagData.dependencyTasks.length > 0 && (
            <Card title="依赖任务" style={{ marginBottom: 16 }}>
              <List
                dataSource={dagData.dependencyTasks}
                renderItem={(item) => (
                  <List.Item>
                    <List.Item.Meta
                      title={
                        <Typography.Link onClick={() => navigate(`/work-tasks/${item.id}`)}>
                          {item.title}
                        </Typography.Link>
                      }
                      description={`${item.taskNumber} | ${TASK_STATUS_OPTIONS[item.status]}`}
                    />
                  </List.Item>
                )}
              />
            </Card>
          )}
          {dagData?.dependentTasks && dagData.dependentTasks.length > 0 && (
            <Card title="后续任务">
              <List
                dataSource={dagData.dependentTasks}
                renderItem={(item) => (
                  <List.Item>
                    <List.Item.Meta
                      title={
                        <Typography.Link onClick={() => navigate(`/work-tasks/${item.id}`)}>
                          {item.title}
                        </Typography.Link>
                      }
                      description={`${item.taskNumber} | ${TASK_STATUS_OPTIONS[item.status]}`}
                    />
                  </List.Item>
                )}
              />
            </Card>
          )}
          {(!dagData?.dependencyTasks || dagData.dependencyTasks.length === 0) &&
            (!dagData?.dependentTasks || dagData.dependentTasks.length === 0) && (
              <Empty description="暂无依赖关系" />
            )}
        </div>
      ),
    },
    {
      key: 'subtasks',
      label: '子任务',
      children: (
        <div>
          {subtasks && subtasks.length > 0 ? (
            <List
              dataSource={subtasks}
              renderItem={(item: WorkSubtask) => (
                <List.Item>
                  <List.Item.Meta
                    title={item.title}
                    description={`${item.subtaskNumber} | ${item.status} | ${formatDateTime(item.plannedStartTime)} ~ ${formatDateTime(item.plannedEndTime)}`}
                  />
                  <Tag color={item.status === 'completed' ? 'green' : item.status === 'in_progress' ? 'blue' : 'default'}>
                    {item.status}
                  </Tag>
                </List.Item>
              )}
            />
          ) : (
            <Empty description="暂无子任务" />
          )}
        </div>
      ),
    },
  ];

  return (
    <div>
      <Card
        title={
          <Space>
            <Button icon={<ArrowLeftOutlined />} onClick={() => navigate('/work-tasks')}>
              返回
            </Button>
            <span>{task.title}</span>
          </Space>
        }
        extra={
          <Space>
            {task.status === 'pending' && (
              <Button icon={<UserAddOutlined />} onClick={() => setIsAssignModalOpen(true)}>
                分配任务
              </Button>
            )}
            {(task.status === 'assigned' || task.status === 'pending') && (
              <Button type="primary" icon={<PlayCircleOutlined />} onClick={handleStart}>
                开始任务
              </Button>
            )}
            {task.status === 'in_progress' && (
              <Button type="primary" icon={<CheckCircleOutlined />} onClick={handleComplete}>
                完成任务
              </Button>
            )}
            {task.status !== 'completed' && task.status !== 'cancelled' && (
              <Button danger icon={<CloseCircleOutlined />} onClick={handleCancel}>
                取消任务
              </Button>
            )}
          </Space>
        }
      >
        <Tabs items={tabItems} />
      </Card>

      <Modal
        title="分配任务"
        open={isAssignModalOpen}
        onOk={handleAssign}
        onCancel={() => {
          setIsAssignModalOpen(false);
          assignForm.resetFields();
        }}
        width={500}
        okText="分配"
        cancelText="取消"
      >
        <Form form={assignForm} layout="vertical">
          <Form.Item name="assigneeId" label="执行人ID" rules={[{ required: true, message: '请输入执行人ID' }]}>
            <InputNumber style={{ width: '100%' }} placeholder="请输入执行人ID" />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
};

export default WorkTaskDetailPage;


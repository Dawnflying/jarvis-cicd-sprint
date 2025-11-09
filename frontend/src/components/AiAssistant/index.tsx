import { useState, useRef, useEffect } from 'react';
import {
  FloatButton,
  Modal,
  Input,
  List,
  Space,
  Tag,
  Spin,
  Empty,
  Card,
  message,
  Typography,
  Divider,
  Badge,
} from 'antd';
import {
  RobotOutlined,
  SendOutlined,
  QuestionCircleOutlined,
  UserOutlined,
  BellOutlined,
} from '@ant-design/icons';
import { useNavigate } from 'react-router-dom';
import { aiApi, AiChatResponse, CommonQuestion } from '@/api/ai';
import { useUnreadAiMessages, useRecentAiMessages, useMarkAiMessageAsRead } from '@/hooks/useAiMessages';
import ReactMarkdown from 'react-markdown';
import { Link } from 'react-router-dom';

const { TextArea } = Input;
const { Text, Title } = Typography;

interface ChatMessage {
  id: string;
  type: 'user' | 'ai';
  content: string;
  timestamp: Date;
  suggestions?: string[];
}

export const AiAssistant = () => {
  const navigate = useNavigate();
  const [open, setOpen] = useState(false);
  const [messages, setMessages] = useState<ChatMessage[]>([]);
  const [inputValue, setInputValue] = useState('');
  const [loading, setLoading] = useState(false);
  const [commonQuestions, setCommonQuestions] = useState<CommonQuestion[]>([]);
  const messagesEndRef = useRef<HTMLDivElement>(null);
  
  // 获取未读消息
  const { data: unreadMessages = [], refetch: refetchUnread } = useUnreadAiMessages();
  const { data: recentMessages = [] } = useRecentAiMessages(20);
  const markAsReadMutation = useMarkAiMessageAsRead();
  
  const unreadCount = unreadMessages.length;

  const scrollToBottom = () => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' });
  };

  useEffect(() => {
    scrollToBottom();
  }, [messages]);

  useEffect(() => {
    if (open && commonQuestions.length === 0) {
      loadCommonQuestions();
    }
    // 打开时加载未读消息并显示
    if (open && unreadMessages.length > 0 && messages.length === 0) {
      // 将未读消息转换为聊天消息并显示
      const notificationMessages: ChatMessage[] = unreadMessages.map((msg) => ({
        id: `notification-${msg.id}`,
        type: 'ai',
        content: msg.content,
        timestamp: new Date(msg.createdAt),
      }));
      setMessages(notificationMessages);
      
      // 标记消息为已读
      unreadMessages.forEach((msg) => {
        markAsReadMutation.mutate(msg.id);
      });
    }
  }, [open, unreadMessages.length]);

  const loadCommonQuestions = async () => {
    try {
      const questions = await aiApi.getCommonQuestions();
      setCommonQuestions(questions);
    } catch (error) {
      console.error('Failed to load common questions:', error);
    }
  };

  const handleSend = async (question?: string) => {
    const questionText = question || inputValue.trim();
    if (!questionText) return;

    // 添加用户消息
    const userMessage: ChatMessage = {
      id: `user-${Date.now()}`,
      type: 'user',
      content: questionText,
      timestamp: new Date(),
    };
    setMessages((prev) => [...prev, userMessage]);
    setInputValue('');
    setLoading(true);

    // 创建AI消息占位符
    const aiMessageId = `ai-${Date.now()}`;
    const aiMessage: ChatMessage = {
      id: aiMessageId,
      type: 'ai',
      content: '',
      timestamp: new Date(),
    };
    setMessages((prev) => [...prev, aiMessage]);

    try {
      // 使用流式API
      await aiApi.chatStream(
        { question: questionText },
        (content) => {
          // 流式更新消息内容
          setMessages((prev) =>
            prev.map((msg) =>
              msg.id === aiMessageId
                ? { ...msg, content: msg.content + content }
                : msg
            )
          );
        },
        (error) => {
          message.error('AI助手暂时无法回答，请稍后再试');
          console.error('AI chat error:', error);
          // 移除失败的AI消息
          setMessages((prev) => prev.filter((msg) => msg.id !== aiMessageId));
        },
        () => {
          setLoading(false);
          scrollToBottom();
        }
      );
    } catch (error: any) {
      message.error('AI助手暂时无法回答，请稍后再试');
      console.error('AI chat error:', error);
      setMessages((prev) => prev.filter((msg) => msg.id !== aiMessageId));
      setLoading(false);
    }
  };

  const handleQuestionClick = (question: string) => {
    handleSend(question);
  };

  const handleClear = () => {
    setMessages([]);
  };

  // 处理消息中的链接点击
  const handleLinkClick = (url: string) => {
    if (url.startsWith('/')) {
      navigate(url);
      setOpen(false);
    } else {
      window.open(url, '_blank');
    }
  };

  // 自定义Markdown组件，支持链接点击
  const markdownComponents = {
    a: ({ href, children }: any) => {
      if (href) {
        return (
          <a
            href={href}
            onClick={(e) => {
              e.preventDefault();
              handleLinkClick(href);
            }}
            style={{ color: '#1890ff', textDecoration: 'underline', cursor: 'pointer' }}
          >
            {children}
          </a>
        );
      }
      return <a href={href}>{children}</a>;
    },
  };

  return (
    <>
      <Badge count={unreadCount} offset={[-8, 8]}>
        <FloatButton
          icon={<RobotOutlined />}
          type="primary"
          style={{ right: 24, bottom: 24 }}
          onClick={() => {
            setOpen(true);
            refetchUnread();
          }}
          tooltip={unreadCount > 0 ? `AI助手 (${unreadCount}条新消息)` : 'AI助手'}
        />
      </Badge>

      <Modal
        title={
          <Space>
            <RobotOutlined style={{ color: '#1890ff' }} />
            <span>AI智能助手</span>
            {unreadCount > 0 && (
              <Badge count={unreadCount} style={{ marginLeft: 8 }}>
                <BellOutlined style={{ color: '#ff4d4f' }} />
              </Badge>
            )}
          </Space>
        }
        open={open}
        onCancel={() => setOpen(false)}
        footer={null}
        width={700}
        bodyStyle={{ padding: 0 }}
        style={{ top: 20 }}
      >
        <div style={{ display: 'flex', flexDirection: 'column', height: '70vh' }}>
          {/* 聊天消息区域 */}
          <div
            style={{
              flex: 1,
              overflowY: 'auto',
              padding: '16px',
              background: '#f5f5f5',
            }}
          >
            {messages.length === 0 ? (
              <div>
                <Empty
                  image={<RobotOutlined style={{ fontSize: 64, color: '#1890ff' }} />}
                  description={
                    <div>
                      <Title level={4}>您好！我是研发项目管理智能助手</Title>
                      <Text type="secondary">您可以向我提问关于项目管理的任何问题</Text>
                    </div>
                  }
                />

                {commonQuestions.length > 0 && (
                  <div style={{ marginTop: 24 }}>
                    <Divider orientation="left">
                      <QuestionCircleOutlined /> 常见问题
                    </Divider>
                    <Space wrap>
                      {commonQuestions.map((item, index) => (
                        <Tag
                          key={index}
                          color="blue"
                          style={{ cursor: 'pointer', marginBottom: 8 }}
                          onClick={() => handleQuestionClick(item.question)}
                        >
                          {item.question}
                        </Tag>
                      ))}
                    </Space>
                  </div>
                )}
              </div>
            ) : (
              <List
                dataSource={messages}
                renderItem={(msg) => (
                  <div
                    key={msg.id}
                    style={{
                      marginBottom: 16,
                      display: 'flex',
                      justifyContent: msg.type === 'user' ? 'flex-end' : 'flex-start',
                    }}
                  >
                    <div
                      style={{
                        maxWidth: '70%',
                        display: 'flex',
                        flexDirection: msg.type === 'user' ? 'row-reverse' : 'row',
                        gap: 8,
                      }}
                    >
                      <div
                        style={{
                          width: 32,
                          height: 32,
                          borderRadius: '50%',
                          background: msg.type === 'user' ? '#1890ff' : '#52c41a',
                          display: 'flex',
                          alignItems: 'center',
                          justifyContent: 'center',
                          color: 'white',
                          flexShrink: 0,
                        }}
                      >
                        {msg.type === 'user' ? <UserOutlined /> : <RobotOutlined />}
                      </div>

                      <div style={{ flex: 1 }}>
                        <Card
                          size="small"
                          style={{
                            background: msg.type === 'user' ? '#1890ff' : 'white',
                            color: msg.type === 'user' ? 'white' : 'inherit',
                            borderRadius: 8,
                          }}
                          bodyStyle={{ padding: '8px 12px' }}
                        >
                          {msg.type === 'ai' ? (
                            <div style={{ whiteSpace: 'pre-wrap' }}>
                              <ReactMarkdown components={markdownComponents}>{msg.content}</ReactMarkdown>
                            </div>
                          ) : (
                            <div style={{ whiteSpace: 'pre-wrap' }}>{msg.content}</div>
                          )}
                        </Card>

                        {msg.suggestions && msg.suggestions.length > 0 && (
                          <div style={{ marginTop: 8 }}>
                            <Text type="secondary" style={{ fontSize: 12 }}>
                              您可能还想了解：
                            </Text>
                            <div style={{ marginTop: 4 }}>
                              <Space wrap>
                                {msg.suggestions.map((suggestion, idx) => (
                                  <Tag
                                    key={idx}
                                    color="blue"
                                    style={{ cursor: 'pointer', fontSize: 12 }}
                                    onClick={() => handleQuestionClick(suggestion)}
                                  >
                                    {suggestion}
                                  </Tag>
                                ))}
                              </Space>
                            </div>
                          </div>
                        )}

                        <div style={{ marginTop: 4 }}>
                          <Text type="secondary" style={{ fontSize: 11 }}>
                            {msg.timestamp.toLocaleTimeString()}
                          </Text>
                        </div>
                      </div>
                    </div>
                  </div>
                )}
              />
            )}
            {loading && (
              <div style={{ textAlign: 'center', padding: 16 }}>
                <Spin tip="AI正在思考..." />
              </div>
            )}
            <div ref={messagesEndRef} />
          </div>

          {/* 输入区域 */}
          <div
            style={{
              padding: '16px',
              borderTop: '1px solid #f0f0f0',
              background: 'white',
            }}
          >
            <Space.Compact style={{ width: '100%' }}>
              <TextArea
                value={inputValue}
                onChange={(e) => setInputValue(e.target.value)}
                placeholder="请输入您的问题..."
                autoSize={{ minRows: 1, maxRows: 4 }}
                onPressEnter={(e) => {
                  if (e.key === 'Enter' && !e.shiftKey) {
                    e.preventDefault();
                    handleSend();
                  }
                }}
                disabled={loading}
                style={{ resize: 'none' }}
              />
              <button
                onClick={() => handleSend()}
                disabled={loading || !inputValue.trim()}
                style={{
                  padding: '4px 15px',
                  background: '#1890ff',
                  color: 'white',
                  border: 'none',
                  cursor: loading || !inputValue.trim() ? 'not-allowed' : 'pointer',
                  opacity: loading || !inputValue.trim() ? 0.6 : 1,
                }}
              >
                <SendOutlined />
              </button>
            </Space.Compact>
            {messages.length > 0 && (
              <div style={{ marginTop: 8, textAlign: 'right' }}>
                <a onClick={handleClear} style={{ fontSize: 12 }}>
                  清空对话
                </a>
              </div>
            )}
          </div>
        </div>
      </Modal>
    </>
  );
};

export default AiAssistant;

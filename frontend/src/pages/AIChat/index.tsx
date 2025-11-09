import { useState, useRef, useEffect } from 'react';
import { Input, Button, Empty, Spin, Avatar, Space, Tooltip, Card } from 'antd';
import { SendOutlined, ClearOutlined, BgColorsOutlined } from '@ant-design/icons';
import styles from './aichat.module.css';

interface Message {
  id: string;
  type: 'user' | 'assistant';
  content: string;
  timestamp: Date;
}

const AIChatPage = () => {
  const [messages, setMessages] = useState<Message[]>([]);
  const [inputValue, setInputValue] = useState('');
  const [loading, setLoading] = useState(false);
  const messagesEndRef = useRef<HTMLDivElement>(null);
  const inputRef = useRef<any>(null);

  // 滚动到最底部
  const scrollToBottom = () => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' });
  };

  useEffect(() => {
    scrollToBottom();
  }, [messages]);

  // 发送消息
  const handleSendMessage = async () => {
    if (!inputValue.trim()) return;

    const userMessage: Message = {
      id: `user-${Date.now()}`,
      type: 'user',
      content: inputValue,
      timestamp: new Date(),
    };

    setMessages((prev) => [...prev, userMessage]);
    setInputValue('');
    setLoading(true);

    // 模拟AI响应
    setTimeout(() => {
      const assistantMessage: Message = {
        id: `assistant-${Date.now()}`,
        type: 'assistant',
        content: `这是针对 "${userMessage.content}" 的AI回复示例。您可以继续提出问题，我会尽力帮助您。`,
        timestamp: new Date(),
      };
      setMessages((prev) => [...prev, assistantMessage]);
      setLoading(false);
      inputRef.current?.focus();
    }, 800);
  };

  // 清空对话
  const handleClearChat = () => {
    setMessages([]);
    inputRef.current?.focus();
  };

  // 处理Enter键发送
  const handleKeyPress = (e: any) => {
    if (e.key === 'Enter' && !e.shiftKey && !loading) {
      e.preventDefault();
      handleSendMessage();
    }
  };

  return (
    <div className={styles.chatContainer}>
      <div className={styles.chatHeader}>
        <div className={styles.headerTitle}>
          <BgColorsOutlined className={styles.headerIcon} />
          <span>AI 智能问答助手</span>
        </div>
        <Tooltip title="清空对话">
          <Button
            type="text"
            size="small"
            icon={<ClearOutlined />}
            onClick={handleClearChat}
            disabled={messages.length === 0}
          />
        </Tooltip>
      </div>

      <div className={styles.messagesContainer}>
        {messages.length === 0 ? (
          <div className={styles.emptyState}>
            <Empty
              description="开始对话"
              style={{ marginTop: '60px' }}
            />
            <p className={styles.emptyHint}>
              请在下方输入您的问题，AI 助手会为您解答
            </p>
          </div>
        ) : (
          <div className={styles.messagesList}>
            {messages.map((message) => (
              <div
                key={message.id}
                className={`${styles.messageItem} ${styles[message.type]}`}
              >
                <Avatar
                  className={styles.avatar}
                  icon={message.type === 'user' ? '👤' : '🤖'}
                />
                <Card className={styles.messageBubble}>
                  <p className={styles.messageText}>{message.content}</p>
                  <span className={styles.timestamp}>
                    {message.timestamp.toLocaleTimeString()}
                  </span>
                </Card>
              </div>
            ))}
            {loading && (
              <div className={`${styles.messageItem} ${styles.assistant}`}>
                <Avatar className={styles.avatar} icon="🤖" />
                <Card className={styles.messageBubble}>
                  <Spin size="small" />
                </Card>
              </div>
            )}
            <div ref={messagesEndRef} />
          </div>
        )}
      </div>

      <div className={styles.inputContainer}>
        <Input.TextArea
          ref={inputRef}
          value={inputValue}
          onChange={(e) => setInputValue(e.target.value)}
          onKeyPress={handleKeyPress}
          placeholder="输入您的问题...（Shift+Enter 换行，Enter 发送）"
          autoFocus
          rows={3}
          disabled={loading}
          className={styles.input}
        />
        <div className={styles.buttonGroup}>
          <Button
            type="primary"
            icon={<SendOutlined />}
            onClick={handleSendMessage}
            loading={loading}
            disabled={!inputValue.trim() || loading}
            block
          >
            发送
          </Button>
        </div>
      </div>
    </div>
  );
};

export default AIChatPage;

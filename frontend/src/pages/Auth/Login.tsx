import { useState } from 'react';
import { Card, Form, Input, Button, Typography, message, Tabs } from 'antd';
import { LockOutlined, UserOutlined, MailOutlined } from '@ant-design/icons';
import { useNavigate } from 'react-router-dom';

import { authApi } from '@/api/auth';
import { useAuthStore } from '@/store/authStore';

const LoginPage = () => {
  const [form] = Form.useForm();
  const navigate = useNavigate();
  const setToken = useAuthStore((state) => state.setToken);
  const setUser = useAuthStore((state) => state.setUser);
  const [activeTab, setActiveTab] = useState('login');

  const handleLogin = async () => {
    try {
      const values = await form.validateFields(['username', 'password']);
      const { data } = await authApi.login({
        username: values.username,
        password: values.password,
      });
      setToken(data.data.token);
      setUser(data.data.user);
      message.success('登录成功');
      navigate('/dashboard', { replace: true });
    } catch (error: any) {
      message.error(error.response?.data?.message || error.message || '登录失败');
    }
  };

  const handleRegister = async () => {
    try {
      const values = await form.validateFields();
      const { data } = await authApi.register({
        username: values.username,
        password: values.password,
        realName: values.realName,
        email: values.email,
      });
      setToken(data.data.token);
      setUser(data.data.user);
      message.success('注册成功');
      navigate('/dashboard', { replace: true });
    } catch (error: any) {
      message.error(error.response?.data?.message || error.message || '注册失败');
    }
  };

  const handleSubmit = () => {
    if (activeTab === 'login') {
      handleLogin();
    } else {
      handleRegister();
    }
  };

  return (
    <div
      style={{
        minHeight: '100vh',
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center',
        background: 'linear-gradient(135deg, #f0f5ff 0%, #f5faff 100%)',
      }}
    >
      <Card style={{ width: 420, boxShadow: '0 16px 40px -24px rgba(22, 119, 255, 0.65)' }}>
        <Typography.Title level={3} style={{ textAlign: 'center', marginBottom: 32 }}>
          研发项目管理工具
        </Typography.Title>
        <Tabs
          activeKey={activeTab}
          onChange={setActiveTab}
          items={[
            {
              key: 'login',
              label: '登录',
            },
            {
              key: 'register',
              label: '注册',
            },
          ]}
        />
        <Form
          form={form}
          layout="vertical"
          onFinish={handleSubmit}
          initialValues={{ username: '', password: '', realName: '', email: '' }}
        >
          <Form.Item
            name="username"
            label="用户名"
            rules={[{ required: true, message: '请输入用户名' }]}
          >
            <Input prefix={<UserOutlined />} placeholder="请输入用户名" />
          </Form.Item>
          {activeTab === 'register' && (
            <>
              <Form.Item
                name="realName"
                label="真实姓名"
                rules={[{ required: true, message: '请输入真实姓名' }]}
              >
                <Input placeholder="请输入真实姓名" />
              </Form.Item>
              <Form.Item
                name="email"
                label="邮箱"
                rules={[
                  { type: 'email', message: '请输入正确的邮箱格式' },
                ]}
              >
                <Input prefix={<MailOutlined />} placeholder="请输入邮箱（可选）" />
              </Form.Item>
            </>
          )}
          <Form.Item
            name="password"
            label="密码"
            rules={[
              { required: true, message: '请输入密码' },
              { min: 6, message: '密码长度至少6位' },
            ]}
          >
            <Input.Password prefix={<LockOutlined />} placeholder="请输入密码" />
          </Form.Item>
          {activeTab === 'register' && (
            <Form.Item
              name="confirmPassword"
              label="确认密码"
              dependencies={['password']}
              rules={[
                { required: true, message: '请确认密码' },
                ({ getFieldValue }) => ({
                  validator(_, value) {
                    if (!value || getFieldValue('password') === value) {
                      return Promise.resolve();
                    }
                    return Promise.reject(new Error('两次输入的密码不一致'));
                  },
                }),
              ]}
            >
              <Input.Password prefix={<LockOutlined />} placeholder="请再次输入密码" />
            </Form.Item>
          )}
          <Button type="primary" htmlType="submit" block size="large">
            {activeTab === 'login' ? '登录' : '注册'}
          </Button>
        </Form>
      </Card>
    </div>
  );
};

export default LoginPage;

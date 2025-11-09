import { Layout, Dropdown, Avatar, Space, Typography } from 'antd';
import { LogoutOutlined, SettingOutlined } from '@ant-design/icons';
import { useMemo } from 'react';

import { useAuthStore } from '@/store/authStore';

const { Header } = Layout;

const AppHeader = () => {
  const user = useAuthStore((state) => state.user);
  const logout = useAuthStore((state) => state.logout);

  const menuItems = useMemo(
    () => [
      {
        key: 'profile',
        icon: <SettingOutlined />,
        label: '账号设置',
        disabled: true,
      },
      {
        type: 'divider',
      },
      {
        key: 'logout',
        icon: <LogoutOutlined />, 
        label: '退出登录',
        onClick: logout,
      },
    ],
    [logout],
  );

  return (
    <Header style={{ background: '#fff', padding: '0 24px', display: 'flex', alignItems: 'center', justifyContent: 'space-between', borderBottom: '1px solid #f0f0f0' }}>
      <Typography.Title level={4} style={{ margin: 0 }}>
        研发项目管理工具
      </Typography.Title>
      <Dropdown menu={{ items: menuItems }}>
        <Space style={{ cursor: 'pointer' }}>
          <Avatar src={user?.avatarUrl}>{user?.realName?.[0] ?? '?'}</Avatar>
          <div>
            <div style={{ fontWeight: 500 }}>{user?.realName ?? '未登录'}</div>
            <Typography.Text type="secondary" style={{ fontSize: 12 }}>
              {user?.department ?? '未分配部门'}
            </Typography.Text>
          </div>
        </Space>
      </Dropdown>
    </Header>
  );
};

export default AppHeader;

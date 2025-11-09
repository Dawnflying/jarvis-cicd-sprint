import { Layout, Menu } from 'antd';
import {
  DashboardOutlined,
  CalendarOutlined,
  ProfileOutlined,
  AuditOutlined,
  RocketOutlined,
  BarChartOutlined,
  CheckCircleOutlined,
  UserOutlined,
} from '@ant-design/icons';
import { useMemo } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';

const { Sider } = Layout;

const AppSidebar = () => {
  const navigate = useNavigate();
  const location = useLocation();

  const menuItems = useMemo(
    () => [
      { key: '/dashboard', icon: <DashboardOutlined />, label: '工作台' },
      { key: '/iterations', icon: <CalendarOutlined />, label: '迭代管理' },
      { key: '/requirements', icon: <ProfileOutlined />, label: '需求管理' },
      { key: '/reviews', icon: <AuditOutlined />, label: '评审管理' },
      { key: '/release', icon: <RocketOutlined />, label: '发布管理' },
      { key: '/work-tasks', icon: <CheckCircleOutlined />, label: '研发任务' },
      { key: '/my-tasks', icon: <UserOutlined />, label: '我的任务' },
      { key: '/statistics', icon: <BarChartOutlined />, label: '数据统计' },
    ],
    [],
  );

  return (
    <Sider width={220} breakpoint="lg" collapsedWidth={64} style={{ background: '#fff' }}>
      <div
        style={{
          height: 56,
          margin: 16,
          borderRadius: 12,
          background: 'linear-gradient(135deg, #1677ff 0%, #69b1ff 100%)',
          color: '#fff',
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'center',
          fontWeight: 600,
          letterSpacing: 1,
        }}
      >
        PM SYSTEM
      </div>
      <Menu
        mode="inline"
        selectedKeys={[location.pathname === '/' ? '/dashboard' : location.pathname]}
        onClick={(info) => navigate(info.key)}
        items={menuItems}
      />
    </Sider>
  );
};

export default AppSidebar;

import { Layout } from 'antd';
import { Outlet } from 'react-router-dom';

import AppHeader from '@/components/Layout/AppHeader';
import AppSidebar from '@/components/Layout/AppSidebar';
import AiAssistant from '@/components/AiAssistant';
import styles from './layout.module.css';

const { Content } = Layout;

const MainLayout = () => (
  <Layout className={styles.layoutRoot}>
    <AppSidebar />
    <Layout>
      <AppHeader />
      <Content className={styles.content}>
        <Outlet />
      </Content>
    </Layout>
    <AiAssistant />
  </Layout>
);

export default MainLayout;

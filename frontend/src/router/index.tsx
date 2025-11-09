import { Navigate, useRoutes } from 'react-router-dom';

import MainLayout from '@/components/Layout/MainLayout';
import LoginPage from '@/pages/Auth/Login';
import DashboardPage from '@/pages/Dashboard';
import IterationListPage from '@/pages/Iterations/List';
import IterationDetailPage from '@/pages/Iterations/Detail';
import RequirementListPage from '@/pages/Requirements/List';
import RequirementDetailPage from '@/pages/Requirements/Detail';
import ReviewListPage from '@/pages/Reviews/List';
import ReleaseListPage from '@/pages/Release/List';
import WorkTaskListPage from '@/pages/WorkTasks/List';
import WorkTaskDetailPage from '@/pages/WorkTasks/Detail';
import MyTasksPage from '@/pages/WorkTasks/MyTasks';
import StatisticsPage from '@/pages/Statistics';
import ProtectedRoute from '@/router/protected-route';

function AppRouter() {
  const element = useRoutes([
    {
      path: '/login',
      element: <LoginPage />,
    },
    {
      path: '/',
      element: (
        <ProtectedRoute>
          <MainLayout />
        </ProtectedRoute>
      ),
      children: [
        { index: true, element: <Navigate to="/dashboard" replace /> },
        { path: 'dashboard', element: <DashboardPage /> },
        { path: 'iterations', element: <IterationListPage /> },
        { path: 'iterations/:id', element: <IterationDetailPage /> },
        { path: 'requirements', element: <RequirementListPage /> },
        { path: 'requirements/:id', element: <RequirementDetailPage /> },
        { path: 'reviews', element: <ReviewListPage /> },
        { path: 'release', element: <ReleaseListPage /> },
        { path: 'work-tasks', element: <WorkTaskListPage /> },
        { path: 'work-tasks/:id', element: <WorkTaskDetailPage /> },
        { path: 'my-tasks', element: <MyTasksPage /> },
        { path: 'statistics', element: <StatisticsPage /> },
        { path: '*', element: <Navigate to="/dashboard" replace /> },
      ],
    },
  ]);

  return element;
}

export default AppRouter;

import { Navigate } from 'react-router-dom';
import { PropsWithChildren } from 'react';

import { useAuthStore } from '@/store/authStore';

const ProtectedRoute = ({ children }: PropsWithChildren) => {
  const isAuthenticated = useAuthStore((state) => state.isAuthenticated);

  if (!isAuthenticated) {
    return <Navigate to="/login" replace />;
  }

  return <>{children}</>;
};

export default ProtectedRoute;

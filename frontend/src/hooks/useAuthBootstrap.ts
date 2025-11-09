import { useEffect } from 'react';
import { authApi } from '@/api/auth';
import { useAuthStore } from '@/store/authStore';

export const useAuthBootstrap = () => {
  const token = useAuthStore((state) => state.token);
  const setUser = useAuthStore((state) => state.setUser);
  const logout = useAuthStore((state) => state.logout);

  useEffect(() => {
    let isMounted = true;

    if (!token) {
      setUser(null);
      return;
    }

    authApi
      .getCurrentUser()
      .then((response) => {
        if (isMounted) {
          setUser(response.data.data);
        }
      })
      .catch(() => {
        logout();
      });

    return () => {
      isMounted = false;
    };
  }, [token, setUser, logout]);
};

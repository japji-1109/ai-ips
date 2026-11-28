import type { ReactNode } from 'react';
import { Navigate, Outlet, useLocation } from 'react-router-dom';
import { useAuth } from '@/hooks/useAuth';
import { LoadingSpinner } from '@/components/common/LoadingSpinner';

export interface ProtectedRouteProps {
  adminOnly?: boolean;
  children?: ReactNode;
}

export function ProtectedRoute({ adminOnly = false, children }: ProtectedRouteProps) {
  const { isAuthenticated, isAdmin, initialized, loading } = useAuth();
  const location = useLocation();

  if (!initialized || (loading && !isAuthenticated)) {
    return <LoadingSpinner fullScreen size="lg" label="Checking authentication..." />;
  }

  if (!isAuthenticated) {
    return <Navigate to="/login" state={{ from: location }} replace />;
  }

  if (adminOnly && !isAdmin) {
    return <Navigate to="/" replace />;
  }

  return children ? <>{children}</> : <Outlet />;
}

export default ProtectedRoute;

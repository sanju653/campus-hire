import { Navigate, Outlet, useLocation } from "react-router-dom";
import useAuthStore from "../store/authStore";

interface ProtectedRouteProps {
  allowedRoles?: string[];
}

function ProtectedRoute({ allowedRoles }: ProtectedRouteProps) {
  const accessToken = useAuthStore((state) => state.accessToken);
  const isLoggedIn = useAuthStore((state) => state.isLoggedIn);
  const user = useAuthStore((state) => state.user);
  const location = useLocation();

  // 1. Not logged in -> redirect to /login (remembering where they came from)
  if (!accessToken || !isLoggedIn) {
    return <Navigate to="/login" replace state={{ from: location }} />;
  }

  // 2. Optional role check (for TPO_ADMIN / RECRUITER routes)
  if (allowedRoles && user && !allowedRoles.includes(user.role)) {
    return <Navigate to="/dashboard" replace />;
  }

  return <Outlet />;
}

export default ProtectedRoute;
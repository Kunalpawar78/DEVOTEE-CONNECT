// import { Navigate } from "react-router-dom";
// import { useAuth } from "../context/AuthContext.jsx";

// /**
//  * @param {boolean} adminOnly - only ADMIN accounts may view this route
//  * @param {boolean} blockAdmin - ADMIN accounts are redirected to /admin instead
//  *   (used on devotee-only booking pages, so admins always land in their own
//  *   dashboard rather than a booking form meant for devotees)
//  */
// export default function ProtectedRoute({ children, adminOnly = false, blockAdmin = false }) {
//   const { user } = useAuth();
//   if (!user) return <Navigate to="/login" replace />;
//   if (adminOnly && user.userRole !== "ADMIN") return <Navigate to="/dashboard" replace />;
//   if (blockAdmin && user.userRole === "ADMIN") return <Navigate to="/admin" replace />;
//   return children;
// }

import { Navigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext.jsx";

/**
 * @param {boolean} adminOnly - only ADMIN or SUPER_ADMIN accounts may view this route
 * @param {boolean} blockAdmin - ADMIN/SUPER_ADMIN accounts are redirected to /admin instead
 *   (used on devotee-only booking pages, so admins always land in their own
 *   dashboard rather than a booking form meant for devotees)
 */
export default function ProtectedRoute({
  children,
  adminOnly = false,
  blockAdmin = false,
}) {
  const { user } = useAuth();
  const isAdminOrAbove =
    user && (user.userRole === "ADMIN" || user.userRole === "SUPER_ADMIN");

  if (!user) return <Navigate to="/login" replace />;
  if (adminOnly && !isAdminOrAbove) return <Navigate to="/dashboard" replace />;
  if (blockAdmin && isAdminOrAbove) return <Navigate to="/admin" replace />;
  return children;
}

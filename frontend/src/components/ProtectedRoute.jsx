import { Navigate } from 'react-router-dom';
import { homePathFor, useAuth } from '../AuthContext';
import Layout from './Layout';

// Only lets the listed roles in. Everyone else is sent to their own home page.
export default function ProtectedRoute({ roles }) {
  const { user } = useAuth();
  if (!user) return <Navigate to="/login" replace />;
  if (roles && !roles.includes(user.role)) return <Navigate to={homePathFor(user.role)} replace />;
  return <Layout />;
}

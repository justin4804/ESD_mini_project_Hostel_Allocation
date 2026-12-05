import { Navigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import Loader from './Loader';
import Layout from './Layout';

/** Requires login; if `role` is given, also requires that role (else -> /access-denied). */
export default function ProtectedRoute({ role, children }) {
  const { user, loading } = useAuth();

  if (loading) return <Loader text="Checking your session..." />;
  if (!user) return <Navigate to="/login" replace />;
  if (role && user.role !== role) return <Navigate to="/access-denied" replace />;

  return <Layout>{children}</Layout>;
}

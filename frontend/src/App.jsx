import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { AuthProvider, homePathFor, useAuth } from './context/AuthContext';
import { ToastProvider } from './components/Toast';
import ProtectedRoute from './components/ProtectedRoute';
import Loader from './components/Loader';
import LoginPage from './pages/LoginPage';
import RoomsPage from './pages/RoomsPage';
import MyRoomPage from './pages/MyRoomPage';
import AccessDeniedPage from './pages/AccessDeniedPage';
import NotFoundPage from './pages/NotFoundPage';

/** "/" sends each person to the right place for their role (or to login). */
function HomeRedirect() {
  const { user, loading } = useAuth();
  if (loading) return <Loader text="Checking your session..." />;
  return <Navigate to={homePathFor(user)} replace />;
}

export default function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <ToastProvider>
          <Routes>
            <Route path="/" element={<HomeRedirect />} />
            <Route path="/login" element={<LoginPage />} />
            <Route path="/rooms" element={<ProtectedRoute role="ADMIN"><RoomsPage /></ProtectedRoute>} />
            <Route path="/my-room" element={<ProtectedRoute role="USER"><MyRoomPage /></ProtectedRoute>} />
            <Route path="/access-denied" element={<AccessDeniedPage />} />
            <Route path="*" element={<NotFoundPage />} />
          </Routes>
        </ToastProvider>
      </AuthProvider>
    </BrowserRouter>
  );
}

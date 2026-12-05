import { Navigate, useSearchParams } from 'react-router-dom';
import { useAuth, homePathFor } from '../context/AuthContext';
import { googleLoginUrl } from '../api/authApi';
import Loader from '../components/Loader';

const MESSAGES = {
  account_not_registered: 'This Google account is not registered in the system. Please sign in with your registered account.',
  not_authorized: 'Only Estate department employees and students can use this application.',
  email_not_verified: 'Your Google account email is missing or not verified.',
  session_expired: 'Your session has expired. Please sign in again.',
  login_failed: 'Sign-in failed. Please try again.',
};

export default function LoginPage() {
  const { user, loading } = useAuth();
  const [params] = useSearchParams();
  const code = params.get('error');

  if (loading) return <Loader text="Checking your session..." />;
  if (user) return <Navigate to={homePathFor(user)} replace />;

  return (
    <div className="login-wrap">
      <div className="login-card">
        <h1>Hostel Room Allocation</h1>
        <p className="muted">Sign in with your registered Google account.</p>

        {code && <div className="inline-error">{MESSAGES[code] || MESSAGES.login_failed}</div>}

        <a className="btn primary big" href={googleLoginUrl}>Sign in with Google</a>
      </div>
    </div>
  );
}

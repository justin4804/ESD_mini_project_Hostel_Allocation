import { Link } from 'react-router-dom';

export default function AccessDeniedPage() {
  return (
    <div className="login-wrap">
      <div className="login-card">
        <h1>Access denied</h1>
        <p className="muted">You do not have permission to view this page.</p>
        <Link className="btn primary" to="/">Go back</Link>
      </div>
    </div>
  );
}

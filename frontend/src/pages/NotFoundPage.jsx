import { Link } from 'react-router-dom';

export default function NotFoundPage() {
  return (
    <div className="login-wrap">
      <div className="login-card">
        <h1>Page not found</h1>
        <p className="muted">The page you are looking for does not exist.</p>
        <Link className="btn primary" to="/">Go home</Link>
      </div>
    </div>
  );
}

import { NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function NavBar() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = async () => {
    await logout();
    navigate('/login');
  };

  return (
    <header className="navbar">
      <div className="brand">Hostel Room Allocation</div>
      <nav>
        {user?.role === 'ADMIN' && <NavLink to="/rooms">Rooms</NavLink>}
        {user?.role === 'USER' && <NavLink to="/my-room">My Room</NavLink>}
      </nav>
      <div className="nav-user">
        <span>{user?.email}</span>
        <span className={`badge ${user?.role === 'ADMIN' ? 'badge-admin' : 'badge-user'}`}>
          {user?.role === 'ADMIN' ? 'Estate Admin' : 'Student'}
        </span>
        <button className="btn sm" onClick={handleLogout}>Logout</button>
      </div>
    </header>
  );
}

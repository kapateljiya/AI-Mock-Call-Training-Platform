import { NavLink, useNavigate } from 'react-router-dom';
import { homePathFor, useAuth } from '../AuthContext';
import { ROLE_LABEL } from '../labels';
import { Logo } from './ui';

export default function Navbar() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const links = [];
  if (user.role === 'TRAINEE') links.push({ to: '/trainee', label: 'My practice' });
  if (user.role === 'ADMIN') links.push({ to: '/admin', label: 'Users' });
  if (user.role === 'TRAINER' || user.role === 'ADMIN') links.push({ to: '/trainer', label: 'Scenarios' });

  const signOut = () => {
    logout();
    navigate('/login', { replace: true });
  };

  return (
    <header className="navbar">
      <div className="navbar-inner">
        <NavLink to={homePathFor(user.role)} className="brand">
          <Logo />
          <span>MockCall</span>
        </NavLink>

        <nav className="nav-links" aria-label="Main">
          {links.map((l) => (
            <NavLink key={l.to} to={l.to} className={({ isActive }) => (isActive ? 'nav-link active' : 'nav-link')}>
              {l.label}
            </NavLink>
          ))}
        </nav>

        <div className="nav-user">
          <div className="nav-user-text">
            <span className="nav-user-name">{user.name}</span>
            <span className="nav-user-meta">
              {ROLE_LABEL[user.role]}
              {user.organization ? ` · ${user.organization.name}` : ''}
            </span>
          </div>
          <button type="button" className="btn btn-ghost btn-sm" onClick={signOut}>
            Log out
          </button>
        </div>
      </div>
    </header>
  );
}

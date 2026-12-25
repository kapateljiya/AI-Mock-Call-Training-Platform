import { useState } from 'react';
import { Link, Navigate, useNavigate } from 'react-router-dom';
import { homePathFor, useAuth } from '../AuthContext';
import { errorMessage } from '../api';
import AuthShell from '../components/AuthShell';
import { Alert } from '../components/ui';

const DEMO_ACCOUNTS = [
  { label: 'Admin', email: 'admin@demo.com', password: 'Admin@123' },
  { label: 'Trainer (locum)', email: 'trainer1@demo.com', password: 'Trainer@123' },
  { label: 'Trainer (IT)', email: 'trainer2@demo.com', password: 'Trainer@123' },
  { label: 'Trainee', email: 'trainee1@demo.com', password: 'Trainee@123' },
];

export default function Login() {
  const { user, login } = useAuth();
  const navigate = useNavigate();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  if (user) return <Navigate to={homePathFor(user.role)} replace />;

  async function onSubmit(e) {
    e.preventDefault();
    setError('');
    setBusy(true);
    try {
      const signedIn = await login(email.trim(), password);
      navigate(homePathFor(signedIn.role), { replace: true });
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setBusy(false);
    }
  }

  return (
    <AuthShell
      title="Welcome back"
      subtitle="Log in to continue your practice."
      footer={
        <>
          New here? <Link to="/signup">Create an account</Link>
        </>
      }
    >
      <form onSubmit={onSubmit} className="form">
        <Alert>{error}</Alert>
        <div className="field">
          <label htmlFor="email">Email</label>
          <input id="email" type="email" autoComplete="email" value={email}
            onChange={(e) => setEmail(e.target.value)} required />
        </div>
        <div className="field">
          <label htmlFor="password">Password</label>
          <input id="password" type="password" autoComplete="current-password" value={password}
            onChange={(e) => setPassword(e.target.value)} required />
        </div>
        <button type="submit" className="btn btn-primary btn-block" disabled={busy}>
          {busy ? 'Logging in…' : 'Log in'}
        </button>
      </form>

      <details className="demo">
        <summary>Demo accounts</summary>
        <div className="demo-list">
          {DEMO_ACCOUNTS.map((a) => (
            <button key={a.email} type="button" className="demo-item"
              onClick={() => { setEmail(a.email); setPassword(a.password); setError(''); }}>
              <span>{a.label}</span>
              <span className="muted">{a.email}</span>
            </button>
          ))}
        </div>
      </details>
    </AuthShell>
  );
}

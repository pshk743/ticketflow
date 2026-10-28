import { useState } from 'react';
import { Link, Navigate, useLocation, useNavigate } from 'react-router-dom';
import { authApi } from '../api/client';
import { useAuth } from '../auth/AuthContext';

export default function LoginPage() {
  const { login, isAuthed } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const redirectTo = location.state?.from || '/concerts';
  const sessionExpired = location.state?.reason === 'session';

  if (isAuthed) return <Navigate to={redirectTo} replace />;

  const onSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      const res = await authApi.login(email, password);
      login(res);
      navigate(redirectTo, { replace: true });
    } catch (err) {
      setError(err.message || 'Не удалось войти');
    } finally {
      setLoading(false);
    }
  };

  return (
    <section className="auth-panel">
      <div className="auth-card">
        <p className="eyebrow">TicketFlow</p>
        <h1>Снова на сцену</h1>
        <p className="muted">
          {sessionExpired
            ? 'Сессия истекла — войдите снова.'
            : 'Войдите, чтобы выбрать концерт и место.'}
        </p>
        <form onSubmit={onSubmit} className="stack">
          <label>
            Email
            <input
              type="text"
              inputMode="email"
              autoComplete="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              required
            />
          </label>
          <label>
            Пароль
            <input type="password" value={password} onChange={(e) => setPassword(e.target.value)} required />
          </label>
          {error && <p className="error">{error}</p>}
          <button className="btn primary" disabled={loading}>
            {loading ? 'Входим…' : 'Войти'}
          </button>
        </form>
        <p className="muted small">
          Нет аккаунта? <Link to="/register">Регистрация</Link>
        </p>
      </div>
    </section>
  );
}

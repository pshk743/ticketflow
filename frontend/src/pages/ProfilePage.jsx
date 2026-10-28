import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { userApi } from '../api/client';
import { useAuth } from '../auth/AuthContext';

export default function ProfilePage() {
  const { user, updateProfile } = useAuth();
  const [username, setUsername] = useState('');
  const [email, setEmail] = useState('');
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');
  const [ok, setOk] = useState('');

  useEffect(() => {
    let cancelled = false;
    (async () => {
      try {
        const data = await userApi.get(user.userId);
        if (!cancelled) {
          setUsername(data.username || '');
          setEmail(data.email || '');
        }
      } catch (err) {
        if (!cancelled) setError(err.message || 'Не удалось загрузить профиль');
      } finally {
        if (!cancelled) setLoading(false);
      }
    })();
    return () => {
      cancelled = true;
    };
  }, [user.userId]);

  const onSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setOk('');
    setSaving(true);
    try {
      const data = await userApi.update(user.userId, { username, email });
      updateProfile({ username: data.username, email: data.email });
      setUsername(data.username);
      setEmail(data.email);
      setOk('Данные сохранены');
    } catch (err) {
      setError(err.message || 'Не удалось сохранить');
    } finally {
      setSaving(false);
    }
  };

  return (
    <section className="page narrow">
      <header className="page-head">
        <h1>Личный кабинет</h1>
        <p className="muted">Имя и email аккаунта.</p>
      </header>

      {loading && <p className="muted">Загрузка…</p>}

      {!loading && (
        <form onSubmit={onSubmit} className="stack profile-form">
          <label>
            Имя пользователя
            <input
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              required
              autoComplete="username"
            />
          </label>
          <label>
            Email
            <input
              type="text"
              inputMode="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              required
              autoComplete="email"
            />
          </label>
          {error && <p className="error">{error}</p>}
          {ok && <p className="ok-msg">{ok}</p>}
          <button className="btn primary" disabled={saving}>
            {saving ? 'Сохраняем…' : 'Сохранить'}
          </button>
        </form>
      )}

      <p className="muted small">
        <Link to="/my-tickets">Мои билеты</Link>
      </p>
    </section>
  );
}

import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { concertApi } from '../api/client';

function formatDate(iso) {
  if (!iso) return '';
  return new Date(iso).toLocaleString('ru-RU', {
    day: 'numeric',
    month: 'long',
    hour: '2-digit',
    minute: '2-digit',
  });
}

export default function ConcertsPage() {
  const [concerts, setConcerts] = useState([]);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    let cancelled = false;
    (async () => {
      try {
        const data = await concertApi.list();
        if (!cancelled) setConcerts(data || []);
      } catch (err) {
        if (!cancelled) setError(err.message || 'Не удалось загрузить афишу');
      } finally {
        if (!cancelled) setLoading(false);
      }
    })();
    return () => {
      cancelled = true;
    };
  }, []);

  return (
    <section className="page">
      <header className="page-head">
        <h1>Афиша</h1>
        <p className="muted">Выберите концерт и место.</p>
      </header>
      {loading && <p className="muted">Загрузка…</p>}
      {error && <p className="error">{error}</p>}
      <div className="concert-grid">
        {concerts.map((c) => (
          <Link key={c.id} to={`/concerts/${c.id}`} className="concert-card">
            <span className="concert-id">#{c.id}</span>
            <h2>{c.name}</h2>
            <p className="venue">{c.venue}</p>
            <p className="when">{formatDate(c.eventDate)}</p>
          </Link>
        ))}
      </div>
      {!loading && !error && concerts.length === 0 && (
        <p className="muted">Концертов пока нет. Создайте через API / Postman.</p>
      )}
    </section>
  );
}

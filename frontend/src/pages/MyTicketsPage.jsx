import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { ticketApi } from '../api/client';

function statusLabel(status) {
  switch (status) {
    case 'PAID':
      return 'Оплачен';
    case 'RESERVED':
      return 'Забронирован';
    case 'PENDING':
      return 'Ожидает оплату';
    case 'AVAILABLE':
      return 'Свободен';
    default:
      return status || '—';
  }
}

function formatRemain(sec) {
  if (sec == null || sec <= 0) return null;
  const m = Math.floor(sec / 60);
  const s = sec % 60;
  return `${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`;
}

export default function MyTicketsPage() {
  const [tickets, setTickets] = useState([]);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(true);
  const [nowTick, setNowTick] = useState(0);

  useEffect(() => {
    let cancelled = false;
    (async () => {
      try {
        const data = await ticketApi.mine();
        if (!cancelled) setTickets(data || []);
      } catch (err) {
        if (!cancelled) setError(err.message || 'Не удалось загрузить билеты');
      } finally {
        if (!cancelled) setLoading(false);
      }
    })();
    return () => {
      cancelled = true;
    };
  }, []);

  useEffect(() => {
    const id = setInterval(() => setNowTick((n) => n + 1), 1000);
    return () => clearInterval(id);
  }, []);

  return (
    <section className="page">
      <header className="page-head">
        <h1>Мои билеты</h1>
        <p className="muted">Забронированные и оплаченные места.</p>
      </header>

      {loading && <p className="muted">Загрузка…</p>}
      {error && <p className="error">{error}</p>}

      <div className="ticket-list">
        {tickets.map((t) => {
          const base = typeof t.reservationSecondsLeft === 'number' ? t.reservationSecondsLeft : null;
          const left =
            t.status === 'RESERVED' && base != null ? Math.max(0, base - nowTick) : null;
          const timer = formatRemain(left);
          const paid = t.status === 'PAID';

          return (
            <article
              key={t.id}
              className={`ticket-card ${paid ? 'ticket-card-paid' : 'ticket-card-hold'}`}
            >
              <div className="ticket-stub" aria-hidden>
                <span className="ticket-stub-code">TF</span>
              </div>

              <div className="ticket-body">
                <div className="ticket-body-top">
                  <div>
                    <p className="ticket-seat">{t.seatNumber}</p>
                    <p className="ticket-meta">Концерт #{t.concertId}</p>
                  </div>
                  <span className={`badge status-${(t.status || '').toLowerCase()}`}>
                    {statusLabel(t.status)}
                  </span>
                </div>

                <div className="ticket-body-bottom">
                  <div>
                    <p className="ticket-price">
                      {t.price} <span>Br</span>
                    </p>
                    {timer && left > 0 && (
                      <p className="ticket-timer">Бронь ещё {timer}</p>
                    )}
                  </div>
                  <div className="ticket-actions">
                    {(t.status === 'RESERVED' || t.status === 'PENDING') && left !== 0 && (
                      <Link className="btn primary" to={`/checkout/${t.id}`}>
                        Оплатить
                      </Link>
                    )}
                    {paid && <span className="ticket-done">Готово</span>}
                  </div>
                </div>
              </div>
            </article>
          );
        })}
      </div>

      {!loading && !error && tickets.length === 0 && (
        <p className="muted">
          Пока пусто. Выберите место на <Link to="/">афише</Link>.
        </p>
      )}
    </section>
  );
}

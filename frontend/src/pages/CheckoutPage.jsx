import { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { paymentApi, ticketApi, waitForTicketStatus } from '../api/client';

function formatRemain(totalSec) {
  if (totalSec == null || totalSec <= 0) return '00:00';
  const m = Math.floor(totalSec / 60);
  const s = totalSec % 60;
  return `${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`;
}

export default function CheckoutPage() {
  const { ticketId } = useParams();
  const navigate = useNavigate();
  const [ticket, setTicket] = useState(null);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(true);
  const [paying, setPaying] = useState(false);
  const [secondsLeft, setSecondsLeft] = useState(null);

  useEffect(() => {
    let cancelled = false;
    (async () => {
      try {
        const t = await ticketApi.get(ticketId);
        if (!cancelled) setTicket(t);
      } catch (err) {
        if (!cancelled) setError(err.message || 'Билет не найден');
      } finally {
        if (!cancelled) setLoading(false);
      }
    })();
    return () => {
      cancelled = true;
    };
  }, [ticketId]);

  useEffect(() => {
    if (!ticket || ticket.status === 'PAID') {
      setSecondsLeft(null);
      return undefined;
    }
    if (typeof ticket.reservationSecondsLeft !== 'number') {
      setSecondsLeft(null);
      return undefined;
    }
    setSecondsLeft(ticket.reservationSecondsLeft);
    const id = setInterval(() => {
      setSecondsLeft((prev) => Math.max(0, (prev ?? 0) - 1));
    }, 1000);
    return () => clearInterval(id);
  }, [ticket?.id, ticket?.reservationSecondsLeft, ticket?.status]);

  const onPay = async () => {
    if (!ticket) return;
    setPaying(true);
    setError('');
    try {
      await paymentApi.process(ticket.id, ticket.price, 'CARD');
      const updated = await waitForTicketStatus(ticket.id, { target: 'PAID', timeoutMs: 25000 });
      setTicket(updated);
      if (updated.status !== 'PAID') {
        setError('Оплата принята. Обновите страницу через несколько секунд.');
      }
    } catch (err) {
      setError(err.message || 'Оплата не прошла');
    } finally {
      setPaying(false);
    }
  };

  const onCancel = async () => {
    setError('');
    try {
      await ticketApi.cancel(ticketId);
      if (ticket?.concertId) {
        navigate(`/concerts/${ticket.concertId}`);
      } else {
        navigate('/');
      }
    } catch (err) {
      setError(err.message || 'Не удалось отменить');
    }
  };

  const goBack = () => {
    if (ticket?.concertId) {
      navigate(`/concerts/${ticket.concertId}`);
    } else {
      navigate('/');
    }
  };

  if (loading) return <p className="page muted">Загрузка…</p>;

  const paid = ticket?.status === 'PAID';
  const expired =
    !paid &&
    secondsLeft != null &&
    secondsLeft <= 0 &&
    (ticket?.status === 'RESERVED' || ticket?.status === 'PENDING');
  const canPay = !paid && !expired && (ticket?.status === 'RESERVED' || ticket?.status === 'PENDING');

  return (
    <section className="page narrow">
      <button type="button" className="back-link back-btn" onClick={goBack}>
        ← Вернуться к местам
      </button>

      <header className="page-head">
        <h1>{paid ? 'Билет оплачен' : expired ? 'Время брони истекло' : 'Оформление билета'}</h1>
      </header>

      {ticket && (
        <div className={`info-block ${paid ? 'success-block' : ''}`}>
          {paid && <p className="success-title">Готово — билет ваш</p>}
          <p>
            Место: <strong>{ticket.seatNumber}</strong>
          </p>
          <p>
            Цена: <strong>{ticket.price} Br</strong>
          </p>

          {!paid && !expired && secondsLeft != null && secondsLeft > 0 && (
            <p className="timer">
              Бронь действует ещё <strong>{formatRemain(secondsLeft)}</strong>
            </p>
          )}

          {expired && (
            <p className="muted">Место снова доступно другим. Выберите место заново.</p>
          )}
        </div>
      )}

      {error && <p className="error">{error}</p>}

      <div className="hero-actions">
        {canPay && (
          <button className="btn primary" disabled={paying || !ticket} onClick={onPay}>
            {paying ? 'Оплачиваем…' : 'Оплатить'}
          </button>
        )}
        {!paid && ticket?.status === 'RESERVED' && !expired && (
          <button className="btn ghost" disabled={paying} onClick={onCancel}>
            Отменить бронь
          </button>
        )}
        {(paid || expired) && (
          <button type="button" className="btn primary" onClick={goBack}>
            {paid ? 'К концерту' : 'Выбрать место снова'}
          </button>
        )}
        <Link className="btn ghost" to="/">
          На афишу
        </Link>
      </div>
    </section>
  );
}

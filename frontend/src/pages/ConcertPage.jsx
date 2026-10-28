import { useEffect, useMemo, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { concertApi, ticketApi } from '../api/client';
import { useAuth } from '../auth/AuthContext';

function formatDate(iso) {
  if (!iso) return '';
  return new Date(iso).toLocaleString('ru-RU', {
    day: 'numeric',
    month: 'long',
    hour: '2-digit',
    minute: '2-digit',
  });
}

function buildHall(seats) {
  const sectors = new Map();
  for (const seat of seats) {
    const sector = seat.sector || 'A';
    if (!sectors.has(sector)) sectors.set(sector, new Map());
    const rows = sectors.get(sector);
    if (!rows.has(seat.rowNumber)) rows.set(seat.rowNumber, []);
    rows.get(seat.rowNumber).push(seat);
  }
  for (const rows of sectors.values()) {
    for (const list of rows.values()) {
      list.sort((a, b) => a.seatInRow - b.seatInRow);
    }
  }
  return [...sectors.entries()]
    .sort(([a], [b]) => String(a).localeCompare(String(b), 'ru'))
    .map(([sector, rowsMap]) => ({
      sector,
      rows: [...rowsMap.entries()]
        .sort(([a], [b]) => a - b)
        .map(([rowNumber, seatsInRow]) => ({ rowNumber, seats: seatsInRow })),
    }));
}

function splitAisle(seats) {
  if (seats.length < 4) return { left: seats, right: [] };
  const mid = Math.ceil(seats.length / 2);
  return { left: seats.slice(0, mid), right: seats.slice(mid) };
}

function seatArcStyle(index, total, rowIndex, rowCount) {
  const mid = (total - 1) / 2;
  const offset = index - mid;
  const arc = Math.abs(offset) * 1.15;
  const angle = offset * 1.35;
  const depth = (rowIndex / Math.max(rowCount - 1, 1)) * 4;
  return {
    transform: `translateY(${arc + depth}px) rotate(${angle}deg)`,
  };
}

function SeatButton({ seat, sector, selectedId, onSelect }) {
  const cls = [
    'seat',
    !seat.available ? 'taken' : '',
    selectedId === seat.id ? 'pick' : '',
  ]
    .filter(Boolean)
    .join(' ');

  return (
    <button
      type="button"
      className={cls}
      disabled={!seat.available}
      title={`${sector} · ряд ${seat.rowNumber} · место ${seat.seatInRow}`}
      onClick={() => onSelect(seat.id)}
    >
      {seat.seatInRow}
    </button>
  );
}

export default function ConcertPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const { isAuthed } = useAuth();
  const [concert, setConcert] = useState(null);
  const [seats, setSeats] = useState([]);
  const [selectedId, setSelectedId] = useState(null);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(true);
  const [reserving, setReserving] = useState(false);

  useEffect(() => {
    let cancelled = false;
    (async () => {
      setLoading(true);
      setError('');
      try {
        const [c, s] = await Promise.all([concertApi.get(id), concertApi.seats(id)]);
        if (!cancelled) {
          setConcert(c);
          setSeats(s || []);
        }
      } catch (err) {
        if (!cancelled) setError(err.message || 'Не удалось загрузить концерт');
      } finally {
        if (!cancelled) setLoading(false);
      }
    })();
    return () => {
      cancelled = true;
    };
  }, [id]);

  const hall = useMemo(() => buildHall(seats), [seats]);
  const selected = seats.find((s) => s.id === selectedId);
  const multiSector = hall.length > 1;

  const onReserve = async () => {
    if (!selectedId) return;
    if (!isAuthed) {
      navigate('/login', { state: { from: `/checkout/${selectedId}`, reserveTicketId: selectedId } });
      return;
    }
    setReserving(true);
    setError('');
    try {
      await ticketApi.reserve(selectedId);
      navigate(`/checkout/${selectedId}`);
    } catch (err) {
      setError(err.message || 'Не удалось зарезервировать');
    } finally {
      setReserving(false);
    }
  };

  if (loading) return <p className="page muted">Загрузка…</p>;
  if (!concert && error) {
    return (
      <section className="page">
        <p className="error">{error}</p>
        <Link to="/">← К афише</Link>
      </section>
    );
  }

  return (
    <section className="page hall-page">
      <Link to="/" className="back-link">
        ← Афиша
      </Link>
      <header className="page-head">
        <h1>{concert?.name}</h1>
        <p className="muted">
          {concert?.venue} · {formatDate(concert?.eventDate)}
        </p>
        <p className="muted small">Свободно: {concert?.availableTickets ?? '—'}</p>
      </header>

      <div className="seat-legend">
        <span>
          <i className="dot free" /> свободно
        </span>
        <span>
          <i className="dot taken" /> занято
        </span>
        <span>
          <i className="dot pick" /> выбрано
        </span>
      </div>

      <div className="hall">
        <div className="stage-block">
          <div className="stage-lights" aria-hidden>
            <span />
            <span />
            <span />
            <span />
            <span />
          </div>
          <div className="stage-curve">сцена</div>
          <div className="stage-apron">оркестровая яма</div>
        </div>

        <div className={`hall-floor ${multiSector ? 'hall-floor-multi' : ''}`}>
          {hall.map(({ sector, rows }, sectorIndex) => {
            const wing =
              multiSector && sectorIndex === 0
                ? 'wing-left'
                : multiSector && sectorIndex === hall.length - 1
                  ? 'wing-right'
                  : 'wing-center';

            return (
              <div key={sector} className={`hall-sector ${wing}`}>
                <div className="hall-sector-title">{sector}</div>
                <div className="hall-rows">
                  {rows.map(({ rowNumber, seats: rowSeats }, rowIndex) => {
                    const { left, right } = splitAisle(rowSeats);
                    const total = rowSeats.length;
                    const rowPad = 6 + rowIndex * 2.5;

                    return (
                      <div
                        key={rowNumber}
                        className="hall-row"
                        style={{ paddingInline: `${rowPad}px` }}
                      >
                        <span className="row-label">{rowNumber}</span>
                        <div className="row-block">
                          <div className="row-seats">
                            {left.map((seat, i) => (
                              <span
                                key={seat.id}
                                className="seat-wrap"
                                style={seatArcStyle(i, total, rowIndex, rows.length)}
                              >
                                <SeatButton
                                  seat={seat}
                                  sector={sector}
                                  selectedId={selectedId}
                                  onSelect={setSelectedId}
                                />
                              </span>
                            ))}
                          </div>
                          {right.length > 0 && <div className="aisle" aria-hidden />}
                          {right.length > 0 && (
                            <div className="row-seats">
                              {right.map((seat, i) => (
                                <span
                                  key={seat.id}
                                  className="seat-wrap"
                                  style={seatArcStyle(left.length + i, total, rowIndex, rows.length)}
                                >
                                  <SeatButton
                                    seat={seat}
                                    sector={sector}
                                    selectedId={selectedId}
                                    onSelect={setSelectedId}
                                  />
                                </span>
                              ))}
                            </div>
                          )}
                        </div>
                        <span className="row-label">{rowNumber}</span>
                      </div>
                    );
                  })}
                </div>
              </div>
            );
          })}
        </div>

        <p className="hall-hint muted small">Вид со стороны сцены · проход по центру</p>
      </div>

      {error && <p className="error">{error}</p>}

      <div className="checkout-bar">
        <div>
          {selected ? (
            <p>
              <strong>
                {selected.sector} · ряд {selected.rowNumber} · место {selected.seatInRow}
              </strong>
              <span className="muted small"> · #{selected.id}</span>
            </p>
          ) : (
            <p className="muted">Выберите место на схеме</p>
          )}
        </div>
        <button className="btn primary" disabled={!selectedId || reserving} onClick={onReserve}>
          {reserving ? 'Резерв…' : isAuthed ? 'Зарезервировать' : 'Войти и зарезервировать'}
        </button>
      </div>
    </section>
  );
}

import { Link, NavLink, Outlet } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext';

export default function Layout() {
  const { user, logout, isAuthed } = useAuth();

  return (
    <div className="app-shell">
      <header className="topbar">
        <Link to="/" className="brand">
          TicketFlow
        </Link>
        <nav className="nav">
          <NavLink to="/" end>
            Афиша
          </NavLink>
          {isAuthed && (
            <>
              <NavLink to="/my-tickets">Мои билеты</NavLink>
              <NavLink to="/profile">Кабинет</NavLink>
            </>
          )}
        </nav>
        <div className="topbar-right">
          {isAuthed ? (
            <>
              <NavLink to="/profile" className="user-chip">
                {user.username}
              </NavLink>
              <button type="button" className="btn ghost" onClick={logout}>
                Выйти
              </button>
            </>
          ) : (
            <NavLink to="/login" className="btn">
              Войти
            </NavLink>
          )}
        </div>
      </header>
      <main className="main">
        <Outlet />
      </main>
    </div>
  );
}

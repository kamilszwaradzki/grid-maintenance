import { NavLink, Outlet, useNavigate } from 'react-router'
import { useLogout } from '../features/auth/api'
import { can, roleLabels } from '../features/auth/permissions'
import { useUser } from '../features/auth/useUser'
import { SystemStatus } from '../features/system/SystemStatus'

export function Layout() {
  const user = useUser()
  const logout = useLogout()
  const navigate = useNavigate()

  return (
    <div className="layout">
      <header className="layout__header">
        <h1>Grid Maintenance</h1>
        <nav className="nav">
          <NavLink to="/incidents">Zgłoszenia</NavLink>
          <NavLink to="/sites">Stacje</NavLink>
          <NavLink to="/assets">Urządzenia</NavLink>
          {can.manageUsers(user) && <NavLink to="/users">Użytkownicy</NavLink>}
        </nav>
        <div className="user-menu">
          <NavLink to="/account" className="user-menu__name">
            {user.fullName} <span className="muted">· {roleLabels[user.role]}</span>
          </NavLink>
          <button
            type="button"
            className="button button--small"
            onClick={() => logout.mutate(undefined, { onSettled: () => navigate('/login') })}
          >
            Wyloguj
          </button>
        </div>
      </header>
      <main className="layout__main">
        <Outlet />
      </main>
      <footer className="layout__footer">
        <SystemStatus />
      </footer>
    </div>
  )
}

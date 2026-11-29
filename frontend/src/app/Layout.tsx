import { NavLink, Outlet } from 'react-router'
import { SystemStatus } from '../features/system/SystemStatus'

export function Layout() {
  return (
    <div className="layout">
      <header className="layout__header">
        <h1>Grid Maintenance</h1>
        <nav className="nav">
          <NavLink to="/incidents">Zgłoszenia</NavLink>
          <NavLink to="/sites">Stacje</NavLink>
          <NavLink to="/assets">Urządzenia</NavLink>
        </nav>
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

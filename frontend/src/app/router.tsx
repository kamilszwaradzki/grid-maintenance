import { createBrowserRouter, Navigate } from 'react-router'
import { AssetCreatePage, AssetEditPage } from '../features/assets/AssetFormPages'
import { AssetListPage } from '../features/assets/AssetListPage'
import { AccountPage } from '../features/auth/AccountPage'
import { LoginPage } from '../features/auth/LoginPage'
import { RequireAuth } from '../features/auth/RequireAuth'
import { IncidentDetailsPage } from '../features/incidents/IncidentDetailsPage'
import { IncidentCreatePage, IncidentEditPage } from '../features/incidents/IncidentFormPages'
import { IncidentListPage } from '../features/incidents/IncidentListPage'
import { SiteDetailsPage } from '../features/sites/SiteDetailsPage'
import { SiteCreatePage, SiteEditPage } from '../features/sites/SiteFormPages'
import { SiteListPage } from '../features/sites/SiteListPage'
import { UsersPage } from '../features/users/UsersPage'
import { Layout } from './Layout'
import { NotFoundPage } from './NotFoundPage'

export const router = createBrowserRouter([
  { path: 'login', element: <LoginPage /> },
  {
    element: (
      <RequireAuth>
        <Layout />
      </RequireAuth>
    ),
    children: [
      { index: true, element: <Navigate to="/incidents" replace /> },
      { path: 'incidents', element: <IncidentListPage /> },
      { path: 'incidents/new', element: <IncidentCreatePage /> },
      { path: 'incidents/:id', element: <IncidentDetailsPage /> },
      { path: 'incidents/:id/edit', element: <IncidentEditPage /> },
      { path: 'sites', element: <SiteListPage /> },
      { path: 'sites/new', element: <SiteCreatePage /> },
      { path: 'sites/:id', element: <SiteDetailsPage /> },
      { path: 'sites/:id/edit', element: <SiteEditPage /> },
      { path: 'assets', element: <AssetListPage /> },
      { path: 'assets/new', element: <AssetCreatePage /> },
      { path: 'assets/:id/edit', element: <AssetEditPage /> },
      { path: 'users', element: <UsersPage /> },
      { path: 'account', element: <AccountPage /> },
      { path: '*', element: <NotFoundPage /> },
    ],
  },
])

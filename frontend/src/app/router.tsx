import { createBrowserRouter, Navigate } from 'react-router'
import { AssetCreatePage, AssetEditPage } from '../features/assets/AssetFormPages'
import { SiteDetailsPage } from '../features/sites/SiteDetailsPage'
import { SiteCreatePage, SiteEditPage } from '../features/sites/SiteFormPages'
import { SiteListPage } from '../features/sites/SiteListPage'
import { Layout } from './Layout'
import { NotFoundPage } from './NotFoundPage'

export const router = createBrowserRouter([
  {
    element: <Layout />,
    children: [
      { index: true, element: <Navigate to="/sites" replace /> },
      { path: 'sites', element: <SiteListPage /> },
      { path: 'sites/new', element: <SiteCreatePage /> },
      { path: 'sites/:id', element: <SiteDetailsPage /> },
      { path: 'sites/:id/edit', element: <SiteEditPage /> },
      { path: 'assets/new', element: <AssetCreatePage /> },
      { path: 'assets/:id/edit', element: <AssetEditPage /> },
      { path: '*', element: <NotFoundPage /> },
    ],
  },
])

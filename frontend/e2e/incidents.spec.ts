import { expect, test } from '@playwright/test'
import { createAsset, createIncident, createSite, unique } from './fixtures'

test('reports an incident from an asset row and walks it through its lifecycle', async ({ page, request }) => {
  const site = await createSite(request)
  const asset = await createAsset(request, site.id)
  const title = `Zadziałanie zabezpieczenia ${unique()}`

  await page.goto(`/sites/${site.id}`)
  await page.getByRole('link', { name: 'Zgłoś awarię' }).click()

  await expect(page.getByRole('combobox', { name: /^Urządzenie/ })).toHaveValue(asset.id)
  await page.getByLabel('Tytuł').fill(title)
  await page.getByLabel('Ważność').selectOption('HIGH')
  await page.getByRole('button', { name: 'Zgłoś', exact: true }).click()

  const heading = page.getByRole('heading', { level: 2 })
  await expect(heading).toContainText(title)
  await expect(heading).toContainText('Nowe')

  await page.getByRole('button', { name: 'Rozpocznij prace' }).click()
  await expect(heading).toContainText('W realizacji')

  await page.getByRole('button', { name: 'Oznacz jako rozwiązane' }).click()
  await expect(heading).toContainText('Rozwiązane')

  await page.getByRole('button', { name: 'Zamknij', exact: true }).click()
  await expect(heading).toContainText('Zamknięte')
  await expect(page.getByRole('link', { name: 'Edytuj' })).toHaveCount(0)
  await expect(page.getByRole('heading', { name: 'Zmień status' })).toHaveCount(0)
})

test('filters incidents by status and keeps the filter in the URL', async ({ page, request }) => {
  const site = await createSite(request)
  const asset = await createAsset(request, site.id)
  const started = await createIncident(request, asset.id, `W toku ${unique()}`)
  await createIncident(request, asset.id, `Nowe ${unique()}`)
  await request.patch(`/api/incidents/${started.id}/status`, { data: { status: 'IN_PROGRESS', version: started.version } })

  await page.goto(`/incidents?siteId=${site.id}`)
  const table = page.getByRole('table', { name: 'Zgłoszenia' })
  await expect(table.getByRole('row')).toHaveCount(3)

  await page.getByLabel('Status').selectOption('IN_PROGRESS')
  await expect(page).toHaveURL(/status=IN_PROGRESS/)
  await expect(table.getByRole('row')).toHaveCount(2)
  await expect(table).toContainText('W realizacji')

  await page.reload()
  await expect(page.getByLabel('Status')).toHaveValue('IN_PROGRESS')
})

test('searches assets as you type', async ({ page, request }) => {
  const site = await createSite(request)
  const prefix = `Q${unique()}`
  await createAsset(request, site.id, `${prefix}-A`)
  await createAsset(request, site.id, `${prefix}-B`)

  await page.goto('/assets')
  await page.getByLabel('Szukaj urządzeń').fill(`${prefix}-b`)

  const table = page.getByRole('table', { name: 'Urządzenia' })
  await expect(table.getByRole('row')).toHaveCount(2)
  await expect(table).toContainText(`${prefix}-B`)
  await expect(page).toHaveURL(new RegExp(`q=${prefix}-b`))
})

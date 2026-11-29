import { expect, test } from '@playwright/test'
import { createAsset, createIncident, createSite, storageStateOf, unique } from './fixtures'

test.use({ storageState: storageStateOf('manager') })

test('manager reports and assigns, technician fixes, manager closes', async ({ page, browser }) => {
  const site = await createSite(page.request)
  const asset = await createAsset(page.request, site.id)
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
  await page.getByLabel('Technik').selectOption({ label: 'Tomasz Technik' })
  await page.getByRole('button', { name: 'Przydziel' }).click()
  await expect(page.getByText('Przydzielone', { exact: true }).locator('..')).toContainText('Tomasz Technik')
  const incidentUrl = page.url()

  const technicianContext = await browser.newContext({ storageState: storageStateOf('technician') })
  const technician = await technicianContext.newPage()
  await technician.goto(incidentUrl)
  await technician.getByRole('button', { name: 'Rozpocznij prace' }).click()
  await expect(technician.getByRole('heading', { level: 2 })).toContainText('W realizacji')

  await technician.getByRole('button', { name: /Oznacz jako rozwiązane/ }).click()
  await expect(technician.getByText('Komentarz jest wymagany')).toBeVisible()
  await technician.getByLabel('Komentarz').fill('Wymieniono przekładnik prądowy')
  await technician.getByRole('button', { name: /Oznacz jako rozwiązane/ }).click()
  await expect(technician.getByRole('heading', { level: 2 })).toContainText('Rozwiązane')
  await expect(technician.getByRole('button', { name: 'Zamknij' })).toHaveCount(0)
  await technicianContext.close()

  await page.reload()
  await page.getByRole('button', { name: 'Zamknij' }).click()
  await expect(heading).toContainText('Zamknięte')
  await expect(page.getByRole('link', { name: 'Edytuj' })).toHaveCount(0)

  const history = page.getByRole('list', { name: 'Historia zmian' })
  await expect(history.getByRole('listitem')).toHaveCount(5)
  await expect(history).toContainText('Wymieniono przekładnik prądowy')
  await expect(history).toContainText('Tomasz Technik rozpoczął(-ęła) prace')
})

test('filters incidents by status and keeps the filter in the URL', async ({ page }) => {
  const site = await createSite(page.request)
  const asset = await createAsset(page.request, site.id)
  const rejected = await createIncident(page.request, asset.id, `Odrzucone ${unique()}`)
  await createIncident(page.request, asset.id, `Nowe ${unique()}`)
  await page.request.post(`/api/incidents/${rejected.id}/actions`, {
    data: { action: 'REJECT', comment: 'Duplikat', version: rejected.version },
  })

  await page.goto(`/incidents?siteId=${site.id}`)
  const table = page.getByRole('table', { name: 'Zgłoszenia' })
  await expect(table.getByRole('row')).toHaveCount(3)

  await page.getByLabel('Status').selectOption('CLOSED')
  await expect(page).toHaveURL(/status=CLOSED/)
  await expect(table.getByRole('row')).toHaveCount(2)
  await expect(table).toContainText('Zamknięte')

  await page.reload()
  await expect(page.getByLabel('Status')).toHaveValue('CLOSED')
})

test('searches assets as you type', async ({ page }) => {
  const site = await createSite(page.request)
  const prefix = `Q${unique()}`
  await createAsset(page.request, site.id, `${prefix}-A`)
  await createAsset(page.request, site.id, `${prefix}-B`)

  await page.goto('/assets')
  await page.getByLabel('Szukaj urządzeń').fill(`${prefix}-b`)

  const table = page.getByRole('table', { name: 'Urządzenia' })
  await expect(table.getByRole('row')).toHaveCount(2)
  await expect(table).toContainText(`${prefix}-B`)
  await expect(page).toHaveURL(new RegExp(`q=${prefix}-b`))
})

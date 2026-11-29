import { expect, test } from '@playwright/test'

const unique = () => `${Date.now()}${Math.floor(Math.random() * 1000)}`

test('creates a site, adds an asset to it and finds the site by search', async ({ page }) => {
  const code = `E2E-${unique()}`
  const serialNumber = `SN-${unique()}`

  await page.goto('/sites')
  await page.getByRole('link', { name: 'Dodaj stację' }).click()

  await page.getByLabel('Kod stacji').fill(code)
  await page.getByLabel('Nazwa').fill('GPZ Testowy')
  await page.getByLabel('Typ').selectOption('MAIN_SUBSTATION')
  await page.getByLabel('Napięcie znamionowe [kV]').fill('110')
  await page.getByRole('button', { name: 'Utwórz stację' }).click()

  await expect(page.getByRole('heading', { level: 2 })).toContainText(code)
  await expect(page.getByText('Ta stacja nie ma jeszcze urządzeń.')).toBeVisible()

  await page.getByRole('link', { name: 'Dodaj urządzenie' }).click()
  await page.getByLabel('Numer seryjny').fill(serialNumber)
  await page.getByLabel('Nazwa').fill('Transformator T1')
  await page.getByRole('button', { name: 'Dodaj urządzenie' }).click()

  const assets = page.getByRole('table', { name: 'Urządzenia stacji' })
  await expect(assets).toContainText(serialNumber)
  await expect(assets).toContainText('W eksploatacji')

  await page.getByRole('link', { name: 'Stacje' }).first().click()
  await page.getByLabel('Szukaj stacji').fill(code)
  await page.getByRole('button', { name: 'Szukaj' }).click()
  await expect(page.getByRole('link', { name: code })).toBeVisible()
})

test('shows validation errors and the backend conflict for a duplicate code', async ({ page }) => {
  const code = `E2E-${unique()}`
  await page.request.post('/api/sites', {
    data: { code, name: 'Istniejąca', type: 'SUBSTATION', voltageKv: 15, address: null },
  })

  await page.goto('/sites/new')
  await page.getByLabel('Kod stacji').fill('małe litery')
  await page.getByRole('button', { name: 'Utwórz stację' }).click()
  await expect(page.getByText('Tylko wielkie litery, cyfry i myślniki')).toBeVisible()
  await expect(page.getByText('Podaj nazwę')).toBeVisible()

  await page.getByLabel('Kod stacji').fill(code)
  await page.getByLabel('Nazwa').fill('Duplikat')
  await page.getByRole('button', { name: 'Utwórz stację' }).click()
  await expect(page.getByText(`Site with code ${code} already exists`)).toBeVisible()
})

test('refuses to delete a site that still has assets', async ({ page }) => {
  const code = `E2E-${unique()}`
  const site = await (
    await page.request.post('/api/sites', {
      data: { code, name: 'Z urządzeniem', type: 'SUBSTATION', voltageKv: 15, address: null },
    })
  ).json()
  await page.request.post('/api/assets', {
    data: {
      siteId: site.id,
      serialNumber: `SN-${unique()}`,
      name: 'Wyłącznik W1',
      type: 'CIRCUIT_BREAKER',
      status: 'IN_SERVICE',
      manufacturer: null,
      installedOn: null,
    },
  })

  await page.goto(`/sites/${site.id}`)
  await page.getByRole('button', { name: 'Usuń stację' }).click()
  await page.getByRole('button', { name: 'Na pewno?' }).click()

  await expect(page.getByRole('alert')).toContainText('still has assets')
  await expect(page).toHaveURL(new RegExp(`/sites/${site.id}$`))
})

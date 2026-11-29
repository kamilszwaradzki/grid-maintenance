import { expect, test } from '@playwright/test'
import { DEMO_PASSWORD, storageStateOf } from './fixtures'

test.describe('signed out', () => {
  test.use({ storageState: { cookies: [], origins: [] } })

  test('redirects to login and back to the requested page', async ({ page }) => {
    await page.goto('/assets?q=TR')
    await expect(page).toHaveURL(/\/login\?returnTo=/)

    await page.getByLabel('E-mail').fill('kierownik@demo.local')
    await page.getByLabel('Hasło').fill('wrong-password-123')
    await page.getByRole('button', { name: 'Zaloguj' }).click()
    await expect(page.getByRole('alert')).toContainText('Invalid email or password.')

    await page.getByRole('button', { name: 'Kierownik' }).click()
    await expect(page.getByLabel('Hasło')).toHaveValue(DEMO_PASSWORD)
    await page.getByRole('button', { name: 'Zaloguj' }).click()
    await expect(page).toHaveURL(/\/assets\?q=TR$/)

    await page.getByRole('button', { name: 'Wyloguj' }).click()
    await expect(page).toHaveURL(/\/login$/)
    await page.goto('/incidents')
    await expect(page).toHaveURL(/\/login/)
  })
})

test.describe('as technician', () => {
  test.use({ storageState: storageStateOf('technician') })

  test('sees no master data or user management actions', async ({ page }) => {
    await page.goto('/sites')
    await expect(page.getByRole('heading', { name: 'Stacje' })).toBeVisible()
    await expect(page.getByRole('link', { name: 'Dodaj stację' })).toHaveCount(0)
    await expect(page.getByRole('link', { name: 'Użytkownicy' })).toHaveCount(0)
    await expect(page.getByText('Tomasz Technik')).toBeVisible()
  })
})

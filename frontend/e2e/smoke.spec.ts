import { expect, test } from '@playwright/test'

test('app loads and reports the API and database as online', async ({ page }) => {
  await page.goto('/')

  await expect(page.getByRole('heading', { name: 'Grid Maintenance' })).toBeVisible()
  await expect(page).toHaveURL(/\/incidents$/)

  const status = page.getByTestId('system-status')
  await expect(status).toContainText('online')
  await expect(status).toContainText('V4')
})

import { expect, test } from '@playwright/test'

test('app loads and reports backend + database as online', async ({ page }) => {
  await page.goto('/')

  await expect(page.getByRole('heading', { name: 'Grid Maintenance' })).toBeVisible()

  const status = page.getByTestId('system-status')
  await expect(status).toBeVisible()
  await expect(status).toContainText('online')
  await expect(status).toContainText('V1')
})

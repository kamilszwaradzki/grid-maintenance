import { expect, test as setup } from '@playwright/test'
import { DEMO_PASSWORD, demoUsers } from './fixtures'

for (const [role, email] of Object.entries(demoUsers)) {
  setup(`log in as ${role}`, async ({ page }) => {
    await page.goto('/login')
    await page.getByLabel('E-mail').fill(email)
    await page.getByLabel('Hasło').fill(DEMO_PASSWORD)
    await page.getByRole('button', { name: 'Zaloguj' }).click()
    await expect(page).toHaveURL(/\/incidents$/)
    await page.context().storageState({ path: `e2e/.auth/${role}.json` })
  })
}

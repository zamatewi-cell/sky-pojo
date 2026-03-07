import { expect, test } from '@playwright/test'
import { skipOrFail } from './utils/runtime-mode'

test.describe('User H5 menu/search flow @integration', () => {
  test('menu -> search -> menu', async ({ page }) => {
    await page.goto('/menu')
    await expect(page.locator('.menu-page')).toBeVisible()

    await page.locator('.search-bar').click()
    await expect(page).toHaveURL(/\/search$/)
    await expect(page.locator('.search-page')).toBeVisible()

    const searchInput = page.locator('.search-page input').first()
    await searchInput.fill('demo')

    const resultItems = page.locator('.result-item')
    let resultCount = 0
    for (let i = 0; i < 10; i++) {
      resultCount = await resultItems.count()
      if (resultCount > 0) {
        break
      }
      await page.waitForTimeout(300)
    }

    if (resultCount === 0) {
      skipOrFail('no search results available for current environment')
      return
    }

    await resultItems.first().locator('.el-button').first().click()
    await expect(page).toHaveURL(/\/menu$/)
    await expect(page.locator('.menu-page')).toBeVisible()
  })
})

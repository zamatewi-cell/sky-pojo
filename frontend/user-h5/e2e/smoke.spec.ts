import { expect, test } from '@playwright/test'
import { skipOrFail } from './utils/runtime-mode'

test.describe('User H5 smoke @integration', () => {
  test('menu page renders', async ({ page }) => {
    await page.goto('/menu')
    await expect(page.locator('.menu-page')).toBeVisible()
    await expect(page.locator('.search-bar')).toBeVisible()
    await expect(page.locator('.error-boundary')).toHaveCount(0)
  })

  test('search page renders', async ({ page }) => {
    await page.goto('/search')
    await expect(page.locator('.search-page')).toBeVisible()
    await expect(page.locator('.search-page input').first()).toBeVisible()
  })

  test('login page renders', async ({ page }) => {
    await page.goto('/login')
    await expect(page.locator('.login-page')).toBeVisible()
    await expect(page.locator('input').first()).toBeVisible()
  })

  test('public category and product api return success', async ({ request }) => {
    const apiBase = process.env.PW_API_BASE_URL || 'http://127.0.0.1:8080'

    let categoryResp
    try {
      categoryResp = await request.get(`${apiBase}/user/category/list?merchantId=1`)
    } catch (error) {
      skipOrFail(`backend is not reachable at ${apiBase}: ${String(error)}`)
      return
    }

    expect(categoryResp.ok()).toBeTruthy()
    const categoryBody = await categoryResp.json()
    expect(categoryBody.code).toBe(200)

    const productResp = await request.get(`${apiBase}/user/product/recommend?limit=6`)
    expect(productResp.ok()).toBeTruthy()
    const productBody = await productResp.json()
    expect(productBody.code).toBe(200)
  })
})

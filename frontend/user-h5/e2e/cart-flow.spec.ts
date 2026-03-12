import { expect, test } from '@playwright/test'
import { skipOrFail } from './utils/runtime-mode'

const apiBase = process.env.PW_API_BASE_URL || 'http://127.0.0.1:8080'

const randomPhone = () => `13${Math.floor(Math.random() * 1_000_000_000).toString().padStart(9, '0')}`

test.describe('User H5 cart flow @integration', () => {
  test('login -> add to cart -> cart page', async ({ page, request }) => {
    let categoriesResp
    try {
      categoriesResp = await request.get(`${apiBase}/user/category/list?merchantId=1`)
    } catch (error) {
      skipOrFail(`backend is not reachable at ${apiBase}: ${String(error)}`)
      return
    }

    if (!categoriesResp.ok()) {
      skipOrFail(`category endpoint is unavailable: ${categoriesResp.status()}`)
      return
    }

    const categoryBody = await categoriesResp.json()
    const categories = Array.isArray(categoryBody?.data) ? categoryBody.data : []
    if (categories.length === 0) {
      skipOrFail('no real categories available for cart flow')
      return
    }

    let targetProduct: { id: number; name: string } | null = null
    for (const category of categories) {
      const productResp = await request.get(
        `${apiBase}/user/product/list?categoryId=${encodeURIComponent(category.id)}`
      )
      if (!productResp.ok()) continue
      const productBody = await productResp.json()
      const products = Array.isArray(productBody?.data) ? productBody.data : []
      const candidate = products.find((item: any) => typeof item?.id === 'number' && item.id < 9000)
      if (candidate) {
        targetProduct = { id: candidate.id, name: candidate.name }
        break
      }
    }

    if (!targetProduct) {
      skipOrFail('no non-demo products available for add-to-cart flow')
      return
    }

    const timestamp = Date.now()
    const credentials = {
      username: `e2e_${timestamp}`,
      password: 'e2ePass123',
      phone: randomPhone(),
      nickname: 'E2E User'
    }

    const registerResp = await request.post(`${apiBase}/user/register`, { data: credentials })
    if (!registerResp.ok()) {
      skipOrFail(`register endpoint failed: ${registerResp.status()}`)
      return
    }

    const registerBody = await registerResp.json()
    if (registerBody?.code !== 200) {
      skipOrFail(`register failed: ${registerBody?.message || registerBody?.msg || 'unknown'}`)
      return
    }

    const loginResp = await request.post(`${apiBase}/user/login`, {
      data: {
        username: credentials.username,
        password: credentials.password
      }
    })
    if (!loginResp.ok()) {
      skipOrFail(`login endpoint failed: ${loginResp.status()}`)
      return
    }

    const loginBody = await loginResp.json()
    const token = loginBody?.data?.token
    if (!token) {
      skipOrFail('login did not return a valid token')
      return
    }

    await page.addInitScript((rawToken) => {
      window.sessionStorage.setItem('token', rawToken)
      window.localStorage.removeItem('token')
    }, token)

    await page.goto('/menu')
    await expect(page.locator('.menu-page')).toBeVisible()

    const productCard = page.locator('.product-card').filter({ hasText: targetProduct.name }).first()
    await expect(productCard).toBeVisible()
    await productCard.locator('.actions .el-button').last().click()

    await expect(page.locator('.cart-bar')).toBeVisible()
    await page.locator('.cart-bar').click()

    await expect(page).toHaveURL(/\/cart$/)
    await expect
      .poll(async () => page.locator('.cart-item').count(), {
        message: 'expected cart list to contain at least one item'
      })
      .toBeGreaterThan(0)
  })
})

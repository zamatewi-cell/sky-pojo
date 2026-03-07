import { expect, test } from '@playwright/test'

type Product = {
  id: number
  name: string
  description: string
  image: string
  price: number
}

const mockCategories = [{ id: 501, name: 'Mock Category' }]
const mockProductsByCategory: Record<number, Product[]> = {
  501: [
    {
      id: 6001,
      name: 'Mock Beef Bowl',
      description: 'Mocked by Playwright route',
      image: 'https://example.com/mock-beef-bowl.jpg',
      price: 28
    }
  ]
}

const success = (data: unknown) => ({
  status: 200,
  contentType: 'application/json',
  body: JSON.stringify({
    code: 200,
    data
  })
})

test.describe('User H5 mock flow', () => {
  test.beforeEach(async ({ page }) => {
    await page.route('**/user/category/list**', async (route) => {
      await route.fulfill(success(mockCategories))
    })

    await page.route('**/user/product/list**', async (route) => {
      const url = new URL(route.request().url())
      const categoryId = Number(url.searchParams.get('categoryId') || 0)
      const data = mockProductsByCategory[categoryId] || []
      await route.fulfill(success(data))
    })
  })

  test('menu page renders mocked category/product @mock', async ({ page }) => {
    await page.goto('/menu')

    await expect(page.locator('.menu-page')).toBeVisible()
    await expect(page.locator('.category-item')).toHaveCount(1)
    await expect(page.locator('.category-item').first()).toContainText('Mock Category')
    await expect(page.locator('.product-card')).toHaveCount(1)
    await expect(page.locator('.product-card').first()).toContainText('Mock Beef Bowl')
  })

  test('search page uses mocked results and can return menu @mock', async ({ page }) => {
    await page.goto('/search')

    await expect(page.locator('.search-page')).toBeVisible()
    const searchInput = page.locator('.search-page input').first()
    await searchInput.fill('Mock')

    await expect(page.locator('.result-item')).toHaveCount(1)
    await expect(page.locator('.result-item').first()).toContainText('Mock Beef Bowl')

    await page.locator('.result-item .el-button').first().click()
    await expect(page).toHaveURL(/\/menu$/)
    await expect(page.locator('.menu-page')).toBeVisible()
  })
})

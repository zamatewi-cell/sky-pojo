import { expect, test, type APIRequestContext, type Page } from '@playwright/test'
import { skipOrFail } from './utils/runtime-mode'

const apiBase = process.env.PW_API_BASE_URL || 'http://127.0.0.1:8080'

type UserCredentials = {
  username: string
  password: string
  phone: string
  nickname: string
}

const randomPhone = () => `13${Math.floor(Math.random() * 1_000_000_000).toString().padStart(9, '0')}`

const authHeaders = (token: string) => ({
  Authorization: `Bearer ${token}`
})

const ensureBackendReady = async (request: APIRequestContext) => {
  let response
  try {
    response = await request.get(`${apiBase}/user/category/list?merchantId=1`)
  } catch (error) {
    skipOrFail(`backend is not reachable at ${apiBase}: ${String(error)}`)
    return
  }
  if (!response.ok()) {
    skipOrFail(`backend category endpoint is unavailable: ${response.status()}`)
  }
}

const registerAndLogin = async (
  request: APIRequestContext
): Promise<{ token: string; credentials: UserCredentials }> => {
  const timestamp = Date.now()
  const credentials: UserCredentials = {
    username: `e2e_user_${timestamp}`,
    password: 'e2ePass123',
    phone: randomPhone(),
    nickname: 'E2E User'
  }

  const registerResp = await request.post(`${apiBase}/user/register`, { data: credentials })
  if (!registerResp.ok()) {
    skipOrFail(`register endpoint failed: ${registerResp.status()}`)
    throw new Error('register failed')
  }

  const registerBody = await registerResp.json()
  if (registerBody?.code !== 200) {
    skipOrFail(`register failed: ${registerBody?.message || registerBody?.msg || 'unknown error'}`)
    throw new Error('register failed')
  }

  const loginResp = await request.post(`${apiBase}/user/login`, {
    data: {
      username: credentials.username,
      password: credentials.password
    }
  })
  if (!loginResp.ok()) {
    skipOrFail(`login endpoint failed: ${loginResp.status()}`)
    throw new Error('login failed')
  }

  const loginBody = await loginResp.json()
  const token = loginBody?.data?.token
  if (!token) {
    skipOrFail('login did not return token')
    throw new Error('token missing')
  }

  return { token, credentials }
}

const setLoginToken = async (page: Page, token: string) => {
  await page.addInitScript((rawToken) => {
    window.sessionStorage.setItem('token', rawToken)
    window.localStorage.removeItem('token')
  }, token)
}

test.describe('User H5 user-center flow @integration', () => {
  test('address create flow', async ({ page, request }) => {
    await ensureBackendReady(request)
    const { token } = await registerAndLogin(request)
    await setLoginToken(page, token)

    await page.goto('/address/edit')
    await expect(page.locator('.address-edit-page')).toBeVisible()

    const inputs = page.locator('.address-edit-page input')
    await inputs.nth(0).fill('E2E Tester')
    await inputs.nth(1).fill('13800000000')
    await inputs.nth(2).fill('Shanghai')
    await inputs.nth(3).fill('Shanghai')
    await inputs.nth(4).fill('Pudong')
    await page.locator('.address-edit-page textarea').fill('No.1 E2E Road')
    await inputs.nth(5).fill('Home')

    await page.locator('.edit-footer .el-button').click()
    await expect(page).toHaveURL(/\/address/)
    await expect(page.locator('.address-page')).toBeVisible()
    await expect(page.locator('.address-card').first()).toContainText('E2E Tester')
  })

  test('coupon receive flow', async ({ page, request }) => {
    await ensureBackendReady(request)
    const { token } = await registerAndLogin(request)
    await setLoginToken(page, token)

    await page.goto('/coupon')
    await expect(page.locator('.coupon-page')).toBeVisible()

    const receiveButton = page.locator('.coupon-card .el-button:not(.is-disabled)').first()
    if ((await receiveButton.count()) === 0) {
      skipOrFail('no receivable coupon in current environment')
      return
    }

    await receiveButton.click()

    await expect
      .poll(async () => {
        const myResp = await request.get(`${apiBase}/user/coupon/my`, { headers: authHeaders(token) })
        if (!myResp.ok()) return 0
        const body = await myResp.json()
        const list = Array.isArray(body?.data) ? body.data : []
        return list.length
      })
      .toBeGreaterThan(0)
  })

  test('settings profile + password flow', async ({ page, request }) => {
    await ensureBackendReady(request)
    const { token, credentials } = await registerAndLogin(request)
    await setLoginToken(page, token)

    await page.goto('/settings')
    await expect(page.locator('.settings-page')).toBeVisible()

    const profileBlock = page.locator('.settings-page .block').nth(0)
    const profileInputs = profileBlock.locator('input')
    await profileInputs.nth(0).fill('E2E Nickname')
    await profileInputs.nth(1).fill(credentials.phone)
    await profileBlock.locator('.el-button').first().click()

    const passwordBlock = page.locator('.settings-page .block').nth(1)
    const passwordInputs = passwordBlock.locator('input[type="password"]')
    await passwordInputs.nth(0).fill(credentials.password)
    await passwordInputs.nth(1).fill('e2ePass456')
    await passwordInputs.nth(2).fill('e2ePass456')
    await passwordBlock.locator('.el-button').first().click()

    await expect
      .poll(async () => {
        const loginResp = await request.post(`${apiBase}/user/login`, {
          data: {
            username: credentials.username,
            password: 'e2ePass456'
          }
        })
        if (!loginResp.ok()) return false
        const body = await loginResp.json()
        return Boolean(body?.data?.token)
      })
      .toBeTruthy()
  })
})

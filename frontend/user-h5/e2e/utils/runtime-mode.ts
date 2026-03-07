import { test } from '@playwright/test'

const isBackendRequired = process.env.PW_REQUIRE_BACKEND === 'true'

export const skipOrFail = (message: string) => {
  if (isBackendRequired) {
    throw new Error(message)
  }

  test.skip(true, message)
}

import { spawnSync } from 'node:child_process'

const env = {
  ...process.env,
  PW_REQUIRE_BACKEND: 'true'
}

const result =
  process.platform === 'win32'
    ? spawnSync(
        'cmd.exe',
        ['/d', '/s', '/c', 'npx playwright test e2e --grep @integration --reporter=line'],
        { stdio: 'inherit', env }
      )
    : spawnSync(
        'npx',
        ['playwright', 'test', 'e2e', '--grep', '@integration', '--reporter=line'],
        { stdio: 'inherit', env }
      )

if (typeof result.status === 'number') {
  process.exit(result.status)
}

if (result.error) {
  console.error(`[e2e:integration:strict] failed to start: ${result.error.message}`)
}

process.exit(1)

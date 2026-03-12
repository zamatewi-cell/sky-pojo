@echo off
setlocal

for /f "tokens=1" %%I in ('wsl -d Ubuntu -u zrx-pc -- hostname -I') do set "WSL_IP=%%I"
for /f "usebackq delims=" %%T in (`wsl -d Ubuntu -u zrx-pc -- python3 -c "import json; print(json.load(open('/home/zrx-pc/.openclaw/openclaw.json'))['gateway']['auth']['token'])"`) do set "TOKEN=%%T"

if not defined WSL_IP (
  echo Failed to resolve WSL IP.
  pause
  exit /b 1
)

if not defined TOKEN (
  echo Failed to resolve OpenClaw token.
  pause
  exit /b 1
)

start "" "http://%WSL_IP%:18789/#token=%TOKEN%"

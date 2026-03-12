@echo off
setlocal
start "" /min wsl -d Ubuntu -u zrx-pc -- bash -lc "systemctl --user start openclaw-gateway.service openclaw-wsl-bridge.service >/dev/null 2>&1 || true; exec tail -f /dev/null"

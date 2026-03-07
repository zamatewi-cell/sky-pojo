param(
  [string]$HostName = $env:DB_HOST,
  [int]$Port = $(if ($env:DB_PORT) { [int]$env:DB_PORT } else { 3306 }),
  [string]$Database = $(if ($env:DB_NAME) { $env:DB_NAME } else { "sky_delivery_pm" }),
  [string]$Username = $(if ($env:DB_USERNAME) { $env:DB_USERNAME } else { "root" }),
  [string]$Password = $env:DB_PASSWORD
)

$scriptPath = Join-Path $PSScriptRoot "..\backend\sql\demo_data.sql"
$scriptPath = (Resolve-Path $scriptPath).Path

if (-not (Get-Command mysql -ErrorAction SilentlyContinue)) {
  Write-Error "未找到 mysql 客户端，请先安装 MySQL Client 并加入 PATH。"
  exit 1
}

if ([string]::IsNullOrWhiteSpace($Password)) {
  Write-Error "请设置 DB_PASSWORD 环境变量或通过 -Password 参数传入数据库密码。"
  exit 1
}

Write-Output "正在导入演示数据: $scriptPath"
& mysql -h $HostName -P $Port -u $Username "-p$Password" $Database -e "source $scriptPath;"

if ($LASTEXITCODE -ne 0) {
  Write-Error "演示数据导入失败。"
  exit $LASTEXITCODE
}

Write-Output "演示数据导入完成。"

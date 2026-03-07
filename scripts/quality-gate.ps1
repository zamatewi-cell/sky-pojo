param(
    [switch]$RunE2E,
    [switch]$SkipApiSmoke
)

$ErrorActionPreference = 'Stop'

function Invoke-Step {
    param(
        [string]$Name,
        [scriptblock]$Action
    )
    Write-Host ""
    Write-Host "==> $Name" -ForegroundColor Cyan
    & $Action
}

$repoRoot = Split-Path -Parent $PSScriptRoot
$backendDir = Join-Path $repoRoot "backend"
$userH5Dir = Join-Path $repoRoot "frontend\\user-h5"
$mavenCmd = Join-Path $repoRoot "maven\\bin\\mvn.cmd"

Invoke-Step -Name "Backend compile (skip tests)" -Action {
    Push-Location $backendDir
    try {
        & $mavenCmd -pl sky-server -am -DskipTests compile
    } finally {
        Pop-Location
    }
}

if (-not $SkipApiSmoke) {
    Invoke-Step -Name "API smoke check" -Action {
        $category = Invoke-RestMethod -Uri 'http://localhost:8080/user/category/list?merchantId=1' -Method Get
        if ($category.code -ne 200) {
            throw "Category API smoke failed: code=$($category.code), message=$($category.message)"
        }

        $product = Invoke-RestMethod -Uri 'http://localhost:8080/user/product/recommend?limit=6' -Method Get
        if ($product.code -ne 200) {
            throw "Product API smoke failed: code=$($product.code), message=$($product.message)"
        }
    }
}

Invoke-Step -Name "User H5 build (vite)" -Action {
    Push-Location $userH5Dir
    try {
        & npx vite build --mode development
    } finally {
        Pop-Location
    }
}

if ($RunE2E) {
    Invoke-Step -Name "User H5 Playwright smoke" -Action {
        Push-Location $userH5Dir
        try {
            & npx playwright test e2e/smoke.spec.ts
        } finally {
            Pop-Location
        }
    }
}

Write-Host ""
Write-Host "Quality gate passed." -ForegroundColor Green

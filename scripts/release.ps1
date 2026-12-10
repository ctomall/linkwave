# 一键发版：改版本号 → 本地签名构建 → 提交 → 打 tag → 触发 CI → 等待 Release
#
# 用法：
#   pwsh -File scripts\release.ps1 1.3.0 "fix(ui): 玻璃修复与安全区" -Notes "P0 批次"
#
# 前置：local.properties 里配好 sdk.dir；环境变量需有 LINKWAVE_* 签名参数（见下）

param(
    [Parameter(Mandatory = $true)][string]$Version,
    [Parameter(Mandatory = $true)][string]$Message,
    [string]$Notes = ""
)

$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot
Set-Location $root

$versionCode = [int](($Version -split '\.')[-1]) + 2   # 1.3.0 -> 3+2=5 的主版本偏移，保证单调递增
$gradleFile = Join-Path $root "app\build.gradle.kts"
$content = [IO.File]::ReadAllText($gradleFile)

$current = [regex]::Match($content, 'versionCode = (\d+)').Groups[1].Value
$newCode = [int]$current + 1
$content = [regex]::Replace($content, 'versionCode = \d+', "versionCode = $newCode")
$content = [regex]::Replace($content, 'versionName = "[^"]+"', "versionName = `"$Version`"")
[IO.File]::WriteAllText($gradleFile, $content, (New-Object Text.UTF8Encoding($false)))
Write-Host "versionCode=$newCode versionName=$Version"

$env:JAVA_HOME = 'E:\dev\jdk17\jdk-17.0.21+9'
$env:GRADLE_USER_HOME = 'E:\dev\gradle-home'
$env:ANDROID_HOME = 'E:\dev\android-sdk'

$gradle = Get-ChildItem "$env:GRADLE_USER_HOME\wrapper\dists\gradle-8.14.3-all" -Directory -ErrorAction SilentlyContinue |
    ForEach-Object { Join-Path $_.FullName "gradle-8.14.3\bin\gradle.bat" } | Where-Object { Test-Path $_ } | Select-Object -First 1
if (-not $gradle) { $gradle = "gradlew.bat" }

& $gradle -p $root :app:assembleRelease --no-daemon --console=plain 2>&1 |
    Select-String -Pattern "^e:|FAILED|BUILD " | Out-String -Width 160

$apk = Join-Path $root "app\build\outputs\apk\release\app-release.apk"
if (-not (Test-Path $apk)) { throw "APK 未生成" }
New-Item -ItemType Directory -Force -Path (Join-Path $root "dist") | Out-Null
Copy-Item $apk (Join-Path $root "dist\linkwave-$Version.apk") -Force
Write-Host ("APK {0:N1} MB" -f ((Get-Item $apk).Length / 1MB))

git add -A
git commit -m $Message
git push origin master
git tag -a "v$Version" -m "Linkwave $Version $Notes"
git push origin "v$Version"

$gh = 'C:\Program Files\GitHub CLI\gh.exe'
& $gh run list --repo ctomall/linkwave --limit 1 | Out-String -Width 120
Write-Host "已触发 CI；用 gh run watch 等待 Release，然后核对 /releases/latest 的 tag 与 assets。"

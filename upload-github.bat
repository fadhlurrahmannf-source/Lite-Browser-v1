@echo off
setlocal
cd /d "%~dp0"
title Upload LiteBrowser ke GitHub
where git >nul 2>nul || (echo [!] Git belum terinstall. Download: https://git-scm.com/download/win & pause & exit /b)
where gh  >nul 2>nul || (echo [!] GitHub CLI belum terinstall. Download: https://cli.github.com & pause & exit /b)
gh auth status >nul 2>nul || gh auth login -w -p https
set /p REPO=Nama repo [LiteBrowser]: 
if "%REPO%"=="" set REPO=LiteBrowser
if not exist .git (git init -b main >nul)
git config user.name  >nul 2>nul || git config user.name "LiteBrowser"
git config user.email >nul 2>nul || git config user.email "lite@users.noreply.github.com"
git add -A
git commit -m "update LiteBrowser" >nul 2>nul
git remote get-url origin >nul 2>nul || gh repo create %REPO% --public --source=. --remote=origin
git push -u origin main
if errorlevel 1 (echo [!] Push gagal. & pause & exit /b)
echo.
echo [OK] Terupload. GitHub lagi build APK (~5 menit)...
timeout /t 15 >nul
gh run watch --exit-status
echo Mengunduh APK...
if exist apk rmdir /s /q apk
gh run download -n LiteBrowser-apk -D apk && (echo [OK] APK ada di folder "apk" & start "" apk) || (echo [!] Build gagal. Buka tab Actions di GitHub untuk lihat error.)
pause

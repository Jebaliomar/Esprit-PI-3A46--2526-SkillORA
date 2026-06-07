@echo off
echo ========================================
echo Clearing Symfony Cache
echo ========================================
echo.

REM Stop any running PHP processes
taskkill /F /IM php.exe 2>nul

REM Remove cache directories
echo Removing cache directories...
if exist var\cache\dev rmdir /s /q var\cache\dev
if exist var\cache\prod rmdir /s /q var\cache\prod
if exist var\cache\test rmdir /s /q var\cache\test

REM Recreate cache directory structure
echo Recreating cache directories...
mkdir var\cache\dev 2>nul
mkdir var\cache\prod 2>nul
mkdir var\log 2>nul

REM Warmup cache
echo.
echo Warming up cache...
php bin\console cache:warmup --env=dev

echo.
echo ========================================
echo Cache cleared successfully!
echo ========================================
pause

@echo off

title Kranthi Nursing Home - Database Backup

echo ==========================================
echo   KRANTHI NURSING HOME DATABASE BACKUP
echo ==========================================

set "BACKUP_DIR=%~dp0database-backup"

if not exist "%BACKUP_DIR%" mkdir "%BACKUP_DIR%"

for /f %%i in ('powershell -NoProfile -Command "Get-Date -Format yyyy-MM-dd_HH-mm-ss"') do set "BACKUP_DATE=%%i"

set "BACKUP_FILE=%BACKUP_DIR%\kranthi_backup_%BACKUP_DATE%.sql"

echo.
echo Starting database backup...
echo.

"C:\Program Files\MySQL\MySQL Server 8.0\bin\mysqldump.exe" -u root -p kranthi_nursing_home --result-file="%BACKUP_FILE%"

if errorlevel 1 (
    echo.
    echo ERROR: Database backup failed!
    if exist "%BACKUP_FILE%" del "%BACKUP_FILE%"
    pause
    exit /b 1
)

echo.
echo ==========================================
echo   BACKUP COMPLETED SUCCESSFULLY!
echo ==========================================
echo.
echo Backup location:
echo %BACKUP_FILE%

pause
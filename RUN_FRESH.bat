@echo off
echo.
echo ╔════════════════════════════════════════╗
echo ║   FRESH START - Gold Diggers           ║
echo ╚════════════════════════════════════════╝
echo.
echo This deletes old compiled files and recompiles fresh.
echo.

cd /d "%~dp0"

echo [1/2] Clearing old compiled files...
if exist target (
    rmdir /s /q target 2>nul
    if exist target (
        echo WARNING: Could not delete target folder (OneDrive lock)
        echo Trying to continue anyway...
    ) else (
        echo SUCCESS: Old files cleared
    )
) else (
    echo No old files to clear
)

echo.
echo [2/2] Compiling and running...
echo.

mvn compile exec:java -Dexec.mainClass="com.golddiggers.Main"

if %errorlevel% equ 0 (
    echo.
    echo ════════════════════════════════════════
    echo Game closed successfully!
    echo ════════════════════════════════════════
) else (
    echo.
    echo ════════════════════════════════════════
    echo ERROR: Could not start game
    echo ════════════════════════════════════════
    echo.
    echo Try running: RUN_AS_ADMIN.bat
    echo (Right-click → "Run as administrator")
    echo.
)

pause

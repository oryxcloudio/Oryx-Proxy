@echo off
setlocal
cd /d "%~dp0"

echo ============================================
echo        Oryx Proxy v3.3.3 - Windows PC Builder
echo ============================================
echo.

if not exist build mkdir build

set "MINGW_DIR="
set "VS_VCVARS="

:: 1. Check if MSVC (cl.exe) is already in PATH
where cl >nul 2>nul
if %errorlevel%==0 goto :build_msvc

:: 2. Check Visual Studio via vswhere.exe
set "VSWHERE=%ProgramFiles(x86)%\Microsoft Visual Studio\Installer\vswhere.exe"
if exist "%VSWHERE%" (
    for /f "usebackq tokens=*" %%I in (`"%VSWHERE%" -latest -products * -requires Microsoft.VisualStudio.Component.VC.Tools.x86.x64 -property installationPath`) do call :check_vs "%%I"
)
if defined VS_VCVARS (
    echo Found Visual Studio...
    call "%VS_VCVARS%" >nul
    where cl >nul 2>nul
    if not errorlevel 1 goto :build_msvc
)

:: 3. Check if MinGW (g++.exe) is already in PATH
where g++ >nul 2>nul
if %errorlevel%==0 goto :build_mingw_path

:: 4. Search WinGet Packages & common MinGW folders (safe with ! in username)
call :scan_mingw
if defined MINGW_DIR goto :build_mingw_dir

:: 5. Not found -> Auto-install WinLibs via winget (--source winget)
echo [INFO] C++ compiler not found. Installing MinGW-w64 (WinLibs)...
echo.
winget install -e --id BrechtSanders.WinLibs.POSIX.UCRT --source winget --accept-package-agreements --accept-source-agreements
echo.
call :scan_mingw
if defined MINGW_DIR goto :build_mingw_dir

echo.
echo [ERROR] Compiler still not found after installation attempt.
echo Please check your internet connection and run build.bat again.
echo.
pause
exit /b 1

:scan_mingw
for /d %%P in ("%LOCALAPPDATA%\Microsoft\WinGet\Packages\BrechtSanders*") do (
    call :check_mingw "%%~P\mingw64\bin"
    call :check_mingw "%%~P\mingw32\bin"
)
for /d %%P in ("%ProgramFiles%\WinLibs*") do call :check_mingw "%%~P\mingw64\bin"
call :check_mingw "%LOCALAPPDATA%\Microsoft\WinGet\Links"
call :check_mingw "C:\msys64\ucrt64\bin"
call :check_mingw "C:\msys64\mingw64\bin"
call :check_mingw "C:\msys64\clang64\bin"
call :check_mingw "C:\mingw64\bin"
call :check_mingw "C:\WinLibs\mingw64\bin"
call :check_mingw "C:\MinGW\bin"
goto :eof

:check_mingw
if defined MINGW_DIR goto :eof
if exist "%~1\g++.exe" set "MINGW_DIR=%~1"
goto :eof

:check_vs
if defined VS_VCVARS goto :eof
if exist "%~1\VC\Auxiliary\Build\vcvars64.bat" set "VS_VCVARS=%~1\VC\Auxiliary\Build\vcvars64.bat"
goto :eof

:build_msvc
echo [MSVC] Compiling resources (src\app.rc)...
rc /nologo /I . /fo build\app.res src\app.rc
if errorlevel 1 (
    echo [ERROR] Resource compilation failed!
    pause
    exit /b 1
)
echo [MSVC] Compiling OryxProxy.exe...
cl /nologo /std:c++17 /O2 /EHsc /DUNICODE /D_UNICODE /utf-8 ^
   src\main.cpp build\app.res ^
   /Fe:build\OryxProxy.exe ^
   /link /SUBSYSTEM:WINDOWS gdiplus.lib shell32.lib wininet.lib ws2_32.lib user32.lib gdi32.lib ole32.lib advapi32.lib comdlg32.lib
if errorlevel 1 (
    echo [ERROR] C++ compilation failed!
    pause
    exit /b 1
)
if exist main.obj del /q main.obj
goto :done

:build_mingw_dir
echo Found MinGW at: %MINGW_DIR%
set "PATH=%MINGW_DIR%;%PATH%"

:build_mingw_path
echo [MinGW] Compiling resources (src\app.rc)...
windres -I . src\app.rc -O coff -o build\app.res
if errorlevel 1 (
    echo [ERROR] Resource compilation failed!
    pause
    exit /b 1
)
echo [MinGW] Compiling OryxProxy.exe...
g++ -std=c++17 -O2 -mwindows -municode -DUNICODE -D_UNICODE ^
    src\main.cpp build\app.res ^
    -o build\OryxProxy.exe ^
    -lgdiplus -lshell32 -lwininet -lws2_32 -lole32 -luser32 -lgdi32 -ladvapi32 -lcomdlg32 -static -static-libgcc -static-libstdc++
if errorlevel 1 (
    echo [ERROR] C++ compilation failed!
    pause
    exit /b 1
)

:done
echo.
echo ============================================
echo   SUCCESS! Built: build\OryxProxy.exe
echo ============================================
echo.
if exist build\OryxProxy.exe explorer /select,"%CD%\build\OryxProxy.exe"
pause
exit /b 0

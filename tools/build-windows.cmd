@echo off
setlocal
cd /d "%~dp0.."
if not exist build mkdir build
where cl.exe >nul 2>nul
if errorlevel 1 (
  pushd "%ProgramFiles(x86)%\Microsoft Visual Studio\Installer" || exit /b 1
  for /f "usebackq tokens=*" %%i in (`vswhere.exe -latest -products * -requires Microsoft.VisualStudio.Component.VC.Tools.x86.x64 -property installationPath`) do call "%%i\Common7\Tools\VsDevCmd.bat" -arch=x64 -host_arch=x64
  popd
)
where cl.exe >nul 2>nul || exit /b 1
pushd build
cl /nologo /MT /EHsc /std:c++17 ..\native\backdrop_policy_test.cpp /Fe:policy.exe || exit /b 1
policy.exe || exit /b 1
cl /nologo /MT /EHsc /std:c++17 /DUNICODE /D_UNICODE ..\native\backdrop_apply_test.cpp /Fe:apply.exe /link user32.lib gdi32.lib dcomp.lib ole32.lib dwmapi.lib advapi32.lib || exit /b 1
apply.exe || exit /b 1
cl /nologo /LD /MT /EHsc /std:c++17 /W4 /DUNICODE /D_UNICODE ..\native\probe.cpp /link user32.lib gdi32.lib dcomp.lib ole32.lib dwmapi.lib advapi32.lib /OUT:liqwig-glass.dll || exit /b 1
dumpbin /exports liqwig-glass.dll | findstr /C:"Java_LiquidGlassNativeProbe_snapshot" || exit /b 1
popd
python tools\package.py --port614
exit /b %errorlevel%

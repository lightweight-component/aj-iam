@echo off
setlocal
pushd "%~dp0.." || exit /b 1
call npm run sync:widget -- %*
set "result=%errorlevel%"
popd
exit /b %result%

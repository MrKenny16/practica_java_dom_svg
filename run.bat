@echo off
call build.bat
if errorlevel 1 exit /b %errorlevel%
java -cp out svgviewer.Main %*

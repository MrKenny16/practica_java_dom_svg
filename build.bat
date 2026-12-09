@echo off
if not exist out mkdir out
javac -encoding UTF-8 -d out src\svgviewer\*.java src\svgviewer\model\*.java src\svgviewer\parser\*.java src\svgviewer\ui\*.java
exit /b %errorlevel%

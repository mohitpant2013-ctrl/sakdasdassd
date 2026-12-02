@echo off
rem Needs JDK 8 on JAVA_HOME. First run downloads Forge + Minecraft (slow, once).
call gradlew.bat build
echo.
echo Jar: build\libs\deftcull-1.16.5-1.0.0.jar
pause

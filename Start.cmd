@echo off
cd /d "%~dp0"
set "STUDIO=%ProgramFiles%\Android\Android Studio"
set "JAVA=%STUDIO%\jbr\bin\java.exe"
set "JDBC=%STUDIO%\plugins\gemini\lib\sqlite-jdbc-3.43.0.0.jar"
if not exist "%JAVA%" set "JAVA=java"
if not exist "%JDBC%" set "JDBC=sqlite-jdbc.jar"
if not exist "%JDBC%" (
 echo SQLite JDBC driver missing. See README.md.
 pause
 exit /b 1
)
"%JAVA%" -cp "%JDBC%" Parking.java --open
if errorlevel 1 pause

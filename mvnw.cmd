@REM Maven Wrapper script for Windows
@REM Downloads Maven if needed and runs it

@echo off
setlocal

set "MAVEN_WRAPPER_PROPERTIES=.mvn\wrapper\maven-wrapper.properties"
set "MAVEN_HOME=%USERPROFILE%\.m2\wrapper\dists"

for /f "tokens=1,* delims==" %%a in ('findstr "distributionUrl" "%MAVEN_WRAPPER_PROPERTIES%"') do set "DIST_URL=%%b"

for %%i in ("%DIST_URL%") do set "DIST_FILE=%%~ni"

set "MAVEN_DIR=%MAVEN_HOME%\%DIST_FILE%"

if not exist "%MAVEN_DIR%" (
    echo Downloading Maven from %DIST_URL%...
    mkdir "%MAVEN_DIR%"
    powershell -Command "Invoke-WebRequest -Uri '%DIST_URL%' -OutFile '%MAVEN_DIR%\maven.zip'"
    powershell -Command "Expand-Archive -Path '%MAVEN_DIR%\maven.zip' -DestinationPath '%MAVEN_DIR%'"
    del "%MAVEN_DIR%\maven.zip"
)

for /r "%MAVEN_DIR%" %%f in (mvn.cmd) do set "MVN_CMD=%%f"

"%MVN_CMD%" %*

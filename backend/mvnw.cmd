@REM Maven Wrapper for Windows
@echo off
set MAVEN_PROJECTBASEDIR=%~dp0
set MAVEN_WRAPPER_PROPERTIES=%MAVEN_PROJECTBASEDIR%.mvn\wrapper\maven-wrapper.properties
set MAVEN_USER_HOME=%USERPROFILE%\.m2
set MAVEN_DIST_DIR=%MAVEN_USER_HOME%\wrapper\dists

@REM Read distribution URL
for /f "tokens=2 delims==" %%a in ('findstr /r "^distributionUrl" "%MAVEN_WRAPPER_PROPERTIES%"') do set DIST_URL=%%a

@REM Extract filename
for %%i in (%DIST_URL%) do set DIST_FILE=%%~nxi
for %%i in (%DIST_FILE%) do set DIST_FOLDER=%%~ni
set DIST_FOLDER=%DIST_FOLDER:-bin=%

set MAVEN_HOME=%MAVEN_DIST_DIR%\%DIST_FOLDER%

if not exist "%MAVEN_HOME%" (
    if not exist "%MAVEN_DIST_DIR%" mkdir "%MAVEN_DIST_DIR%"
    echo Downloading Maven from: %DIST_URL%
    powershell -Command "Invoke-WebRequest -Uri '%DIST_URL%' -OutFile '%MAVEN_DIST_DIR%\%DIST_FILE%'"
    powershell -Command "Expand-Archive -Path '%MAVEN_DIST_DIR%\%DIST_FILE%' -DestinationPath '%MAVEN_DIST_DIR%'"
    del "%MAVEN_DIST_DIR%\%DIST_FILE%"
)

set MVN_CMD=%MAVEN_HOME%\bin\mvn.cmd
if not exist "%MVN_CMD%" (
    for /r "%MAVEN_DIST_DIR%" %%f in (mvn.cmd) do set MVN_CMD=%%f
)

"%MVN_CMD%" %*

@echo off

REM
if "%~1"=="" (
    echo BLAD: Musisz podac port!
    echo Uzycie: start.bat ^<PORT^>
    echo Przyklad: start.bat 8080
    exit /b 1
)

REM
set PORT=%1

echo Uruchamianie Stock Market API na porcie %PORT%...
REM
docker compose up --build


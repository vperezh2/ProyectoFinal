@echo off
cd /d %~dp0
if not exist lib\mysql-connector-j.jar (
  echo Falta lib\mysql-connector-j.jar
  echo Descargue MySQL Connector/J y copie el jar en la carpeta lib.
  pause
  exit /b
)
java -cp "dist\POSRetail.jar;lib\mysql-connector-j.jar" posretail.Main
pause

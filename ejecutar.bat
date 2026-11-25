@echo off
rem Ejecuta el juego (o la clase indicada, como el ejecutar.bat del kit). Compilar antes con compilar.bat.
rem Debe correr desde esta carpeta para encontrar datos\
cd /d "%~dp0"
if "%~1"=="" (
    java -cp out juego.Main
) else (
    java -cp out %1
)

@echo off
rem Ejecuta el verificador del kit (Lista, Pila y Cola propias) y la bateria de pruebas del equipo.
cd /d "%~dp0"
chcp 65001 >nul
echo === Verificador del kit ===
java -Dstdout.encoding=UTF-8 -cp out verificador.PruebaMisEstructuras
echo.
java -Dstdout.encoding=UTF-8 -cp out pruebas.PruebaEstructuras

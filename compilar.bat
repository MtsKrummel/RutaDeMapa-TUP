@echo off
rem Compila de cero el kit de la catedra y el juego en la carpeta out (Java 11 o superior).
rem (El compilar.bat original del kit falla si la ruta tiene espacios; este usa rutas relativas.)
cd /d "%~dp0"
if exist out rmdir /s /q out
mkdir out
javac --release 11 -encoding UTF-8 -d out -sourcepath src ^
  src\contratos\*.java src\motor\*.java src\ui\*.java src\entidades\*.java src\fisica\*.java ^
  src\estructuras\*.java src\provisorio\*.java src\verificador\*.java src\demo\*.java ^
  src\arboles\*.java src\tokens\*.java src\grafos\*.java src\markov\*.java ^
  src\juego\reglas\*.java src\persistencia\*.java src\juego\pantallas\*.java src\juego\*.java src\pruebas\*.java
if errorlevel 1 (
  echo.
  echo *** Error de compilacion ***
  exit /b 1
)
echo Compilacion OK. Para jugar: ejecutar.bat   Para las pruebas: probar.bat

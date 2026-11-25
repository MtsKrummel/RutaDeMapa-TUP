#!/bin/sh
# Compila de cero el kit de la catedra y el juego en la carpeta out (Java 11 o superior).
cd "$(dirname "$0")" || exit 1
rm -rf out
mkdir out
find src -name "*.java" > fuentes.txt
javac --release 11 -encoding UTF-8 -d out -sourcepath src @fuentes.txt
estado=$?
rm -f fuentes.txt
if [ $estado -ne 0 ]; then
  echo "*** Error de compilacion ***"
  exit 1
fi
echo "Compilacion OK. Para jugar: ./ejecutar.sh   Para las pruebas: ./probar.sh"

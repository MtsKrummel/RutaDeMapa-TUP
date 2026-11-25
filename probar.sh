#!/bin/sh
cd "$(dirname "$0")" || exit 1
echo "=== Verificador del kit ==="
java -cp out verificador.PruebaMisEstructuras
echo
java -cp out pruebas.PruebaEstructuras

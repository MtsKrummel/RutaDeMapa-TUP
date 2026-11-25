#!/bin/sh
cd "$(dirname "$0")" || exit 1
if [ -z "$1" ]; then
  java -cp out juego.Main
else
  java -cp out "$1"
fi

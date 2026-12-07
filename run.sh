#!/bin/sh
cd "$(dirname "$0")" || exit 1
mkdir -p out
javac -d out -sourcepath src/main/java src/main/java/lu/uni/modelling/monopoly/Main.java && java -cp out lu.uni.modelling.monopoly.Main "$@"

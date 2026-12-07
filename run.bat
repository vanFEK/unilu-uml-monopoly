@echo off
cd /d "%~dp0"
if not exist out mkdir out
javac -d out -sourcepath src\main\java src\main\java\lu\uni\modelling\monopoly\Main.java
if errorlevel 1 exit /b 1
java -cp out lu.uni.modelling.monopoly.Main %*

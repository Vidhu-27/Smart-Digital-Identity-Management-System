@echo off
dir /s /b src\*.java > sources.txt
javac -cp "lib/*" -d target @sources.txt
echo Compilation complete

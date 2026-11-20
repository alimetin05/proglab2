@echo off
if exist out rmdir /s /q out
mkdir out

javac -d out src\util\*.java src\exception\*.java src\body\*.java src\terrain\*.java src\command\*.java src\model\*.java src\ui\*.java src\engine\*.java
if %errorlevel% neq 0 exit /b %errorlevel%

set HARITA=%1
if "%HARITA%"=="" set HARITA=harita.txt

set KOMUTLAR=%2
if "%KOMUTLAR%"=="" set KOMUTLAR=komutlar.txt

java -cp out engine.Main "%HARITA%" "%KOMUTLAR%" %3

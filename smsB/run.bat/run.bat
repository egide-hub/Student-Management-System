@echo off
echo Compiling fixed MainPage...
javac -cp "lib/mysql-connector-java-9.6.0.jar;." src\*.java -d bin

echo.
echo Running Student Management System...
java -cp "bin;lib/mysql-connector-java-9.6.0.jar" LoginPage
pause
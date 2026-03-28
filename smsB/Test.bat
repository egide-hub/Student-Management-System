@echo off
echo Testing MySQL JDBC Driver...
echo.

echo Compiling test...
javac -cp "lib/mysql-connector-java-9.6.0.jar;." src/TestDriver.java

if %errorlevel% neq 0 (
    echo Compilation failed!
    pause
    exit /b
)

echo.
echo Running test...
java -cp "src;lib/mysql-connector-java-9.6.0.jar" TestDriver

echo.
pause
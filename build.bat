@echo off
echo ========================================
echo  HOSPITAL MANAGEMENT SYSTEM - BUILD
echo ========================================
echo.

set MYSQL_JAR=mysql-connector-j-8.0.33.jar
if exist "mysql-connector-java-8.0.33.jar" (
    set MYSQL_JAR=mysql-connector-java-8.0.33.jar
) else (
    if not exist "mysql-connector-j-8.0.33.jar" (
        echo ERROR: MySQL Connector JAR not found!
        echo Please download MySQL Connector from:
        echo https://dev.mysql.com/downloads/connector/j/
        echo.
        echo Or download directly:
        powershell -Command "Invoke-WebRequest -Uri 'https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/8.0.33/mysql-connector-j-8.0.33.jar' -OutFile 'mysql-connector-j-8.0.33.jar'"
        set MYSQL_JAR=mysql-connector-j-8.0.33.jar
        echo.
    )
)

echo Step 1: Compiling all Java files...
echo.

javac -cp ".;%MYSQL_JAR%" *.java

if %ERRORLEVEL% EQU 0 (
    echo ✓ Compilation successful!
    echo.
    echo ========================================
    echo  BUILD COMPLETE!
    echo ========================================
    echo.
    echo Next steps:
    echo 1. Ensure MySQL server is running
    echo 2. Create database: CREATE DATABASE hospital;
    echo 3. Run schema: mysql -u root -p hospital ^< hospital_database_schema.sql
    echo 4. Test connection: java -cp ".;%MYSQL_JAR%" DatabaseConnection
    echo.
    echo Then run the HMS application!
    echo.
) else (
    echo ✗ Compilation failed!
    echo Please check the errors above.
    echo.
)

pause

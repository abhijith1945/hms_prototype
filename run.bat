@echo off
echo ================================================================
echo   Hospital Management System - Complete Setup and Launch
echo ================================================================
echo.

set MYSQL_JAR=mysql-connector-j-8.0.33.jar
if exist "mysql-connector-java-8.0.33.jar" (
    set MYSQL_JAR=mysql-connector-java-8.0.33.jar
) else (
    if not exist "mysql-connector-j-8.0.33.jar" (
        echo ERROR: MySQL Connector JAR not found!
        echo Please place mysql-connector-j-8.0.33.jar in this folder.
        echo You can download it from https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/8.0.33/
        pause
        exit /b 1
    )
)

echo [1/5] Setting up MySQL Database...
echo.
mysql -u root -pabhi@2006 < setup_database.sql 2>nul
if %errorlevel% neq 0 (
    echo WARNING: Database setup skipped or already exists
    echo Continuing with compilation...
)
echo.

echo [2/5] Compiling core classes...
javac -cp ".;%MYSQL_JAR%" -encoding UTF-8 Patient.java Doctor.java Department.java Medicine.java Appointment.java Bill.java BillItem.java User.java Role.java MedicalRecord.java Prescription.java PrescriptionMedicine.java 2>nul

echo [3/5] Compiling payment and data layers...
javac -cp ".;%MYSQL_JAR%" -encoding UTF-8 Payment.java CashPayment.java CardPayment.java UPIPayment.java InsurancePayment.java ChequePayment.java OnlinePayment.java DatabaseConnection.java PatientDAO.java 2>nul

echo [4/5] Compiling services and authentication...
javac -cp ".;%MYSQL_JAR%" -encoding UTF-8 PatientService.java AppointmentService.java BillingService.java InventoryService.java PasswordEncoder.java SessionManager.java LoginService.java 2>nul

echo [5/5] Compiling GUI modules...
javac -cp ".;%MYSQL_JAR%" -encoding UTF-8 GUIPanels.java CompletePanels.java ReportsModule.java HospitalGUI.java 2>nul

echo.
echo ================================================================
echo   Build Complete! Launching Application...
echo ================================================================
echo.
echo   Login Credentials:
echo   Username: admin
echo   Password: admin123
echo ================================================================
echo.

java -cp ".;%MYSQL_JAR%" HospitalGUI

pause

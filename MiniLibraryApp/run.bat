@echo off
echo Compiling Mini Library App...
javac -cp ".;mysql-connector-j-*.jar" Book.java BookDAO.java BookGUI.java
if errorlevel 1 (
    echo.
    echo [ERROR] Compilation failed! Make sure mysql-connector-j-*.jar is in this folder.
    pause
    exit /b 1
)
echo Starting BookGUI...
java -cp ".;mysql-connector-j-*.jar" BookGUI
pause

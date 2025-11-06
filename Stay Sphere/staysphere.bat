@echo off
REM Compile Java files
javac -cp ".;lib/mysql-connector-j-8.4.0.jar" src\ui\*.java src\db\*.java src\services\*.java src\models\*.java src\utils\*.java

REM Run the application
java -cp ".;lib/mysql-connector-j-8.4.0.jar;src" ui.Main
pause

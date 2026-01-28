@echo off
title "Apotek Kasir - Setup & Runner"
echo ======================================================
echo          APOTEK KASIR - AUTOMATED RUNNER
echo ======================================================
echo.

:: 1. Cek Java
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo [ERROR] Java tidak ditemukan. Harap install JRE/JDK 8 atau lebih baru.
    pause
    exit
)
echo [OK] Java terdeteksi.

:: 2. Cek Database (Hanya info)
echo [INFO] Pastikan MySQL/XAMPP sudah berjalan.
echo [INFO] Gunakan file 'database/setup_database.sql' jika database belum dibuat.
echo.

:: 3. Jalankan Aplikasi
echo Mencoba menjalankan aplikasi...
java -jar apotek-kasir-1.0-SNAPSHOT-jar-with-dependencies.jar
if %errorlevel% neq 0 (
    echo.
    echo [ERROR] Gagal menjalankan JAR. 
    echo Pastikan file 'apotek-kasir-1.0-SNAPSHOT-jar-with-dependencies.jar' ada di folder ini.
    echo Jika belum ada, jalankan 'mvn clean package' terlebih dahulu.
)
pause

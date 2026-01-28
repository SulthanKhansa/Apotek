# Panduan Instalasi & Produksi - Sistem Apotek Kasir

Dokumen ini menjelaskan langkah-langkah untuk melakukan deployment aplikasi Apotek Kasir (Final Project).

## 1. Persiapan Produksi (Task 50)
Aplikasi ini menggunakan Maven. Untuk menghasilkan file executable tunggal (Fat JAR), ikuti langkah berikut:
1. Buka terminal di folder root proyek.
2. Jalankan perintah:
   ```bash
   mvn clean package
   ```
3. File JAR akan muncul di folder `target/` dengan nama `apotek-kasir-1.0-SNAPSHOT-jar-with-dependencies.jar`.
4. Salin file tersebut ke folder `production/`.

## 2. Instalasi (Task 51)
Folder `production/` berisi aset yang siap didistribusikan:
- **`database/setup_database.sql`**: Gunakan ini untuk mengimpor skema database ke MySQL/XAMPP.
- **`Run_Apotek.bat`**: Script untuk menjalankan aplikasi secara otomatis (klik 2x).

## 3. Langkah Instalasi User (Task 52)
1. Install **XAMPP** atau MySQL Server.
2. Buka **phpMyAdmin**, buat database baru bernama `apotek_kasir`.
3. Import file `database/setup_database.sql` ke database tersebut.
4. Pastikan **Java (JRE/JDK)** sudah terinstall di komputer.
5. Jalankan `Run_Apotek.bat` untuk membuka aplikasi.

---
**Status Proyek:**
- Database: OK
- Fungsionalitas: OK
- UI: OK (Sky Blue Theme)
- Build Config: OK (POM Updated)

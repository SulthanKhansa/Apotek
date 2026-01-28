-- ==========================================================
-- DATABASE: apotek_kasir (SIMPLE & CLEAN VERSION)
-- ==========================================================

CREATE DATABASE IF NOT EXISTS apotek_kasir;
USE apotek_kasir;

-- 1. Tabel User
DROP TABLE IF EXISTS user;
CREATE TABLE user (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(50) NOT NULL,
    level ENUM('admin', 'kasir', 'owner') NOT NULL
) ENGINE=InnoDB;

-- 2. Tabel Obat
DROP TABLE IF EXISTS obat;
CREATE TABLE obat (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nama VARCHAR(100) NOT NULL,
    kategori VARCHAR(50),
    harga DOUBLE DEFAULT 0,
    stok INT DEFAULT 0
) ENGINE=InnoDB;

-- 3. Tabel Transaksi (Header)
DROP TABLE IF EXISTS transaksi;
CREATE TABLE transaksi (
    id INT AUTO_INCREMENT PRIMARY KEY,
    no_faktur VARCHAR(20) NOT NULL UNIQUE,
    tgl_transaksi DATETIME DEFAULT CURRENT_TIMESTAMP,
    total_harga DOUBLE NOT NULL,
    bayar DOUBLE NOT NULL,
    kembali DOUBLE NOT NULL,
    user_id INT, 
    CONSTRAINT fk_transaksi_user FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- 4. Tabel Transaksi Detail
DROP TABLE IF EXISTS transaksi_detail;
CREATE TABLE transaksi_detail (
    id INT AUTO_INCREMENT PRIMARY KEY,
    transaksi_id INT NOT NULL,
    obat_id INT NOT NULL,
    jumlah INT NOT NULL,
    harga_satuan DOUBLE NOT NULL,
    subtotal DOUBLE NOT NULL,
    CONSTRAINT fk_detail_transaksi FOREIGN KEY (transaksi_id) REFERENCES transaksi(id) ON DELETE CASCADE,
    CONSTRAINT fk_detail_obat FOREIGN KEY (obat_id) REFERENCES obat(id)
) ENGINE=InnoDB;

-- ==========================================================
-- SEED DATA (DATA AWAL)
-- ==========================================================

-- Data User (Password: 123)
INSERT INTO user (username, password, level) VALUES 
('admin', '123', 'admin'),
('kasir', '123', 'kasir'),
('owner', '123', 'owner');

-- Data Obat Awal
INSERT INTO obat (nama, kategori, harga, stok) VALUES
('Paracetamol 500mg', 'bebas', 7500, 50),
('Amoxicillin 500mg', 'keras', 15000, 30),
('Promag Tablet', 'bebas', 10000, 40),
('OBH Combi Sirup', 'sirup', 18000, 15),
('Panadol Merah', 'bebas', 11500, 25);

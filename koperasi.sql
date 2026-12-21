-- =====================================================
-- SISTEM INFORMASI KASIR KOPERASI MAHASISWA
-- Cara pakai: mysql -u root -p < sql/koperasi.sql
-- =====================================================
DROP DATABASE IF EXISTS koperasi_db;
CREATE DATABASE koperasi_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE koperasi_db;

CREATE TABLE petugas (
    id_petugas INT AUTO_INCREMENT PRIMARY KEY,
    username   VARCHAR(30)  NOT NULL UNIQUE,
    password   VARCHAR(100) NOT NULL,
    nama       VARCHAR(100) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE pelanggan (
    id_pelanggan INT AUTO_INCREMENT PRIMARY KEY,
    nama         VARCHAR(100) NOT NULL,
    no_hp        VARCHAR(15),
    jenis        ENUM('UMUM','ANGGOTA') NOT NULL DEFAULT 'UMUM',
    no_anggota   VARCHAR(20) UNIQUE,
    CONSTRAINT chk_anggota CHECK (jenis = 'UMUM' OR no_anggota IS NOT NULL)
) ENGINE=InnoDB;

CREATE TABLE produk (
    id_produk INT AUTO_INCREMENT PRIMARY KEY,
    kode      VARCHAR(20)  NOT NULL UNIQUE,
    nama      VARCHAR(100) NOT NULL,
    jenis     ENUM('SATUAN','TIMBANG') NOT NULL,
    harga     DECIMAL(12,2) NOT NULL,
    stok      DECIMAL(10,3) NOT NULL DEFAULT 0,
    CONSTRAINT chk_harga CHECK (harga > 0),
    CONSTRAINT chk_stok  CHECK (stok >= 0)
) ENGINE=InnoDB;

CREATE TABLE penjualan (
    id_penjualan  INT AUTO_INCREMENT PRIMARY KEY,
    no_transaksi  VARCHAR(30) NOT NULL UNIQUE,
    tanggal       DATETIME NOT NULL,
    id_petugas    INT NOT NULL,
    id_pelanggan  INT NOT NULL,
    total_belanja DECIMAL(12,2) NOT NULL,
    diskon        DECIMAL(12,2) NOT NULL DEFAULT 0,
    total_bayar   DECIMAL(12,2) NOT NULL,
    uang_bayar    DECIMAL(12,2) NOT NULL,
    kembalian     DECIMAL(12,2) NOT NULL,
    CONSTRAINT fk_penjualan_petugas   FOREIGN KEY (id_petugas)   REFERENCES petugas(id_petugas)     ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_penjualan_pelanggan FOREIGN KEY (id_pelanggan) REFERENCES pelanggan(id_pelanggan) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE detail_penjualan (
    id_detail    INT AUTO_INCREMENT PRIMARY KEY,
    id_penjualan INT NOT NULL,
    id_produk    INT NOT NULL,
    jumlah       DECIMAL(10,3) NOT NULL,
    harga_satuan DECIMAL(12,2) NOT NULL,
    subtotal     DECIMAL(12,2) NOT NULL,
    CONSTRAINT fk_detail_penjualan FOREIGN KEY (id_penjualan) REFERENCES penjualan(id_penjualan) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_detail_produk    FOREIGN KEY (id_produk)    REFERENCES produk(id_produk)       ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- ===================== DATA CONTOH =====================
INSERT INTO petugas (username, password, nama) VALUES
('admin',  'admin123', 'Administrator Koperasi'),
('kasir1', 'kasir123', 'Rina Kasir'),
('kasir2', 'kasir123', 'Doni Kasir');

INSERT INTO pelanggan (nama, no_hp, jenis, no_anggota) VALUES
('Budi Santoso',  '081234567890', 'UMUM',    NULL),
('Siti Aminah',   '081298765432', 'ANGGOTA', 'AGT-001'),
('Andi Pratama',  '081377788899', 'UMUM',    NULL),
('Dewi Lestari',  '085611122233', 'ANGGOTA', 'AGT-002'),
('Rizky Maulana', '087855566677', 'ANGGOTA', 'AGT-003'),
('Putri Ayu',     '082144455566', 'UMUM',    NULL);

-- stok sudah disesuaikan dengan 5 transaksi contoh di bawah
INSERT INTO produk (kode, nama, jenis, harga, stok) VALUES
('BK001', 'Buku Tulis 38 Lembar', 'SATUAN',  5000,  90),
('PL001', 'Pulpen Hitam',         'SATUAN',  3000, 193),
('PN001', 'Pensil 2B',            'SATUAN',  2500, 146),
('PR001', 'Penggaris 30 cm',      'SATUAN',  4000,  58),
('MN001', 'Mi Instan',            'SATUAN',  3500, 105),
('BR001', 'Beras Premium',        'TIMBANG', 14000, 42.5),
('GL001', 'Gula Pasir',           'TIMBANG', 16000, 26.5),
('TP001', 'Tepung Terigu',        'TIMBANG', 12000, 23);

INSERT INTO penjualan (id_penjualan, no_transaksi, tanggal, id_petugas, id_pelanggan, total_belanja, diskon, total_bayar, uang_bayar, kembalian) VALUES
(1, 'TRX-20261215-091000', '2026-12-15 09:10:00', 2, 1,  56000,     0,  56000,  60000,  4000),
(2, 'TRX-20261216-103000', '2026-12-16 10:30:00', 2, 2,  69000,  6900,  62100,  70000,  7900),
(3, 'TRX-20261218-134500', '2026-12-18 13:45:00', 3, 4, 119000, 11900, 107100, 110000,  2900),
(4, 'TRX-20261219-152000', '2026-12-19 15:20:00', 3, 3,  40500,     0,  40500,  50000,  9500),
(5, 'TRX-20261219-160500', '2026-12-19 16:05:00', 2, 2,  42000,  4200,  37800,  40000,  2200);

INSERT INTO detail_penjualan (id_penjualan, id_produk, jumlah, harga_satuan, subtotal) VALUES
(1, 1, 3,   5000, 15000),
(1, 2, 2,   3000,  6000),
(1, 6, 2.5, 14000, 35000),
(2, 5, 10,  3500, 35000),
(2, 7, 1.5, 16000, 24000),
(2, 3, 4,   2500, 10000),
(3, 6, 5,   14000, 70000),
(3, 8, 2,   12000, 24000),
(3, 1, 5,   5000, 25000),
(4, 4, 2,   4000,  8000),
(4, 2, 5,   3000, 15000),
(4, 5, 5,   3500, 17500),
(5, 7, 2,   16000, 32000),
(5, 1, 2,   5000, 10000);

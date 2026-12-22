package com.umk.koperasi.service;

import com.umk.koperasi.dao.PenjualanDao;
import com.umk.koperasi.dao.ProdukDao;
import com.umk.koperasi.model.DetailPenjualan;
import com.umk.koperasi.model.Penjualan;
import com.umk.koperasi.model.RekapPenjualan;
import com.umk.koperasi.util.Koneksi;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Aturan bisnis transaksi + pengelolaan transaksi JDBC (commit / rollback). */
public class PenjualanService {

    private final PenjualanDao penjualanDao = new PenjualanDao();
    private final ProdukDao produkDao = new ProdukDao();

    public String buatNoTransaksi() {
        return "TRX-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
    }

    /**
     * Menyimpan transaksi: header + detail + pengurangan stok dalam SATU transaksi JDBC.
     * Jika salah satu langkah gagal, semuanya dibatalkan (rollback).
     */
    public void simpanTransaksi(Penjualan p) throws SQLException {
        if (p.getDaftarDetail().isEmpty()) {
            throw new IllegalArgumentException("Keranjang masih kosong");
        }
        if (p.getUangBayar() < p.getTotalBayar()) {
            throw new IllegalArgumentException("Uang bayar kurang dari total pembayaran");
        }
        p.setTanggal(LocalDateTime.now());

        try (Connection conn = Koneksi.getConnection()) {
            try {
                conn.setAutoCommit(false);                 // mulai transaksi
                penjualanDao.simpan(conn, p);              // 1) header + detail
                for (DetailPenjualan d : p.getDaftarDetail()) {
                    produkDao.kurangiStok(conn, d.getProduk().getId(), d.getJumlah());   // 2) stok
                }
                conn.commit();                             // semua berhasil -> simpan permanen
            } catch (SQLException | RuntimeException e) {
                conn.rollback();                           // ada yang gagal -> batalkan semua
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    /** Untuk laporan L1. */
    public Penjualan ambilTransaksi(String noTransaksi) throws SQLException {
        if (noTransaksi == null || noTransaksi.trim().isEmpty()) {
            throw new IllegalArgumentException("Nomor transaksi wajib diisi");
        }
        Penjualan p = penjualanDao.cariByNoTransaksi(noTransaksi.trim());
        if (p == null) {
            throw new IllegalArgumentException("Transaksi " + noTransaksi + " tidak ditemukan");
        }
        return p;
    }

    public List<String> daftarNoTransaksi() throws SQLException {
        return penjualanDao.daftarNoTransaksi();
    }

    /** Untuk laporan L2. */
    public List<RekapPenjualan> rekap(LocalDate awal, LocalDate akhir) throws SQLException {
        if (awal.isAfter(akhir)) {
            throw new IllegalArgumentException("Tanggal awal tidak boleh setelah tanggal akhir");
        }
        return penjualanDao.rekapPeriode(awal, akhir);
    }
}

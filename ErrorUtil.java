package com.umk.koperasi.util;

import java.sql.SQLException;

/** Mengubah SQLException menjadi pesan yang mudah dipahami kasir. */
public class ErrorUtil {

    private ErrorUtil() {
    }

    public static String ramah(SQLException e) {
        String state = e.getSQLState();
        String pesan = e.getMessage() == null ? "" : e.getMessage();
        if ((state != null && state.startsWith("08")) || pesan.contains("Communications link failure")) {
            return "Tidak dapat terhubung ke MySQL.\nPastikan MySQL sudah berjalan dan isi db.properties benar.";
        }
        switch (e.getErrorCode()) {
            case 1062:
                return "Data duplikat: kode / nomor anggota / username sudah dipakai.";
            case 1451:
                return "Data tidak bisa dihapus karena sudah dipakai di data lain (misalnya transaksi).";
            case 1452:
                return "Data yang dirujuk tidak ditemukan.";
            case 1045:
                return "Username atau password MySQL salah. Periksa db.properties.";
            case 1049:
                return "Database koperasi_db belum dibuat. Jalankan sql/koperasi.sql terlebih dahulu.";
            case 3819:
                return "Data melanggar aturan database (harga harus > 0, stok tidak boleh negatif).";
            default:
                return "Terjadi kesalahan database: " + pesan;
        }
    }
}

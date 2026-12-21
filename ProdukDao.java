package com.umk.koperasi.dao;

import com.umk.koperasi.model.Produk;
import com.umk.koperasi.model.ProdukSatuan;
import com.umk.koperasi.model.ProdukTimbang;
import com.umk.koperasi.util.Koneksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Akses tabel produk. Semua query memakai PreparedStatement. */
public class ProdukDao implements Dao<Produk> {

    private static final String KOLOM = "id_produk, kode, nama, jenis, harga, stok";

    @Override
    public void simpan(Produk p) throws SQLException {
        String sql = "INSERT INTO produk (kode, nama, jenis, harga, stok) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getKode());
            ps.setString(2, p.getNama());
            ps.setString(3, p.getJenis());
            ps.setDouble(4, p.getHarga());
            ps.setDouble(5, p.getStok());
            ps.executeUpdate();
        }
    }

    @Override
    public void ubah(Produk p) throws SQLException {
        String sql = "UPDATE produk SET kode = ?, nama = ?, jenis = ?, harga = ?, stok = ? WHERE id_produk = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getKode());
            ps.setString(2, p.getNama());
            ps.setString(3, p.getJenis());
            ps.setDouble(4, p.getHarga());
            ps.setDouble(5, p.getStok());
            ps.setInt(6, p.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void hapus(int id) throws SQLException {
        String sql = "DELETE FROM produk WHERE id_produk = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public List<Produk> cariSemua() throws SQLException {
        return cari("");
    }

    // ===== Overloading: dua versi cari() =====
    public List<Produk> cari(String keyword) throws SQLException {
        return cari(keyword, "SEMUA");
    }

    public List<Produk> cari(String keyword, String jenis) throws SQLException {
        String sql = "SELECT " + KOLOM + " FROM produk "
                + "WHERE (kode LIKE ? OR nama LIKE ?) AND (? = 'SEMUA' OR jenis = ?) ORDER BY kode";
        String pola = "%" + keyword.trim() + "%";
        List<Produk> hasil = new ArrayList<>();
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pola);
            ps.setString(2, pola);
            ps.setString(3, jenis);
            ps.setString(4, jenis);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(buatProduk(rs.getInt("id_produk"), rs.getString("kode"), rs.getString("nama"),
                            rs.getString("jenis"), rs.getDouble("harga"), rs.getDouble("stok")));
                }
            }
        }
        return hasil;
    }

    /**
     * Mengurangi stok memakai koneksi milik PenjualanService, agar ikut dalam satu transaksi JDBC.
     * Syarat "stok >= ?" membuat update gagal (0 baris) jika stok tidak cukup.
     */
    public void kurangiStok(Connection conn, int idProduk, double jumlah) throws SQLException {
        double jumlahBulat = Math.round(jumlah * 1000) / 1000.0;   // 3 desimal, sama dengan kolom stok
        String sql = "UPDATE produk SET stok = stok - ? WHERE id_produk = ? AND stok >= ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, jumlahBulat);
            ps.setInt(2, idProduk);
            ps.setDouble(3, jumlahBulat);
            if (ps.executeUpdate() == 0) {
                throw new IllegalStateException("Stok produk (ID " + idProduk
                        + ") tidak cukup atau produk tidak ditemukan. Transaksi dibatalkan.");
            }
        }
    }

    /** Pabrik objek: memilih subclass berdasarkan kolom jenis; hasil bertipe Produk (upcasting). */
    public static Produk buatProduk(int id, String kode, String nama, String jenis, double harga, double stok) {
        if ("TIMBANG".equals(jenis)) {
            return new ProdukTimbang(id, kode, nama, harga, stok);
        }
        return new ProdukSatuan(id, kode, nama, harga, stok);
    }
}

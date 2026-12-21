package com.umk.koperasi.dao;

import com.umk.koperasi.model.AnggotaKoperasi;
import com.umk.koperasi.model.Pelanggan;
import com.umk.koperasi.model.PelangganUmum;
import com.umk.koperasi.util.Koneksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Akses tabel pelanggan. Semua query memakai PreparedStatement. */
public class PelangganDao implements Dao<Pelanggan> {

    private static final String KOLOM = "id_pelanggan, nama, no_hp, jenis, no_anggota";

    @Override
    public void simpan(Pelanggan p) throws SQLException {
        String sql = "INSERT INTO pelanggan (nama, no_hp, jenis, no_anggota) VALUES (?, ?, ?, ?)";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNama());
            ps.setString(2, p.getNoHp());
            ps.setString(3, p.getJenis());       // dynamic binding: UMUM / ANGGOTA
            ps.setString(4, p.getNoAnggota());   // null untuk pelanggan umum
            ps.executeUpdate();
        }
    }

    @Override
    public void ubah(Pelanggan p) throws SQLException {
        String sql = "UPDATE pelanggan SET nama = ?, no_hp = ?, jenis = ?, no_anggota = ? WHERE id_pelanggan = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNama());
            ps.setString(2, p.getNoHp());
            ps.setString(3, p.getJenis());
            ps.setString(4, p.getNoAnggota());
            ps.setInt(5, p.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void hapus(int id) throws SQLException {
        String sql = "DELETE FROM pelanggan WHERE id_pelanggan = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public List<Pelanggan> cariSemua() throws SQLException {
        return cari("");
    }

    // ===== Overloading: dua versi cari() =====
    public List<Pelanggan> cari(String keyword) throws SQLException {
        return cari(keyword, "SEMUA");
    }

    public List<Pelanggan> cari(String keyword, String jenis) throws SQLException {
        String sql = "SELECT " + KOLOM + " FROM pelanggan "
                + "WHERE (nama LIKE ? OR no_hp LIKE ? OR no_anggota LIKE ?) "
                + "AND (? = 'SEMUA' OR jenis = ?) ORDER BY nama";
        String pola = "%" + keyword.trim() + "%";
        List<Pelanggan> hasil = new ArrayList<>();
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pola);
            ps.setString(2, pola);
            ps.setString(3, pola);
            ps.setString(4, jenis);
            ps.setString(5, jenis);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(buatPelanggan(rs.getInt("id_pelanggan"), rs.getString("nama"),
                            rs.getString("no_hp"), rs.getString("jenis"), rs.getString("no_anggota")));
                }
            }
        }
        return hasil;
    }

    /**
     * Pabrik objek: memilih subclass berdasarkan kolom jenis.
     * Hasilnya bertipe Pelanggan (upcasting), dipakai di seluruh aplikasi tanpa perlu tahu subclass-nya.
     */
    public static Pelanggan buatPelanggan(int id, String nama, String noHp, String jenis, String noAnggota) {
        if ("ANGGOTA".equals(jenis)) {
            return new AnggotaKoperasi(id, nama, noHp, noAnggota);
        }
        return new PelangganUmum(id, nama, noHp);
    }
}

package com.umk.koperasi.dao;

import com.umk.koperasi.model.DetailPenjualan;
import com.umk.koperasi.model.Pelanggan;
import com.umk.koperasi.model.Penjualan;
import com.umk.koperasi.model.Petugas;
import com.umk.koperasi.model.Produk;
import com.umk.koperasi.model.RekapPenjualan;
import com.umk.koperasi.util.Koneksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Akses tabel penjualan dan detail_penjualan, termasuk query laporan. */
public class PenjualanDao {

    /**
     * Menyimpan header + semua detail. Koneksi DIPINJAM dari PenjualanService
     * supaya commit/rollback dikendalikan di satu tempat.
     */
    public void simpan(Connection conn, Penjualan p) throws SQLException {
        String sqlHeader = "INSERT INTO penjualan (no_transaksi, tanggal, id_petugas, id_pelanggan, "
                + "total_belanja, diskon, total_bayar, uang_bayar, kembalian) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sqlHeader, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getNoTransaksi());
            ps.setTimestamp(2, Timestamp.valueOf(p.getTanggal()));
            ps.setInt(3, p.getPetugas().getId());
            ps.setInt(4, p.getPelanggan().getId());
            ps.setDouble(5, p.getTotalBelanja());
            ps.setDouble(6, p.getDiskon());
            ps.setDouble(7, p.getTotalBayar());
            ps.setDouble(8, p.getUangBayar());
            ps.setDouble(9, p.getKembalian());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    p.setId(keys.getInt(1));
                }
            }
        }

        String sqlDetail = "INSERT INTO detail_penjualan (id_penjualan, id_produk, jumlah, harga_satuan, subtotal) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sqlDetail)) {
            for (DetailPenjualan d : p.getDaftarDetail()) {
                ps.setInt(1, p.getId());
                ps.setInt(2, d.getProduk().getId());
                ps.setDouble(3, d.getJumlah());
                ps.setDouble(4, d.getHargaSatuan());
                ps.setDouble(5, d.getSubtotal());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    /** Membaca satu transaksi lengkap (untuk laporan L1). @return null bila nomor tidak ada. */
    public Penjualan cariByNoTransaksi(String noTransaksi) throws SQLException {
        String sqlHeader = "SELECT p.id_penjualan, p.no_transaksi, p.tanggal, p.uang_bayar, "
                + "pl.id_pelanggan, pl.nama AS nama_pelanggan, pl.no_hp, pl.jenis AS jenis_pelanggan, pl.no_anggota, "
                + "pt.id_petugas, pt.username, pt.password, pt.nama AS nama_petugas "
                + "FROM penjualan p "
                + "JOIN pelanggan pl ON p.id_pelanggan = pl.id_pelanggan "
                + "JOIN petugas pt ON p.id_petugas = pt.id_petugas "
                + "WHERE p.no_transaksi = ?";
        String sqlDetail = "SELECT d.id_detail, d.jumlah, d.harga_satuan, "
                + "pr.id_produk, pr.kode, pr.nama, pr.jenis, pr.stok "
                + "FROM detail_penjualan d JOIN produk pr ON d.id_produk = pr.id_produk "
                + "WHERE d.id_penjualan = ? ORDER BY d.id_detail";

        try (Connection conn = Koneksi.getConnection()) {
            Penjualan penjualan;
            try (PreparedStatement ps = conn.prepareStatement(sqlHeader)) {
                ps.setString(1, noTransaksi);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return null;
                    }
                    Pelanggan pelanggan = PelangganDao.buatPelanggan(rs.getInt("id_pelanggan"),
                            rs.getString("nama_pelanggan"), rs.getString("no_hp"),
                            rs.getString("jenis_pelanggan"), rs.getString("no_anggota"));
                    Petugas petugas = new Petugas(rs.getInt("id_petugas"), rs.getString("username"),
                            rs.getString("password"), rs.getString("nama_petugas"));
                    penjualan = new Penjualan(rs.getString("no_transaksi"), pelanggan, petugas);
                    penjualan.setId(rs.getInt("id_penjualan"));
                    penjualan.setTanggal(rs.getTimestamp("tanggal").toLocalDateTime());
                    penjualan.setUangBayar(rs.getDouble("uang_bayar"));
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(sqlDetail)) {
                ps.setInt(1, penjualan.getId());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        double hargaSaatTransaksi = rs.getDouble("harga_satuan");
                        // Produk dibuat dengan harga SAAT TRANSAKSI agar subtotal bukti lama tetap benar
                        Produk produk = ProdukDao.buatProduk(rs.getInt("id_produk"), rs.getString("kode"),
                                rs.getString("nama"), rs.getString("jenis"), hargaSaatTransaksi, rs.getDouble("stok"));
                        DetailPenjualan detail = new DetailPenjualan(produk, rs.getDouble("jumlah"));
                        detail.setId(rs.getInt("id_detail"));
                        detail.setHargaSatuan(hargaSaatTransaksi);
                        penjualan.tambahDetail(detail);
                    }
                }
            }
            return penjualan;
        }
    }

    /** Daftar nomor transaksi (terbaru dulu) untuk pilihan di laporan. */
    public List<String> daftarNoTransaksi() throws SQLException {
        String sql = "SELECT no_transaksi FROM penjualan ORDER BY tanggal DESC, id_penjualan DESC";
        List<String> hasil = new ArrayList<>();
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(rs.getString("no_transaksi"));
            }
        }
        return hasil;
    }

    /**
     * Laporan L2: rekap penjualan per pelanggan pada rentang tanggal.
     * JOIN 3 tabel (penjualan, pelanggan, detail_penjualan) + COUNT, SUM, GROUP BY.
     * Diskon per baris detail dihitung proporsional agar tidak terhitung ganda akibat JOIN.
     */
    public List<RekapPenjualan> rekapPeriode(LocalDate awal, LocalDate akhir) throws SQLException {
        String sql = "SELECT pl.nama, pl.jenis, "
                + "COUNT(DISTINCT p.id_penjualan) AS jumlah_transaksi, "
                + "COUNT(d.id_detail) AS jumlah_item, "
                + "SUM(d.subtotal) AS total_belanja, "
                + "ROUND(SUM(d.subtotal * p.diskon / p.total_belanja), 0) AS total_diskon "
                + "FROM penjualan p "
                + "JOIN pelanggan pl ON p.id_pelanggan = pl.id_pelanggan "
                + "JOIN detail_penjualan d ON d.id_penjualan = p.id_penjualan "
                + "WHERE p.tanggal >= ? AND p.tanggal < ? "
                + "GROUP BY pl.id_pelanggan, pl.nama, pl.jenis "
                + "ORDER BY total_belanja DESC";
        List<RekapPenjualan> hasil = new ArrayList<>();
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(awal.atStartOfDay()));
            ps.setTimestamp(2, Timestamp.valueOf(akhir.plusDays(1).atStartOfDay()));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new RekapPenjualan(rs.getString("nama"), rs.getString("jenis"),
                            rs.getInt("jumlah_transaksi"), rs.getInt("jumlah_item"),
                            rs.getDouble("total_belanja"), rs.getDouble("total_diskon")));
                }
            }
        }
        return hasil;
    }
}

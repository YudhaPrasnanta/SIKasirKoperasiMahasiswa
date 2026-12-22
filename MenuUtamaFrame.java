package com.umk.koperasi.view;

import com.umk.koperasi.dao.PelangganDao;
import com.umk.koperasi.dao.ProdukDao;
import com.umk.koperasi.model.Petugas;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/** Dashboard / menu utama. */
public class MenuUtamaFrame extends JFrame {

    private final Petugas petugas;

    public MenuUtamaFrame(Petugas petugas) {
        this.petugas = petugas;
        setTitle("Menu Utama - Kasir Koperasi Mahasiswa");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JLabel judul = new JLabel("<html><center>SISTEM INFORMASI KASIR KOPERASI MAHASISWA<br>"
                + "<small>Selamat datang, " + petugas.getNama() + "</small></center></html>", SwingConstants.CENTER);
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 16f));
        judul.setBorder(BorderFactory.createEmptyBorder(15, 10, 10, 10));

        JPanel tombol = new JPanel(new GridLayout(2, 3, 12, 12));
        tombol.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        tombol.add(buatTombol("Data Pelanggan", () -> new PelangganFrame().setVisible(true)));
        tombol.add(buatTombol("Data Produk", () -> new ProdukFrame().setVisible(true)));
        tombol.add(buatTombol("Transaksi Penjualan", () -> new TransaksiFrame(petugas).setVisible(true)));
        tombol.add(buatTombol("Laporan", () -> new LaporanFrame().setVisible(true)));
        tombol.add(buatTombol("Logout", this::logout));
        tombol.add(buatTombol("Keluar", () -> System.exit(0)));

        JLabel statistik = new JLabel(ambilStatistik(), SwingConstants.CENTER);
        statistik.setBorder(BorderFactory.createEmptyBorder(5, 10, 15, 10));

        add(judul, BorderLayout.NORTH);
        add(tombol, BorderLayout.CENTER);
        add(statistik, BorderLayout.SOUTH);
        setSize(650, 330);
        setLocationRelativeTo(null);
    }

    private JButton buatTombol(String teks, Runnable aksi) {
        JButton b = new JButton(teks);
        b.setFont(b.getFont().deriveFont(Font.BOLD, 13f));
        b.addActionListener(e -> aksi.run());
        return b;
    }

    private String ambilStatistik() {
        try {
            int jmlPelanggan = new PelangganDao().cariSemua().size();
            int jmlProduk = new ProdukDao().cariSemua().size();
            return "Jumlah pelanggan: " + jmlPelanggan + "   |   Jumlah produk: " + jmlProduk;
        } catch (SQLException e) {
            return "Database belum terhubung";
        }
    }

    private void logout() {
        new LoginFrame().setVisible(true);
        dispose();
    }
}

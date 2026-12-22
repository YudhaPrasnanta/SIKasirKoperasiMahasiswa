package com.umk.koperasi.view;

import com.umk.koperasi.dao.PelangganDao;
import com.umk.koperasi.dao.ProdukDao;
import com.umk.koperasi.model.DetailPenjualan;
import com.umk.koperasi.model.Pelanggan;
import com.umk.koperasi.model.Penjualan;
import com.umk.koperasi.model.Petugas;
import com.umk.koperasi.model.Produk;
import com.umk.koperasi.service.PenjualanService;
import com.umk.koperasi.util.BuktiUtil;
import com.umk.koperasi.util.FormatUtil;
import com.umk.koperasi.util.UiUtil;
import com.umk.koperasi.util.Validasi;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/**
 * Form transaksi penjualan: pilih pelanggan, isi keranjang, bayar.
 * Keranjang = objek Penjualan di memori. Penyimpanan dilakukan PenjualanService.
 */
public class TransaksiFrame extends JFrame {

    private final Petugas petugas;
    private final PelangganDao pelangganDao = new PelangganDao();
    private final ProdukDao produkDao = new ProdukDao();
    private final PenjualanService service = new PenjualanService();

    private final JComboBox<Pelanggan> cmbPelanggan = new JComboBox<>();
    private final JLabel lblNoTransaksi = new JLabel();

    private final JTextField txtCari = new JTextField(12);
    private final JTextField txtJumlah = new JTextField("1", 6);
    private final DefaultTableModel modelProduk = UiUtil.modelTabel("Kode", "Nama", "Jenis", "Harga", "Stok", "Satuan");
    private final JTable tblProduk = new JTable(modelProduk);
    private final DefaultTableModel modelKeranjang =
            UiUtil.modelTabel("Kode", "Nama", "Jumlah", "Satuan", "Harga", "Subtotal");
    private final JTable tblKeranjang = new JTable(modelKeranjang);

    private final JLabel lblTotal = new JLabel("Rp0");
    private final JLabel lblDiskon = new JLabel("Rp0");
    private final JLabel lblTotalBayar = new JLabel("Rp0");
    private final JLabel lblKembalian = new JLabel("Rp0");
    private final JTextField txtBayar = new JTextField(12);

    private List<Produk> daftarProduk = new ArrayList<>();   // isi tabel produk (upcasting: tipe Produk)
    private Penjualan penjualan;                             // keranjang aktif

    public TransaksiFrame(Petugas petugas) {
        this.petugas = petugas;
        setTitle("Transaksi Penjualan");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        // ---------- ATAS: info transaksi ----------
        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        atas.add(new JLabel("No Transaksi:"));
        atas.add(lblNoTransaksi);
        atas.add(new JLabel("   Kasir: " + petugas.getNama() + "   Pelanggan:"));
        atas.add(cmbPelanggan);

        // ---------- KIRI: daftar produk ----------
        tblProduk.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JButton btnCari = new JButton("Cari");
        JPanel cariPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        cariPanel.add(new JLabel("Cari produk:"));
        cariPanel.add(txtCari);
        cariPanel.add(btnCari);

        JButton btnTambah = new JButton("Tambah ke Keranjang");
        JPanel tambahPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tambahPanel.add(new JLabel("Jumlah (pcs / kg):"));
        tambahPanel.add(txtJumlah);
        tambahPanel.add(btnTambah);

        JPanel kiri = new JPanel(new BorderLayout());
        kiri.setBorder(BorderFactory.createTitledBorder("Daftar Produk"));
        kiri.add(cariPanel, BorderLayout.NORTH);
        kiri.add(new JScrollPane(tblProduk), BorderLayout.CENTER);
        kiri.add(tambahPanel, BorderLayout.SOUTH);

        // ---------- KANAN: keranjang ----------
        tblKeranjang.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JButton btnHapusItem = new JButton("Hapus Item");
        JButton btnBatal = new JButton("Batalkan Transaksi");
        JPanel keranjangTombol = new JPanel(new FlowLayout(FlowLayout.LEFT));
        keranjangTombol.add(btnHapusItem);
        keranjangTombol.add(btnBatal);

        JPanel kanan = new JPanel(new BorderLayout());
        kanan.setBorder(BorderFactory.createTitledBorder("Keranjang Belanja"));
        kanan.add(new JScrollPane(tblKeranjang), BorderLayout.CENTER);
        kanan.add(keranjangTombol, BorderLayout.SOUTH);

        JPanel tengah = new JPanel(new GridLayout(1, 2, 8, 0));
        tengah.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        tengah.add(kiri);
        tengah.add(kanan);

        // ---------- BAWAH: ringkasan & pembayaran ----------
        JPanel ringkasan = new JPanel(new GridLayout(2, 6, 10, 6));
        ringkasan.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        ringkasan.add(new JLabel("Total Belanja"));
        ringkasan.add(lblTotal);
        ringkasan.add(new JLabel("Diskon"));
        ringkasan.add(lblDiskon);
        ringkasan.add(new JLabel("TOTAL BAYAR"));
        ringkasan.add(lblTotalBayar);
        ringkasan.add(new JLabel("Uang Bayar"));
        ringkasan.add(txtBayar);
        ringkasan.add(new JLabel("Kembalian"));
        ringkasan.add(lblKembalian);
        JButton btnBayar = new JButton("BAYAR & SIMPAN");
        btnBayar.setFont(btnBayar.getFont().deriveFont(Font.BOLD));
        ringkasan.add(new JLabel(""));
        ringkasan.add(btnBayar);
        lblTotalBayar.setFont(lblTotalBayar.getFont().deriveFont(Font.BOLD, 15f));

        add(atas, BorderLayout.NORTH);
        add(tengah, BorderLayout.CENTER);
        add(ringkasan, BorderLayout.SOUTH);

        // ---------- aksi ----------
        btnCari.addActionListener(e -> muatProduk());
        txtCari.addActionListener(e -> muatProduk());
        btnTambah.addActionListener(e -> tambahKeKeranjang());
        btnHapusItem.addActionListener(e -> hapusItem());
        btnBatal.addActionListener(e -> batal());
        btnBayar.addActionListener(e -> bayar());
        txtBayar.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                refreshRingkasan();
            }
        });

        setSize(1100, 640);
        setLocationRelativeTo(null);
        mulai();
    }

    private void mulai() {
        try {
            for (Pelanggan p : pelangganDao.cariSemua()) {
                cmbPelanggan.addItem(p);
            }
            muatProduk();
        } catch (SQLException e) {
            UiUtil.error(this, e);
            return;
        }
        if (cmbPelanggan.getItemCount() == 0) {
            UiUtil.peringatan(this, "Belum ada data pelanggan. Tambahkan pelanggan terlebih dahulu.");
            return;
        }
        mulaiTransaksiBaru();
        // dipasang SETELAH keranjang dibuat, supaya tidak terpanggil saat combo diisi
        cmbPelanggan.addActionListener(e -> {
            penjualan.setPelanggan((Pelanggan) cmbPelanggan.getSelectedItem());
            refreshRingkasan();
        });
    }

    private void mulaiTransaksiBaru() {
        penjualan = new Penjualan(service.buatNoTransaksi(),
                (Pelanggan) cmbPelanggan.getSelectedItem(), petugas);
        lblNoTransaksi.setText(penjualan.getNoTransaksi());
        txtBayar.setText("");
        txtJumlah.setText("1");
        tampilkanKeranjang();
    }

    private void muatProduk() {
        try {
            daftarProduk = produkDao.cari(txtCari.getText());
            modelProduk.setRowCount(0);
            for (Produk p : daftarProduk) {
                modelProduk.addRow(new Object[]{p.getKode(), p.getNama(), p.getJenis(),
                        FormatUtil.rupiah(p.getHarga()), FormatUtil.angka(p.getStok()), p.getSatuan()});
            }
        } catch (SQLException e) {
            UiUtil.error(this, e);
        }
    }

    private void tambahKeKeranjang() {
        if (penjualan == null) {
            return;
        }
        int baris = tblProduk.getSelectedRow();
        if (baris < 0) {
            UiUtil.peringatan(this, "Pilih produk di daftar produk terlebih dahulu");
            return;
        }
        try {
            Produk produk = daftarProduk.get(baris);   // bisa ProdukSatuan atau ProdukTimbang
            double jumlah = Validasi.parseDouble(txtJumlah.getText(), "Jumlah");
            penjualan.tambahDetail(produk, jumlah);
            tampilkanKeranjang();
        } catch (IllegalArgumentException e) {
            UiUtil.peringatan(this, e.getMessage());
        }
    }

    private void hapusItem() {
        int baris = tblKeranjang.getSelectedRow();
        if (penjualan == null || baris < 0) {
            UiUtil.peringatan(this, "Pilih item di keranjang terlebih dahulu");
            return;
        }
        penjualan.hapusDetail(baris);
        tampilkanKeranjang();
    }

    private void batal() {
        if (penjualan != null && UiUtil.konfirmasi(this, "Batalkan transaksi dan kosongkan keranjang?")) {
            mulaiTransaksiBaru();
        }
    }

    private void tampilkanKeranjang() {
        modelKeranjang.setRowCount(0);
        for (DetailPenjualan d : penjualan.getDaftarDetail()) {
            modelKeranjang.addRow(new Object[]{d.getProduk().getKode(), d.getProduk().getNama(),
                    FormatUtil.angka(d.getJumlah()), d.getProduk().getSatuan(),
                    FormatUtil.rupiah(d.getHargaSatuan()), FormatUtil.rupiah(d.getSubtotal())});
        }
        refreshRingkasan();
    }

    private void refreshRingkasan() {
        if (penjualan == null) {
            return;
        }
        long persen = Math.round(penjualan.getPelanggan().getPersenDiskon() * 100);
        lblTotal.setText(FormatUtil.rupiah(penjualan.getTotalBelanja()));
        lblDiskon.setText(FormatUtil.rupiah(penjualan.getDiskon()) + " (" + persen + "%)");
        lblTotalBayar.setText(FormatUtil.rupiah(penjualan.getTotalBayar()));

        double bayar;
        try {
            bayar = Validasi.parseUang(txtBayar.getText(), "Uang bayar");
        } catch (IllegalArgumentException e) {
            bayar = 0;
        }
        double selisih = bayar - penjualan.getTotalBayar();
        lblKembalian.setText(selisih >= 0 ? FormatUtil.rupiah(selisih) : "Kurang " + FormatUtil.rupiah(-selisih));
    }

    private void bayar() {
        if (penjualan == null) {
            return;
        }
        try {
            penjualan.setUangBayar(Validasi.parseUang(txtBayar.getText(), "Uang bayar"));
            service.simpanTransaksi(penjualan);   // commit / rollback ada di service
            String no = penjualan.getNoTransaksi();
            Penjualan tersimpan = service.ambilTransaksi(no);   // baca ulang dari database
            muatProduk();                                       // stok di tabel ikut diperbarui
            mulaiTransaksiBaru();
            new BuktiDialog(this, BuktiUtil.buat(tersimpan)).setVisible(true);
        } catch (IllegalArgumentException | IllegalStateException e) {
            UiUtil.peringatan(this, e.getMessage());
        } catch (SQLException e) {
            UiUtil.error(this, e);
        }
    }
}

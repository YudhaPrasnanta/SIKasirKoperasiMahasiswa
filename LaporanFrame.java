package com.umk.koperasi.view;

import com.umk.koperasi.model.Penjualan;
import com.umk.koperasi.model.RekapPenjualan;
import com.umk.koperasi.service.PenjualanService;
import com.umk.koperasi.util.BuktiUtil;
import com.umk.koperasi.util.FormatUtil;
import com.umk.koperasi.util.UiUtil;
import com.umk.koperasi.util.Validasi;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.print.PrinterException;
import java.sql.SQLException;
import java.text.MessageFormat;
import java.time.LocalDate;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/** Dua laporan: L1 bukti transaksi dan L2 rekap penjualan per periode. */
public class LaporanFrame extends JFrame {

    private final PenjualanService service = new PenjualanService();

    // L1
    private final JComboBox<String> cmbNoTransaksi = new JComboBox<>();

    // L2
    private final JTextField txtAwal = new JTextField(LocalDate.now().withDayOfMonth(1).toString(), 9);
    private final JTextField txtAkhir = new JTextField(LocalDate.now().toString(), 9);
    private final DefaultTableModel modelRekap = UiUtil.modelTabel(
            "Pelanggan", "Jenis", "Jml Transaksi", "Jml Item", "Total Belanja", "Total Diskon", "Total Bayar");
    private final JTable tblRekap = new JTable(modelRekap);
    private final JLabel lblTotal = new JLabel(" ");

    public LaporanFrame() {
        setTitle("Laporan");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JTabbedPane tab = new JTabbedPane();
        tab.addTab("L1 - Bukti Transaksi", buatTabBukti());
        tab.addTab("L2 - Rekap Penjualan", buatTabRekap());
        add(tab);

        setSize(850, 500);
        setLocationRelativeTo(null);
        muatDaftarTransaksi();
    }

    private JPanel buatTabBukti() {
        cmbNoTransaksi.setEditable(true);
        JButton btnMuat = new JButton("Muat Ulang Daftar");
        JButton btnPreview = new JButton("Preview / Cetak");
        btnMuat.addActionListener(e -> muatDaftarTransaksi());
        btnPreview.addActionListener(e -> previewBukti());

        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 15));
        atas.add(new JLabel("No Transaksi:"));
        atas.add(cmbNoTransaksi);
        atas.add(btnPreview);
        atas.add(btnMuat);

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(atas, BorderLayout.NORTH);
        panel.add(new JLabel("  Pilih atau ketik nomor transaksi, lalu klik Preview / Cetak.\n"), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buatTabRekap() {
        JButton btnTampil = new JButton("Tampilkan");
        JButton btnCetak = new JButton("Cetak / Simpan PDF");
        btnTampil.addActionListener(e -> tampilkanRekap());
        btnCetak.addActionListener(e -> cetakRekap());

        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        atas.add(new JLabel("Tanggal awal (yyyy-MM-dd):"));
        atas.add(txtAwal);
        atas.add(new JLabel("Tanggal akhir:"));
        atas.add(txtAkhir);
        atas.add(btnTampil);
        atas.add(btnCetak);

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(atas, BorderLayout.NORTH);
        panel.add(new JScrollPane(tblRekap), BorderLayout.CENTER);
        panel.add(lblTotal, BorderLayout.SOUTH);
        return panel;
    }

    private void muatDaftarTransaksi() {
        try {
            cmbNoTransaksi.removeAllItems();
            for (String no : service.daftarNoTransaksi()) {
                cmbNoTransaksi.addItem(no);
            }
        } catch (SQLException e) {
            UiUtil.error(this, e);
        }
    }

    private void previewBukti() {
        try {
            Object dipilih = cmbNoTransaksi.getSelectedItem();
            Penjualan p = service.ambilTransaksi(dipilih == null ? "" : dipilih.toString());
            new BuktiDialog(this, BuktiUtil.buat(p)).setVisible(true);
        } catch (IllegalArgumentException e) {
            UiUtil.peringatan(this, e.getMessage());
        } catch (SQLException e) {
            UiUtil.error(this, e);
        }
    }

    private void tampilkanRekap() {
        try {
            LocalDate awal = Validasi.parseTanggal(txtAwal.getText(), "Tanggal awal");
            LocalDate akhir = Validasi.parseTanggal(txtAkhir.getText(), "Tanggal akhir");
            List<RekapPenjualan> hasil = service.rekap(awal, akhir);

            modelRekap.setRowCount(0);
            int totalTrx = 0;
            double totalBelanja = 0;
            double totalDiskon = 0;
            for (RekapPenjualan r : hasil) {
                modelRekap.addRow(new Object[]{r.namaPelanggan(), r.jenis(), r.jumlahTransaksi(), r.jumlahItem(),
                        FormatUtil.rupiah(r.totalBelanja()), FormatUtil.rupiah(r.totalDiskon()),
                        FormatUtil.rupiah(r.totalBayar())});
                totalTrx += r.jumlahTransaksi();
                totalBelanja += r.totalBelanja();
                totalDiskon += r.totalDiskon();
            }
            lblTotal.setText("  Total: " + totalTrx + " transaksi | Belanja " + FormatUtil.rupiah(totalBelanja)
                    + " | Diskon " + FormatUtil.rupiah(totalDiskon)
                    + " | Pendapatan " + FormatUtil.rupiah(totalBelanja - totalDiskon));
            if (hasil.isEmpty()) {
                UiUtil.info(this, "Tidak ada transaksi pada periode tersebut");
            }
        } catch (IllegalArgumentException e) {
            UiUtil.peringatan(this, e.getMessage());
        } catch (SQLException e) {
            UiUtil.error(this, e);
        }
    }

    private void cetakRekap() {
        if (modelRekap.getRowCount() == 0) {
            UiUtil.peringatan(this, "Tampilkan data rekap terlebih dahulu");
            return;
        }
        try {
            MessageFormat header = new MessageFormat("Rekap Penjualan Koperasi Mahasiswa "
                    + txtAwal.getText() + " s.d. " + txtAkhir.getText());
            MessageFormat footer = new MessageFormat("Halaman {0}");
            tblRekap.print(JTable.PrintMode.FIT_WIDTH, header, footer);
        } catch (PrinterException e) {
            UiUtil.error(this, "Gagal mencetak: " + e.getMessage());
        }
    }
}

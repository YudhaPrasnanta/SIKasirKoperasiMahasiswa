package com.umk.koperasi.view;

import com.umk.koperasi.dao.ProdukDao;
import com.umk.koperasi.model.Produk;
import com.umk.koperasi.util.FormatUtil;
import com.umk.koperasi.util.UiUtil;
import com.umk.koperasi.util.Validasi;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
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

/** CRUD + pencarian produk. */
public class ProdukFrame extends JFrame {

    private final ProdukDao dao = new ProdukDao();
    private final DefaultTableModel model = UiUtil.modelTabel("ID", "Kode", "Nama", "Jenis", "Harga", "Stok", "Satuan");
    private final JTable tabel = new JTable(model);

    private final JTextField txtKode = new JTextField();
    private final JTextField txtNama = new JTextField();
    private final JComboBox<String> cmbJenis = new JComboBox<>(new String[]{"SATUAN", "TIMBANG"});
    private final JTextField txtHarga = new JTextField();
    private final JTextField txtStok = new JTextField();

    private final JTextField txtCari = new JTextField(18);
    private final JComboBox<String> cmbFilter = new JComboBox<>(new String[]{"SEMUA", "SATUAN", "TIMBANG"});

    private List<Produk> daftarTampil = new ArrayList<>();   // isi tabel saat ini (urutan sama dengan baris)
    private int idTerpilih = 0;

    public ProdukFrame() {
        setTitle("Data Produk");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel panelCari = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelCari.add(new JLabel("Cari (kode / nama):"));
        panelCari.add(txtCari);
        panelCari.add(new JLabel("Jenis:"));
        panelCari.add(cmbFilter);
        JButton btnCari = new JButton("Cari");
        JButton btnReset = new JButton("Tampilkan Semua");
        panelCari.add(btnCari);
        panelCari.add(btnReset);

        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariTabel();
            }
        });

        JPanel form = new JPanel(new GridLayout(3, 4, 8, 8));
        form.add(new JLabel("Kode"));
        form.add(txtKode);
        form.add(new JLabel("Nama"));
        form.add(txtNama);
        form.add(new JLabel("Jenis"));
        form.add(cmbJenis);
        form.add(new JLabel("Harga (per pcs / per kg)"));
        form.add(txtHarga);
        form.add(new JLabel("Stok (pcs / kg)"));
        form.add(txtStok);

        JButton btnTambah = new JButton("Tambah");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnBersih = new JButton("Bersihkan");
        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panelTombol.add(btnTambah);
        panelTombol.add(btnUbah);
        panelTombol.add(btnHapus);
        panelTombol.add(btnBersih);

        JPanel bawah = new JPanel(new BorderLayout(0, 8));
        bawah.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        bawah.add(form, BorderLayout.CENTER);
        bawah.add(panelTombol, BorderLayout.SOUTH);

        add(panelCari, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);

        btnCari.addActionListener(e -> muatData());
        txtCari.addActionListener(e -> muatData());
        btnReset.addActionListener(e -> {
            txtCari.setText("");
            cmbFilter.setSelectedIndex(0);
            muatData();
        });
        btnTambah.addActionListener(e -> tambah());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnBersih.addActionListener(e -> bersihkan());

        setSize(850, 540);
        setLocationRelativeTo(null);
        muatData();
    }

    private void muatData() {
        try {
            daftarTampil = dao.cari(txtCari.getText(), (String) cmbFilter.getSelectedItem());
            model.setRowCount(0);
            for (Produk p : daftarTampil) {
                model.addRow(new Object[]{p.getId(), p.getKode(), p.getNama(), p.getJenis(),
                        FormatUtil.rupiah(p.getHarga()), FormatUtil.angka(p.getStok()), p.getSatuan()});
            }
        } catch (SQLException e) {
            UiUtil.error(this, e);
        }
    }

    private void isiFormDariTabel() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            return;
        }
        Produk p = daftarTampil.get(baris);
        idTerpilih = p.getId();
        txtKode.setText(p.getKode());
        txtNama.setText(p.getNama());
        cmbJenis.setSelectedItem(p.getJenis());
        txtHarga.setText(String.valueOf(p.getHarga()));
        txtStok.setText(String.valueOf(p.getStok()));
    }

    /** Membaca form menjadi objek Produk; validasi angka oleh Validasi, validasi nilai oleh setter model. */
    private Produk bacaForm(int id) {
        double harga = Validasi.parseDouble(txtHarga.getText(), "Harga");
        double stok = Validasi.parseDouble(txtStok.getText(), "Stok");
        return ProdukDao.buatProduk(id, txtKode.getText(), txtNama.getText(),
                (String) cmbJenis.getSelectedItem(), harga, stok);
    }

    private void tambah() {
        try {
            dao.simpan(bacaForm(0));
            UiUtil.info(this, "Produk berhasil ditambahkan");
            bersihkan();
            muatData();
        } catch (IllegalArgumentException e) {
            UiUtil.peringatan(this, e.getMessage());
        } catch (SQLException e) {
            UiUtil.error(this, e);
        }
    }

    private void ubah() {
        if (idTerpilih == 0) {
            UiUtil.peringatan(this, "Pilih produk di tabel terlebih dahulu");
            return;
        }
        try {
            dao.ubah(bacaForm(idTerpilih));
            UiUtil.info(this, "Data produk berhasil diubah");
            bersihkan();
            muatData();
        } catch (IllegalArgumentException e) {
            UiUtil.peringatan(this, e.getMessage());
        } catch (SQLException e) {
            UiUtil.error(this, e);
        }
    }

    private void hapus() {
        if (idTerpilih == 0) {
            UiUtil.peringatan(this, "Pilih produk di tabel terlebih dahulu");
            return;
        }
        if (!UiUtil.konfirmasi(this, "Yakin menghapus produk ini?")) {
            return;
        }
        try {
            dao.hapus(idTerpilih);
            UiUtil.info(this, "Produk berhasil dihapus");
            bersihkan();
            muatData();
        } catch (SQLException e) {
            UiUtil.error(this, e);
        }
    }

    private void bersihkan() {
        idTerpilih = 0;
        txtKode.setText("");
        txtNama.setText("");
        cmbJenis.setSelectedIndex(0);
        txtHarga.setText("");
        txtStok.setText("");
        tabel.clearSelection();
    }
}

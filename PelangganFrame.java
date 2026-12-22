package com.umk.koperasi.view;

import com.umk.koperasi.dao.PelangganDao;
import com.umk.koperasi.model.Pelanggan;
import com.umk.koperasi.util.UiUtil;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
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

/** CRUD + pencarian pelanggan. Form ini hanya mengatur tampilan; data diurus PelangganDao. */
public class PelangganFrame extends JFrame {

    private final PelangganDao dao = new PelangganDao();
    private final DefaultTableModel model = UiUtil.modelTabel("ID", "Nama", "No HP", "Jenis", "No Anggota", "Diskon");
    private final JTable tabel = new JTable(model);

    private final JTextField txtNama = new JTextField();
    private final JTextField txtHp = new JTextField();
    private final JComboBox<String> cmbJenis = new JComboBox<>(new String[]{"UMUM", "ANGGOTA"});
    private final JTextField txtNoAnggota = new JTextField();

    private final JTextField txtCari = new JTextField(18);
    private final JComboBox<String> cmbFilter = new JComboBox<>(new String[]{"SEMUA", "UMUM", "ANGGOTA"});

    private int idTerpilih = 0;   // 0 = belum ada baris yang dipilih

    public PelangganFrame() {
        setTitle("Data Pelanggan");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        // --- Panel pencarian (atas) ---
        JPanel panelCari = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelCari.add(new JLabel("Cari (nama / HP / no anggota):"));
        panelCari.add(txtCari);
        panelCari.add(new JLabel("Jenis:"));
        panelCari.add(cmbFilter);
        JButton btnCari = new JButton("Cari");
        JButton btnReset = new JButton("Tampilkan Semua");
        panelCari.add(btnCari);
        panelCari.add(btnReset);

        // --- Tabel (tengah) ---
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariTabel();
            }
        });

        // --- Form + tombol (bawah) ---
        JPanel form = new JPanel(new GridLayout(2, 4, 8, 8));
        form.add(new JLabel("Nama"));
        form.add(txtNama);
        form.add(new JLabel("No HP"));
        form.add(txtHp);
        form.add(new JLabel("Jenis"));
        form.add(cmbJenis);
        form.add(new JLabel("No Anggota"));
        form.add(txtNoAnggota);
        txtNoAnggota.setEnabled(false);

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

        // --- Aksi tombol ---
        cmbJenis.addActionListener(e -> {
            boolean anggota = "ANGGOTA".equals(cmbJenis.getSelectedItem());
            txtNoAnggota.setEnabled(anggota);
            if (!anggota) {
                txtNoAnggota.setText("");
            }
        });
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

        setSize(800, 520);
        setLocationRelativeTo(null);
        muatData();
    }

    private void muatData() {
        try {
            List<Pelanggan> hasil = dao.cari(txtCari.getText(), (String) cmbFilter.getSelectedItem());
            model.setRowCount(0);
            for (Pelanggan p : hasil) {
                model.addRow(new Object[]{
                        p.getId(), p.getNama(), p.getNoHp(), p.getJenis(),
                        p.getNoAnggota() == null ? "" : p.getNoAnggota(),
                        Math.round(p.getPersenDiskon() * 100) + "%"});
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
        idTerpilih = (Integer) model.getValueAt(baris, 0);
        txtNama.setText((String) model.getValueAt(baris, 1));
        txtHp.setText((String) model.getValueAt(baris, 2));
        cmbJenis.setSelectedItem(model.getValueAt(baris, 3));
        txtNoAnggota.setText((String) model.getValueAt(baris, 4));
    }

    /** Membaca form menjadi objek Pelanggan; validasi dilakukan oleh setter di model. */
    private Pelanggan bacaForm(int id) {
        return PelangganDao.buatPelanggan(id, txtNama.getText(), txtHp.getText(),
                (String) cmbJenis.getSelectedItem(), txtNoAnggota.getText());
    }

    private void tambah() {
        try {
            dao.simpan(bacaForm(0));
            UiUtil.info(this, "Pelanggan berhasil ditambahkan");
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
            UiUtil.peringatan(this, "Pilih pelanggan di tabel terlebih dahulu");
            return;
        }
        try {
            dao.ubah(bacaForm(idTerpilih));
            UiUtil.info(this, "Data pelanggan berhasil diubah");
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
            UiUtil.peringatan(this, "Pilih pelanggan di tabel terlebih dahulu");
            return;
        }
        if (!UiUtil.konfirmasi(this, "Yakin menghapus pelanggan ini?")) {
            return;
        }
        try {
            dao.hapus(idTerpilih);
            UiUtil.info(this, "Pelanggan berhasil dihapus");
            bersihkan();
            muatData();
        } catch (SQLException e) {
            UiUtil.error(this, e);
        }
    }

    private void bersihkan() {
        idTerpilih = 0;
        txtNama.setText("");
        txtHp.setText("");
        cmbJenis.setSelectedIndex(0);
        txtNoAnggota.setText("");
        tabel.clearSelection();
    }
}

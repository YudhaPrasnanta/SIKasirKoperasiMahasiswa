package com.umk.koperasi.view;

import com.umk.koperasi.util.UiUtil;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.print.PrinterException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

/**
 * Preview bukti transaksi (L1). Tombol Cetak membuka dialog cetak sistem;
 * pilih printer "Microsoft Print to PDF" / "Save as PDF" untuk mengekspor PDF.
 */
public class BuktiDialog extends JDialog {

    private final JTextArea area = new JTextArea();

    public BuktiDialog(Frame owner, String teksBukti) {
        super(owner, "Preview Bukti Transaksi", true);
        area.setText(teksBukti);
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        area.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        area.setCaretPosition(0);

        JButton btnCetak = new JButton("Cetak / Simpan PDF");
        JButton btnTutup = new JButton("Tutup");
        btnCetak.addActionListener(e -> cetak());
        btnTutup.addActionListener(e -> dispose());
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.CENTER));
        tombol.add(btnCetak);
        tombol.add(btnTutup);

        add(new JScrollPane(area), BorderLayout.CENTER);
        add(tombol, BorderLayout.SOUTH);
        setSize(460, 520);
        setLocationRelativeTo(owner);
    }

    private void cetak() {
        try {
            area.print();   // menampilkan dialog cetak
        } catch (PrinterException e) {
            UiUtil.error(this, "Gagal mencetak: " + e.getMessage());
        }
    }
}

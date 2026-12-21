package com.umk.koperasi.util;

import java.awt.Component;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/** Pembantu tampilan: dialog pesan dan model tabel yang tidak bisa diedit. */
public class UiUtil {

    private UiUtil() {
    }

    public static DefaultTableModel modelTabel(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public static void info(Component parent, String pesan) {
        JOptionPane.showMessageDialog(parent, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void peringatan(Component parent, String pesan) {
        JOptionPane.showMessageDialog(parent, pesan, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }

    public static void error(Component parent, String pesan) {
        JOptionPane.showMessageDialog(parent, pesan, "Kesalahan", JOptionPane.ERROR_MESSAGE);
    }

    // Overloading: versi khusus untuk SQLException
    public static void error(Component parent, SQLException e) {
        e.printStackTrace();   // detail lengkap hanya di konsol (untuk debugging)
        error(parent, ErrorUtil.ramah(e));
    }

    public static boolean konfirmasi(Component parent, String pesan) {
        return JOptionPane.showConfirmDialog(parent, pesan, "Konfirmasi",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }
}

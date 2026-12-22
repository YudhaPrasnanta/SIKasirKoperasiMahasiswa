package com.umk.koperasi;

import com.umk.koperasi.view.LoginFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Titik awal aplikasi: membuka form login. */
public class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // gagal memakai tampilan sistem -> pakai tampilan bawaan Java
        }
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}

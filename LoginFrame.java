package com.umk.koperasi.view;

import com.umk.koperasi.dao.PetugasDao;
import com.umk.koperasi.model.Petugas;
import com.umk.koperasi.util.UiUtil;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/** Form login kasir. Tidak ada SQL di sini: pengecekan dilakukan oleh PetugasDao. */
public class LoginFrame extends JFrame {

    private final JTextField txtUsername = new JTextField(15);
    private final JPasswordField txtPassword = new JPasswordField(15);
    private final PetugasDao petugasDao = new PetugasDao();

    public LoginFrame() {
        setTitle("Login Kasir - Koperasi Mahasiswa");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JLabel judul = new JLabel("SISTEM INFORMASI KASIR KOPERASI MAHASISWA", SwingConstants.CENTER);
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 15f));
        judul.setBorder(BorderFactory.createEmptyBorder(15, 15, 5, 15));

        JPanel form = new JPanel(new GridLayout(2, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 30));
        form.add(new JLabel("Username"));
        form.add(txtUsername);
        form.add(new JLabel("Password"));
        form.add(txtPassword);

        JButton btnLogin = new JButton("Login");
        btnLogin.addActionListener(e -> prosesLogin());
        getRootPane().setDefaultButton(btnLogin);   // tombol Enter = Login
        JPanel bawah = new JPanel();
        bawah.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        bawah.add(btnLogin);

        add(judul, BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(null);
    }

    private void prosesLogin() {
        String user = txtUsername.getText().trim();
        String pass = new String(txtPassword.getPassword());
        if (user.isEmpty() || pass.isEmpty()) {
            UiUtil.peringatan(this, "Username dan password wajib diisi");
            return;
        }
        try {
            Petugas petugas = petugasDao.login(user, pass);
            if (petugas == null) {
                UiUtil.peringatan(this, "Username atau password salah");
                return;
            }
            new MenuUtamaFrame(petugas).setVisible(true);
            dispose();
        } catch (SQLException ex) {
            UiUtil.error(this, ex);
        }
    }
}

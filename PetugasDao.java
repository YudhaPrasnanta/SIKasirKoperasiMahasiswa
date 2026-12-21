package com.umk.koperasi.dao;

import com.umk.koperasi.model.Petugas;
import com.umk.koperasi.util.Koneksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Akses tabel petugas (khusus untuk login). */
public class PetugasDao {

    /** @return Petugas bila username dan password cocok, atau null bila salah. */
    public Petugas login(String username, String password) throws SQLException {
        String sql = "SELECT id_petugas, username, password, nama FROM petugas WHERE username = ? AND password = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Petugas(rs.getInt("id_petugas"), rs.getString("username"),
                            rs.getString("password"), rs.getString("nama"));
                }
            }
        }
        return null;
    }
}

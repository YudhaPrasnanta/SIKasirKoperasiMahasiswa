package com.umk.koperasi.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Satu-satunya class yang membuat koneksi ke MySQL. Konfigurasi dibaca dari db.properties. */
public class Koneksi {

    private static Properties config;

    private Koneksi() {
    }

    private static synchronized Properties muatKonfigurasi() throws SQLException {
        if (config == null) {
            Properties p = new Properties();
            try (InputStream in = Koneksi.class.getResourceAsStream("/db.properties")) {
                if (in == null) {
                    throw new SQLException("File db.properties tidak ditemukan di src/main/resources");
                }
                p.load(in);
            } catch (IOException e) {
                throw new SQLException("Gagal membaca db.properties: " + e.getMessage(), e);
            }
            config = p;
        }
        return config;
    }

    /** Setiap pemanggil WAJIB menutup koneksi ini (pakai try-with-resources). */
    public static Connection getConnection() throws SQLException {
        Properties p = muatKonfigurasi();
        return DriverManager.getConnection(
                p.getProperty("db.url"),
                p.getProperty("db.user"),
                p.getProperty("db.password", ""));
    }
}

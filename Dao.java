package com.umk.koperasi.dao;

import java.sql.SQLException;
import java.util.List;

/**
 * Kontrak CRUD umum untuk semua DAO master.
 * T adalah tipe data yang ditangani (generic), misalnya Pelanggan atau Produk.
 */
public interface Dao<T> {

    void simpan(T obj) throws SQLException;

    void ubah(T obj) throws SQLException;

    void hapus(int id) throws SQLException;

    List<T> cariSemua() throws SQLException;
}

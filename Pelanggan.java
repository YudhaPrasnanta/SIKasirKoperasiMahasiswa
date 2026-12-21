package com.umk.koperasi.model;

/**
 * Superclass abstract untuk semua jenis pelanggan.
 * Subclass wajib menentukan persen diskon dan jenisnya (overriding).
 */
public abstract class Pelanggan {

    // Encapsulation: semua atribut private
    private int id;
    private String nama;
    private String noHp;

    // Constructor kosong
    public Pelanggan() {
    }

    // Constructor berparameter
    public Pelanggan(int id, String nama, String noHp) {
        this.id = id;
        setNama(nama);   // lewat setter supaya divalidasi
        setNoHp(noHp);
    }

    // ===== Method abstract: WAJIB di-override oleh subclass =====
    /** Persentase diskon, contoh 0.10 berarti 10%. */
    public abstract double getPersenDiskon();

    /** Jenis pelanggan, disimpan di kolom pelanggan.jenis. */
    public abstract String getJenis();

    /** Hanya anggota koperasi yang punya nomor anggota; pelanggan umum mengembalikan null. */
    public String getNoAnggota() {
        return null;
    }

    // ===== Method biasa: memanggil method abstract (polymorphism) =====
    public double hitungDiskon(double totalBelanja) {
        return totalBelanja * getPersenDiskon();
    }

    // ===== Getter & Setter dengan validasi =====
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama pelanggan tidak boleh kosong");
        }
        this.nama = nama.trim();
    }

    public String getNoHp() {
        return noHp;
    }

    public void setNoHp(String noHp) {
        if (noHp != null && !noHp.trim().isEmpty() && !noHp.trim().matches("[0-9]{8,15}")) {
            throw new IllegalArgumentException("No HP harus berupa angka 8-15 digit");
        }
        this.noHp = (noHp == null) ? "" : noHp.trim();
    }

    @Override
    public String toString() {
        return nama + " (" + getJenis() + ")";
    }
}

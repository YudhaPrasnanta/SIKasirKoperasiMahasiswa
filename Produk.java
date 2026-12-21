package com.umk.koperasi.model;

/**
 * Superclass abstract untuk semua produk.
 * Cara menghitung subtotal berbeda tiap jenis, jadi dibuat abstract.
 */
public abstract class Produk {

    private int id;
    private String kode;
    private String nama;
    private double harga;   // harga per satuan (unit) atau per kg
    private double stok;    // unit atau kg

    public Produk() {
    }

    public Produk(int id, String kode, String nama, double harga, double stok) {
        this.id = id;
        setKode(kode);
        setNama(nama);
        setHarga(harga);
        setStok(stok);
    }

    // ===== Method abstract =====
    /** Menghitung subtotal untuk jumlah/berat tertentu. */
    public abstract double hitungSubtotal(double jumlah);

    /** Nama satuan untuk ditampilkan: "pcs" atau "kg". */
    public abstract String getSatuan();

    /** Jenis produk, disimpan di kolom produk.jenis. */
    public abstract String getJenis();

    // ===== Getter & Setter dengan validasi =====
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getKode() {
        return kode;
    }

    public void setKode(String kode) {
        if (kode == null || kode.trim().isEmpty()) {
            throw new IllegalArgumentException("Kode produk tidak boleh kosong");
        }
        this.kode = kode.trim().toUpperCase();
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama produk tidak boleh kosong");
        }
        this.nama = nama.trim();
    }

    public double getHarga() {
        return harga;
    }

    public void setHarga(double harga) {
        if (harga <= 0) {
            throw new IllegalArgumentException("Harga harus lebih dari 0");
        }
        this.harga = harga;
    }

    public double getStok() {
        return stok;
    }

    public void setStok(double stok) {
        if (stok < 0) {
            throw new IllegalArgumentException("Stok tidak boleh negatif");
        }
        this.stok = stok;
    }

    /** Dipanggil setelah transaksi berhasil. */
    public void kurangiStok(double jumlah) {
        if (jumlah > stok) {
            throw new IllegalArgumentException("Stok " + nama + " tidak cukup (sisa " + stok + ")");
        }
        this.stok -= jumlah;
    }

    @Override
    public String toString() {
        return kode + " - " + nama;
    }
}

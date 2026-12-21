package com.umk.koperasi.model;

/**
 * Satu baris belanja dalam sebuah transaksi (Composition di dalam Penjualan).
 * Variabel bertipe Produk bisa berisi ProdukSatuan atau ProdukTimbang (upcasting).
 */
public class DetailPenjualan {

    private int id;
    private Produk produk;
    private double jumlah;
    private double hargaSatuan;   // harga saat transaksi (snapshot)

    public DetailPenjualan() {
    }

    public DetailPenjualan(Produk produk, double jumlah) {
        setProduk(produk);
        setJumlah(jumlah);
        this.hargaSatuan = produk.getHarga();
    }

    /** Subtotal dihitung oleh produk itu sendiri (dynamic binding), dibulatkan ke rupiah. */
    public double getSubtotal() {
        return Math.round(produk.hitungSubtotal(jumlah));
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Produk getProduk() {
        return produk;
    }

    public void setProduk(Produk produk) {
        if (produk == null) {
            throw new IllegalArgumentException("Produk tidak boleh null");
        }
        this.produk = produk;
    }

    public double getJumlah() {
        return jumlah;
    }

    public void setJumlah(double jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah harus lebih dari 0");
        }
        this.jumlah = jumlah;
    }

    public double getHargaSatuan() {
        return hargaSatuan;
    }

    public void setHargaSatuan(double hargaSatuan) {
        if (hargaSatuan < 0) {
            throw new IllegalArgumentException("Harga satuan tidak boleh negatif");
        }
        this.hargaSatuan = hargaSatuan;
    }
}

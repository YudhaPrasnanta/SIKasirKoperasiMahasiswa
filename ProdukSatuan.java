package com.umk.koperasi.model;

/** Produk yang dijual per unit (pcs), contoh: buku tulis, pulpen. */
public class ProdukSatuan extends Produk {

    public ProdukSatuan() {
        super();
    }

    public ProdukSatuan(int id, String kode, String nama, double harga, double stok) {
        super(id, kode, nama, harga, stok);
    }

    /** Stok barang satuan harus bilangan bulat. */
    @Override
    public void setStok(double stok) {
        if (stok != Math.floor(stok)) {
            throw new IllegalArgumentException("Stok produk satuan harus bilangan bulat");
        }
        super.setStok(stok);
    }

    @Override
    public double hitungSubtotal(double jumlah) {
        if (jumlah <= 0 || jumlah != Math.floor(jumlah)) {
            throw new IllegalArgumentException("Jumlah produk satuan harus bilangan bulat positif");
        }
        return getHarga() * jumlah;
    }

    @Override
    public String getSatuan() {
        return "pcs";
    }

    @Override
    public String getJenis() {
        return "SATUAN";
    }
}

package com.umk.koperasi.model;

/** Produk yang dijual berdasarkan berat (kg), contoh: beras, gula. */
public class ProdukTimbang extends Produk {

    private static final double BERAT_MINIMAL = 0.001;   // 1 gram

    public ProdukTimbang() {
        super();
    }

    public ProdukTimbang(int id, String kode, String nama, double hargaPerKg, double stokKg) {
        super(id, kode, nama, hargaPerKg, stokKg);
    }

    @Override
    public double hitungSubtotal(double berat) {
        if (berat < BERAT_MINIMAL) {
            throw new IllegalArgumentException("Berat minimal 0.001 kg");
        }
        return getHarga() * berat;   // boleh pecahan, mis. 2.5 kg
    }

    @Override
    public String getSatuan() {
        return "kg";
    }

    @Override
    public String getJenis() {
        return "TIMBANG";
    }
}

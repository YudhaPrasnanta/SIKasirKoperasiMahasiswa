package com.umk.koperasi.model;

/** Pelanggan biasa: tidak mendapat diskon. */
public class PelangganUmum extends Pelanggan {

    public PelangganUmum() {
        super();
    }

    public PelangganUmum(int id, String nama, String noHp) {
        super(id, nama, noHp);   // memanggil constructor superclass
    }

    @Override
    public double getPersenDiskon() {
        return 0.0;   // 0%
    }

    @Override
    public String getJenis() {
        return "UMUM";
    }
}

package com.umk.koperasi.model;

/** Satu baris hasil laporan L2 (rekap penjualan per pelanggan). Hanya untuk membawa data. */
public record RekapPenjualan(String namaPelanggan, String jenis, int jumlahTransaksi,
                             int jumlahItem, double totalBelanja, double totalDiskon) {

    public double totalBayar() {
        return totalBelanja - totalDiskon;
    }
}

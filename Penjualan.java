package com.umk.koperasi.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Header transaksi penjualan (sekaligus "keranjang belanja").
 * - Composition : memiliki List<DetailPenjualan> (detail tidak berdiri sendiri)
 * - Aggregation : memakai Pelanggan (pelanggan tetap ada walau transaksi dihapus)
 * - Association : dicatat oleh Petugas
 */
public class Penjualan {

    private int id;
    private String noTransaksi;
    private LocalDateTime tanggal;
    private Pelanggan pelanggan;
    private Petugas petugas;
    private final List<DetailPenjualan> daftarDetail = new ArrayList<>();
    private double uangBayar;

    public Penjualan() {
        this.tanggal = LocalDateTime.now();
    }

    public Penjualan(String noTransaksi, Pelanggan pelanggan, Petugas petugas) {
        this();
        setNoTransaksi(noTransaksi);
        setPelanggan(pelanggan);
        setPetugas(petugas);
    }

    // ===== Overloading: dua versi tambahDetail =====

    /** Dipakai kasir: produk sama yang ditambah dua kali digabung, stok dicek. */
    public void tambahDetail(Produk produk, double jumlah) {
        if (produk == null) {
            throw new IllegalArgumentException("Produk harus dipilih");
        }
        produk.hitungSubtotal(jumlah);   // validasi jumlah sesuai jenis produk (pcs bulat / kg pecahan)
        DetailPenjualan ada = cariDetail(produk);
        double sudahDiKeranjang = (ada == null) ? 0 : ada.getJumlah();
        if (sudahDiKeranjang + jumlah > produk.getStok()) {
            throw new IllegalArgumentException("Stok " + produk.getNama() + " tidak cukup (tersedia "
                    + produk.getStok() + " " + produk.getSatuan() + ")");
        }
        if (ada == null) {
            daftarDetail.add(new DetailPenjualan(produk, jumlah));
        } else {
            ada.setJumlah(ada.getJumlah() + jumlah);
        }
    }

    /** Dipakai DAO saat membaca transaksi lama dari database. */
    public void tambahDetail(DetailPenjualan detail) {
        if (detail == null) {
            throw new IllegalArgumentException("Detail tidak boleh null");
        }
        daftarDetail.add(detail);
    }

    private DetailPenjualan cariDetail(Produk produk) {
        for (DetailPenjualan d : daftarDetail) {
            if (d.getProduk().getId() == produk.getId()) {
                return d;
            }
        }
        return null;
    }

    public void hapusDetail(int index) {
        if (index < 0 || index >= daftarDetail.size()) {
            throw new IllegalArgumentException("Item keranjang tidak valid");
        }
        daftarDetail.remove(index);
    }

    public void kosongkanDetail() {
        daftarDetail.clear();
    }

    // ===== Perhitungan otomatis (polymorphism lewat loop) =====
    public double getTotalBelanja() {
        double total = 0;
        for (DetailPenjualan d : daftarDetail) {
            total += d.getSubtotal();
        }
        return total;
    }

    public double getDiskon() {
        return Math.round(pelanggan.hitungDiskon(getTotalBelanja()));
    }

    public double getTotalBayar() {
        return getTotalBelanja() - getDiskon();
    }

    public double getKembalian() {
        return uangBayar - getTotalBayar();
    }

    // ===== Getter & Setter =====
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNoTransaksi() {
        return noTransaksi;
    }

    public void setNoTransaksi(String noTransaksi) {
        if (noTransaksi == null || noTransaksi.trim().isEmpty()) {
            throw new IllegalArgumentException("No transaksi tidak boleh kosong");
        }
        this.noTransaksi = noTransaksi.trim();
    }

    public LocalDateTime getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDateTime tanggal) {
        if (tanggal == null) {
            throw new IllegalArgumentException("Tanggal tidak boleh null");
        }
        this.tanggal = tanggal;
    }

    public Pelanggan getPelanggan() {
        return pelanggan;
    }

    public void setPelanggan(Pelanggan pelanggan) {
        if (pelanggan == null) {
            throw new IllegalArgumentException("Pelanggan harus dipilih");
        }
        this.pelanggan = pelanggan;
    }

    public Petugas getPetugas() {
        return petugas;
    }

    public void setPetugas(Petugas petugas) {
        if (petugas == null) {
            throw new IllegalArgumentException("Petugas tidak boleh null");
        }
        this.petugas = petugas;
    }

    /** Daftar hanya-baca: perubahan harus lewat tambahDetail/hapusDetail. */
    public List<DetailPenjualan> getDaftarDetail() {
        return Collections.unmodifiableList(daftarDetail);
    }

    public double getUangBayar() {
        return uangBayar;
    }

    public void setUangBayar(double uangBayar) {
        if (uangBayar < 0) {
            throw new IllegalArgumentException("Uang bayar tidak boleh negatif");
        }
        this.uangBayar = uangBayar;
    }
}

package com.umk.koperasi.util;

import com.umk.koperasi.model.DetailPenjualan;
import com.umk.koperasi.model.Penjualan;

import java.time.format.DateTimeFormatter;

/** Menyusun teks bukti transaksi (laporan L1) dalam huruf monospasi lebar 42 karakter. */
public class BuktiUtil {

    private static final int LEBAR = 42;

    private BuktiUtil() {
    }

    public static String buat(Penjualan p) {
        StringBuilder sb = new StringBuilder();
        sb.append(tengah("KOPERASI MAHASISWA")).append('\n');
        sb.append(tengah("Universitas Muria Kudus")).append('\n');
        sb.append(garis('=')).append('\n');
        sb.append(String.format("No Transaksi : %s%n", p.getNoTransaksi()));
        sb.append(String.format("Tanggal      : %s%n",
                p.getTanggal().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"))));
        sb.append(String.format("Kasir        : %s%n", p.getPetugas().getNama()));
        sb.append(String.format("Pelanggan    : %s%n", p.getPelanggan().getNama()));
        String noAnggota = p.getPelanggan().getNoAnggota();
        sb.append(String.format("Jenis        : %s%s%n", p.getPelanggan().getJenis(),
                noAnggota == null ? "" : " (" + noAnggota + ")"));
        sb.append(garis('-')).append('\n');

        for (DetailPenjualan d : p.getDaftarDetail()) {
            sb.append(d.getProduk().getNama()).append('\n');
            String kiri = "  " + FormatUtil.angka(d.getJumlah()) + " " + d.getProduk().getSatuan()
                    + " x " + FormatUtil.rupiah(d.getHargaSatuan());
            sb.append(kiriKanan(kiri, FormatUtil.rupiah(d.getSubtotal()))).append('\n');
        }

        sb.append(garis('-')).append('\n');
        sb.append(kiriKanan("Total Belanja", FormatUtil.rupiah(p.getTotalBelanja()))).append('\n');
        String labelDiskon = "Diskon (" + Math.round(p.getPelanggan().getPersenDiskon() * 100) + "%)";
        sb.append(kiriKanan(labelDiskon, "-" + FormatUtil.rupiah(p.getDiskon()))).append('\n');
        sb.append(kiriKanan("TOTAL PEMBAYARAN", FormatUtil.rupiah(p.getTotalBayar()))).append('\n');
        sb.append(kiriKanan("Uang Bayar", FormatUtil.rupiah(p.getUangBayar()))).append('\n');
        sb.append(kiriKanan("Kembalian", FormatUtil.rupiah(p.getKembalian()))).append('\n');
        sb.append(garis('=')).append('\n');
        sb.append(tengah("Terima kasih sudah berbelanja")).append('\n');
        return sb.toString();
    }

    private static String garis(char c) {
        return String.valueOf(c).repeat(LEBAR);
    }

    private static String tengah(String teks) {
        int spasi = Math.max(0, (LEBAR - teks.length()) / 2);
        return " ".repeat(spasi) + teks;
    }

    private static String kiriKanan(String kiri, String kanan) {
        int spasi = Math.max(1, LEBAR - kiri.length() - kanan.length());
        return kiri + " ".repeat(spasi) + kanan;
    }
}

package com.umk.koperasi.util;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/** Pembantu validasi input dari form. Selalu melempar IllegalArgumentException berpesan jelas. */
public class Validasi {

    private Validasi() {
    }

    public static double parseDouble(String teks, String namaField) {
        if (teks == null || teks.trim().isEmpty()) {
            throw new IllegalArgumentException(namaField + " tidak boleh kosong");
        }
        try {
            double nilai = Double.parseDouble(teks.trim().replace(',', '.'));
            if (Double.isNaN(nilai) || Double.isInfinite(nilai)) {
                throw new NumberFormatException();
            }
            return nilai;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(namaField + " harus berupa angka");
        }
    }

    /** Untuk uang: titik/koma pemisah ribuan diabaikan, "100.000" menjadi 100000. */
    public static double parseUang(String teks, String namaField) {
        if (teks == null) {
            throw new IllegalArgumentException(namaField + " tidak boleh kosong");
        }
        String angka = teks.replaceAll("[^0-9]", "");
        if (angka.isEmpty()) {
            throw new IllegalArgumentException(namaField + " harus berupa angka");
        }
        return Double.parseDouble(angka);
    }

    public static LocalDate parseTanggal(String teks, String namaField) {
        try {
            return LocalDate.parse(teks.trim());
        } catch (DateTimeParseException | NullPointerException e) {
            throw new IllegalArgumentException(namaField + " harus berformat yyyy-MM-dd, contoh 2026-12-20");
        }
    }
}

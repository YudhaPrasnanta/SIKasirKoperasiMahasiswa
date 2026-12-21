package com.umk.koperasi.util;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;

/** Format angka gaya Indonesia: 1.250.000 dan koma untuk desimal. */
public class FormatUtil {

    private static final DecimalFormatSymbols SIMBOL = new DecimalFormatSymbols();

    static {
        SIMBOL.setGroupingSeparator('.');
        SIMBOL.setDecimalSeparator(',');
    }

    private FormatUtil() {
    }

    public static String rupiah(double nilai) {
        return "Rp" + new DecimalFormat("#,##0", SIMBOL).format(nilai);
    }

    /** Jumlah/berat: 3 -> "3", 2.5 -> "2,5". */
    public static String angka(double nilai) {
        return new DecimalFormat("#,##0.###", SIMBOL).format(nilai);
    }
}

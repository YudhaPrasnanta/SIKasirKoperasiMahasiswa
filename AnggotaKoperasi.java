package com.umk.koperasi.model;

/** Anggota koperasi: mendapat diskon khusus 10%. */
public class AnggotaKoperasi extends Pelanggan {

    private String noAnggota;

    public AnggotaKoperasi() {
        super();
    }

    public AnggotaKoperasi(int id, String nama, String noHp, String noAnggota) {
        super(id, nama, noHp);
        setNoAnggota(noAnggota);
    }

    @Override
    public String getNoAnggota() {
        return noAnggota;
    }

    public void setNoAnggota(String noAnggota) {
        if (noAnggota == null || noAnggota.trim().isEmpty()) {
            throw new IllegalArgumentException("No anggota wajib diisi untuk anggota koperasi");
        }
        this.noAnggota = noAnggota.trim();
    }

    @Override
    public double getPersenDiskon() {
        return 0.10;   // 10%
    }

    @Override
    public String getJenis() {
        return "ANGGOTA";
    }
}

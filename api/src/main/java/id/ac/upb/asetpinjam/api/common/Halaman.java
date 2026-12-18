package id.ac.upb.asetpinjam.api.common;

import java.util.List;

/**
 * Pembungkus generik untuk hasil daftar agar bentuk respons bisa dipakai ulang
 * untuk tipe data apa pun (aset, peminjaman, dan seterusnya).
 */
public record Halaman<T>(List<T> data, long total) {

    public static <T> Halaman<T> dari(List<T> data) {
        return new Halaman<>(List.copyOf(data), data.size());
    }
}

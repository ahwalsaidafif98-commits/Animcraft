package com.contoh.animasi;

import java.io.UnsupportedEncodingException;
import java.util.LinkedHashMap;
import java.util.Map;

/** Pembaca arsip .brarchive (format Bedrock): header 16 byte, lalu 256 byte per entri. */
public final class BrArchive {

    private BrArchive() {}

    private static int u32(byte[] d, int p) {
        return (d[p] & 0xFF) | (d[p + 1] & 0xFF) << 8 | (d[p + 2] & 0xFF) << 16 | (d[p + 3] & 0xFF) << 24;
    }

    public static Map<String, byte[]> baca(byte[] d) {
        Map<String, byte[]> hasil = new LinkedHashMap<String, byte[]>();
        int jumlah = u32(d, 8);
        int dasar = 16 + 256 * jumlah;
        for (int k = 0; k < jumlah; k++) {
            int b = 16 + 256 * k;
            int panjangNama = d[b] & 0xFF;
            String nama;
            try {
                nama = new String(d, b + 1, panjangNama, "UTF-8");
            } catch (UnsupportedEncodingException e) {
                throw new IllegalStateException(e);
            }
            int offset = u32(d, b + 248);
            int panjang = u32(d, b + 252);
            byte[] isi = new byte[panjang];
            System.arraycopy(d, dasar + offset, isi, 0, panjang);
            hasil.put(nama, isi);
        }
        return hasil;
    }
}

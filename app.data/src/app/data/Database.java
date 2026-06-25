package app.data;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Simulasi database internal untuk menyimpan data Buku dan Kategori.
 * Kelas ini hanya digunakan secara internal oleh modul app.data.
 */
class Database {
    private static final List<Buku> daftarBuku = new ArrayList<>();
    private static final List<Kategori> daftarKategori = new ArrayList<>();
    private static int bukuIdCounter = 1;
    private static int kategoriIdCounter = 1;

    static {
        // Inisialisasi data awal
        Kategori fiksi = tambahKategori("Fiksi");
        Kategori nonFiksi = tambahKategori("Non-Fiksi");
        Kategori teknologi = tambahKategori("Teknologi");
        Kategori sejarah = tambahKategori("Sejarah");

        tambahBuku("Laskar Pelangi", "Andrea Hirata", 85000, 15, fiksi);
        tambahBuku("Bumi Manusia", "Pramoedya Ananta Toer", 95000, 10, fiksi);
        tambahBuku("Sapiens", "Yuval Noah Harari", 120000, 8, nonFiksi);
        tambahBuku("Clean Code", "Robert C. Martin", 150000, 5, teknologi);
        tambahBuku("Java Programming", "Herbert Schildt", 200000, 3, teknologi);
        tambahBuku("Sejarah Indonesia Modern", "M.C. Ricklefs", 110000, 7, sejarah);
        tambahBuku("Atomic Habits", "James Clear", 105000, 12, nonFiksi);
        tambahBuku("The Pragmatic Programmer", "David Thomas", 175000, 4, teknologi);
    }

    static Kategori tambahKategori(String nama) {
        Kategori k = new Kategori(kategoriIdCounter++, nama);
        daftarKategori.add(k);
        return k;
    }

    static Buku tambahBuku(String judul, String penulis, double harga, int stok, Kategori kategori) {
        Buku b = new Buku(bukuIdCounter++, judul, penulis, harga, stok, kategori);
        daftarBuku.add(b);
        return b;
    }

    static List<Buku> semuaBuku() {
        return new ArrayList<>(daftarBuku);
    }

    static List<Kategori> semuaKategori() {
        return new ArrayList<>(daftarKategori);
    }

    static Optional<Buku> cariBukuById(int id) {
        return daftarBuku.stream().filter(b -> b.getId() == id).findFirst();
    }

    static Optional<Kategori> cariKategoriById(int id) {
        return daftarKategori.stream().filter(k -> k.getId() == id).findFirst();
    }

    static List<Buku> cariBukuByKategori(int kategoriId) {
        return daftarBuku.stream()
                .filter(b -> b.getKategori().getId() == kategoriId)
                .collect(java.util.stream.Collectors.toList());
    }

    static boolean hapusBuku(int id) {
        return daftarBuku.removeIf(b -> b.getId() == id);
    }
}

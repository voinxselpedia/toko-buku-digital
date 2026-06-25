package app.data;

import java.util.List;
import java.util.Optional;

/**
 * Service publik modul app.data.
 * Menyediakan akses ke data Buku dan Kategori melalui Database internal.
 */
public class DataService {

    public List<Buku> semuaBuku() {
        return Database.semuaBuku();
    }

    public List<Kategori> semuaKategori() {
        return Database.semuaKategori();
    }

    public Optional<Buku> cariBukuById(int id) {
        return Database.cariBukuById(id);
    }

    public Optional<Kategori> cariKategoriById(int id) {
        return Database.cariKategoriById(id);
    }

    public List<Buku> cariBukuByKategori(int kategoriId) {
        return Database.cariBukuByKategori(kategoriId);
    }

    public Buku tambahBuku(String judul, String penulis, double harga, int stok, int kategoriId) {
        Kategori kategori = Database.cariKategoriById(kategoriId)
                .orElseThrow(() -> new IllegalArgumentException("Kategori dengan ID " + kategoriId + " tidak ditemukan."));
        return Database.tambahBuku(judul, penulis, harga, stok, kategori);
    }

    public Kategori tambahKategori(String nama) {
        return Database.tambahKategori(nama);
    }

    public boolean hapusBuku(int id) {
        return Database.hapusBuku(id);
    }

    public boolean updateStok(int bukuId, int jumlah) {
        Optional<Buku> buku = Database.cariBukuById(bukuId);
        buku.ifPresent(b -> b.setStok(jumlah));
        return buku.isPresent();
    }
}

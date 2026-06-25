package app.ui;

import app.data.Buku;
import app.data.DataService;
import app.data.Kategori;
import app.logic.ItemKeranjang;
import app.logic.LogicService;

import java.util.List;
import java.util.Scanner;

/**
 * Antarmuka CLI untuk Sistem Manajemen Toko Buku Digital.
 * Merupakan main entry point dari seluruh aplikasi.
 * Modul ini HANYA mengakses app.logic dan app.data (paket publik),
 * TIDAK boleh mengakses paket internal app.data secara langsung.
 */
public class MainApp {

    private static final Scanner scanner = new Scanner(System.in);
    private static LogicService logicService;
    private static DataService dataService;

    public static void main(String[] args) {
        dataService  = new DataService();
        logicService = new LogicService(dataService);

        System.out.println("============================================================");
        System.out.println("     SELAMAT DATANG DI SISTEM MANAJEMEN TOKO BUKU DIGITAL  ");
        System.out.println("============================================================");

        boolean running = true;
        while (running) {
            tampilkanMenuUtama();
            int pilihan = readInt("Pilih menu: ");
            switch (pilihan) {
                case 1 -> menuKatalogBuku();
                case 2 -> menuKeranjang();
                case 3 -> menuAdministrasi();
                case 0 -> {
                    System.out.println("\nTerima kasih! Sampai jumpa.");
                    running = false;
                }
                default -> System.out.println("[!] Pilihan tidak valid.\n");
            }
        }
        scanner.close();
    }

    // =========================================================================
    // MENU UTAMA
    // =========================================================================

    private static void tampilkanMenuUtama() {
        System.out.println("\n╔══════════════════════════════╗");
        System.out.println("║        MENU UTAMA            ║");
        System.out.println("╠══════════════════════════════╣");
        System.out.println("║  1. Katalog & Pencarian Buku ║");
        System.out.println("║  2. Keranjang Belanja        ║");
        System.out.println("║  3. Administrasi             ║");
        System.out.println("║  0. Keluar                   ║");
        System.out.println("╚══════════════════════════════╝");
    }

    // =========================================================================
    // MENU KATALOG
    // =========================================================================

    private static void menuKatalogBuku() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- KATALOG BUKU ---");
            System.out.println("1. Lihat semua buku");
            System.out.println("2. Lihat buku per kategori");
            System.out.println("3. Cari buku (judul/penulis)");
            System.out.println("4. Detail buku");
            System.out.println("0. Kembali");

            int pilihan = readInt("Pilih: ");
            switch (pilihan) {
                case 1 -> tampilkanSemuaBuku();
                case 2 -> tampilkanBukuPerKategori();
                case 3 -> cariBuku();
                case 4 -> detailBuku();
                case 0 -> back = true;
                default -> System.out.println("[!] Pilihan tidak valid.");
            }
        }
    }

    private static void tampilkanSemuaBuku() {
        List<Buku> daftar = dataService.semuaBuku();
        System.out.println("\n=== DAFTAR SEMUA BUKU ===");
        if (daftar.isEmpty()) {
            System.out.println("(Tidak ada buku tersedia)");
        } else {
            daftar.forEach(System.out::println);
        }
    }

    private static void tampilkanBukuPerKategori() {
        List<Kategori> kategoriList = dataService.semuaKategori();
        System.out.println("\n=== DAFTAR KATEGORI ===");
        kategoriList.forEach(System.out::println);

        int idKategori = readInt("Masukkan ID kategori: ");
        List<Buku> bukuList = dataService.cariBukuByKategori(idKategori);

        if (bukuList.isEmpty()) {
            System.out.println("[!] Tidak ada buku dalam kategori ini.");
        } else {
            System.out.println("\n--- Buku dalam kategori ---");
            bukuList.forEach(System.out::println);
        }
    }

    private static void cariBuku() {
        System.out.print("Masukkan kata kunci (judul/penulis): ");
        String keyword = scanner.nextLine().trim();
        List<Buku> hasil = logicService.cariBukuByJudul(keyword);

        if (hasil.isEmpty()) {
            System.out.println("[!] Buku tidak ditemukan.");
        } else {
            System.out.println("\n--- Hasil Pencarian ---");
            hasil.forEach(System.out::println);
        }
    }

    private static void detailBuku() {
        int id = readInt("Masukkan ID buku: ");
        dataService.cariBukuById(id).ifPresentOrElse(
            buku -> {
                System.out.println("\n=== DETAIL BUKU ===");
                System.out.println("ID      : " + buku.getId());
                System.out.println("Judul   : " + buku.getJudul());
                System.out.println("Penulis : " + buku.getPenulis());
                System.out.printf ("Harga   : Rp%.0f%n", buku.getHarga());
                System.out.println("Stok    : " + buku.getStok());
                System.out.println("Kategori: " + buku.getKategori().getNama());
            },
            () -> System.out.println("[!] Buku tidak ditemukan.")
        );
    }

    // =========================================================================
    // MENU KERANJANG
    // =========================================================================

    private static void menuKeranjang() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- KERANJANG BELANJA ---");
            System.out.println("1. Lihat keranjang");
            System.out.println("2. Tambah buku ke keranjang");
            System.out.println("3. Hapus buku dari keranjang");
            System.out.println("4. Checkout");
            System.out.println("5. Kosongkan keranjang");
            System.out.println("0. Kembali");

            int pilihan = readInt("Pilih: ");
            switch (pilihan) {
                case 1 -> tampilkanKeranjang();
                case 2 -> tambahKeKeranjang();
                case 3 -> hapusDariKeranjang();
                case 4 -> checkout();
                case 5 -> {
                    logicService.kosongkanKeranjang();
                    System.out.println("[OK] Keranjang dikosongkan.");
                }
                case 0 -> back = true;
                default -> System.out.println("[!] Pilihan tidak valid.");
            }
        }
    }

    private static void tampilkanKeranjang() {
        List<ItemKeranjang> keranjang = logicService.getKeranjang();
        System.out.println("\n=== ISI KERANJANG ===");
        if (keranjang.isEmpty()) {
            System.out.println("(Keranjang kosong)");
        } else {
            keranjang.forEach(System.out::println);
            System.out.printf("Subtotal : Rp%.0f%n", logicService.hitungSubtotal());
            System.out.println("Diskon   :\n" + logicService.getRincianDiskon());
            System.out.printf("Total    : Rp%.0f%n", logicService.hitungTotal());
        }
    }

    private static void tambahKeKeranjang() {
        tampilkanSemuaBuku();
        int idBuku  = readInt("Masukkan ID buku: ");
        int jumlah  = readInt("Masukkan jumlah : ");
        String hasil = logicService.tambahKeKeranjang(idBuku, jumlah);
        System.out.println("[INFO] " + hasil);
    }

    private static void hapusDariKeranjang() {
        tampilkanKeranjang();
        int idBuku = readInt("Masukkan ID buku yang akan dihapus: ");
        if (logicService.hapusDariKeranjang(idBuku)) {
            System.out.println("[OK] Buku berhasil dihapus dari keranjang.");
        } else {
            System.out.println("[!] Buku tidak ditemukan di keranjang.");
        }
    }

    private static void checkout() {
        tampilkanKeranjang();
        if (logicService.getKeranjang().isEmpty()) return;

        System.out.print("Konfirmasi checkout? (y/n): ");
        String konfirmasi = scanner.nextLine().trim();
        if (konfirmasi.equalsIgnoreCase("y")) {
            System.out.println(logicService.prosesCheckout());
        } else {
            System.out.println("[INFO] Checkout dibatalkan.");
        }
    }

    // =========================================================================
    // MENU ADMINISTRASI
    // =========================================================================

    private static void menuAdministrasi() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- ADMINISTRASI ---");
            System.out.println("1. Tambah buku baru");
            System.out.println("2. Hapus buku");
            System.out.println("3. Update stok buku");
            System.out.println("4. Tambah kategori");
            System.out.println("0. Kembali");

            int pilihan = readInt("Pilih: ");
            switch (pilihan) {
                case 1 -> tambahBuku();
                case 2 -> hapusBuku();
                case 3 -> updateStok();
                case 4 -> tambahKategori();
                case 0 -> back = true;
                default -> System.out.println("[!] Pilihan tidak valid.");
            }
        }
    }

    private static void tambahBuku() {
        System.out.println("\n=== TAMBAH BUKU BARU ===");
        System.out.print("Judul   : ");
        String judul   = scanner.nextLine().trim();
        System.out.print("Penulis : ");
        String penulis = scanner.nextLine().trim();
        double harga   = readDouble("Harga   : Rp");
        int stok       = readInt("Stok    : ");

        dataService.semuaKategori().forEach(System.out::println);
        int idKategori = readInt("ID Kategori: ");

        try {
            var buku = dataService.tambahBuku(judul, penulis, harga, stok, idKategori);
            System.out.println("[OK] Buku berhasil ditambahkan: " + buku);
        } catch (IllegalArgumentException e) {
            System.out.println("[!] " + e.getMessage());
        }
    }

    private static void hapusBuku() {
        tampilkanSemuaBuku();
        int id = readInt("Masukkan ID buku yang akan dihapus: ");
        if (dataService.hapusBuku(id)) {
            System.out.println("[OK] Buku berhasil dihapus.");
        } else {
            System.out.println("[!] Buku tidak ditemukan.");
        }
    }

    private static void updateStok() {
        tampilkanSemuaBuku();
        int id   = readInt("Masukkan ID buku: ");
        int stok = readInt("Stok baru       : ");
        if (dataService.updateStok(id, stok)) {
            System.out.println("[OK] Stok berhasil diperbarui.");
        } else {
            System.out.println("[!] Buku tidak ditemukan.");
        }
    }

    private static void tambahKategori() {
        System.out.print("Nama kategori baru: ");
        String nama = scanner.nextLine().trim();
        var k = dataService.tambahKategori(nama);
        System.out.println("[OK] Kategori ditambahkan: " + k);
    }

    // =========================================================================
    // HELPER INPUT
    // =========================================================================

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("[!] Input harus berupa angka.");
            }
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Double.parseDouble(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("[!] Input harus berupa angka.");
            }
        }
    }
}

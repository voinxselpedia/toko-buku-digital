package app.logic;

import app.data.Buku;
import app.data.DataService;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Service utama modul app.logic.
 * Menangani logika bisnis: diskon, perhitungan total, validasi stok, keranjang belanja.
 */
public class LogicService {

    private final DataService dataService;
    private final List<ItemKeranjang> keranjang = new ArrayList<>();

    // Konstanta diskon
    public static final double DISKON_PEMBELIAN_BANYAK = 0.10;  // diskon 10% jika beli >= 3 buku berbeda
    public static final double DISKON_TEKNOLOGI       = 0.05;  // diskon 5% untuk kategori Teknologi
    public static final int    BATAS_PEMBELIAN_BANYAK  = 3;

    public LogicService(DataService dataService) {
        this.dataService = dataService;
    }

    // -------------------------------------------------------------------------
    // Validasi Stok
    // -------------------------------------------------------------------------

    public boolean validasiStok(int bukuId, int jumlahDiminta) {
        Optional<Buku> buku = dataService.cariBukuById(bukuId);
        return buku.map(b -> b.getStok() >= jumlahDiminta).orElse(false);
    }

    // -------------------------------------------------------------------------
    // Keranjang Belanja
    // -------------------------------------------------------------------------

    public String tambahKeKeranjang(int bukuId, int jumlah) {
        Optional<Buku> optBuku = dataService.cariBukuById(bukuId);
        if (optBuku.isEmpty()) {
            return "ERROR: Buku dengan ID " + bukuId + " tidak ditemukan.";
        }
        Buku buku = optBuku.get();

        if (!validasiStok(bukuId, jumlah)) {
            return "ERROR: Stok tidak mencukupi. Stok tersedia: " + buku.getStok();
        }

        // Cek apakah sudah ada di keranjang
        Optional<ItemKeranjang> existing = keranjang.stream()
                .filter(i -> i.getBuku().getId() == bukuId)
                .findFirst();

        if (existing.isPresent()) {
            int totalBaru = existing.get().getJumlah() + jumlah;
            if (!validasiStok(bukuId, totalBaru)) {
                return "ERROR: Stok tidak mencukupi untuk total " + totalBaru + " item.";
            }
            existing.get().setJumlah(totalBaru);
        } else {
            keranjang.add(new ItemKeranjang(buku, jumlah));
        }

        return "OK: \"" + buku.getJudul() + "\" (x" + jumlah + ") ditambahkan ke keranjang.";
    }

    public boolean hapusDariKeranjang(int bukuId) {
        return keranjang.removeIf(i -> i.getBuku().getId() == bukuId);
    }

    public void kosongkanKeranjang() {
        keranjang.clear();
    }

    public List<ItemKeranjang> getKeranjang() {
        return new ArrayList<>(keranjang);
    }

    // -------------------------------------------------------------------------
    // Perhitungan Harga
    // -------------------------------------------------------------------------

    public double hitungSubtotal() {
        return keranjang.stream().mapToDouble(ItemKeranjang::getSubtotal).sum();
    }

    public double hitungDiskon() {
        double subtotal = hitungSubtotal();
        double totalDiskon = 0;

        // Diskon pembelian banyak (>= 3 jenis buku)
        if (keranjang.size() >= BATAS_PEMBELIAN_BANYAK) {
            totalDiskon += subtotal * DISKON_PEMBELIAN_BANYAK;
        }

        // Diskon kategori Teknologi
        for (ItemKeranjang item : keranjang) {
            if ("Teknologi".equalsIgnoreCase(item.getBuku().getKategori().getNama())) {
                totalDiskon += item.getSubtotal() * DISKON_TEKNOLOGI;
            }
        }

        return totalDiskon;
    }

    public double hitungTotal() {
        return hitungSubtotal() - hitungDiskon();
    }

    public String getRincianDiskon() {
        StringBuilder sb = new StringBuilder();
        double subtotal = hitungSubtotal();

        if (keranjang.size() >= BATAS_PEMBELIAN_BANYAK) {
            sb.append(String.format("  Diskon pembelian banyak (10%%): -Rp%.0f%n",
                    subtotal * DISKON_PEMBELIAN_BANYAK));
        }

        for (ItemKeranjang item : keranjang) {
            if ("Teknologi".equalsIgnoreCase(item.getBuku().getKategori().getNama())) {
                sb.append(String.format("  Diskon kategori Teknologi (5%%) untuk \"%s\": -Rp%.0f%n",
                        item.getBuku().getJudul(), item.getSubtotal() * DISKON_TEKNOLOGI));
            }
        }

        if (sb.isEmpty()) sb.append("  (Tidak ada diskon)\n");
        return sb.toString();
    }

    // -------------------------------------------------------------------------
    // Proses Checkout
    // -------------------------------------------------------------------------

    public String prosesCheckout() {
        if (keranjang.isEmpty()) {
            return "ERROR: Keranjang belanja kosong.";
        }

        // Validasi ulang semua stok sebelum checkout
        for (ItemKeranjang item : keranjang) {
            if (!validasiStok(item.getBuku().getId(), item.getJumlah())) {
                return "ERROR: Stok \"" + item.getBuku().getJudul() + "\" tidak mencukupi saat checkout.";
            }
        }

        // Kurangi stok
        for (ItemKeranjang item : keranjang) {
            int stokBaru = item.getBuku().getStok() - item.getJumlah();
            dataService.updateStok(item.getBuku().getId(), stokBaru);
        }

        double subtotal = hitungSubtotal();
        double diskon   = hitungDiskon();
        double total    = hitungTotal();

        StringBuilder struk = new StringBuilder();
        struk.append("========================================\n");
        struk.append("        STRUK PEMBELIAN - TOKO BUKU    \n");
        struk.append("========================================\n");
        struk.append("Item yang dibeli:\n");
        for (ItemKeranjang item : keranjang) {
            struk.append(item).append("\n");
        }
        struk.append("----------------------------------------\n");
        struk.append(String.format("Subtotal : Rp%.0f%n", subtotal));
        struk.append("Diskon   :\n").append(getRincianDiskon());
        struk.append(String.format("TOTAL    : Rp%.0f%n", total));
        struk.append("========================================\n");
        struk.append("Terima kasih telah berbelanja!\n");

        kosongkanKeranjang();
        return struk.toString();
    }

    // -------------------------------------------------------------------------
    // Pencarian & Filter
    // -------------------------------------------------------------------------

    public List<Buku> cariBukuByJudul(String keyword) {
        String kw = keyword.toLowerCase();
        return dataService.semuaBuku().stream()
                .filter(b -> b.getJudul().toLowerCase().contains(kw) ||
                             b.getPenulis().toLowerCase().contains(kw))
                .collect(java.util.stream.Collectors.toList());
    }

    public DataService getDataService() {
        return dataService;
    }
}

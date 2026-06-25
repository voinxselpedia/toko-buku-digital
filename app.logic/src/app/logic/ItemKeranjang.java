package app.logic;

import app.data.Buku;

/**
 * Representasi item di dalam keranjang belanja.
 */
public class ItemKeranjang {
    private Buku buku;
    private int jumlah;

    public ItemKeranjang(Buku buku, int jumlah) {
        this.buku = buku;
        this.jumlah = jumlah;
    }

    public Buku getBuku() { return buku; }
    public int getJumlah() { return jumlah; }
    public void setJumlah(int jumlah) { this.jumlah = jumlah; }

    public double getSubtotal() {
        return buku.getHarga() * jumlah;
    }

    @Override
    public String toString() {
        return String.format("  - %s x%d = Rp%.0f",
                buku.getJudul(), jumlah, getSubtotal());
    }
}

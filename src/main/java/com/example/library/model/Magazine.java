package com.example.library.model;

/**
 * Majalah: koleksi baca di tempat (tidak mengimplementasikan Borrowable),
 * sehingga otomatis ditolak saat transaksi peminjaman.
 */
public class Magazine extends Book {
    private final String issue;

    public Magazine(String bookId, String title, int stock, String issue) {
        super(bookId, title, stock);
        this.issue = issue;
    }

    public String getIssue() {
        return issue;
    }

    @Override
    public String getCategory() {
        return "Majalah";
    }

    @Override
    public String toString() {
        return super.toString() + " - " + issue;
    }
}

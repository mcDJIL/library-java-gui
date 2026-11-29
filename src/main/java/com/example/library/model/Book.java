package com.example.library.model;

import com.example.library.interfaces.Searchable;

/**
 * Kelas abstrak yang merepresentasikan sebuah buku dalam sistem peminjaman.
 * Seluruh koleksi buku (Novel, Textbook, Magazine) mewarisi kelas ini.
 */
public abstract class Book implements Searchable {
    private String bookId;
    private String title;
    private int stock;

    public Book(String bookId, String title, int stock) {
        this.bookId = bookId;
        this.title = title;
        this.stock = Math.max(stock, 0);
    }

    public String getBookId() {
        return bookId;
    }

    public String getTitle() {
        return title;
    }

    public int getStock() {
        return stock;
    }

    /**
     * Mengurangi stok sebanyak 1 jika masih tersedia.
     *
     * @return true jika berhasil, false jika stok habis
     */
    public boolean decreaseStock() {
        if (getStock() > 0) {
            stock--;
            return true;
        }
        return false;
    }

    /**
     * Menambahkan stok sebanyak 1.
     *
     * @return stok setelah ditambahkan
     */
    public int increaseStock() {
        return ++stock;
    }

    /**
     * Kategori buku, wajib diimplementasikan oleh subclass.
     *
     * @return kategori buku
     */
    public abstract String getCategory();

    @Override
    public boolean matches(String keyword) {
        String key = keyword.toLowerCase();
        return bookId.toLowerCase().contains(key)
                || title.toLowerCase().contains(key)
                || getCategory().toLowerCase().contains(key);
    }

    @Override
    public String toString() {
        return "[" + bookId + "] " + title + " (" + getCategory() + ", stok: " + stock + ")";
    }
}

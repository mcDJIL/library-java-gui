package com.example.library.model;

import com.example.library.interfaces.Borrowable;

/**
 * Novel: masa pinjam 7 hari, denda Rp1.000/hari, tidak dapat diperpanjang.
 */
public class Novel extends Book implements Borrowable {
    private final String author;

    public Novel(String bookId, String title, int stock, String author) {
        super(bookId, title, stock);
        this.author = author;
    }

    public String getAuthor() {
        return author;
    }

    @Override
    public String getCategory() {
        return "Novel";
    }

    @Override
    public int getLoanDays() {
        return 7;
    }

    @Override
    public int getLateFeePerDay() {
        return 1000;
    }

    @Override
    public boolean matches(String keyword) {
        return super.matches(keyword) || author.toLowerCase().contains(keyword.toLowerCase());
    }

    @Override
    public String toString() {
        return super.toString() + " - Penulis: " + author;
    }
}

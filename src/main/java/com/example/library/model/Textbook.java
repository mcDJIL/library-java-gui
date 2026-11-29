package com.example.library.model;

import com.example.library.interfaces.Borrowable;
import com.example.library.interfaces.Renewable;

/**
 * Buku Ajar: masa pinjam 14 hari, denda Rp2.000/hari,
 * dapat diperpanjang maksimal 1 kali (+7 hari).
 */
public class Textbook extends Book implements Borrowable, Renewable {
    private final String subject;

    public Textbook(String bookId, String title, int stock, String subject) {
        super(bookId, title, stock);
        this.subject = subject;
    }

    public String getSubject() {
        return subject;
    }

    @Override
    public String getCategory() {
        return "Buku Ajar";
    }

    @Override
    public int getLoanDays() {
        return 14;
    }

    @Override
    public int getLateFeePerDay() {
        return 2000;
    }

    @Override
    public int getMaxRenewals() {
        return 1;
    }

    @Override
    public int getRenewalDays() {
        return 7;
    }

    @Override
    public boolean matches(String keyword) {
        return super.matches(keyword) || subject.toLowerCase().contains(keyword.toLowerCase());
    }

    @Override
    public String toString() {
        return super.toString() + " - Bidang: " + subject;
    }
}

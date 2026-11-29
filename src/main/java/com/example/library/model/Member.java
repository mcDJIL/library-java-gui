package com.example.library.model;

import com.example.library.interfaces.Searchable;

/**
 * Anggota perpustakaan. Menjadi induk bagi Student dan Lecturer.
 * Anggota umum memiliki batas maksimal 2 buku.
 */
public class Member implements Searchable {
    private String memberId;
    private String name;
    private int borrowedCount;
    private static final int DEFAULT_LIMIT = 2;

    public Member(String memberId, String name) {
        this.memberId = memberId;
        this.name = name;
        this.borrowedCount = 0;
    }

    public String getMemberId() {
        return memberId;
    }

    public String getName() {
        return name;
    }

    public int getBorrowedCount() {
        return borrowedCount;
    }

    /**
     * Batas maksimum buku yang dapat dipinjam anggota.
     *
     * @return batas maksimum peminjaman
     */
    public int getMaxLimit() {
        return DEFAULT_LIMIT;
    }

    /**
     * Tipe anggota.
     *
     * @return tipe anggota
     */
    public String getType() {
        return "Umum";
    }

    public boolean canBorrow() {
        return getBorrowedCount() < getMaxLimit();
    }

    public void incrementBorrowed() {
        if (canBorrow()) {
            borrowedCount++;
        }
    }

    public void decrementBorrowed() {
        if (getBorrowedCount() > 0) {
            borrowedCount--;
        }
    }

    @Override
    public boolean matches(String keyword) {
        String key = keyword.toLowerCase();
        return memberId.toLowerCase().contains(key)
                || name.toLowerCase().contains(key)
                || getType().toLowerCase().contains(key);
    }

    @Override
    public String toString() {
        return "[" + memberId + "] " + name + " (" + getType() + ", dipinjam: "
                + borrowedCount + "/" + getMaxLimit() + ")";
    }
}

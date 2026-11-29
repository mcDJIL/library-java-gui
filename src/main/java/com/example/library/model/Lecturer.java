package com.example.library.model;

/**
 * Dosen: batas maksimal 5 buku, menyimpan NIDN.
 */
public class Lecturer extends Member {
    private static final int LECTURER_LIMIT = 5;
    private final String nidn;

    public Lecturer(String memberId, String name, String nidn) {
        super(memberId, name);
        this.nidn = nidn;
    }

    public String getNidn() {
        return nidn;
    }

    @Override
    public int getMaxLimit() {
        return LECTURER_LIMIT;
    }

    @Override
    public String getType() {
        return "Dosen";
    }

    @Override
    public String toString() {
        return super.toString() + " - NIDN: " + nidn;
    }
}

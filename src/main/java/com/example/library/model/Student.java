package com.example.library.model;

/**
 * Mahasiswa: batas maksimal 3 buku, menyimpan NRP.
 */
public class Student extends Member {
    private static final int STUDENT_LIMIT = 3;
    private final String nrp;

    public Student(String memberId, String name, String nrp) {
        super(memberId, name);
        this.nrp = nrp;
    }

    public String getNrp() {
        return nrp;
    }

    @Override
    public int getMaxLimit() {
        return STUDENT_LIMIT;
    }

    @Override
    public String getType() {
        return "Mahasiswa";
    }

    @Override
    public String toString() {
        return super.toString() + " - NRP: " + nrp;
    }
}

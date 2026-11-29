package com.example.library.model;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class DataStore {
    // Menggunakan ObservableList agar UI otomatis update jika data berubah
    public static ObservableList<Book> books = FXCollections.observableArrayList();
    public static ObservableList<Member> members = FXCollections.observableArrayList();
    public static History history = new History();
    public static ObservableList<Transaction> activeTransactions = FXCollections.observableArrayList();

    static {
        // Data dummy dengan berbagai subclass Book
        books.addAll(
                new Novel("B001", "Laskar Pelangi", 1, "Andrea Hirata"),
                new Textbook("B002", "Struktur Data & Algoritma", 3, "Informatika"),
                new Magazine("B003", "Tempo", 2, "Edisi 42"),
                new Textbook("B004", "Basis Data Lanjut", 0, "Informatika"),
                new Novel("B005", "Bumi Manusia", 5, "Pramoedya Ananta Toer")
        );

        // Data dummy dengan berbagai subclass Member
        members.addAll(
                new Member("M001", "Dio"),
                new Student("M002", "Areal", "3124600001"),
                new Lecturer("M003", "Dosen Lulu", "0012345601")
        );
    }

    /**
     * Membuat ID buku baru berurutan.
     *
     * @return ID buku berikutnya
     */
    public static String nextBookId() {
        return "B" + String.format("%03d", books.size() + 1);
    }

    /**
     * Membuat ID anggota baru berurutan.
     *
     * @return ID anggota berikutnya
     */
    public static String nextMemberId() {
        return "M" + String.format("%03d", members.size() + 1);
    }
}

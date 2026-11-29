package com.example.library.interfaces;

/**
 * Kontrak untuk item yang dapat dicari berdasarkan kata kunci.
 */
public interface Searchable {

    /**
     * Memeriksa apakah item sesuai dengan kata kunci yang diberikan.
     *
     * @param keyword kata kunci untuk pencarian
     * @return true jika item sesuai dengan kata kunci, false sebaliknya
     */
    boolean matches(String keyword);
}

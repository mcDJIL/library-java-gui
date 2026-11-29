package com.example.library.interfaces;

/**
 * Kontrak untuk item yang dapat diperpanjang masa pinjamnya.
 */
public interface Renewable {

    /**
     * Mendapatkan jumlah maksimum perpanjangan untuk item.
     *
     * @return jumlah maksimum perpanjangan
     */
    int getMaxRenewals();

    /**
     * Mendapatkan jumlah hari yang dapat diperpanjang untuk item.
     *
     * @return periode perpanjangan dalam hari
     */
    int getRenewalDays();
}

package com.example.library.model;

import com.example.library.interfaces.Borrowable;
import com.example.library.interfaces.Renewable;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

/**
 * Transaksi peminjaman, perpanjangan, dan pengembalian buku.
 * Menerapkan polimorfisme melalui interface Borrowable dan Renewable.
 */
public class Transaction {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final String transactionId;
    private final Member member;
    private final Book book;
    private boolean isReturned;
    private LocalDate borrowedDate;
    private LocalDate returnedDate;
    private int renewalCount = 0;
    private int lateFee = 0;
    private String lastMessage = "";

    public Transaction(String transactionId, Member member, Book book) {
        this.transactionId = transactionId;
        this.member = member;
        this.book = book;
        this.isReturned = false;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public Member getMember() {
        return member;
    }

    public Book getBook() {
        return book;
    }

    public boolean isReturned() {
        return isReturned;
    }

    public LocalDate getBorrowedDate() {
        return borrowedDate;
    }

    public LocalDate getReturnedDate() {
        return returnedDate;
    }

    public int getRenewalCount() {
        return renewalCount;
    }

    /**
     * Denda yang dikenakan saat pengembalian (0 jika tepat waktu / belum kembali).
     *
     * @return total denda dalam rupiah
     */
    public int getLateFee() {
        return lateFee;
    }

    /**
     * Pesan terakhir dari proses peminjaman/perpanjangan/pengembalian,
     * dipakai UI untuk menampilkan alasan berhasil atau gagal.
     *
     * @return pesan status terakhir
     */
    public String getLastMessage() {
        return lastMessage;
    }

    /**
     * Tanggal jatuh tempo, memperhitungkan perpanjangan.
     *
     * @return tanggal jatuh tempo atau null jika transaksi belum diproses
     */
    public LocalDate getDueDate() {
        if (borrowedDate == null || !(book instanceof Borrowable borrowable)) {
            return null;
        }
        int extraDays = (book instanceof Renewable renewable) ? renewalCount * renewable.getRenewalDays() : 0;
        return borrowedDate.plusDays(borrowable.getLoanDays() + extraDays);
    }

    public String getStatus() {
        if (borrowedDate == null) {
            return "Ditolak";
        }
        return isReturned ? "Dikembalikan" : "Sedang Dipinjam";
    }

    public boolean processBorrow() {
        return processBorrow(LocalDate.now());
    }

    /**
     * Memproses peminjaman pada tanggal tertentu.
     * Gagal jika transaksi sudah diproses, buku tidak Borrowable,
     * kuota anggota penuh, atau stok habis.
     *
     * @param borrowDate tanggal peminjaman
     * @return true jika berhasil
     */
    public boolean processBorrow(LocalDate borrowDate) {
        if (borrowedDate != null) {
            lastMessage = "Transaksi ini sudah pernah diproses.";
            return false;
        }
        if (!(book instanceof Borrowable)) {
            lastMessage = book.getCategory() + " \"" + book.getTitle()
                    + "\" tidak dapat dipinjam (hanya dibaca di tempat).";
            return false;
        }
        if (!member.canBorrow()) {
            lastMessage = member.getName() + " (" + member.getType()
                    + ") sudah mencapai batas maksimal peminjaman ("
                    + member.getBorrowedCount() + "/" + member.getMaxLimit() + ").";
            return false;
        }
        if (!book.decreaseStock()) {
            lastMessage = "Stok buku \"" + book.getTitle() + "\" habis.";
            return false;
        }

        member.incrementBorrowed();
        borrowedDate = borrowDate;
        isReturned = false;
        lastMessage = member.getName() + " (" + member.getType() + ") meminjam \""
                + book.getTitle() + "\" [" + book.getCategory() + "]. Jatuh tempo: "
                + getDueDate().format(FORMAT) + ". Sisa stok: " + book.getStock();
        return true;
    }

    /**
     * Memperpanjang masa peminjaman bila buku mengimplementasikan Renewable
     * dan batas perpanjangan belum tercapai.
     *
     * @return true jika berhasil
     */
    public boolean renewLoan() {
        if (borrowedDate == null || isReturned) {
            lastMessage = "Transaksi tidak aktif untuk diperpanjang.";
            return false;
        }
        if (!(book instanceof Renewable renewable)) {
            lastMessage = book.getCategory() + " \"" + book.getTitle() + "\" tidak dapat diperpanjang.";
            return false;
        }
        if (renewalCount >= renewable.getMaxRenewals()) {
            lastMessage = "Batas perpanjangan maksimal (" + renewable.getMaxRenewals()
                    + "x) sudah tercapai.";
            return false;
        }
        renewalCount++;
        lastMessage = "Masa pinjam \"" + book.getTitle() + "\" diperpanjang "
                + renewable.getRenewalDays() + " hari. Jatuh tempo baru: "
                + getDueDate().format(FORMAT);
        return true;
    }

    public boolean processReturn() {
        return processReturn(LocalDate.now());
    }

    /**
     * Memproses pengembalian pada tanggal tertentu, menghitung denda keterlambatan.
     *
     * @param returnDate tanggal pengembalian
     * @return true jika berhasil
     */
    public boolean processReturn(LocalDate returnDate) {
        if (borrowedDate == null) {
            lastMessage = "Transaksi ini tidak pernah berhasil dipinjam.";
            return false;
        }
        if (isReturned) {
            lastMessage = "Buku \"" + book.getTitle() + "\" sudah pernah dikembalikan.";
            return false;
        }

        book.increaseStock();
        member.decrementBorrowed();
        isReturned = true;
        returnedDate = returnDate;

        Borrowable borrowable = (Borrowable) book;
        long daysLate = ChronoUnit.DAYS.between(getDueDate(), returnDate);
        lateFee = daysLate > 0 ? borrowable.calculateLateFee((int) daysLate) : 0;

        lastMessage = member.getName() + " mengembalikan \"" + book.getTitle()
                + "\" pada " + returnDate.format(FORMAT) + ". "
                + (daysLate > 0
                    ? "Terlambat " + daysLate + " hari, denda " + rupiah(lateFee)
                    : "Tepat waktu, tanpa denda")
                + ". Stok sekarang: " + book.getStock();
        return true;
    }

    private static String rupiah(int amount) {
        return "Rp" + String.format(Locale.US, "%,d", amount).replace(',', '.');
    }

    private static String formatDate(LocalDate date) {
        return date == null ? "-" : date.format(FORMAT);
    }

    @Override
    public String toString() {
        return "Transaksi " + transactionId + " | " + member.getName() + " | " + book.getTitle()
                + " | " + getStatus() + " | Pinjam: " + formatDate(borrowedDate)
                + " | Kembali: " + formatDate(returnedDate);
    }
}

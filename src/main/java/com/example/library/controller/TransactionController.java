package com.example.library.controller;

import com.example.library.interfaces.Borrowable;
import com.example.library.interfaces.Renewable;
import com.example.library.model.Book;
import com.example.library.model.DataStore;
import com.example.library.model.Member;
import com.example.library.model.Transaction;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

public class TransactionController {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @FXML private ComboBox<Member> memberComboBox;
    @FXML private ComboBox<Book> bookComboBox;
    @FXML private ComboBox<Transaction> activeTransactionComboBox;
    @FXML private Label statusLabel;
    @FXML private Label returnStatusLabel;
    @FXML private Label lblMemberQuota;
    @FXML private Label lblBookPolicy;
    @FXML private Label lblActiveInfo;

    private int trxCounter = 1;

    @FXML
    public void initialize() {
        memberComboBox.setItems(DataStore.members);
        bookComboBox.setItems(DataStore.books);
        activeTransactionComboBox.setItems(DataStore.activeTransactions);

        memberComboBox.setConverter(new StringConverter<>() {
            @Override public String toString(Member m) {
                return m != null ? m.getName() + " (" + m.getType() + ", " + m.getBorrowedCount()
                        + "/" + m.getMaxLimit() + ")" : "";
            }
            @Override public Member fromString(String s) { return null; }
        });

        bookComboBox.setConverter(new StringConverter<>() {
            @Override public String toString(Book b) {
                return b != null ? b.getTitle() + " [" + b.getCategory() + "] (Stok: " + b.getStock() + ")" : "";
            }
            @Override public Book fromString(String s) { return null; }
        });

        activeTransactionComboBox.setConverter(new StringConverter<>() {
            @Override public String toString(Transaction t) {
                return t != null ? t.getTransactionId() + " - " + t.getMember().getName()
                        + " (" + t.getBook().getTitle() + ")" : "";
            }
            @Override public Transaction fromString(String s) { return null; }
        });

        memberComboBox.valueProperty().addListener((obs, old, value) -> updateMemberInfo(value));
        bookComboBox.valueProperty().addListener((obs, old, value) -> updateBookInfo(value));
        activeTransactionComboBox.valueProperty().addListener((obs, old, value) -> updateActiveInfo(value));

        updateMemberInfo(null);
        updateBookInfo(null);
        updateActiveInfo(null);
    }

    /**
     * Menampilkan batas pinjam role dan sisa kuota anggota terpilih.
     */
    private void updateMemberInfo(Member member) {
        if (member == null) {
            lblMemberQuota.setText("Pilih anggota untuk melihat batas pinjam dan sisa kuota.");
            return;
        }

        int remaining = Math.max(member.getMaxLimit() - member.getBorrowedCount(), 0);
        lblMemberQuota.setText("Role " + member.getType() + " • Batas pinjam: " + member.getMaxLimit()
                + " buku • Dipinjam: " + member.getBorrowedCount()
                + " • Sisa kuota: " + remaining + " buku");
    }

    /**
     * Menampilkan kebijakan peminjaman buku terpilih berdasarkan interface
     * Borrowable dan Renewable.
     */
    private void updateBookInfo(Book book) {
        if (book == null) {
            lblBookPolicy.setText("Pilih buku untuk melihat masa pinjam, denda, dan perpanjangan.");
            return;
        }

        if (!(book instanceof Borrowable borrowable)) {
            lblBookPolicy.setText("Koleksi baca di tempat — tidak dapat dipinjam.");
            return;
        }

        String renewInfo = book instanceof Renewable renewable
                ? "Bisa diperpanjang " + renewable.getMaxRenewals() + "x (+" + renewable.getRenewalDays() + " hari)"
                : "Tidak dapat diperpanjang";

        lblBookPolicy.setText("Masa pinjam: " + borrowable.getLoanDays() + " hari • Denda: "
                + rupiah(borrowable.getLateFeePerDay()) + "/hari • " + renewInfo);
    }

    /**
     * Menampilkan jatuh tempo, keterlambatan, dan estimasi denda transaksi aktif.
     */
    private void updateActiveInfo(Transaction trx) {
        if (trx == null) {
            lblActiveInfo.setText("Pilih transaksi aktif untuk melihat jatuh tempo dan denda.");
            return;
        }

        LocalDate dueDate = trx.getDueDate();
        if (dueDate == null) {
            lblActiveInfo.setText("Transaksi belum memiliki tanggal jatuh tempo.");
            return;
        }

        long daysLate = ChronoUnit.DAYS.between(dueDate, LocalDate.now());
        String feeInfo;
        if (daysLate > 0 && trx.getBook() instanceof Borrowable borrowable) {
            feeInfo = "Terlambat " + daysLate + " hari • Denda saat ini: "
                    + rupiah(borrowable.calculateLateFee((int) daysLate));
        } else {
            feeInfo = "Belum terlambat • Tanpa denda";
        }

        lblActiveInfo.setText("Jatuh tempo: " + dueDate.format(FORMAT) + " • Status: "
                + trx.getStatus() + " • " + feeInfo);
    }

    @FXML
    void handleBorrow(ActionEvent event) {
        Member m = memberComboBox.getValue();
        Book b = bookComboBox.getValue();

        if (m == null || b == null) {
            showStatus(statusLabel, "Pilih anggota dan buku!", false);
            return;
        }

        String trxId = "TRX-" + String.format("%03d", trxCounter++);
        Transaction trx = new Transaction(trxId, m, b);

        if (trx.processBorrow(LocalDate.now())) {
            DataStore.history.addRecord(trx);
            DataStore.activeTransactions.add(trx);
            showStatus(statusLabel, "Sukses: " + trx.getLastMessage(), true);
            refreshComboBoxes();
        } else {
            showStatus(statusLabel, "Gagal: " + trx.getLastMessage(), false);
        }
    }

    @FXML
    void handleRenew(ActionEvent event) {
        Transaction trx = activeTransactionComboBox.getValue();
        if (trx == null) {
            showStatus(returnStatusLabel, "Pilih transaksi yang ingin diperpanjang!", false);
            return;
        }

        if (trx.renewLoan()) {
            showStatus(returnStatusLabel, "Sukses: " + trx.getLastMessage(), true);
        } else {
            showStatus(returnStatusLabel, "Gagal: " + trx.getLastMessage(), false);
        }
        refreshComboBoxes();
        updateActiveInfo(trx);
    }

    @FXML
    void handleReturn(ActionEvent event) {
        Transaction trx = activeTransactionComboBox.getValue();
        if (trx == null) {
            showStatus(returnStatusLabel, "Pilih transaksi yang ingin dikembalikan!", false);
            return;
        }

        if (trx.processReturn(LocalDate.now())) {
            DataStore.activeTransactions.remove(trx);
            showStatus(returnStatusLabel, "Sukses: " + trx.getLastMessage(), true);
            refreshComboBoxes();
            updateActiveInfo(null);
        } else {
            showStatus(returnStatusLabel, "Gagal: " + trx.getLastMessage(), false);
        }
    }

    private void showStatus(Label label, String msg, boolean isSuccess) {
        label.setText(msg);
        label.setStyle(isSuccess ? "-fx-text-fill: #10b981;" : "-fx-text-fill: #ef4444;");
    }

    private void refreshComboBoxes() {
        // Render ulang isi ComboBox agar stok/kuota terbaru langsung tampil
        bookComboBox.setItems(null);
        bookComboBox.setItems(DataStore.books);
        memberComboBox.setItems(null);
        memberComboBox.setItems(DataStore.members);
    }

    private static String rupiah(int amount) {
        return "Rp" + String.format(Locale.US, "%,d", amount).replace(',', '.');
    }
}

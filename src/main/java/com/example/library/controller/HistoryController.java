package com.example.library.controller;

import com.example.library.model.DataStore;
import com.example.library.model.Transaction;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class HistoryController {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @FXML private TableView<Transaction> historyTable;
    @FXML private TableColumn<Transaction, String> colTrxId;
    @FXML private TableColumn<Transaction, String> colMember;
    @FXML private TableColumn<Transaction, String> colBook;
    @FXML private TableColumn<Transaction, String> colBorrowedDate;
    @FXML private TableColumn<Transaction, String> colDueDate;
    @FXML private TableColumn<Transaction, String> colReturnedDate;
    @FXML private TableColumn<Transaction, String> colStatus;
    @FXML private TableColumn<Transaction, String> colFee;

    @FXML private TextField txtSearch;
    @FXML private Label lblTotalFine;

    private FilteredList<Transaction> filteredLog;

    private String parseDate(LocalDate date) {
        return date == null ? "-" : date.format(FORMAT);
    }

    @FXML
    public void initialize() {
        // Mengubah List biasa dari model History menjadi ObservableList agar bisa dibaca TableView
        ObservableList<Transaction> logData = FXCollections.observableArrayList(DataStore.history.getLog());

        colTrxId.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getTransactionId()));

        colMember.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getMember().getName()
                        + " (" + cell.getValue().getMember().getType() + ")"));

        colBook.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getBook().getTitle()));

        colBorrowedDate.setCellValueFactory(cell ->
                new SimpleStringProperty(parseDate(cell.getValue().getBorrowedDate())));

        colDueDate.setCellValueFactory(cell ->
                new SimpleStringProperty(parseDate(cell.getValue().getDueDate())));

        colReturnedDate.setCellValueFactory(cell ->
                new SimpleStringProperty(parseDate(cell.getValue().getReturnedDate())));

        colStatus.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getStatus()));

        colFee.setCellValueFactory(cell -> {
            int fee = cell.getValue().getLateFee();
            return new SimpleStringProperty(fee > 0 ? rupiah(fee) : "-");
        });

        filteredLog = new FilteredList<>(logData, t -> true);
        historyTable.setItems(filteredLog);

        txtSearch.textProperty().addListener((obs, old, value) -> applyFilter());
        updateTotalFine(logData);
    }

    /**
     * Menyaring riwayat memakai interface Searchable dari Book dan Member.
     */
    private void applyFilter() {
        String keyword = txtSearch.getText() == null ? "" : txtSearch.getText().trim();
        String key = keyword.toLowerCase();

        filteredLog.setPredicate(trx -> {
            if (keyword.isEmpty()) {
                return true;
            }
            return trx.getTransactionId().toLowerCase().contains(key)
                    || trx.getStatus().toLowerCase().contains(key)
                    || trx.getBook().matches(keyword)
                    || trx.getMember().matches(keyword);
        });
    }

    /**
     * Menghitung total denda yang sudah tercatat pada seluruh riwayat transaksi.
     */
    private void updateTotalFine(ObservableList<Transaction> logData) {
        int total = logData.stream().mapToInt(Transaction::getLateFee).sum();
        lblTotalFine.setText("Total denda terkumpul: " + rupiah(total));
    }

    private static String rupiah(int amount) {
        return "Rp" + String.format(Locale.US, "%,d", amount).replace(',', '.');
    }
}

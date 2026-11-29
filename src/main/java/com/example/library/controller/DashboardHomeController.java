package com.example.library.controller;

import com.example.library.model.DataStore;
import com.example.library.model.Transaction;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

import java.util.Locale;

public class DashboardHomeController {

    @FXML private Label lblTotalBooks;
    @FXML private Label lblTotalMembers;
    @FXML private Label lblActiveTransactions;
    @FXML private Label lblTotalHistory;
    @FXML private Label lblTotalFine;

    @FXML
    public void initialize() {
        lblTotalBooks.setText(String.valueOf(DataStore.books.size()));
        lblTotalMembers.setText(String.valueOf(DataStore.members.size()));
        lblActiveTransactions.setText(String.valueOf(DataStore.activeTransactions.size()));
        lblTotalHistory.setText(String.valueOf(DataStore.history.getLog().size()));

        int totalFine = DataStore.history.getLog().stream()
                .mapToInt(Transaction::getLateFee)
                .sum();
        lblTotalFine.setText(rupiah(totalFine));
    }

    private static String rupiah(int amount) {
        return "Rp" + String.format(Locale.US, "%,d", amount).replace(',', '.');
    }
}

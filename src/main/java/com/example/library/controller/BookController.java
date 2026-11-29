package com.example.library.controller;

import com.example.library.interfaces.Borrowable;
import com.example.library.interfaces.Renewable;
import com.example.library.interfaces.Searchable;
import com.example.library.model.Book;
import com.example.library.model.DataStore;
import com.example.library.model.Magazine;
import com.example.library.model.Novel;
import com.example.library.model.Textbook;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.Locale;

public class BookController {
    @FXML private TableView<Book> bookTable;
    @FXML private TableColumn<Book, String> colId, colTitle, colCategory, colDetail, colLoan, colFee, colRenew;
    @FXML private TableColumn<Book, Integer> colStock;

    @FXML private ComboBox<String> cmbCategory;
    @FXML private ComboBox<String> cmbFilter;
    @FXML private TextField txtSearch;
    @FXML private TextField txtTitle;
    @FXML private TextField txtDetail;
    @FXML private TextField txtStock;

    private FilteredList<Book> filteredBooks;

    @FXML
    public void initialize() {
        cmbCategory.setItems(FXCollections.observableArrayList("Novel", "Buku Ajar", "Majalah"));
        cmbCategory.getSelectionModel().selectFirst();
        cmbCategory.valueProperty().addListener((obs, old, value) -> updateDetailPrompt(value));
        updateDetailPrompt(cmbCategory.getValue());

        cmbFilter.setItems(FXCollections.observableArrayList(
                "Semua Kategori", "Novel", "Buku Ajar", "Majalah"));
        cmbFilter.getSelectionModel().selectFirst();

        colId.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getBookId()));
        colTitle.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTitle()));
        colCategory.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getCategory()));
        colStock.setCellValueFactory(cell ->
                new SimpleIntegerProperty(cell.getValue().getStock()).asObject());

        // Polimorfisme inheritance: detail diambil sesuai subclass Book.
        colDetail.setCellValueFactory(cell -> {
            Book b = cell.getValue();
            String detail = "-";
            if (b instanceof Novel n) detail = n.getAuthor();
            else if (b instanceof Textbook t) detail = t.getSubject();
            else if (b instanceof Magazine m) detail = m.getIssue();
            return new SimpleStringProperty(detail);
        });

        // Masa pinjam berasal dari kontrak interface Borrowable.
        colLoan.setCellValueFactory(cell -> {
            Book b = cell.getValue();
            String info = b instanceof Borrowable borrowable
                    ? borrowable.getLoanDays() + " hari"
                    : "Baca di tempat";
            return new SimpleStringProperty(info);
        });

        // Denda per hari berasal dari method Borrowable.
        colFee.setCellValueFactory(cell -> {
            Book b = cell.getValue();
            String info = b instanceof Borrowable borrowable
                    ? rupiah(borrowable.getLateFeePerDay()) + "/hari"
                    : "-";
            return new SimpleStringProperty(info);
        });

        // Kemampuan perpanjangan berasal dari kontrak interface Renewable.
        colRenew.setCellValueFactory(cell -> {
            Book b = cell.getValue();
            String info = b instanceof Renewable renewable
                    ? renewable.getMaxRenewals() + "x (+" + renewable.getRenewalDays() + " hari)"
                    : "Tidak bisa";
            return new SimpleStringProperty(info);
        });

        filteredBooks = new FilteredList<>(DataStore.books, b -> true);
        bookTable.setItems(filteredBooks);

        txtSearch.textProperty().addListener((obs, old, value) -> applyFilter());
        cmbFilter.valueProperty().addListener((obs, old, value) -> applyFilter());
    }

    /**
     * Menyaring katalog memakai kontrak interface Searchable secara polimorfik.
     */
    private void applyFilter() {
        String keyword = txtSearch.getText() == null ? "" : txtSearch.getText().trim();
        String category = cmbFilter.getValue();

        filteredBooks.setPredicate(book -> {
            boolean matchesCategory = category == null
                    || "Semua Kategori".equals(category)
                    || category.equals(book.getCategory());

            if (!matchesCategory) {
                return false;
            }

            Searchable searchable = book;
            return keyword.isEmpty() || searchable.matches(keyword);
        });
    }

    private void updateDetailPrompt(String category) {
        if ("Novel".equals(category)) {
            txtDetail.setPromptText("Nama Penulis");
        } else if ("Buku Ajar".equals(category)) {
            txtDetail.setPromptText("Bidang Studi");
        } else {
            txtDetail.setPromptText("Nomor Edisi");
        }
    }

    @FXML
    void handleAddBook(ActionEvent event) {
        String category = cmbCategory.getValue();
        String title = txtTitle.getText();
        String detail = txtDetail.getText();
        String stockStr = txtStock.getText();

        if (title.isBlank() || stockStr.isBlank()) {
            showAlert("Input Tidak Valid", "Judul dan Stok tidak boleh kosong!");
            return;
        }

        try {
            int stock = Integer.parseInt(stockStr);
            if (stock < 0) throw new NumberFormatException();

            String newId = DataStore.nextBookId();
            String info = detail.isBlank() ? "-" : detail;

            Book book = switch (category) {
                case "Novel" -> new Novel(newId, title, stock, info);
                case "Buku Ajar" -> new Textbook(newId, title, stock, info);
                default -> new Magazine(newId, title, stock, info);
            };

            DataStore.books.add(book);

            txtTitle.clear();
            txtDetail.clear();
            txtStock.clear();
        } catch (NumberFormatException e) {
            showAlert("Input Tidak Valid", "Stok harus berupa angka positif!");
        }
    }

    private static String rupiah(int amount) {
        return "Rp" + String.format(Locale.US, "%,d", amount).replace(',', '.');
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}

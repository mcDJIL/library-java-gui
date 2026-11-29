package com.example.library.controller;

import com.example.library.interfaces.Searchable;
import com.example.library.model.DataStore;
import com.example.library.model.Lecturer;
import com.example.library.model.Member;
import com.example.library.model.Student;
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

public class MemberController {
    @FXML private TableView<Member> memberTable;
    @FXML private TableColumn<Member, String> colId, colName, colType, colIdentity, colBorrowed, colLimit, colRemaining;

    @FXML private ComboBox<String> cmbType;
    @FXML private TextField txtSearch;
    @FXML private TextField txtName;
    @FXML private TextField txtIdentity;

    private FilteredList<Member> filteredMembers;

    @FXML
    public void initialize() {
        cmbType.setItems(FXCollections.observableArrayList("Umum", "Mahasiswa", "Dosen"));
        cmbType.getSelectionModel().selectFirst();

        colId.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getMemberId()));
        colName.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getName()));
        colType.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getType()));

        // Polimorfisme inheritance: identitas diambil sesuai subclass Member.
        colIdentity.setCellValueFactory(cell -> {
            Member m = cell.getValue();
            String id = "-";
            if (m instanceof Student s) id = s.getNrp();
            else if (m instanceof Lecturer l) id = l.getNidn();
            return new SimpleStringProperty(id);
        });

        // Batas pinjam ditentukan oleh override getMaxLimit() tiap role.
        colLimit.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getMaxLimit() + " buku"));

        // Sisa kuota dihitung dari batas pinjam role dikurangi jumlah pinjaman aktif.
        colRemaining.setCellValueFactory(cell -> {
            Member m = cell.getValue();
            int remaining = Math.max(m.getMaxLimit() - m.getBorrowedCount(), 0);
            return new SimpleStringProperty(remaining + " buku");
        });

        colBorrowed.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getBorrowedCount()
                        + "/" + cell.getValue().getMaxLimit()));

        filteredMembers = new FilteredList<>(DataStore.members, m -> true);
        memberTable.setItems(filteredMembers);

        txtSearch.textProperty().addListener((obs, old, value) -> applyFilter());
    }

    /**
     * Menyaring anggota memakai kontrak interface Searchable secara polimorfik.
     */
    private void applyFilter() {
        String keyword = txtSearch.getText() == null ? "" : txtSearch.getText().trim();

        filteredMembers.setPredicate(member -> {
            Searchable searchable = member;
            return keyword.isEmpty() || searchable.matches(keyword);
        });
    }

    @FXML
    void handleAddMember(ActionEvent event) {
        String type = cmbType.getValue();
        String name = txtName.getText();
        String identity = txtIdentity.getText();

        if (name.isBlank()) {
            showAlert("Nama anggota tidak boleh kosong!");
            return;
        }

        String newId = DataStore.nextMemberId();
        String info = identity.isBlank() ? "-" : identity;

        Member member = switch (type) {
            case "Mahasiswa" -> new Student(newId, name, info);
            case "Dosen" -> new Lecturer(newId, name, info);
            default -> new Member(newId, name);
        };

        DataStore.members.add(member);
        txtName.clear();
        txtIdentity.clear();
    }

    private void showAlert(String content) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Input Tidak Valid");
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}

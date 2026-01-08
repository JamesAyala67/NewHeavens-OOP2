package com.example.demo3;

import com.example.demo3.Client;
import com.example.demo3.DBConnection;
import com.example.demo3.Interment;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;

import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ResourceBundle;

public class HelloController implements Initializable {

    // Client Details
    @FXML private Label clientName, contactNumber, address, pafNumber, clientFile;

    // List and Table
    @FXML private ListView<Client> clientListView;
    @FXML private TableView<Interment> intermentTable;
    @FXML private TableColumn<Interment, Integer> id;
    @FXML private TableColumn<Interment, String> fullName;
    @FXML private TableColumn<Interment, String> dateofBirth;
    @FXML private TableColumn<Interment, String> dateofDeath;

    // Buttons and Popup
    @FXML private Button addIntermentBtn;
    @FXML private AnchorPane intermentPopUp;
    @FXML private AnchorPane editPopUp;
    @FXML private Button editBtn;
    @FXML private Button deleteBtn;

    // Interment Inputs
    @FXML private TextField nameInput;
    @FXML private TextField birthInput;
    @FXML private TextField intermentDateTime;
    @FXML private TextField deathInput;
    @FXML private TextField remarksInput;

    // Contact Person
    @FXML private Label contactPersonName;
    @FXML private Label contactPersonNumber;
    @FXML private Label relation;

    // Edit Fields
    @FXML private TextField holderNameField;
    @FXML private TextField holderNumberField;
    @FXML private TextField holderAddressField;
    @FXML private TextField holderPafField;

    @FXML
    private TableView<Interment> editIntermentTable;
    @FXML private TableColumn<Interment, Integer> intermentNoField;
    @FXML private TableColumn<Interment, String> intermentNameField;
    @FXML private TableColumn<Interment, String> intermentBirthField;
    @FXML private TableColumn<Interment, String> intermentDeathField;

    @FXML private TextField contactNameField;
    @FXML private TextField contactNumberField;
    @FXML private TextField contactRelationField;

    @FXML
    private Button editDeleteBtn;

    @FXML private Label purchaserName;
    @FXML private Label purchaserContact;

    @FXML private Label lotType;
    @FXML private Label lotSize;
    @FXML private Label blockNumber;
    @FXML private Label lotNumber;
    @FXML private Label paymentPrice;
    @FXML private Label paymentYearsToPay;
    @FXML private Label downpayment;
    @FXML private Label monthlyPayment;

    // Selected Client (STRING ID)
    private String selectedClientId = null;

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        loadPeople();
        ListView();
        setupSelectionListener();

        intermentTable.setVisible(false);
        addIntermentBtn.setVisible(false);
        intermentPopUp.setVisible(false);
        editPopUp.setVisible(false);
        editBtn.setVisible(false);
        deleteBtn.setVisible(false);
        editDeleteBtn.setDisable(true);

        editIntermentTable.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, oldSelection, newSelection) -> {
                    editDeleteBtn.setDisable(newSelection == null);
                });


        intermentTable.managedProperty().bind(intermentTable.visibleProperty());
        addIntermentBtn.managedProperty().bind(addIntermentBtn.visibleProperty());
        intermentPopUp.managedProperty().bind(intermentPopUp.visibleProperty());
        editPopUp.managedProperty().bind(editPopUp.visibleProperty());
        editBtn.managedProperty().bind(editBtn.visibleProperty());
        deleteBtn.managedProperty().bind(deleteBtn.visibleProperty());

        id.setCellValueFactory(data ->
                new javafx.beans.property.SimpleIntegerProperty(data.getValue().getId()).asObject());

        fullName.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getFullName()));

        dateofBirth.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getDateOfBirth()));

        dateofDeath.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getDateOfDeath()));



        intermentNoField.setCellValueFactory(data ->
                new javafx.beans.property.SimpleIntegerProperty(data.getValue().getId()).asObject());

        intermentNameField.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getFullName()));

        intermentBirthField.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getDateOfBirth()));

        intermentDeathField.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getDateOfDeath()));

    }

    // LOAD CLIENT LIST
    private void loadPeople() {

        ObservableList<Client> people = FXCollections.observableArrayList();
        String sql = "SELECT client_id, name FROM clients";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                people.add(new Client(
                        rs.getString("name"),
                        rs.getString("client_id")
                ));
            }

            clientListView.setItems(people);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void ListView() {
        clientListView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Client c, boolean empty) {
                super.updateItem(c, empty);
                if (empty || c == null) {
                    setGraphic(null);
                } else {
                    Label idLabel = new Label(c.getId());
                    Label nameLabel = new Label(c.getName());
                    setGraphic(new HBox(20, idLabel, nameLabel));
                }
            }
        });
    }

    private void setupSelectionListener() {
        clientListView.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, oldVal, selected) -> {

                    if (selected == null) return;

                    selectedClientId = selected.getId();

                    loadClientDetails(selectedClientId);
                    loadIntermentByClient(selectedClientId);
                    loadContactPerson(selectedClientId);
                    loadPurchaser(selectedClientId);
                    loadPayment(selectedClientId);

                    editBtn.setVisible(true);
                    deleteBtn.setVisible(true);
                });
    }

    // CLIENT DETAILS
    private void loadClientDetails(String client_id) {

        String sql = """
            SELECT 
            name,
             a.contact_number,
             a.address,
             a.paf_no,
             b.file_name
            FROM clients a
            LEFT JOIN client_files b ON a.client_id = b.client_id
            WHERE a.client_id = ?
        """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, client_id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                clientName.setText(rs.getString("name"));
                contactNumber.setText(rs.getString("contact_number"));
                address.setText(rs.getString("address"));
                pafNumber.setText(rs.getString("paf_no"));

                clientFile.setText(rs.getString("file_name"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }



    private void loadPayment(String clientId){

        String sql = """
                SELECT lot_type,
                lot_size,
                block_no,
                lot_no,
                price,
                years_to_pay,
                downpayment,
                monthly_payment
                FROM payments
                WHERE client_id = ?
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, clientId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                lotType.setText(rs.getString("lot_type"));
                lotSize.setText(rs.getString("lot_size"));
                blockNumber.setText(rs.getString("block_no"));
                lotNumber.setText(rs.getString("lot_no"));
                paymentPrice.setText(rs.getString("price"));
                paymentYearsToPay.setText(rs.getString("years_to_pay"));
                downpayment.setText(rs.getString("downpayment"));
                monthlyPayment.setText(rs.getString("monthly_payment"));

            } else {
                lotType.setText(rs.getString(""));
                lotSize.setText(rs.getString(""));
                blockNumber.setText(rs.getString(""));
                lotNumber.setText(rs.getString(""));
                paymentPrice.setText(rs.getString(""));
                paymentYearsToPay.setText(rs.getString(""));
                downpayment.setText(rs.getString(""));
                monthlyPayment.setText(rs.getString(""));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void loadPurchaser(String clientId){

        String sql = """
                SELECT name, contact_number
                FROM copurchasers
                WHERE client_id = ?
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, clientId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                purchaserName.setText(rs.getString("name"));
                purchaserContact.setText(rs.getString("contact_number"));
            } else {
                purchaserName.setText("");
                purchaserContact.setText("");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // CONTACT PERSON
    private void loadContactPerson(String clientId) {

        String sql = """
            SELECT name, contact_number, relation
            FROM contact_persons
            WHERE client_id = ?
        """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, clientId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                contactPersonName.setText(rs.getString("name"));
                contactPersonNumber.setText(rs.getString("contact_number"));
                relation.setText(rs.getString("relation"));
            } else {
                contactPersonName.setText("");
                contactPersonNumber.setText("");
                relation.setText("");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // INTERMENT
    private void loadIntermentByClient(String clientId) {

        ObservableList<Interment> interments = FXCollections.observableArrayList();

        String sql = """
            SELECT id, full_name, dob, dod
            FROM interments
            WHERE client_id = ?
        """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, clientId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                interments.add(new Interment(
                        rs.getInt("id"),
                        rs.getString("full_name"),
                        rs.getString("dob"),
                        rs.getString("dod")
                ));
            }

            if (interments.isEmpty()) {
                intermentTable.getItems().clear();
                intermentTable.setVisible(false);
                addIntermentBtn.setVisible(true);
            } else {
                intermentTable.setItems(interments);
                intermentTable.setVisible(true);
                addIntermentBtn.setVisible(false);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void addInterment(ActionEvent event) {

        if (selectedClientId == null) return;

        String fullName = nameInput.getText().trim();
        String dob = birthInput.getText().trim();
        String dod = deathInput.getText().trim();
        String intermentDT = intermentDateTime.getText().trim();
        String remarks = remarksInput.getText().trim();

        // basic validation
        if (fullName.isEmpty() || intermentDT.isEmpty()) {
            return;
        }

        String sql = """
        INSERT INTO interments
        (client_id, full_name, dob, dod, interment_datetime, remarks)
        VALUES (?, ?, ?, ?, ?, ?)
    """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, selectedClientId);
            ps.setString(2, fullName);
            ps.setString(3, dob.isEmpty() ? null : dob);
            ps.setString(4, dod.isEmpty() ? null : dod);
            ps.setString(5, intermentDT);
            ps.setString(6, remarks.isEmpty() ? null : remarks);

            ps.executeUpdate();

            clearIntermentInputs();
            hideIntermentPopUp();
            loadIntermentByClient(selectedClientId);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    private void clearIntermentInputs() {
        nameInput.clear();
        birthInput.clear();
        deathInput.clear();
        intermentDateTime.clear();
        remarksInput.clear();
    }

    @FXML
    private void showIntermentPopUp() {
        intermentPopUp.setVisible(true);
    }

    @FXML
    private void hideIntermentPopUp() {
        intermentPopUp.setVisible(false);
    }

    @FXML
    private void showEditPopUp(){

        holderNameField.setText(clientName.getText());
        holderNumberField.setText(contactNumber.getText());
        holderAddressField.setText(address.getText());
        holderPafField.setText(pafNumber.getText());

        editIntermentTable.setItems(intermentTable.getItems());

        contactNameField.setText(contactPersonName.getText());
        contactNumberField.setText(contactPersonNumber.getText());
        contactRelationField.setText(relation.getText());

        editPopUp.setVisible(true);
    }

    @FXML
    private void editDeleteItem() {

        Object selectedItem = editIntermentTable.getSelectionModel().getSelectedItem();

        if (selectedItem == null) {
            return;
        }

        editIntermentTable.getItems().remove(selectedItem);

        //disable delete again after removal
        editDeleteBtn.setDisable(true);
    }














    @FXML
    private void editSaveChanges() {

        if (selectedClientId == null) return;

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false); // transactional safety

            // Update the client details
            String updateClient = """
            UPDATE clients
            SET name = ?, contact_number = ?, address = ?, paf_no = ?
            WHERE client_id = ?
        """;

            try (PreparedStatement ps = con.prepareStatement(updateClient)) {
                ps.setString(1, holderNameField.getText());
                ps.setString(2, holderNumberField.getText());
                ps.setString(3, holderAddressField.getText());
                ps.setString(4, holderPafField.getText());
                ps.setString(5, selectedClientId);
                ps.executeUpdate();
            }

            // update the contact person
            String updateContact = """
            UPDATE contact_persons
            SET name = ?, contact_number = ?, relation = ?
            WHERE client_id = ?
        """;

            try (PreparedStatement ps = con.prepareStatement(updateContact)) {
                ps.setString(1, contactNameField.getText());
                ps.setString(2, contactNumberField.getText());
                ps.setString(3, contactRelationField.getText());
                ps.setString(4, selectedClientId);
                ps.executeUpdate();
            }

            // update the interment table
            String deleteInterment = "DELETE FROM interments WHERE id = ?";

            try (PreparedStatement ps = con.prepareStatement(deleteInterment)) {

                // get current IDs in UI
                ObservableList<Interment> current = editIntermentTable.getItems();

                String fetchIds = "SELECT id FROM interments WHERE client_id = ?";
                try (PreparedStatement fetch = con.prepareStatement(fetchIds)) {
                    fetch.setString(1, selectedClientId);
                    ResultSet rs = fetch.executeQuery();

                    while (rs.next()) {
                        int dbId = rs.getInt("id");

                        boolean stillExists = current.stream()
                                .anyMatch(i -> i.getId() == dbId);

                        if (!stillExists) {
                            ps.setInt(1, dbId);
                            ps.executeUpdate();
                        }
                    }
                }
            }

            con.commit();

            // Refresh the UI and close the Edit Section
            loadClientDetails(selectedClientId);
            loadContactPerson(selectedClientId);
            loadIntermentByClient(selectedClientId);

            editPopUp.setVisible(false);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void deleteClient() {

        if (selectedClientId == null) return;

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            // 1. Delete interments
            try (PreparedStatement ps =
                         con.prepareStatement("DELETE FROM interments WHERE client_id = ?")) {
                ps.setString(1, selectedClientId);
                ps.executeUpdate();
            }

            // 2. Delete contact persons
            try (PreparedStatement ps =
                         con.prepareStatement("DELETE FROM contact_persons WHERE client_id = ?")) {
                ps.setString(1, selectedClientId);
                ps.executeUpdate();
            }

            // 3. Delete client files
            try (PreparedStatement ps =
                         con.prepareStatement("DELETE FROM client_files WHERE client_id = ?")) {
                ps.setString(1, selectedClientId);
                ps.executeUpdate();
            }

            // 4. Delete client itself
            try (PreparedStatement ps =
                         con.prepareStatement("DELETE FROM clients WHERE client_id = ?")) {
                ps.setString(1, selectedClientId);
                ps.executeUpdate();
            }

            con.commit();

            // Reset UI
            selectedClientId = null;
            clientListView.getItems().clear();
            loadPeople();

            clientName.setText("");
            contactNumber.setText("");
            address.setText("");
            pafNumber.setText("");
            clientFile.setText("");

            intermentTable.getItems().clear();
            intermentTable.setVisible(false);

            contactPersonName.setText("");
            contactPersonNumber.setText("");
            relation.setText("");

            editBtn.setVisible(false);
            deleteBtn.setVisible(false);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}


package oi.hamadeni.tp4_javafx.Controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import java.sql.SQLException;
import java.util.Optional;

import oi.hamadeni.tp4_javafx.DAO.CoursDAO;
import oi.hamadeni.tp4_javafx.Model.Cours;

public class CoursController {
    @FXML private TableView<Cours> tableView;
    @FXML private TableColumn<Cours, String> colCode;
    @FXML private TableColumn<Cours, String> colIntitule;

    @FXML private TextField txtCode;
    @FXML private TextField txtIntitule;

    @FXML private Button btnSupprimer;
    @FXML private Button btnEnregistrer;
    @FXML private Button btnAnnuler;

    private CoursDAO coursDAO;
    private ObservableList<Cours> coursList;
    private Cours selectedCours;
    private boolean modeEdition = false;

    public void initialize() {
        coursDAO = new CoursDAO();
        coursList = FXCollections.observableArrayList();

        colCode.setCellValueFactory(new PropertyValueFactory<>("code"));
        colIntitule.setCellValueFactory(new PropertyValueFactory<>("intitule"));

        tableView.setItems(coursList);
        tableView.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldVal, newVal) -> onCoursSelected(newVal)
        );

        chargerCours();
    }

    private void chargerCours() {
        try {
            coursList.clear();
            coursList.addAll(coursDAO.findAll());
        } catch (SQLException e) {
            showError("Erreur de chargement", "Impossible de charger les cours : " + e.getMessage());
        }
    }

    private void onCoursSelected(Cours cours) {
        selectedCours = cours;
        if (cours != null && !modeEdition) {
            txtCode.setText(cours.getCode());
            txtIntitule.setText(cours.getIntitule());
            btnSupprimer.setDisable(false);
        }
    }

    @FXML
    private void handleNouveau() {
        modeEdition = true;
        selectedCours = null;
        txtCode.clear();
        txtIntitule.clear();

        txtCode.setDisable(false);
        txtIntitule.setDisable(false);
        btnEnregistrer.setDisable(false);
        btnAnnuler.setDisable(false);
        btnSupprimer.setDisable(true);
        tableView.setDisable(true);
    }

    @FXML
    private void handleEnregistrer() {
        if (!validerChamps()) {
            return;
        }

        try {
            if (selectedCours == null) {
                Cours cours = new Cours();
                cours.setCode(txtCode.getText().trim());
                cours.setIntitule(txtIntitule.getText().trim());
                coursDAO.create(cours);
                showInfo("Succès", "Cours créé avec succès");
            } else {
                selectedCours.setCode(txtCode.getText().trim());
                selectedCours.setIntitule(txtIntitule.getText().trim());
                coursDAO.update(selectedCours);
                showInfo("Succès", "Cours modifié avec succès");
            }

            chargerCours();
            handleAnnuler();
        } catch (SQLException e) {
            showError("Erreur", "Impossible d'enregistrer : " + e.getMessage());
        }
    }

    @FXML
    private void handleAnnuler() {
        modeEdition = false;
        txtCode.setDisable(true);
        txtIntitule.setDisable(true);
        btnEnregistrer.setDisable(true);
        btnAnnuler.setDisable(true);
        tableView.setDisable(false);

        if (selectedCours != null) {
            onCoursSelected(selectedCours);
        } else {
            txtCode.clear();
            txtIntitule.clear();
        }
    }

    @FXML
    private void handleSupprimer() {
        if (selectedCours == null) return;

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmation");
        confirm.setHeaderText("Supprimer le cours ?");
        confirm.setContentText("Toutes les associations avec les filières et étudiants seront supprimées.");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                coursDAO.delete(selectedCours.getId());
                showInfo("Succès", "Cours supprimé avec succès");
                chargerCours();
                selectedCours = null;
                txtCode.clear();
                txtIntitule.clear();
                btnSupprimer.setDisable(true);
            } catch (SQLException e) {
                showError("Erreur", e.getMessage());
            }
        }
    }

    @FXML
    private void handleRetour() {
        Stage stage = (Stage) tableView.getScene().getWindow();
        stage.close();
    }

    private boolean validerChamps() {
        if (txtCode.getText().trim().isEmpty()) {
            showWarning("Attention", "Le code est obligatoire");
            return false;
        }
        if (txtIntitule.getText().trim().isEmpty()) {
            showWarning("Attention", "L'intitulé est obligatoire");
            return false;
        }
        return true;
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showWarning(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

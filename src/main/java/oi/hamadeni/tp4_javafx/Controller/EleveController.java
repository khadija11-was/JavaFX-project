package oi.hamadeni.tp4_javafx.Controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import oi.hamadeni.tp4_javafx.DAO.EleveDAO;
import oi.hamadeni.tp4_javafx.DAO.FiliereDAO;
import oi.hamadeni.tp4_javafx.Model.Cours;
import oi.hamadeni.tp4_javafx.Model.Eleve;
import oi.hamadeni.tp4_javafx.Model.Filiere;


import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EleveController {

    @FXML private TableView<Eleve> tableView;
    @FXML private TableColumn<Eleve, String> colMatricule;
    @FXML private TableColumn<Eleve, String> colNom;
    @FXML private TableColumn<Eleve, String> colPrenom;

    @FXML private TextField txtMatricule;
    @FXML private TextField txtNom;
    @FXML private TextField txtPrenom;
    @FXML private TextField txtEmail;
    @FXML private ComboBox<Filiere> comboFiliere;

    @FXML private Button btnSupprimer;
    @FXML private Button btnEnregistrer;
    @FXML private Button btnAnnuler;
    @FXML private Button btnVoirDossier;
    @FXML private Button btnInscrireCours;
    @FXML private Button btnDesinscrireCours;

    @FXML private ListView<Cours> listViewCours;

    private EleveDAO eleveDAO;
    private FiliereDAO filiereDAO;
    private ObservableList<Eleve> eleveList;
    private Eleve selectedEleve;
    private boolean modeEdition = false;

    public void initialize() {
        eleveDAO = new EleveDAO();
        filiereDAO = new FiliereDAO();
        eleveList = FXCollections.observableArrayList();

        colMatricule.setCellValueFactory(new PropertyValueFactory<>("matricule"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));

        tableView.setItems(eleveList);
        tableView.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldVal, newVal) -> onEleveSelected(newVal)
        );

        chargerFilieres();
        chargerEleves();
    }

    private void chargerFilieres() {
        try {
            comboFiliere.setItems(FXCollections.observableArrayList(filiereDAO.findAll()));
        } catch (SQLException e) {
            showError("Erreur", "Impossible de charger les filières : " + e.getMessage());
        }
    }

    private void chargerEleves() {
        try {
            eleveList.clear();
            eleveList.addAll(eleveDAO.findAll());
        } catch (SQLException e) {
            showError("Erreur", "Impossible de charger les étudiants : " + e.getMessage());
        }
    }

    private void onEleveSelected(Eleve eleve) {
        selectedEleve = eleve;
        if (eleve != null && !modeEdition) {
            txtMatricule.setText(eleve.getMatricule());
            txtNom.setText(eleve.getNom());
            txtPrenom.setText(eleve.getPrenom());
            txtEmail.setText(eleve.getEmail());
            comboFiliere.setValue(eleve.getFiliere());
            btnSupprimer.setDisable(false);
            btnVoirDossier.setDisable(false);
            btnInscrireCours.setDisable(false);
            chargerCoursEleve(eleve.getId());
        }
    }

    private void chargerCoursEleve(int eleveId) {
        try {
            List<Cours> cours = eleveDAO.getCoursForEleve(eleveId);
            listViewCours.setItems(FXCollections.observableArrayList(cours));
            btnDesinscrireCours.setDisable(cours.isEmpty());
        } catch (SQLException e) {
            showError("Erreur", "Impossible de charger les cours : " + e.getMessage());
        }
    }

    @FXML
    private void handleNouveau() {
        modeEdition = true;
        selectedEleve = null;
        txtMatricule.clear();
        txtNom.clear();
        txtPrenom.clear();
        txtEmail.clear();
        comboFiliere.setValue(null);
        listViewCours.getItems().clear();

        txtMatricule.setDisable(false);
        txtNom.setDisable(false);
        txtPrenom.setDisable(false);
        txtEmail.setDisable(false);
        comboFiliere.setDisable(false);
        btnEnregistrer.setDisable(false);
        btnAnnuler.setDisable(false);
        btnSupprimer.setDisable(true);
        btnVoirDossier.setDisable(true);
        btnInscrireCours.setDisable(true);
        btnDesinscrireCours.setDisable(true);
        tableView.setDisable(true);
    }

    @FXML
    private void handleEnregistrer() {
        if (!validerChamps()) {
            return;
        }

        try {
            if (selectedEleve == null) {
                Eleve eleve = new Eleve();
                eleve.setMatricule(txtMatricule.getText().trim());
                eleve.setNom(txtNom.getText().trim());
                eleve.setPrenom(txtPrenom.getText().trim());
                eleve.setEmail(txtEmail.getText().trim());
                eleve.setFiliereId(comboFiliere.getValue().getId());
                eleveDAO.create(eleve);
                showInfo("Succès", "Étudiant créé avec succès");
            } else {
                selectedEleve.setMatricule(txtMatricule.getText().trim());
                selectedEleve.setNom(txtNom.getText().trim());
                selectedEleve.setPrenom(txtPrenom.getText().trim());
                selectedEleve.setEmail(txtEmail.getText().trim());
                selectedEleve.setFiliereId(comboFiliere.getValue().getId());
                eleveDAO.update(selectedEleve);
                showInfo("Succès", "Étudiant modifié avec succès");
            }

            chargerEleves();
            handleAnnuler();
        } catch (SQLException e) {
            showError("Erreur", "Impossible d'enregistrer : " + e.getMessage());
        }
    }

    @FXML
    private void handleAnnuler() {
        modeEdition = false;
        txtMatricule.setDisable(true);
        txtNom.setDisable(true);
        txtPrenom.setDisable(true);
        txtEmail.setDisable(true);
        comboFiliere.setDisable(true);
        btnEnregistrer.setDisable(true);
        btnAnnuler.setDisable(true);
        tableView.setDisable(false);

        if (selectedEleve != null) {
            onEleveSelected(selectedEleve);
        } else {
            txtMatricule.clear();
            txtNom.clear();
            txtPrenom.clear();
            txtEmail.clear();
            comboFiliere.setValue(null);
        }
    }

    @FXML
    private void handleSupprimer() {
        if (selectedEleve == null) return;

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmation");
        confirm.setHeaderText("Supprimer l'étudiant ?");
        confirm.setContentText("Toutes les données associées seront supprimées.");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                eleveDAO.delete(selectedEleve.getId());
                showInfo("Succès", "Étudiant supprimé avec succès");
                chargerEleves();
                clearForm();
            } catch (SQLException e) {
                showError("Erreur", e.getMessage());
            }
        }
    }

    @FXML
    private void handleInscrireCours() {
        if (selectedEleve == null) return;

        try {
            List<Cours> coursDisponibles = eleveDAO.getAvailableCoursForEleve(selectedEleve.getId());

            if (coursDisponibles.isEmpty()) {
                showInfo("Information", "Aucun cours disponible pour inscription");
                return;
            }

            Dialog<List<Cours>> dialog = new Dialog<>();
            dialog.setTitle("Inscription aux cours");
            dialog.setHeaderText("Sélectionnez les cours");

            ListView<Cours> listView = new ListView<>(FXCollections.observableArrayList(coursDisponibles));
            listView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
            listView.setPrefHeight(300);

            dialog.getDialogPane().setContent(listView);
            dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

            dialog.setResultConverter(button -> {
                if (button == ButtonType.OK) {
                    return new ArrayList<>(listView.getSelectionModel().getSelectedItems());
                }
                return null;
            });

            Optional<List<Cours>> result = dialog.showAndWait();
            if (result.isPresent() && !result.get().isEmpty()) {
                List<Integer> coursIds = new ArrayList<>();
                for (Cours c : result.get()) {
                    coursIds.add(c.getId());
                }
                eleveDAO.inscrireCours(selectedEleve.getId(), coursIds);
                chargerCoursEleve(selectedEleve.getId());
                showInfo("Succès", "Inscription effectuée avec succès");
            }
        } catch (SQLException e) {
            showError("Erreur", e.getMessage());
        }
    }

    @FXML
    private void handleDesinscrireCours() {
        Cours selectedCours = listViewCours.getSelectionModel().getSelectedItem();
        if (selectedCours == null) {
            showWarning("Attention", "Veuillez sélectionner un cours");
            return;
        }

        try {
            eleveDAO.desinscrireCours(selectedEleve.getId(), selectedCours.getId());
            chargerCoursEleve(selectedEleve.getId());
            showInfo("Succès", "Désinscription effectuée avec succès");
        } catch (SQLException e) {
            showError("Erreur", e.getMessage());
        }
    }

    @FXML
    private void handleVoirDossier() {
        if (selectedEleve == null) return;

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ma/examen/view/DossierDialog.fxml"));
            Parent root = loader.load();

            DossierDialogController controller = loader.getController();
            controller.setEleve(selectedEleve);

            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle("Dossier Administratif");
            stage.setScene(new Scene(root));
            stage.showAndWait();
        } catch (Exception e) {
            showError("Erreur", "Impossible d'ouvrir le dossier : " + e.getMessage());
        }
    }

    @FXML
    private void handleRetour() {
        Stage stage = (Stage) tableView.getScene().getWindow();
        stage.close();
    }

    private void clearForm() {
        selectedEleve = null;
        txtMatricule.clear();
        txtNom.clear();
        txtPrenom.clear();
        txtEmail.clear();
        comboFiliere.setValue(null);
        listViewCours.getItems().clear();
        btnSupprimer.setDisable(true);
        btnVoirDossier.setDisable(true);
        btnInscrireCours.setDisable(true);
        btnDesinscrireCours.setDisable(true);
    }

    private boolean validerChamps() {
        if (txtMatricule.getText().trim().isEmpty()) {
            showWarning("Attention", "Le matricule est obligatoire");
            return false;
        }
        if (txtNom.getText().trim().isEmpty()) {
            showWarning("Attention", "Le nom est obligatoire");
            return false;
        }
        if (txtPrenom.getText().trim().isEmpty()) {
            showWarning("Attention", "Le prénom est obligatoire");
            return false;
        }
        if (comboFiliere.getValue() == null) {
            showWarning("Attention", "La filière est obligatoire");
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

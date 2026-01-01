package oi.hamadeni.tp4_javafx.Controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import oi.hamadeni.tp4_javafx.DAO.CoursDAO;
import oi.hamadeni.tp4_javafx.DAO.FiliereDAO;
import oi.hamadeni.tp4_javafx.Model.Cours;
import oi.hamadeni.tp4_javafx.Model.Filiere;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class FiliereController {
    @FXML
    private TableView<Filiere> tableView;
    @FXML
    private TableColumn<Filiere, String> colCode;
    @FXML
    private TableColumn<Filiere, String> colNom;

    @FXML private TextField txtCode;
    @FXML private TextField txtNom;
    @FXML private TextArea txtDescription;

    @FXML private Button btnSupprimer;
    @FXML private Button btnEnregistrer;
    @FXML private Button btnAnnuler;
    @FXML private Button btnAjouterCours;
    @FXML private Button btnRetirerCours;

    @FXML private ListView<Cours> listViewCours;


    private ObservableList<Filiere> filiereList;
    private FiliereDAO filiereDAO;
    private CoursDAO coursDAO;
    private Filiere selectedFiliere;
    private boolean modeEdition = false;

    public FiliereController() {}
    public void initialize(){
        filiereDAO = new FiliereDAO();
        coursDAO= new CoursDAO();
        filiereList= FXCollections.observableArrayList();
        colCode.setCellValueFactory(new PropertyValueFactory<>("code"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        tableView.setItems(filiereList);
        tableView.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldVal, newVal) -> onFiliereSelected(newVal)
        );
        chargerFilieres();
    }
    private void chargerFilieres(){
        try {
            filiereList.clear();
            filiereList.addAll(filiereDAO.findAll());
        } catch (SQLException e) {
            showError("probleme lors de chargement des filiere", e.getMessage());
        }
    }
    private void onFiliereSelected(Filiere filiere) {
        selectedFiliere = filiere;
        if (filiere != null && !modeEdition) {
            txtCode.setText(filiere.getCode());
            txtNom.setText(filiere.getNom());
            txtDescription.setText(filiere.getDescription());
            btnSupprimer.setDisable(false);
            btnAjouterCours.setDisable(false);
            chargerCoursFiliere(filiere.getId());
        }
    }
    private void chargerCoursFiliere(int filiereId) {
        try {
            List<Cours> cours = filiereDAO.getCoursForFiliere(filiereId);
            listViewCours.setItems(FXCollections.observableArrayList(cours));
            btnRetirerCours.setDisable(cours.isEmpty());
        } catch (SQLException e) {
            showError("Erreur", "Impossible de charger les cours : " + e.getMessage());
        }
    }
    @FXML
    private void handleNouveau() { //ajouter une filiere
        modeEdition = true;
        selectedFiliere = null;
        txtCode.clear();
        txtNom.clear();
        txtDescription.clear();
        listViewCours.getItems().clear();

        txtCode.setDisable(false);
        txtNom.setDisable(false);
        txtDescription.setDisable(false);
        btnEnregistrer.setDisable(false);
        btnAnnuler.setDisable(false);
        btnSupprimer.setDisable(true);
        btnAjouterCours.setDisable(true);
        btnRetirerCours.setDisable(true);
        tableView.setDisable(true);
    }
    @FXML
    private void handleSupprimer() {
        if (selectedFiliere == null) return;

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmation");
        confirm.setHeaderText("Supprimer la filière ?");
        confirm.setContentText("Êtes-vous sûr de vouloir supprimer cette filière ?");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                filiereDAO.delete(selectedFiliere.getId());
                showInfo("Succès", "Filière supprimée avec succès");
                chargerFilieres();
                selectedFiliere = null;
                txtCode.clear();
                txtNom.clear();
                txtDescription.clear();
                listViewCours.getItems().clear();
                btnSupprimer.setDisable(true);
            } catch (SQLException e) {
                showError("Erreur", e.getMessage());
            }
        }
    }
    @FXML
    private void handleAjouterCours() {
        if (selectedFiliere == null) return;

        try {
            List<Cours> coursDisponibles = coursDAO.getCoursNotInFiliere(selectedFiliere.getId());

            if (coursDisponibles.isEmpty()) {
                showInfo("Information", "Aucun cours disponible à ajouter");
                return;
            }

            ChoiceDialog<Cours> dialog = new ChoiceDialog<>(coursDisponibles.get(0), coursDisponibles);
            dialog.setTitle("Ajouter un cours");
            dialog.setHeaderText("Sélectionnez un cours à ajouter");
            dialog.setContentText("Cours :");

            Optional<Cours> result = dialog.showAndWait();
            if (result.isPresent()) {
                filiereDAO.associateCours(selectedFiliere.getId(), result.get().getId());
                chargerCoursFiliere(selectedFiliere.getId());
                showInfo("Succès", "Cours ajouté avec succès");
            }
        } catch (SQLException e) {
            showError("Erreur", "Impossible d'ajouter le cours : " + e.getMessage());
        }
    }
    @FXML
    private void handleRetirerCours() {
        Cours selectedCours = listViewCours.getSelectionModel().getSelectedItem();
        if (selectedCours == null) {
            showWarning("Attention", "Veuillez sélectionner un cours");
            return;
        }

        try {
            filiereDAO.dissociateCours(selectedFiliere.getId(), selectedCours.getId());
            chargerCoursFiliere(selectedFiliere.getId());
            showInfo("Succès", "Cours retiré avec succès");
        } catch (SQLException e) {
            showError("Erreur", "Impossible de retirer le cours : " + e.getMessage());
        }
    }
    @FXML
    private void handleAnnuler() {
        modeEdition = false;
        txtCode.setDisable(true);
        txtNom.setDisable(true);
        txtDescription.setDisable(true);
        btnEnregistrer.setDisable(true);
        btnAnnuler.setDisable(true);
        tableView.setDisable(false);

        if (selectedFiliere != null) {
            onFiliereSelected(selectedFiliere);
        } else {
            txtCode.clear();
            txtNom.clear();
            txtDescription.clear();
        }
    }
    @FXML
    private void handleRetour() {
        Stage stage = (Stage) tableView.getScene().getWindow();
        stage.close();
    }

    @FXML
    private void handleEnregistrer() {
        if (!validerChamps()) {
            return;
        }

        try {
            if (selectedFiliere == null) {
                Filiere filiere = new Filiere();
                filiere.setCode(txtCode.getText().trim());
                filiere.setNom(txtNom.getText().trim());
                filiere.setDescription(txtDescription.getText().trim());
                filiereDAO.create(filiere);
                showInfo("Succès", "Filière créée avec succès");
            } else {
                selectedFiliere.setCode(txtCode.getText().trim());
                selectedFiliere.setNom(txtNom.getText().trim());
                selectedFiliere.setDescription(txtDescription.getText().trim());
                filiereDAO.update(selectedFiliere);
                showInfo("Succès", "Filière modifiée avec succès");
            }

            chargerFilieres();
            handleAnnuler();
        } catch (SQLException e) {
            showError("Erreur", "Impossible d'enregistrer : " + e.getMessage());
        }
    }













    private boolean validerChamps() {
        if (txtCode.getText().trim().isEmpty()) {
            showWarning("Attention", "Le code est obligatoire");
            return false;
        }
        if (txtNom.getText().trim().isEmpty()) {
            showWarning("Attention", "Le nom est obligatoire");
            return false;
        }
        return true;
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

























































    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

}

package oi.hamadeni.tp4_javafx.Controller;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import oi.hamadeni.tp4_javafx.DAO.DossierAdministratifDAO;
import oi.hamadeni.tp4_javafx.Model.DossierAdministratif;
import oi.hamadeni.tp4_javafx.Model.Eleve;

import java.sql.SQLException;
import java.time.LocalDate;

public class DossierDialogController {
    @FXML private Label lblEleve;
    @FXML private Label lblMatricule;
    @FXML private Label lblFiliere;
    @FXML private TextField txtNumeroInscription;
    @FXML private DatePicker dateCreation;
    @FXML private Button btnCreer;
    @FXML private Button btnModifier;

    private DossierAdministratifDAO dossierDAO;
    private Eleve eleve;
    private DossierAdministratif dossier;

    public void initialize() {
        dossierDAO = new DossierAdministratifDAO();
        dateCreation.setValue(LocalDate.now());
    }

    public void setEleve(Eleve eleve) {
        this.eleve = eleve;
        lblEleve.setText(eleve.getNomComplet());
        lblMatricule.setText(eleve.getMatricule());
        lblFiliere.setText(eleve.getFiliere() != null ? eleve.getFiliere().getNom() : "");

        chargerDossier();
    }

    private void chargerDossier() {
        try {
            dossier = dossierDAO.findByEleveId(eleve.getId());
            if (dossier != null) {
                txtNumeroInscription.setText(dossier.getNumeroInscription());
                dateCreation.setValue(dossier.getDateCreation());
                btnCreer.setVisible(false);
                btnModifier.setVisible(true);
            } else {
                btnCreer.setVisible(true);
                btnModifier.setVisible(false);
            }
        } catch (SQLException e) {
            showError("Erreur", "Impossible de charger le dossier : " + e.getMessage());
        }
    }

    @FXML
    private void handleCreer() {
        if (!validerChamps()) {
            return;
        }

        try {
            DossierAdministratif nouveauDossier = new DossierAdministratif();
            nouveauDossier.setNumeroInscription(txtNumeroInscription.getText().trim());
            nouveauDossier.setDateCreation(dateCreation.getValue());
            nouveauDossier.setEleveId(eleve.getId());

            dossierDAO.create(nouveauDossier);
            showInfo("Succès", "Dossier administratif créé avec succès");
            chargerDossier();
        } catch (SQLException e) {
            showError("Erreur", e.getMessage());
        }
    }

    @FXML
    private void handleModifier() {
        if (!validerChamps()) {
            return;
        }

        try {
            dossier.setNumeroInscription(txtNumeroInscription.getText().trim());
            dossier.setDateCreation(dateCreation.getValue());

            dossierDAO.update(dossier);
            showInfo("Succès", "Dossier administratif modifié avec succès");
        } catch (SQLException e) {
            showError("Erreur", "Impossible de modifier le dossier : " + e.getMessage());
        }
    }

    @FXML
    private void handleFermer() {
        Stage stage = (Stage) lblEleve.getScene().getWindow();
        stage.close();
    }

    private boolean validerChamps() {
        if (txtNumeroInscription.getText().trim().isEmpty()) {
            showWarning("Attention", "Le numéro d'inscription est obligatoire");
            return false;
        }
        if (dateCreation.getValue() == null) {
            showWarning("Attention", "La date de création est obligatoire");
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

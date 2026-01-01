package oi.hamadeni.tp4_javafx.Controller;


import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.control.Alert;

public class MainController {

    @FXML
    private void openFilieres() {
        openView("FiliereView.fxml", "Gestion des Filières");
    }

    @FXML
    private void openEleves() {
        openView("EleveView.fxml", "Gestion des Étudiants");
    }

    @FXML
    private void openCours() {
        openView("CoursView.fxml", "Gestion des Cours");
    }

    @FXML
    private void openDossiers() {
        openView("DossierDialog.fxml", "Gestion des Dossiers Administratifs");
    }

    private void openView(String fxmlFile, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/oi/hamadeni/tp4_javafx/View/" + fxmlFile));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle(title);
            stage.setScene(new Scene(root));
            stage.show();
        } catch (Exception e) {
            showError("Erreur d'ouverture", "Impossible d'ouvrir la vue : " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
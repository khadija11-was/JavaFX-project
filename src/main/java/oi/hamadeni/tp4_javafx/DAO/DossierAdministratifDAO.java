package oi.hamadeni.tp4_javafx.DAO;

import oi.hamadeni.tp4_javafx.Model.DossierAdministratif;
import oi.hamadeni.tp4_javafx.Model.Eleve;
import oi.hamadeni.tp4_javafx.Util.DatabaseConnection;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DossierAdministratifDAO {
    public void create(DossierAdministratif dossier) throws SQLException {
        // Vérifier qu'il n'existe pas déjà un dossier pour cet élève
        if (existsForEleve(dossier.getEleveId())) {
            throw new SQLException("Cet élève possède déjà un dossier administratif");
        }

        String sql = "INSERT INTO dossieradministratif (numero_inscription, date_creation, eleve_id) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, dossier.getNumeroInscription());
            stmt.setDate(2, Date.valueOf(dossier.getDateCreation()));
            stmt.setInt(3, dossier.getEleveId());

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    dossier.setId(rs.getInt(1));
                }
            }
        }
    }

    public DossierAdministratif findById(int id) throws SQLException {
        String sql = "SELECT d.*, e.matricule, e.nom, e.prenom, e.email, e.filiere_id " +
                "FROM dossieradministratif d " +
                "INNER JOIN eleve e ON d.eleve_id = e.id " +
                "WHERE d.id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToDossier(rs);
                }
            }
        }
        return null;
    }

    public DossierAdministratif findByEleveId(int eleveId) throws SQLException {
        String sql = "SELECT d.*, e.matricule, e.nom, e.prenom, e.email, e.filiere_id " +
                "FROM dossieradministratif d " +
                "INNER JOIN eleve e ON d.eleve_id = e.id " +
                "WHERE d.eleve_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, eleveId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToDossier(rs);
                }
            }
        }
        return null;
    }

    public List<DossierAdministratif> findAll() throws SQLException {
        List<DossierAdministratif> dossiers = new ArrayList<>();
        String sql = "SELECT d.*, e.matricule, e.nom, e.prenom, e.email, e.filiere_id " +
                "FROM dossieradministratif d " +
                "INNER JOIN eleve e ON d.eleve_id = e.id " +
                "ORDER BY d.date_creation DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                dossiers.add(mapResultSetToDossier(rs));
            }
        }
        return dossiers;
    }

    public void update(DossierAdministratif dossier) throws SQLException {
        String sql = "UPDATE dossieradministratif SET numero_inscription = ?, date_creation = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, dossier.getNumeroInscription());
            stmt.setDate(2, Date.valueOf(dossier.getDateCreation()));
            stmt.setInt(3, dossier.getId());

            stmt.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM dossieradministratif WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    public boolean existsForEleve(int eleveId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM dossieradministratif WHERE eleve_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, eleveId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    private DossierAdministratif mapResultSetToDossier(ResultSet rs) throws SQLException {
        DossierAdministratif dossier = new DossierAdministratif();
        dossier.setId(rs.getInt("id"));
        dossier.setNumeroInscription(rs.getString("numero_inscription"));

        Date dateCreation = rs.getDate("date_creation");
        if (dateCreation != null) {
            dossier.setDateCreation(dateCreation.toLocalDate());
        }

        dossier.setEleveId(rs.getInt("eleve_id"));

        Eleve eleve = new Eleve();
        eleve.setId(rs.getInt("eleve_id"));
        eleve.setMatricule(rs.getString("matricule"));
        eleve.setNom(rs.getString("nom"));
        eleve.setPrenom(rs.getString("prenom"));
        eleve.setEmail(rs.getString("email"));
        eleve.setFiliereId(rs.getInt("filiere_id"));
        dossier.setEleve(eleve);

        return dossier;
    }
}

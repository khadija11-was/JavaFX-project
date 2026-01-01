package oi.hamadeni.tp4_javafx.DAO;

import oi.hamadeni.tp4_javafx.Model.Cours;
import oi.hamadeni.tp4_javafx.Model.Eleve;
import oi.hamadeni.tp4_javafx.Model.Filiere;
import oi.hamadeni.tp4_javafx.Util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EleveDAO implements CRUD<Eleve, Integer>{
    public void create(Eleve eleve) throws SQLException {
        String sql = "INSERT INTO eleve (matricule, nom, prenom, email, filiere_id) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, eleve.getMatricule());
            stmt.setString(2, eleve.getNom());
            stmt.setString(3, eleve.getPrenom());
            stmt.setString(4, eleve.getEmail());
            stmt.setInt(5, eleve.getFiliereId());

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    eleve.setId(rs.getInt(1));
                }
            }
        }
    }

    public Eleve findById(Integer id) throws SQLException {
        String sql = "SELECT e.*, f.code as filiere_code, f.nom as filiere_nom, f.description as filiere_desc " +
                "FROM eleve e " +
                "INNER JOIN filiere f ON e.filiere_id = f.id " +
                "WHERE e.id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToEleve(rs);
                }
            }
        }
        return null;
    }

    public List<Eleve> findAll() throws SQLException {
        List<Eleve> eleves = new ArrayList<>();
        String sql = "SELECT e.*, f.code as filiere_code, f.nom as filiere_nom, f.description as filiere_desc " +
                "FROM eleve e " +
                "INNER JOIN filiere f ON e.filiere_id = f.id " +
                "ORDER BY e.nom, e.prenom";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                eleves.add(mapResultSetToEleve(rs));
            }
        }
        return eleves;
    }

    public void update(Eleve eleve) throws SQLException {
        String sql = "UPDATE eleve SET matricule = ?, nom = ?, prenom = ?, email = ?, filiere_id = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, eleve.getMatricule());
            stmt.setString(2, eleve.getNom());
            stmt.setString(3, eleve.getPrenom());
            stmt.setString(4, eleve.getEmail());
            stmt.setInt(5, eleve.getFiliereId());
            stmt.setInt(6, eleve.getId());

            stmt.executeUpdate();
        }
    }

    public void delete(Integer id) throws SQLException {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            // Supprimer le dossier administratif
            String deleteDossier = "DELETE FROM dossieradministratif WHERE eleve_id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(deleteDossier)) {
                stmt.setInt(1, id);
                stmt.executeUpdate();
            }

            // Supprimer les inscriptions aux cours
            String deleteCours = "DELETE FROM eleve_cours WHERE eleve_id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(deleteCours)) {
                stmt.setInt(1, id);
                stmt.executeUpdate();
            }

            // Supprimer l'élève
            String deleteEleve = "DELETE FROM eleve WHERE id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(deleteEleve)) {
                stmt.setInt(1, id);
                stmt.executeUpdate();
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                conn.rollback();
            }
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
            }
        }
    }

    public List<Cours> getCoursForEleve(int eleveId) throws SQLException {
        List<Cours> cours = new ArrayList<>();
        String sql = "SELECT c.* FROM cours c " +
                "INNER JOIN eleve_cours ec ON c.id = ec.cours_id " +
                "WHERE ec.eleve_id = ? ORDER BY c.code";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, eleveId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Cours c = new Cours();
                    c.setId(rs.getInt("id"));
                    c.setCode(rs.getString("code"));
                    c.setIntitule(rs.getString("intitule"));
                    cours.add(c);
                }
            }
        }
        return cours;
    }

    public List<Cours> getAvailableCoursForEleve(int eleveId) throws SQLException {
        List<Cours> cours = new ArrayList<>();
        String sql = "SELECT DISTINCT c.* FROM cours c " +
                "INNER JOIN filiere_cours fc ON c.id = fc.cours_id " +
                "INNER JOIN eleve e ON e.filiere_id = fc.filiere_id " +
                "WHERE e.id = ? AND c.id NOT IN " +
                "(SELECT cours_id FROM eleve_cours WHERE eleve_id = ?) " +
                "ORDER BY c.code";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, eleveId);
            stmt.setInt(2, eleveId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Cours c = new Cours();
                    c.setId(rs.getInt("id"));
                    c.setCode(rs.getString("code"));
                    c.setIntitule(rs.getString("intitule"));
                    cours.add(c);
                }
            }
        }
        return cours;
    }

    public void inscrireCours(int eleveId, List<Integer> coursIds) throws SQLException {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            String sql = "INSERT INTO eleve_cours (eleve_id, cours_id) VALUES (?, ?)";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                for (Integer coursId : coursIds) {
                    // Vérifier que le cours appartient à la filière
                    if (!isCoursInEleveFiliere(eleveId, coursId, conn)) {
                        throw new SQLException("Le cours ne fait pas partie de la filière de l'élève");
                    }

                    stmt.setInt(1, eleveId);
                    stmt.setInt(2, coursId);
                    stmt.addBatch();
                }
                stmt.executeBatch();
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                conn.rollback();
            }
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
            }
        }
    }

    public void desinscrireCours(int eleveId, int coursId) throws SQLException {
        String sql = "DELETE FROM eleve_cours WHERE eleve_id = ? AND cours_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, eleveId);
            stmt.setInt(2, coursId);
            stmt.executeUpdate();
        }
    }

    private boolean isCoursInEleveFiliere(int eleveId, int coursId, Connection conn) throws SQLException {
        String sql = "SELECT COUNT(*) FROM filiere_cours fc " +
                "INNER JOIN eleve e ON e.filiere_id = fc.filiere_id " +
                "WHERE e.id = ? AND fc.cours_id = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, eleveId);
            stmt.setInt(2, coursId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    private Eleve mapResultSetToEleve(ResultSet rs) throws SQLException {
        Eleve eleve = new Eleve();
        eleve.setId(rs.getInt("id"));
        eleve.setMatricule(rs.getString("matricule"));
        eleve.setNom(rs.getString("nom"));
        eleve.setPrenom(rs.getString("prenom"));
        eleve.setEmail(rs.getString("email"));
        eleve.setFiliereId(rs.getInt("filiere_id"));

        Filiere filiere = new Filiere();
        filiere.setId(rs.getInt("filiere_id"));
        filiere.setCode(rs.getString("filiere_code"));
        filiere.setNom(rs.getString("filiere_nom"));
        filiere.setDescription(rs.getString("filiere_desc"));
        eleve.setFiliere(filiere);

        return eleve;
    }
}

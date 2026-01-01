package oi.hamadeni.tp4_javafx.DAO;

import oi.hamadeni.tp4_javafx.Model.Cours;
import oi.hamadeni.tp4_javafx.Model.Filiere;
import oi.hamadeni.tp4_javafx.Util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FiliereDAO implements CRUD<Filiere, Integer>{
    @Override
    public void create(Filiere filiere) throws SQLException {
        String sql = "INSERT INTO filiere (code, nom, description) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, filiere.getCode());
            stmt.setString(2, filiere.getNom());
            stmt.setString(3, filiere.getDescription());

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    filiere.setId(rs.getInt(1));
                }
            }
        }
    }

    @Override
    public void update(Filiere filiere) throws SQLException {
        String sql = "UPDATE filiere SET code = ?, nom = ?, description = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, filiere.getCode());
            stmt.setString(2, filiere.getNom());
            stmt.setString(3, filiere.getDescription());
            stmt.setInt(4, filiere.getId());

            stmt.executeUpdate();
        }
    }

    @Override
    public Filiere findById(Integer id) throws SQLException {
        String sql = "SELECT * FROM filiere WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Filiere filiere = new Filiere();
                    filiere.setId(rs.getInt("id"));
                    filiere.setCode(rs.getString("code"));
                    filiere.setNom(rs.getString("nom"));
                    filiere.setDescription(rs.getString("description"));

                    return filiere;
                }
            }
        }
        return null;
    }

    @Override
    public List<Filiere> findAll() throws SQLException {
        List<Filiere> filieres = new ArrayList<>();
        String sql = "SELECT * FROM filiere ORDER BY nom";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Filiere filiere = new Filiere();
                filiere.setId(rs.getInt("id"));
                filiere.setCode(rs.getString("code"));
                filiere.setNom(rs.getString("nom"));
                filiere.setDescription(rs.getString("description"));
                filieres.add(filiere);
            }
        }
        return filieres;
    }

    @Override
    public void delete(Integer id) throws SQLException {
        // Vérifier s'il y a des élèves
        if (hasEleves(id)) {
            throw new SQLException("Impossible de supprimer cette filière : elle contient des élèves");
        }

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            // Supprimer les associations avec les cours
            String deleteCours = "DELETE FROM filiere_cours WHERE filiere_id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(deleteCours)) {
                stmt.setInt(1, id);
                stmt.executeUpdate();
            }

            // Supprimer la filière
            String deleteFiliere = "DELETE FROM filiere WHERE id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(deleteFiliere)) {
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
    public boolean hasEleves(int filiereId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM eleve WHERE filiere_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, filiereId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public List<Cours> getCoursForFiliere(int filiereId) throws SQLException {
        List<Cours> cours = new ArrayList<>();
        String sql = "SELECT c.* FROM cours c " +
                "INNER JOIN filiere_cours fc ON c.id = fc.cours_id " +
                "WHERE fc.filiere_id = ? ORDER BY c.code";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, filiereId);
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
    public void associateCours(int filiereId, int coursId) throws SQLException {
        String sql = "INSERT INTO filiere_cours (filiere_id, cours_id) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, filiereId);
            stmt.setInt(2, coursId);
            stmt.executeUpdate();
        }
    }

    public void dissociateCours(int filiereId, int coursId) throws SQLException {
        String sql = "DELETE FROM filiere_cours WHERE filiere_id = ? AND cours_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, filiereId);
            stmt.setInt(2, coursId);
            stmt.executeUpdate();
        }
    }
}

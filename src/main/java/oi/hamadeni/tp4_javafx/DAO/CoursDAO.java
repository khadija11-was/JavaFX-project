package oi.hamadeni.tp4_javafx.DAO;



import oi.hamadeni.tp4_javafx.Model.Cours;
import oi.hamadeni.tp4_javafx.Util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CoursDAO implements CRUD<Cours, Integer>{
    public void create(Cours cours) throws SQLException {
        String sql = "INSERT INTO cours (code, intitule) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, cours.getCode());
            stmt.setString(2, cours.getIntitule());

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    cours.setId(rs.getInt(1));
                }
            }
        }
    }

    public Cours findById(Integer id) throws SQLException {
        String sql = "SELECT * FROM cours WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToCours(rs);
                }
            }
        }
        return null;
    }

    public List<Cours> findAll() throws SQLException {
        List<Cours> coursList = new ArrayList<>();
        String sql = "SELECT * FROM cours ORDER BY code";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                coursList.add(mapResultSetToCours(rs));
            }
        }
        return coursList;
    }

    public void update(Cours cours) throws SQLException {
        String sql = "UPDATE cours SET code = ?, intitule = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, cours.getCode());
            stmt.setString(2, cours.getIntitule());
            stmt.setInt(3, cours.getId());

            stmt.executeUpdate();
        }
    }

    public void delete(Integer id) throws SQLException {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            // Supprimer les associations avec les élèves
            String deleteEleves = "DELETE FROM eleve_cours WHERE cours_id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(deleteEleves)) {
                stmt.setInt(1, id);
                stmt.executeUpdate();
            }

            // Supprimer les associations avec les filières
            String deleteFilieres = "DELETE FROM filiere_cours WHERE cours_id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(deleteFilieres)) {
                stmt.setInt(1, id);
                stmt.executeUpdate();
            }

            // Supprimer le cours
            String deleteCours = "DELETE FROM cours WHERE id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(deleteCours)) {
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

    public List<Cours> getCoursNotInFiliere(int filiereId) throws SQLException {
        List<Cours> cours = new ArrayList<>();
        String sql = "SELECT * FROM cours WHERE id NOT IN " +
                "(SELECT cours_id FROM filiere_cours WHERE filiere_id = ?) " +
                "ORDER BY code";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, filiereId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    cours.add(mapResultSetToCours(rs));
                }
            }
        }
        return cours;
    }

    private Cours mapResultSetToCours(ResultSet rs) throws SQLException {
        Cours cours = new Cours();
        cours.setId(rs.getInt("id"));
        cours.setCode(rs.getString("code"));
        cours.setIntitule(rs.getString("intitule"));
        return cours;
    }
}

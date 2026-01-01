package oi.hamadeni.tp4_javafx.DAO;

import java.sql.SQLException;
import java.util.List;

public interface CRUD<T, PK>{
    public void create(T entite) throws SQLException;
    public void update(T entite) throws SQLException;
    public T findById(PK id) throws SQLException;
    public List<T> findAll() throws SQLException;
    public void delete(PK id) throws SQLException;

}

package oi.hamadeni.tp4_javafx.Model;


import java.util.ArrayList;
import java.util.List;

public class Filiere {
    private Integer id;
    private String code;
    private String nom;
    private String description;
    private List<Cours> cours;

    public Filiere() {
        this.cours = new ArrayList<>();
    }

    public Filiere(Integer id, String code, String nom, String description) {
        this.id = id;
        this.code = code;
        this.nom = nom;
        this.description = description;
        this.cours = new ArrayList<>();
    }

    // Getters et Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<Cours> getCours() {
        return cours;
    }

    public void setCours(List<Cours> cours) {
        this.cours = cours;
    }

    @Override
    public String toString() {
        return nom;
    }
}

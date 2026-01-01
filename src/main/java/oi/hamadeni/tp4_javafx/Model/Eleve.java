package oi.hamadeni.tp4_javafx.Model;

import java.util.ArrayList;
import java.util.List;

public class Eleve {
    private Integer id;
    private String matricule;
    private String nom;
    private String prenom;
    private String email;
    private Integer filiereId;
    private Filiere filiere;
    private List<Cours> cours;

    public Eleve() {
        this.cours = new ArrayList<>();
    }

    public Eleve(Integer id, String matricule, String nom, String prenom, String email, Integer filiereId) {
        this.id = id;
        this.matricule = matricule;
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.filiereId = filiereId;
        this.cours = new ArrayList<>();
    }

    // Getters et Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getMatricule() {
        return matricule;
    }

    public void setMatricule(String matricule) {
        this.matricule = matricule;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Integer getFiliereId() {
        return filiereId;
    }

    public void setFiliereId(Integer filiereId) {
        this.filiereId = filiereId;
    }

    public Filiere getFiliere() {
        return filiere;
    }

    public void setFiliere(Filiere filiere) {
        this.filiere = filiere;
        if (filiere != null) {
            this.filiereId = filiere.getId();
        }
    }

    public List<Cours> getCours() {
        return cours;
    }

    public void setCours(List<Cours> cours) {
        this.cours = cours;
    }

    public String getNomComplet() {
        return prenom + " " + nom;
    }

    @Override
    public String toString() {
        return getNomComplet() + " (" + matricule + ")";
    }
}

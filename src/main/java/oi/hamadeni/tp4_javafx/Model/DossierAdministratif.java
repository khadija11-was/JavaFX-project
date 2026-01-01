package oi.hamadeni.tp4_javafx.Model;


import java.time.LocalDate;

public class DossierAdministratif {
    private Integer id;
    private String numeroInscription;
    private LocalDate dateCreation;
    private Integer eleveId;
    private Eleve eleve;

    public DossierAdministratif() {
    }

    public DossierAdministratif(Integer id, String numeroInscription, LocalDate dateCreation, Integer eleveId) {
        this.id = id;
        this.numeroInscription = numeroInscription;
        this.dateCreation = dateCreation;
        this.eleveId = eleveId;
    }

    // Getters et Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getNumeroInscription() {
        return numeroInscription;
    }

    public void setNumeroInscription(String numeroInscription) {
        this.numeroInscription = numeroInscription;
    }

    public LocalDate getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDate dateCreation) {
        this.dateCreation = dateCreation;
    }

    public Integer getEleveId() {
        return eleveId;
    }

    public void setEleveId(Integer eleveId) {
        this.eleveId = eleveId;
    }

    public Eleve getEleve() {
        return eleve;
    }

    public void setEleve(Eleve eleve) {
        this.eleve = eleve;
        if (eleve != null) {
            this.eleveId = eleve.getId();
        }
    }
}

package oi.hamadeni.tp4_javafx.Model;


import java.util.Objects;

public class Cours {
    private Integer id;
    private String code;
    private String intitule;

    public Cours() {
    }

    public Cours(Integer id, String code, String intitule) {
        this.id = id;
        this.code = code;
        this.intitule = intitule;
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

    public String getIntitule() {
        return intitule;
    }

    public void setIntitule(String intitule) {
        this.intitule = intitule;
    }

    @Override
    public String toString() {
        return code + " - " + intitule;
    }

    @Override
    public boolean equals(Object obj) {
        if(this==obj) return true;
        if(obj==null || getClass() !=obj.getClass()) return false;
        Cours c=(Cours) obj;
        return Objects.equals(this.code, c.getCode());
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }
}
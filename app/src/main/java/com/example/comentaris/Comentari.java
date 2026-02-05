package com.example.comentaris;

public class Comentari {
    private int id;
    private String nom;
    private String text;

    // Constructor buit
    public Comentari() {
    }

    // Constructor amb paràmetres
    public Comentari(String nom, String text) {
        this.nom = nom;
        this.text = text;
    }

    // Constructor complet
    public Comentari(int id, String nom, String text) {
        this.id = id;
        this.nom = nom;
        this.text = text;
    }

    // Getters i Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    @Override
    public String toString() {
        return nom; // Per mostrar en el Spinner
    }
}

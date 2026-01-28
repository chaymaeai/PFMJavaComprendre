package bibliotheque.model;

import java.io.Serializable;

// Classe abstraite représentant un livre dans la bibliothèque
public abstract class Livre implements Serializable {

    // Compteur statique pour générer automatiquement des IDs uniques pour chaque livre
    private static int compteurId = 1;

    // Identifiant unique du livre
    private int id;

    // Titre du livre
    private String titre;

    // Auteur du livre
    private String auteur;

    // Année de publication
    private int anneePublication;

    // Numéro ISBN du livre
    private String isbn;

    // Indique si le livre est disponible pour l'emprunt
    private boolean disponible;

    // Nombre total d'emprunts du livre
    private int nombreEmprunts;

    // Emplacement du livre dans la bibliothèque (rayon/étagère)
    private String emplacement;

    // Note moyenne du livre (sur 5)
    private double note;

    // Nombre d'avis laissés sur le livre
    private int nombreAvis;

    // Constructeur de la classe Livre
    public Livre(String titre, String auteur, int anneePublication, String isbn) {
        this.id = compteurId++; // Génère un ID unique
        this.titre = titre;
        this.auteur = auteur;
        this.anneePublication = anneePublication;
        this.isbn = isbn;
        this.disponible = true; // Par défaut, le livre est disponible
        this.nombreEmprunts = 0; // Aucun emprunt initialement
        this.emplacement = "A-" + (id % 10); // Emplacement automatique
        this.note = 0.0; // Note initiale
        this.nombreAvis = 0; // Aucun avis au départ
    }

    // Méthode abstraite pour obtenir le type de livre (Roman, Thèse, etc.)
    public abstract String getType();

    // Méthode pour ajouter un nouvel avis et recalculer la note moyenne
    public void ajouterAvis(double nouvelleNote) {
        double totalActuel = note * nombreAvis; // Calcul du total actuel
        nombreAvis++; // Incrémente le nombre d'avis
        note = (totalActuel + nouvelleNote) / nombreAvis; // Recalcule la note moyenne
    }

    // =======================
    // Getters et Setters
    // =======================

    public int getId() { return id; }

    // Définit l'ID et met à jour le compteur pour éviter les doublons
    public void setId(int id) { 
        this.id = id; 
        compteurId = Math.max(compteurId, id + 1); 
    }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public String getAuteur() { return auteur; }
    public void setAuteur(String auteur) { this.auteur = auteur; }

    public int getAnneePublication() { return anneePublication; }
    public void setAnneePublication(int anneePublication) { 
        this.anneePublication = anneePublication; 
    }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public boolean isDisponible() { return disponible; }
    public void setDisponible(boolean disponible) { this.disponible = disponible; }

    public int getNombreEmprunts() { return nombreEmprunts; }

    // Incrémente le nombre d'emprunts du livre
    public void incrementerEmprunts() { this.nombreEmprunts++; }

    public String getEmplacement() { return emplacement; }
    public void setEmplacement(String emplacement) { this.emplacement = emplacement; }

    public double getNote() { return note; }
    public void setNote(double note) { this.note = note; }

    public int getNombreAvis() { return nombreAvis; }
    public void setNombreAvis(int nombreAvis) { this.nombreAvis = nombreAvis; }

    // Méthode pour afficher le livre sous forme texte
    @Override
    public String toString() {
        return titre + " - " + auteur + " (" + anneePublication + ")";
    }
}

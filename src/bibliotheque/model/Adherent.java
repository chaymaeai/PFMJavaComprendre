package bibliotheque.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// Classe représentant un adhérent de la bibliothèque
public class Adherent implements Serializable {

    // =======================
    // Attributs statiques
    // =======================
    // Compteur global pour générer des IDs uniques
    private static int compteurId = 1;

    // =======================
    // Propriétés de l'adhérent
    // =======================
    private int id; // Identifiant unique
    private String nom; // Nom de l'adhérent
    private String prenom; // Prénom de l'adhérent
    private String email; // Email de contact
    private String telephone; // Téléphone
    private String adresse; // Adresse
    private LocalDate dateInscription; // Date d'inscription
    private String typeAbonnement; // Type d'abonnement : Standard, Premium, VIP
    private boolean actif; // Indique si l'adhérent est actif
    private double soldeAmendes; // Somme des amendes impayées
    private List<Emprunt> emprunts; // Liste des emprunts effectués

    // =======================
    // Constructeur
    // =======================
    public Adherent(String nom, String prenom, String email) {
        this.id = compteurId++; // Génère un ID unique
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.telephone = "";
        this.adresse = "";
        this.dateInscription = LocalDate.now(); // Date d'inscription = aujourd'hui
        this.typeAbonnement = "Standard"; // Abonnement par défaut
        this.actif = true; // L'adhérent est actif par défaut
        this.soldeAmendes = 0.0; // Pas d'amende initialement
        this.emprunts = new ArrayList<>(); // Initialise la liste des emprunts
    }

    // =======================
    // Méthodes pour gérer les emprunts
    // =======================
    public void ajouterEmprunt(Emprunt emprunt) {
        emprunts.add(emprunt); // Ajoute un nouvel emprunt à la liste
    }

    public void retirerEmprunt(Emprunt emprunt) {
        emprunts.remove(emprunt); // Retire un emprunt de la liste
    }

    public List<Emprunt> getEmpruntsActifs() {
        List<Emprunt> actifs = new ArrayList<>();
        for (Emprunt e : emprunts) {
            if (!e.isRetourne()) { // Ne conserve que les emprunts non retournés
                actifs.add(e);
            }
        }
        return actifs;
    }

    public int getNombreEmpruntsActifs() {
        return getEmpruntsActifs().size(); // Retourne le nombre d'emprunts actifs
    }

    // Retourne la limite d'emprunts selon le type d'abonnement
    public int getLimiteEmprunts() {
        switch (typeAbonnement) {
            case "Premium": return 10;
            case "VIP": return 20;
            default: return 5; // Standard
        }
    }

    // =======================
    // Méthodes pour gérer les amendes
    // =======================
    public void ajouterAmende(double montant) {
        this.soldeAmendes += montant; // Ajoute une amende au solde
    }

    public void payerAmende(double montant) {
        this.soldeAmendes = Math.max(0, this.soldeAmendes - montant); // Paiement, solde ≥ 0
    }

    // =======================
    // Getters et Setters
    // =======================
    public int getId() { return id; }
    public void setId(int id) { this.id = id; compteurId = Math.max(compteurId, id + 1); }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }

    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }

    public LocalDate getDateInscription() { return dateInscription; }
    public void setDateInscription(LocalDate dateInscription) { this.dateInscription = dateInscription; }

    public String getTypeAbonnement() { return typeAbonnement; }
    public void setTypeAbonnement(String typeAbonnement) { this.typeAbonnement = typeAbonnement; }

    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }

    public double getSoldeAmendes() { return soldeAmendes; }
    public void setSoldeAmendes(double soldeAmendes) { this.soldeAmendes = soldeAmendes; }

    public List<Emprunt> getEmprunts() { return emprunts; }

    @Override
    public String toString() {
        return nom + " " + prenom + " (" + email + ")";
    }
}

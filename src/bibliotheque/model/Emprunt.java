package bibliotheque.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

// Classe représentant un emprunt d'un livre par un adhérent
public class Emprunt implements Serializable {

    // =======================
    // Attributs statiques
    // =======================

    // Compteur global pour générer des identifiants uniques pour chaque emprunt
    private static int compteurId = 1;

    // =======================
    // Propriétés de l'emprunt
    // =======================
    private int id; // Identifiant unique de l'emprunt
    private Adherent adherent; // L'adhérent qui emprunte le livre
    private Livre livre; // Livre emprunté
    private LocalDate dateEmprunt; // Date de l'emprunt
    private LocalDate dateRetourPrevue; // Date prévue pour le retour
    private LocalDate dateRetourEffective; // Date réelle du retour
    private boolean retourne; // Indique si le livre a été retourné
    private boolean prolonge; // Indique si l'emprunt a été prolongé
    private double amendeCalculee; // Amende calculée en cas de retard
    private String remarques; // Remarques éventuelles sur l'emprunt

    // =======================
    // Constructeur
    // =======================
    public Emprunt(Adherent adherent, Livre livre) {
        this.id = compteurId++; // Génération d'un ID unique
        this.adherent = adherent;
        this.livre = livre;
        this.dateEmprunt = LocalDate.now(); // Date du jour
        this.dateRetourPrevue = calculerDateRetour(adherent); // Calcul de la date de retour selon type d'abonnement
        this.retourne = false;
        this.prolonge = false;
        this.amendeCalculee = 0.0;
        this.remarques = "";
    }

    // =======================
    // Méthodes internes
    // =======================

    // Calcule la date de retour prévue selon le type d'abonnement de l'adhérent
    private LocalDate calculerDateRetour(Adherent adherent) {
        int jours;
        switch (adherent.getTypeAbonnement()) {
            case "Premium": jours = 21; break;
            case "VIP": jours = 30; break;
            default: jours = 14; // Abonnement standard
        }
        return dateEmprunt.plusDays(jours);
    }

    // Effectue le retour du livre
    public void effectuerRetour() {
        this.dateRetourEffective = LocalDate.now(); // On enregistre la date de retour
        this.retourne = true;
        livre.setDisponible(true); // Livre redevenu disponible

        if (estEnRetard()) { // Si retour en retard
            calculerAmende(); // Calcul de l'amende
        }
    }

    // Vérifie si l'emprunt est en retard
    public boolean estEnRetard() {
        if (retourne) {
            return dateRetourEffective.isAfter(dateRetourPrevue); // Retour déjà effectué
        }
        return LocalDate.now().isAfter(dateRetourPrevue); // Pas encore retourné
    }

    // Calcule le nombre de jours de retard
    public long getJoursRetard() {
        if (!estEnRetard()) return 0;

        LocalDate dateReference = retourne ? dateRetourEffective : LocalDate.now();
        return ChronoUnit.DAYS.between(dateRetourPrevue, dateReference);
    }

    // Calcul de l'amende en fonction des jours de retard
    private void calculerAmende() {
        long joursRetard = getJoursRetard();
        amendeCalculee = joursRetard * 0.5; // 0.50€ par jour
        adherent.ajouterAmende(amendeCalculee); // Mise à jour du solde de l'adhérent
    }

    // Permet de prolonger l'emprunt d'une semaine si possible
    public boolean prolonger() {
        if (prolonge || estEnRetard() || retourne) {
            return false; // Impossible de prolonger
        }
        dateRetourPrevue = dateRetourPrevue.plusWeeks(1);
        prolonge = true;
        return true;
    }

    // =======================
    // Getters et Setters
    // =======================
    public int getId() { return id; }
    public void setId(int id) { this.id = id; compteurId = Math.max(compteurId, id + 1); }

    public Adherent getAdherent() { return adherent; }
    public void setAdherent(Adherent adherent) { this.adherent = adherent; }

    public Livre getLivre() { return livre; }
    public void setLivre(Livre livre) { this.livre = livre; }

    public LocalDate getDateEmprunt() { return dateEmprunt; }
    public void setDateEmprunt(LocalDate dateEmprunt) { this.dateEmprunt = dateEmprunt; }

    public LocalDate getDateRetourPrevue() { return dateRetourPrevue; }
    public void setDateRetourPrevue(LocalDate dateRetourPrevue) { this.dateRetourPrevue = dateRetourPrevue; }

    public LocalDate getDateRetourEffective() { return dateRetourEffective; }
    public void setDateRetourEffective(LocalDate dateRetourEffective) { this.dateRetourEffective = dateRetourEffective; }

    public boolean isRetourne() { return retourne; }
    public void setRetourne(boolean retourne) { this.retourne = retourne; }

    public boolean isProlonge() { return prolonge; }
    public void setProlonge(boolean prolonge) { this.prolonge = prolonge; }

    public double getAmendeCalculee() { return amendeCalculee; }
    public void setAmendeCalculee(double amendeCalculee) { this.amendeCalculee = amendeCalculee; }

    public String getRemarques() { return remarques; }
    public void setRemarques(String remarques) { this.remarques = remarques; }
}

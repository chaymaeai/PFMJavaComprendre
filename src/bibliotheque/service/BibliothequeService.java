package bibliotheque.service;

import bibliotheque.exception.*;
import bibliotheque.model.*;
import java.util.*;

public class BibliothequeService {

    // =======================
    // Propriétés
    // =======================
    private List<Livre> catalogue;      // Liste des livres de la bibliothèque
    private List<Adherent> adherents;   // Liste des adhérents
    private List<Emprunt> emprunts;     // Liste des emprunts

    // =======================
    // Constructeur
    // =======================
    public BibliothequeService() {
        this.catalogue = new ArrayList<>();
        this.adherents = new ArrayList<>();
        this.emprunts = new ArrayList<>();
    }

    // =======================
    // Gestion du catalogue
    // =======================

    // Ajoute un livre unique dans le catalogue
    public void ajouterLivre(Livre livre) {
        catalogue.add(livre);
    }

    // Ajoute plusieurs livres en même temps
    public void ajouterLivres(List<Livre> livres) {
        catalogue.addAll(livres);
    }

    // Supprime un livre dont l’ID correspond
    public void supprimerLivre(int idLivre) {
        catalogue.removeIf(l -> l.getId() == idLivre);
    }

    // Recherche un livre dans le catalogue en utilisant son ID
    public Livre getLivreParId(int id) {
        return catalogue.stream()
                .filter(l -> l.getId() == id)
                .findFirst()
                .orElse(null); // Retourne null si non trouvé
    }

    // =======================
    // Gestion des adhérents
    // =======================

    // Ajoute un adhérent unique
    public void ajouterAdherent(Adherent adherent) {
        adherents.add(adherent);
    }

    // Ajoute plusieurs adhérents
    public void ajouterAdherents(List<Adherent> nouveauxAdherents) {
        adherents.addAll(nouveauxAdherents);
    }

    // Supprime un adhérent avec vérification des emprunts actifs
    public void supprimerAdherent(int idAdherent) throws AdherentInexistantException {
        Adherent adherent = getAdherentParId(idAdherent);
        if (adherent == null) {
            throw new AdherentInexistantException("Adhérent introuvable avec l'ID: " + idAdherent);
        }

        if (adherent.getNombreEmpruntsActifs() > 0) {
            throw new IllegalStateException("Impossible de supprimer un adhérent avec des emprunts actifs");
        }

        adherents.removeIf(a -> a.getId() == idAdherent);
    }

    // Recherche un adhérent spécifique dans la liste par ID
    public Adherent getAdherentParId(int id) {
        return adherents.stream()
                .filter(a -> a.getId() == id)
                .findFirst()
                .orElse(null); // Retourne null si non trouvé
    }

    // =======================
    // Gestion des emprunts
    // =======================

    // Permet à un adhérent d'emprunter un livre
    public Emprunt emprunterLivre(int idAdherent, int idLivre) 
            throws AdherentInexistantException, LivreIndisponibleException {

        // Vérifie que l'adhérent existe
        Adherent adherent = getAdherentParId(idAdherent);
        if (adherent == null) {
            throw new AdherentInexistantException("Adhérent introuvable avec l'ID: " + idAdherent);
        }

        // Vérifie que le livre est disponible
        Livre livre = getLivreParId(idLivre);
        if (livre == null || !livre.isDisponible()) {
            throw new LivreIndisponibleException("Le livre n'est pas disponible");
        }

        // Vérifie la limite d'emprunts de l'adhérent
        if (adherent.getNombreEmpruntsActifs() >= 5) {
            throw new LivreIndisponibleException("L'adhérent a atteint le nombre maximum d'emprunts (5)");
        }

        // Création de l'emprunt
        Emprunt emprunt = new Emprunt(adherent, livre);
        livre.setDisponible(false);          // Livre indisponible après emprunt
        livre.incrementerEmprunts();         // Incrémente le compteur d'emprunts du livre
        adherent.ajouterEmprunt(emprunt);    // Ajoute l'emprunt à l'adhérent
        emprunts.add(emprunt);               // Ajoute l'emprunt à la liste globale

        return emprunt;
    }

    // Retourne un livre en effectuant les mises à jour nécessaires
    public void retournerLivre(int idEmprunt) {
        Emprunt emprunt = emprunts.stream()
                .filter(e -> e.getId() == idEmprunt && !e.isRetourne())
                .findFirst()
                .orElse(null);

        if (emprunt != null) {
            emprunt.effectuerRetour();                  // Met à jour le retour du livre
            emprunt.getAdherent().retirerEmprunt(emprunt); // Retire l'emprunt de l'adhérent
        }
    }

    // Retourne la liste des emprunts en retard
    public List<Emprunt> getEmpruntsEnRetard() {
        List<Emprunt> enRetard = new ArrayList<>();
        for (Emprunt e : emprunts) {
            if (!e.isRetourne() && e.estEnRetard()) {
                enRetard.add(e);
            }
        }
        return enRetard;
    }

    // =======================
    // Getters
    // =======================
    public List<Livre> getCatalogue() { return new ArrayList<>(catalogue); }
    public List<Adherent> getAdherents() { return new ArrayList<>(adherents); }
    public List<Emprunt> getEmprunts() { return new ArrayList<>(emprunts); }

    // =======================
    // Méthodes utilitaires
    // =======================
    public void viderCatalogue() { catalogue.clear(); }
    public void viderAdherents() { adherents.clear(); }
}

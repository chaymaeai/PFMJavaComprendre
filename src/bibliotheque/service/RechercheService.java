package bibliotheque.service;

import bibliotheque.model.*;
import java.util.*;
import java.util.stream.Collectors;

public class RechercheService {
    private BibliothequeService bibliotheque; // Référence au service principal de la bibliothèque

    // Constructeur : injecte la bibliothèque pour permettre les recherches
    public RechercheService(BibliothequeService bibliotheque) {
        this.bibliotheque = bibliotheque;
    }

    // =======================
    // Recherche de livres
    // =======================

    // Recherche de livres par titre (recherche insensible à la casse)
    public List<Livre> rechercherParTitre(String titre) {
        if (titre == null || titre.trim().isEmpty()) {
            return bibliotheque.getCatalogue(); // Si aucun titre fourni, retourne tout le catalogue
        }

        String recherche = titre.toLowerCase().trim();
        return bibliotheque.getCatalogue().stream()
                .filter(l -> l.getTitre().toLowerCase().contains(recherche)) // Contient le mot clé
                .collect(Collectors.toList());
    }

    // Recherche de livres par auteur
    public List<Livre> rechercherParAuteur(String auteur) {
        if (auteur == null || auteur.trim().isEmpty()) {
            return bibliotheque.getCatalogue();
        }

        String recherche = auteur.toLowerCase().trim();
        return bibliotheque.getCatalogue().stream()
                .filter(l -> l.getAuteur().toLowerCase().contains(recherche))
                .collect(Collectors.toList());
    }

    // Recherche de livres par année de publication
    public List<Livre> rechercherParAnnee(Integer annee) {
        if (annee == null) {
            return bibliotheque.getCatalogue();
        }

        return bibliotheque.getCatalogue().stream()
                .filter(l -> l.getAnneePublication() == annee)
                .collect(Collectors.toList());
    }

    // Recherche de livres par type (Roman, Thèse, etc.)
    public List<Livre> rechercherParType(String type) {
        if (type == null || type.trim().isEmpty() || type.equals("Tous")) {
            return bibliotheque.getCatalogue(); // "Tous" retourne tout
        }

        return bibliotheque.getCatalogue().stream()
                .filter(l -> l.getType().equals(type))
                .collect(Collectors.toList());
    }

    // Recherche de livres par disponibilité (true = disponible, false = emprunté)
    public List<Livre> rechercherParDisponibilite(Boolean disponible) {
        if (disponible == null) {
            return bibliotheque.getCatalogue();
        }

        return bibliotheque.getCatalogue().stream()
                .filter(l -> l.isDisponible() == disponible)
                .collect(Collectors.toList());
    }

    // =======================
    // Recherche avancée / multi-critères
    // =======================
    public List<Livre> rechercheAvancee(String titre, String auteur, 
                                        Integer annee, String type, 
                                        Boolean disponible) {
        List<Livre> resultats = bibliotheque.getCatalogue();

        // Filtre par titre si fourni
        if (titre != null && !titre.trim().isEmpty()) {
            String rechercheTitre = titre.toLowerCase().trim();
            resultats = resultats.stream()
                    .filter(l -> l.getTitre().toLowerCase().contains(rechercheTitre))
                    .collect(Collectors.toList());
        }

        // Filtre par auteur si fourni
        if (auteur != null && !auteur.trim().isEmpty()) {
            String rechercheAuteur = auteur.toLowerCase().trim();
            resultats = resultats.stream()
                    .filter(l -> l.getAuteur().toLowerCase().contains(rechercheAuteur))
                    .collect(Collectors.toList());
        }

        // Filtre par année si fourni
        if (annee != null) {
            resultats = resultats.stream()
                    .filter(l -> l.getAnneePublication() == annee)
                    .collect(Collectors.toList());
        }

        // Filtre par type si fourni
        if (type != null && !type.trim().isEmpty() && !type.equals("Tous")) {
            resultats = resultats.stream()
                    .filter(l -> l.getType().equals(type))
                    .collect(Collectors.toList());
        }

        // Filtre par disponibilité si fourni
        if (disponible != null) {
            resultats = resultats.stream()
                    .filter(l -> l.isDisponible() == disponible)
                    .collect(Collectors.toList());
        }

        return resultats;
    }

    // =======================
    // Recherche d'adhérents
    // =======================
    public List<Adherent> rechercherAdherent(String nom) {
        if (nom == null || nom.trim().isEmpty()) {
            return bibliotheque.getAdherents(); // Si aucun nom fourni, retourne tous les adhérents
        }

        String recherche = nom.toLowerCase().trim();
        return bibliotheque.getAdherents().stream()
                .filter(a -> a.getNom().toLowerCase().contains(recherche) ||
                             a.getPrenom().toLowerCase().contains(recherche) ||
                             a.getEmail().toLowerCase().contains(recherche)) // Recherche sur nom, prénom ou email
                .collect(Collectors.toList());
    }
}

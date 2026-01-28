package bibliotheque.service;

import bibliotheque.model.*;
import java.util.*;
import java.util.stream.Collectors;

public class StatistiqueService {
    private BibliothequeService bibliotheque; // Référence au service principal pour accéder aux livres et adhérents

    // Constructeur : injecte le service de bibliothèque
    public StatistiqueService(BibliothequeService bibliotheque) {
        this.bibliotheque = bibliotheque;
    }

    // =======================
    // Statistiques sur les livres
    // =======================

    // Retourne les livres les plus empruntés (triés par popularité)
    public List<Livre> getTopLivresEmpruntes(int limite) {
        return bibliotheque.getCatalogue().stream()
                .sorted((l1, l2) -> Integer.compare(l2.getNombreEmprunts(), l1.getNombreEmprunts()))
                .limit(limite) // Limite le nombre de résultats
                .collect(Collectors.toList());
    }

    // Compte le nombre de livres par type (Roman, Thèse, etc.)
    public Map<String, Integer> getStatistiquesParType() {
        Map<String, Integer> stats = new HashMap<>();

        for (Livre livre : bibliotheque.getCatalogue()) {
            String type = livre.getType();
            stats.put(type, stats.getOrDefault(type, 0) + 1); // Incrémente le compteur pour chaque type
        }

        return stats;
    }

    // Compte combien de romans existent pour chaque genre
    public Map<String, Integer> getStatistiquesParGenre() {
        Map<String, Integer> stats = new HashMap<>();

        for (Livre livre : bibliotheque.getCatalogue()) {
            if (livre instanceof Roman) {
                String genre = ((Roman) livre).getGenre();
                stats.put(genre, stats.getOrDefault(genre, 0) + 1); // Incrémente le compteur pour chaque genre
            }
        }

        return stats;
    }

    // Nombre total de livres dans le catalogue
    public int getNombreTotalLivres() {
        return bibliotheque.getCatalogue().size();
    }

    // Nombre de livres actuellement disponibles pour emprunt
    public int getNombreLivresDisponibles() {
        return (int) bibliotheque.getCatalogue().stream()
                .filter(Livre::isDisponible)
                .count();
    }

    // Nombre de livres actuellement empruntés
    public int getNombreLivresEmpruntes() {
        return getNombreTotalLivres() - getNombreLivresDisponibles();
    }

    // Nombre total d’adhérents
    public int getNombreAdherents() {
        return bibliotheque.getAdherents().size();
    }

    // Nombre total d’emprunts actifs (livres non retournés)
    public int getNombreEmpruntsActifs() {
        return (int) bibliotheque.getEmprunts().stream()
                .filter(e -> !e.isRetourne())
                .count();
    }

    // Nombre d’emprunts en retard
    public int getNombreEmpruntsEnRetard() {
        return bibliotheque.getEmpruntsEnRetard().size();
    }

    // Liste des adhérents ayant des emprunts en retard
    public List<Adherent> getAdherentsAvecRetards() {
        Set<Adherent> adherentsRetard = new HashSet<>(); // Utilisation d'un Set pour éviter les doublons

        for (Emprunt emprunt : bibliotheque.getEmpruntsEnRetard()) {
            adherentsRetard.add(emprunt.getAdherent());
        }

        return new ArrayList<>(adherentsRetard);
    }

    // Génère un résumé complet de la bibliothèque avec différentes statistiques
    public Map<String, Object> getStatistiquesGenerales() {
        Map<String, Object> stats = new HashMap<>();

        stats.put("Total livres", getNombreTotalLivres());
        stats.put("Livres disponibles", getNombreLivresDisponibles());
        stats.put("Livres empruntés", getNombreLivresEmpruntes());
        stats.put("Total adhérents", getNombreAdherents());
        stats.put("Emprunts actifs", getNombreEmpruntsActifs());
        stats.put("Emprunts en retard", getNombreEmpruntsEnRetard());

        return stats;
    }

    // Taux d’occupation : pourcentage de livres actuellement empruntés
    public double getTauxOccupation() {
        int total = getNombreTotalLivres();
        if (total == 0) return 0.0; // Évite la division par zéro
        return (double) getNombreLivresEmpruntes() / total * 100;
    }
}

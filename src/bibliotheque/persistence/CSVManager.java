package bibliotheque.persistence;

import bibliotheque.model.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Classe utilitaire responsable de la persistance des données
 * (sauvegarde et chargement) au format CSV.
 */
public class CSVManager {

    /**
     * Sauvegarde la liste des livres dans un fichier CSV.
     * Chaque livre est écrit sur une ligne avec ses informations.
     *
     * @param livres  la liste des livres à sauvegarder
     * @param fichier le chemin du fichier CSV
     * @throws IOException en cas d'erreur d'écriture
     */
    public static void sauvegarderLivres(List<Livre> livres, String fichier) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(fichier))) {

            // Écriture de l’en-tête du fichier CSV
            writer.println("id,type,titre,auteur,annee,isbn,disponible,emprunts,emplacement,note,nombreAvis,info_supplementaire");

            // Parcours de tous les livres
            for (Livre livre : livres) {
                StringBuilder ligne = new StringBuilder();

                // Informations communes à tous les livres
                ligne.append(livre.getId()).append(",");
                ligne.append(livre.getType()).append(",");
                ligne.append(echapper(livre.getTitre())).append(",");
                ligne.append(echapper(livre.getAuteur())).append(",");
                ligne.append(livre.getAnneePublication()).append(",");
                ligne.append(livre.getIsbn()).append(",");
                ligne.append(livre.isDisponible()).append(",");
                ligne.append(livre.getNombreEmprunts()).append(",");
                ligne.append(livre.getEmplacement()).append(",");
                ligne.append(livre.getNote()).append(",");
                ligne.append(livre.getNombreAvis()).append(",");

                // Informations spécifiques selon le type de livre
                if (livre instanceof Roman) {
                    Roman roman = (Roman) livre;
                    ligne.append(roman.getGenre())
                         .append("|")
                         .append(roman.getNombrePages());

                } else if (livre instanceof These) {
                    These these = (These) livre;
                    ligne.append(these.getDomaine())
                         .append("|")
                         .append(these.getUniversite())
                         .append("|")
                         .append(these.getDirecteurThese());
                }

                // Écriture de la ligne dans le fichier
                writer.println(ligne.toString());
            }
        }
    }

    /**
     * Charge les livres depuis un fichier CSV et reconstruit les objets Livre.
     *
     * @param fichier le chemin du fichier CSV
     * @return la liste des livres chargés
     * @throws IOException en cas d'erreur de lecture
     */
    public static List<Livre> chargerLivres(String fichier) throws IOException {
        List<Livre> livres = new ArrayList<>();
        File file = new File(fichier);

        // Si le fichier n’existe pas, retourner une liste vide
        if (!file.exists()) {
            return livres;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(fichier))) {

            // Ignorer la première ligne (en-tête)
            reader.readLine();

            String ligne;
            while ((ligne = reader.readLine()) != null) {

                // Découpage de la ligne CSV
                String[] parts = ligne.split(",", -1);

                if (parts.length >= 12) {
                    int id = Integer.parseInt(parts[0]);
                    String type = parts[1];
                    String titre = desechapper(parts[2]);
                    String auteur = desechapper(parts[3]);
                    int annee = Integer.parseInt(parts[4]);
                    String isbn = parts[5];
                    boolean disponible = Boolean.parseBoolean(parts[6]);
                    int emprunts = Integer.parseInt(parts[7]);
                    String emplacement = parts[8];
                    double note = Double.parseDouble(parts[9]);
                    int nombreAvis = Integer.parseInt(parts[10]);
                    String[] infos = parts[11].split("\\|");

                    Livre livre;

                    // Reconstruction selon le type de livre
                    if (type.equals("Roman") && infos.length >= 2) {
                        livre = new Roman(titre, auteur, annee, isbn,
                                infos[0], Integer.parseInt(infos[1]));

                    } else if (type.equals("Thèse") && infos.length >= 3) {
                        livre = new These(titre, auteur, annee, isbn,
                                infos[0], infos[1], infos[2]);
                    } else {
                        continue;
                    }

                    // Restauration des attributs
                    livre.setId(id);
                    livre.setDisponible(disponible);
                    livre.setEmplacement(emplacement);
                    livre.setNote(note);
                    livre.setNombreAvis(nombreAvis);

                    // Restauration du nombre d’emprunts
                    for (int i = 0; i < emprunts; i++) {
                        livre.incrementerEmprunts();
                    }

                    livres.add(livre);
                }
            }
        }
        return livres;
    }

    /**
     * Sauvegarde la liste des adhérents dans un fichier CSV.
     */
    public static void sauvegarderAdherents(List<Adherent> adherents, String fichier) throws IOException {
        DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE;

        try (PrintWriter writer = new PrintWriter(
                new OutputStreamWriter(new FileOutputStream(fichier), StandardCharsets.UTF_8))) {

            // En-tête du fichier CSV
            writer.println("id,nom,prenom,email,telephone,adresse,dateInscription,typeAbonnement,actif,soldeAmendes");

            for (Adherent a : adherents) {
                writer.printf(Locale.US,
                        "%d,%s,%s,%s,%s,%s,%s,%s,%s,%.2f%n",
                        a.getId(),
                        escapeCsv(a.getNom()),
                        escapeCsv(a.getPrenom()),
                        escapeCsv(a.getEmail()),
                        escapeCsv(a.getTelephone()),
                        escapeCsv(a.getAdresse()),
                        a.getDateInscription() != null ? a.getDateInscription().format(formatter) : "",
                        escapeCsv(String.valueOf(a.getTypeAbonnement())),
                        a.isActif(),
                        a.getSoldeAmendes()
                );
            }
        }
    }

    /**
     * Échappe une valeur pour le format CSV.
     */
    private static String escapeCsv(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            value = value.replace("\"", "\"\"");
            return "\"" + value + "\"";
        }
        return value;
    }

    /**
     * Charge les adhérents depuis un fichier CSV.
     */
    public static List<Adherent> chargerAdherents(String fichier) throws IOException {
        List<Adherent> adherents = new ArrayList<>();
        File file = new File(fichier);

        if (!file.exists()) {
            return adherents;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(fichier))) {

            // Ignorer l'en-tête
            reader.readLine();

            String ligne;
            while ((ligne = reader.readLine()) != null) {
                String[] parts = ligne.split(",", -1);

                if (parts.length >= 10) {
                    Adherent adherent = new Adherent(
                            desechapper(parts[1]),
                            desechapper(parts[2]),
                            parts[3]
                    );

                    adherent.setId(Integer.parseInt(parts[0]));
                    adherent.setTelephone(parts[4]);
                    adherent.setAdresse(desechapper(parts[5]));
                    adherent.setDateInscription(LocalDate.parse(parts[6]));
                    adherent.setTypeAbonnement(parts[7]);
                    adherent.setActif(Boolean.parseBoolean(parts[8]));
                    adherent.setSoldeAmendes(Double.parseDouble(parts[9]));

                    adherents.add(adherent);
                }
            }
        }
        return adherents;
    }

    /**
     * Échappe les caractères spéciaux pour le CSV.
     */
    private static String echapper(String texte) {
        if (texte == null) return "";
        if (texte.contains(",") || texte.contains("\"")) {
            return "\"" + texte.replace("\"", "\"\"") + "\"";
        }
        return texte;
    }

    /**
     * Supprime l’échappement CSV.
     */
    private static String desechapper(String texte) {
        if (texte.startsWith("\"") && texte.endsWith("\"")) {
            return texte.substring(1, texte.length() - 1).replace("\"\"", "\"");
        }
        return texte;
    }
}

package bibliotheque.model;

// Classe représentant une Thèse, qui est un type spécifique de Livre
public class These extends Livre {

    // =======================
    // Propriétés spécifiques à la Thèse
    // =======================

    // Domaine de recherche de la thèse (ex : Informatique, Médecine, etc.)
    private String domaine;

    // Université où la thèse a été soutenue
    private String universite;

    // Directeur de thèse
    private String directeurThese;

    // =======================
    // Constructeur
    // =======================
    public These(String titre, String auteur, int anneePublication, 
                 String isbn, String domaine, String universite, String directeurThese) {
        // Appel du constructeur de la classe mère Livre
        super(titre, auteur, anneePublication, isbn);

        // Initialisation des propriétés spécifiques à la Thèse
        this.domaine = domaine;
        this.universite = universite;
        this.directeurThese = directeurThese;
    }

    // =======================
    // Méthode abstraite implémentée
    // =======================
    
    // Retourne le type de livre (ici "Thèse")
    @Override
    public String getType() {
        return "Thèse";
    }

    // =======================
    // Getters et Setters spécifiques
    // =======================

    // Retourne le domaine de la thèse
    public String getDomaine() { return domaine; }

    // Définit le domaine de la thèse
    public void setDomaine(String domaine) { this.domaine = domaine; }

    // Retourne l'université
    public String getUniversite() { return universite; }

    // Définit l'université
    public void setUniversite(String universite) { this.universite = universite; }

    // Retourne le directeur de thèse
    public String getDirecteurThese() { return directeurThese; }

    // Définit le directeur de thèse
    public void setDirecteurThese(String directeurThese) { 
        this.directeurThese = directeurThese; 
    }
}

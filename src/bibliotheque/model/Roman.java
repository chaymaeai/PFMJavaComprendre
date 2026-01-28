package bibliotheque.model;

// Classe représentant un Roman, qui est un type spécifique de Livre
public class Roman extends Livre {

    // =======================
    // Propriétés spécifiques au Roman
    // =======================
    
    // Genre littéraire du roman (ex : Fantastique, Policier, Romance, etc.)
    private String genre;

    // Nombre de pages du roman
    private int nombrePages;

    // =======================
    // Constructeur
    // =======================
    public Roman(String titre, String auteur, int anneePublication, 
                 String isbn, String genre, int nombrePages) {
        // Appel du constructeur de la classe mère Livre
        super(titre, auteur, anneePublication, isbn);

        // Initialisation des propriétés spécifiques au Roman
        this.genre = genre;
        this.nombrePages = nombrePages;
    }

    // =======================
    // Méthode abstraite implémentée
    // =======================
    
    // Retourne le type de livre (ici "Roman")
    @Override
    public String getType() {
        return "Roman";
    }

    // =======================
    // Getters et Setters spécifiques
    // =======================

    // Retourne le genre du roman
    public String getGenre() { return genre; }

    // Définit le genre du roman
    public void setGenre(String genre) { this.genre = genre; }

    // Retourne le nombre de pages
    public int getNombrePages() { return nombrePages; }

    // Définit le nombre de pages
    public void setNombrePages(int nombrePages) { this.nombrePages = nombrePages; }
}

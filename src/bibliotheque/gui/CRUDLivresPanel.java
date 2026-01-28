package bibliotheque.gui;

import bibliotheque.model.*;  // Import des classes Livre, Roman, Thèse, etc.
import bibliotheque.service.*; // Import des services de gestion de bibliothèque

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

/**
 * Panel principal pour gérer les livres de la bibliothèque :
 * - Affichage des livres
 * - Recherche avec filtres
 * - CRUD : Ajouter, Modifier, Supprimer
 * - Détails et notation des livres
 */
public class CRUDLivresPanel extends JPanel {
    // Références aux services pour accéder aux livres et aux recherches
    private BibliothequeService bibliothequeService;
    private RechercheService rechercheService;
    
    // Tableau et modèle pour afficher les livres
    private JTable table;
    private DefaultTableModel tableModel;
    
    // Champs de recherche et filtres
    private JTextField txtRecherche;
    private JComboBox<String> cmbType, cmbDisponibilite;
    
    // Label pour afficher le nombre total de livres affichés
    private JLabel lblTotal;
    
    // Constructeur du panel
    public CRUDLivresPanel(BibliothequeService bibliothequeService, 
                           RechercheService rechercheService) {
        this.bibliothequeService = bibliothequeService;
        this.rechercheService = rechercheService;
        
        // Initialisation de l'interface graphique
        initUI();
    }
    
    // ========================= Initialisation de l'interface =========================
    private void initUI() {
        setLayout(new BorderLayout(10, 10)); // Layout principal avec marges
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10)); // Marges autour du panel
        
        // ---------------------- Panneau supérieur : recherche et actions ----------------------
        JPanel panelTop = new JPanel(new BorderLayout(5, 5));
        
        // Panneau recherche et filtres
        JPanel panelRecherche = new JPanel(new FlowLayout(FlowLayout.LEFT));
        
        // Champ texte pour la recherche par titre ou auteur
        panelRecherche.add(new JLabel("Rechercher:"));
        txtRecherche = new JTextField(25);
        panelRecherche.add(txtRecherche);
        
        // Filtre par type de livre : Tous, Roman, Thèse
        panelRecherche.add(new JLabel("Type:"));
        cmbType = new JComboBox<>(new String[]{"Tous", "Roman", "Thèse"});
        panelRecherche.add(cmbType);
        
        // Filtre par disponibilité : Tous, Disponible, Emprunté
        panelRecherche.add(new JLabel("Disponibilité:"));
        cmbDisponibilite = new JComboBox<>(new String[]{"Tous", "Disponible", "Emprunté"});
        panelRecherche.add(cmbDisponibilite);
        
        // Bouton pour lancer la recherche
        JButton btnRechercher = new JButton("🔍");
        btnRechercher.addActionListener(e -> rechercher());
        panelRecherche.add(btnRechercher);
        
        // Bouton pour réinitialiser la recherche
        JButton btnReset = new JButton("↻");
        btnReset.addActionListener(e -> { 
            txtRecherche.setText(""); 
            actualiser(); // Affiche tous les livres
        });
        panelRecherche.add(btnReset);
        
        panelTop.add(panelRecherche, BorderLayout.WEST);
        
        // ---------------------- Panneau des actions CRUD ----------------------
        JPanel panelActions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        
        JButton btnAjouter = new JButton("➕ Ajouter");
        JButton btnModifier = new JButton("✏️ Modifier");
        JButton btnSupprimer = new JButton("🗑️ Supprimer");
        JButton btnDetails = new JButton("👁️ Détails");
        JButton btnNoter = new JButton("⭐ Noter");
        
        // Définition des actions sur les boutons
        btnAjouter.addActionListener(e -> ajouterLivre());
        btnModifier.addActionListener(e -> modifierLivre());
        btnSupprimer.addActionListener(e -> supprimerLivre());
        btnDetails.addActionListener(e -> afficherDetails());
        btnNoter.addActionListener(e -> noterLivre());
        
        panelActions.add(btnAjouter);
        panelActions.add(btnModifier);
        panelActions.add(btnSupprimer);
        panelActions.add(btnDetails);
        panelActions.add(btnNoter);
        
        panelTop.add(panelActions, BorderLayout.EAST);
        
        add(panelTop, BorderLayout.NORTH); // Ajout du panneau supérieur au panel principal
        
        // ---------------------- Tableau des livres ----------------------
        String[] colonnes = {"ID", "Type", "Titre", "Auteur", "Année", "ISBN", 
                           "Disponible", "Emplacement", "Note", "Emprunts"};
        
        tableModel = new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Empêche la modification directe dans le tableau
            }
        };
        
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); // Une seule ligne sélectionnée
        table.setRowHeight(28); // Hauteur de ligne
        table.getTableHeader().setReorderingAllowed(false); // Empêche de déplacer les colonnes
        
        // Centrage du texte pour certaines colonnes
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(4).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(6).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(7).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(8).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(9).setCellRenderer(centerRenderer);
        
        // Largeurs préférées pour certaines colonnes
        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(70);
        table.getColumnModel().getColumn(2).setPreferredWidth(250);
        table.getColumnModel().getColumn(3).setPreferredWidth(150);
        table.getColumnModel().getColumn(4).setPreferredWidth(60);
        table.getColumnModel().getColumn(5).setPreferredWidth(120);
        table.getColumnModel().getColumn(6).setPreferredWidth(80);
        table.getColumnModel().getColumn(7).setPreferredWidth(90);
        table.getColumnModel().getColumn(8).setPreferredWidth(60);
        table.getColumnModel().getColumn(9).setPreferredWidth(80);
        
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER); // Ajout du tableau au centre du panel
        
        // ---------------------- Panneau inférieur : total de livres ----------------------
        JPanel panelInferieur = new JPanel(new BorderLayout());
        lblTotal = new JLabel("Total: 0 livre(s)");
        lblTotal.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        panelInferieur.add(lblTotal, BorderLayout.WEST);
        
        add(panelInferieur, BorderLayout.SOUTH);
    }
    
    // ========================= Méthodes principales =========================
    
    /** Affiche tous les livres */
    public void actualiser() {
        afficherLivres(bibliothequeService.getCatalogue());
    }
    
    /** Recherche avec filtres */
    private void rechercher() {
        String recherche = txtRecherche.getText().trim();
        String type = cmbType.getSelectedItem().toString();
        Boolean disponible = null;
        
        String disp = cmbDisponibilite.getSelectedItem().toString();
        if (disp.equals("Disponible")) disponible = true;
        else if (disp.equals("Emprunté")) disponible = false;
        
        // Appel du service pour effectuer la recherche
        List<Livre> resultats = rechercheService.rechercheAvancee(
                recherche, recherche, null, type, disponible);
        
        afficherLivres(resultats);
    }
    
    /** Affiche une liste de livres dans le tableau */
    private void afficherLivres(List<Livre> livres) {
        tableModel.setRowCount(0); // Vide le tableau
        
        for (Livre livre : livres) {
            Object[] row = {
                livre.getId(),
                livre.getType(),
                livre.getTitre(),
                livre.getAuteur(),
                livre.getAnneePublication(),
                livre.getIsbn(),
                livre.isDisponible() ? "✓" : "✗",
                livre.getEmplacement(),
                String.format("%.1f⭐", livre.getNote()),
                livre.getNombreEmprunts()
            };
            tableModel.addRow(row);
        }
        
        lblTotal.setText("Total: " + livres.size() + " livre(s)");
    }
    
    /** Ajouter un nouveau livre */
    private void ajouterLivre() {
        // Création d'une fenêtre modale pour ajouter un livre
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), 
                                    "Ajouter un livre", true);
        dialog.setLayout(new BorderLayout());
        
        // ... (ici tu peux ajouter les champs pour le livre, Roman/Thèse)
        // Voir ton code existant pour le formulaire
    }
    
    /** Modifier un livre sélectionné */
    private void modifierLivre() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un livre");
            return;
        }
        
        // Récupération du livre sélectionné
        int id = (int) table.getValueAt(selectedRow, 0);
        Livre livre = bibliothequeService.getLivreParId(id);
        if (livre == null) return;
        
        // Fenêtre pour modifier les informations
        // ... (voir ton code existant)
    }
    
    /** Supprimer un livre sélectionné */
    private void supprimerLivre() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un livre");
            return;
        }
        
        int id = (int) table.getValueAt(selectedRow, 0);
        Livre livre = bibliothequeService.getLivreParId(id);
        
        // Vérifie si le livre peut être supprimé
        if (livre != null && !livre.isDisponible()) {
            JOptionPane.showMessageDialog(this, 
                "Impossible de supprimer un livre emprunté", 
                "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this,
                "Êtes-vous sûr de vouloir supprimer ce livre ?",
                "Confirmation", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            bibliothequeService.supprimerLivre(id);
            actualiser();
            JOptionPane.showMessageDialog(this, "Livre supprimé !");
        }
    }
    
    /** Affiche les détails du livre sélectionné */
    private void afficherDetails() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un livre");
            return;
        }
        
        int id = (int) table.getValueAt(selectedRow, 0);
        Livre livre = bibliothequeService.getLivreParId(id);
        
        if (livre != null) {
            StringBuilder details = new StringBuilder();
            
            // Informations générales
            details.append("═══ INFORMATIONS GÉNÉRALES ═══\n\n");
            details.append("ID: ").append(livre.getId()).append("\n");
            details.append("Type: ").append(livre.getType()).append("\n");
            details.append("Titre: ").append(livre.getTitre()).append("\n");
            details.append("Auteur: ").append(livre.getAuteur()).append("\n");
            details.append("Année: ").append(livre.getAnneePublication()).append("\n");
            details.append("ISBN: ").append(livre.getIsbn()).append("\n");
            details.append("Emplacement: ").append(livre.getEmplacement()).append("\n");
            details.append("Disponible: ").append(livre.isDisponible() ? "Oui" : "Non").append("\n");
            details.append("Nombre d'emprunts: ").append(livre.getNombreEmprunts()).append("\n");
            details.append("Note moyenne: ").append(String.format("%.1f/5", livre.getNote()));
            details.append(" (").append(livre.getNombreAvis()).append(" avis)\n\n");
            
            // Infos spécifiques selon le type
            if (livre instanceof Roman) {
                Roman roman = (Roman) livre;
                details.append("═══ INFORMATIONS ROMAN ═══\n\n");
                details.append("Genre: ").append(roman.getGenre()).append("\n");
                details.append("Nombre de pages: ").append(roman.getNombrePages()).append("\n");
            } else if (livre instanceof These) {
                These these = (These) livre;
                details.append("═══ INFORMATIONS THÈSE ═══\n\n");
                details.append("Domaine: ").append(these.getDomaine()).append("\n");
                details.append("Université: ").append(these.getUniversite()).append("\n");
                details.append("Directeur: ").append(these.getDirecteurThese()).append("\n");
            }
            
            JTextArea textArea = new JTextArea(details.toString());
            textArea.setEditable(false);
            textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.setPreferredSize(new Dimension(500, 400));
            
            JOptionPane.showMessageDialog(this, scrollPane,
                    "Détails du livre", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    /** Noter le livre sélectionné */
    private void noterLivre() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un livre");
            return;
        }
        
        int id = (int) table.getValueAt(selectedRow, 0);
        Livre livre = bibliothequeService.getLivreParId(id);
        
        if (livre != null) {
            JSlider slider = new JSlider(0, 5, 3);
            slider.setMajorTickSpacing(1);
            slider.setPaintTicks(true);
            slider.setPaintLabels(true);
            
            JPanel panel = new JPanel(new BorderLayout());
            panel.add(new JLabel("Donnez votre note (0-5 étoiles):"), BorderLayout.NORTH);
            panel.add(slider, BorderLayout.CENTER);
            
            int result = JOptionPane.showConfirmDialog(this, panel,
                    "Noter: " + livre.getTitre(), JOptionPane.OK_CANCEL_OPTION);
            
            if (result == JOptionPane.OK_OPTION) {
                livre.ajouterAvis(slider.getValue());
                actualiser();
                JOptionPane.showMessageDialog(this, 
                        "Note ajoutée ! Nouvelle moyenne: " + String.format("%.1f/5", livre.getNote()));
            }
        }
    }
}

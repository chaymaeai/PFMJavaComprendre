package bibliotheque.gui;

import bibliotheque.model.*;
import bibliotheque.service.StatistiqueService;
import bibliotheque.service.BibliothequeService;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.*;
import java.util.List;

/**
 * StatPanel est le panneau principal d'affichage des statistiques de la bibliothèque.
 *
 * Il inclut :
 * 1. Statistiques générales (livres totaux, disponibles, empruntés, adhérents, emprunts actifs, retards, taux d'occupation)
 * 2. Top 20 des livres les plus empruntés
 * 3. Tableau des emprunts en retard
 * 4. Graphiques de répartition par type de livre et par genre
 *
 * Utilise deux services :
 * - StatistiqueService : fournit toutes les statistiques calculées
 * - BibliothequeService : fournit les données réelles de la bibliothèque
 */
public class StatPanel extends JPanel {

    // Services pour récupérer les données
    private StatistiqueService statistiqueService; 
    private BibliothequeService bibliothequeService; 
    
    // Panneaux contenant les statistiques générales
    private JPanel lblTotalLivres, lblDisponibles, lblEmpruntes;
    private JPanel lblAdherents, lblEmpruntsActifs, lblRetards;
    private JPanel lblTauxOccupation;
    
    // Tableaux pour afficher les données
    private JTable tableTopLivres;
    private DefaultTableModel modelTopLivres;
    
    private JTable tableRetards;
    private DefaultTableModel modelRetards;
    
    // Panel pour les graphiques
    private JPanel panelGraphiques;
    
    /**
     * Constructeur : initialise le panneau avec les services et l'interface
     */
    public StatPanel(StatistiqueService statistiqueService, BibliothequeService bibliothequeService) {
        this.statistiqueService = statistiqueService;
        this.bibliothequeService = bibliothequeService;
        initUI();
    }
    
    /**
     * Initialise toute l'interface graphique
     */
    private void initUI() {
        // Layout principal
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // -----------------------------
        // Panneau supérieur : statistiques générales
        // -----------------------------
        JPanel panelStats = new JPanel(new GridLayout(2, 4, 10, 10));
        panelStats.setBorder(BorderFactory.createTitledBorder("Statistiques générales"));
        
        // Création des panneaux pour chaque statistique avec titre et valeur initiale
        lblTotalLivres = creerLabelStat("Total livres", "0");         // Total des livres dans la bibliothèque
        lblDisponibles = creerLabelStat("Disponibles", "0");          // Livres actuellement disponibles
        lblEmpruntes = creerLabelStat("Empruntés", "0");              // Livres actuellement empruntés
        lblTauxOccupation = creerLabelStat("Taux occupation", "0%");  // Pourcentage de livres empruntés
        
        lblAdherents = creerLabelStat("Adhérents", "0");              // Nombre total d'adhérents
        lblEmpruntsActifs = creerLabelStat("Emprunts actifs", "0");   // Emprunts en cours
        lblRetards = creerLabelStat("Retards", "0");                  // Emprunts en retard
        
        // Bouton pour actualiser toutes les données
        JPanel panelActualiser = new JPanel(new BorderLayout());
        JButton btnActualiser = new JButton("↻ Actualiser");
        btnActualiser.addActionListener(e -> actualiser());
        panelActualiser.add(btnActualiser, BorderLayout.CENTER);
        
        // Ajout des panneaux dans la grille 2x4
        panelStats.add(lblTotalLivres);
        panelStats.add(lblDisponibles);
        panelStats.add(lblEmpruntes);
        panelStats.add(lblTauxOccupation);
        panelStats.add(lblAdherents);
        panelStats.add(lblEmpruntsActifs);
        panelStats.add(lblRetards);
        panelStats.add(panelActualiser);
        
        add(panelStats, BorderLayout.NORTH);
        
        // -----------------------------
        // Panneau central : SplitPane
        // Gauche : Top livres + Retards
        // Droite : Graphiques
        // -----------------------------
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        
        // --------- Panel gauche ---------
        JPanel panelLeft = new JPanel(new BorderLayout(5, 5));
        
        // Top livres les plus empruntés
        JPanel panelTopLivres = new JPanel(new BorderLayout());
        panelTopLivres.setBorder(BorderFactory.createTitledBorder("Top 20 livres les plus empruntés"));
        
        // Colonnes : numéro, titre, auteur, type, nombre d'emprunts
        String[] colonnesTop = {"#", "Titre", "Auteur", "Type", "Emprunts"};
        modelTopLivres = new DefaultTableModel(colonnesTop, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Tableau non modifiable par l'utilisateur
            }
        };
        
        tableTopLivres = new JTable(modelTopLivres);
        tableTopLivres.setRowHeight(25);
        
        // Centrage pour les colonnes # et Emprunts
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        tableTopLivres.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        tableTopLivres.getColumnModel().getColumn(4).setCellRenderer(centerRenderer);
        
        tableTopLivres.getColumnModel().getColumn(0).setPreferredWidth(40);
        tableTopLivres.getColumnModel().getColumn(4).setPreferredWidth(80);
        
        panelTopLivres.add(new JScrollPane(tableTopLivres), BorderLayout.CENTER);
        panelLeft.add(panelTopLivres, BorderLayout.CENTER);
        
        // Emprunts en retard
        JPanel panelRetardsPanel = new JPanel(new BorderLayout());
        panelRetardsPanel.setBorder(BorderFactory.createTitledBorder("Emprunts en retard"));
        
        String[] colonnesRetards = {"Adhérent", "Livre", "Retard (jours)"};
        modelRetards = new DefaultTableModel(colonnesRetards, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        tableRetards = new JTable(modelRetards);
        tableRetards.setRowHeight(25);
        
        // Centrer la colonne du nombre de jours de retard
        DefaultTableCellRenderer centerRenderer2 = new DefaultTableCellRenderer();
        centerRenderer2.setHorizontalAlignment(JLabel.CENTER);
        tableRetards.getColumnModel().getColumn(2).setCellRenderer(centerRenderer2);
        
        panelRetardsPanel.add(new JScrollPane(tableRetards), BorderLayout.CENTER);
        panelLeft.add(panelRetardsPanel, BorderLayout.SOUTH);
        
        splitPane.setLeftComponent(panelLeft);
        
        // --------- Panel droit : Graphiques ---------
        panelGraphiques = new JPanel(new GridLayout(2, 1, 10, 10));
        panelGraphiques.setBorder(BorderFactory.createTitledBorder("Répartition"));
        splitPane.setRightComponent(new JScrollPane(panelGraphiques));
        splitPane.setDividerLocation(500);
        
        add(splitPane, BorderLayout.CENTER);
    }
    
    /**
     * Crée un petit panneau avec un titre et une valeur pour afficher une statistique
     * @param titre Nom de la statistique
     * @param valeur Valeur initiale
     */
    private JPanel creerLabelStat(String titre, String valeur) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        
        JLabel lblTitre = new JLabel(titre, SwingConstants.CENTER);
        lblTitre.setFont(new Font("Arial", Font.PLAIN, 12));
        lblTitre.setForeground(Color.GRAY);
        
        JLabel lblValeur = new JLabel(valeur, SwingConstants.CENTER);
        lblValeur.setFont(new Font("Arial", Font.BOLD, 20));
        
        panel.add(lblTitre, BorderLayout.NORTH);
        panel.add(lblValeur, BorderLayout.CENTER);
        
        return panel;
    }
    
    /**
     * Actualise toutes les statistiques, tableaux et graphiques
     * Étapes :
     * 1. Récupère les statistiques générales et met à jour les labels
     * 2. Récupère le top livres et met à jour le tableau
     * 3. Récupère les emprunts en retard et met à jour le tableau
     * 4. Met à jour les graphiques
     */
    public void actualiser() {
        // -----------------------------
        // 1. Statistiques générales
        // -----------------------------
        Map<String, Object> stats = statistiqueService.getStatistiquesGenerales();
        mettreAJourLabel(lblTotalLivres, stats.get("Total livres").toString());
        mettreAJourLabel(lblDisponibles, stats.get("Livres disponibles").toString());
        mettreAJourLabel(lblEmpruntes, stats.get("Livres empruntés").toString());
        mettreAJourLabel(lblAdherents, stats.get("Total adhérents").toString());
        mettreAJourLabel(lblEmpruntsActifs, stats.get("Emprunts actifs").toString());
        mettreAJourLabel(lblRetards, stats.get("Emprunts en retard").toString());
        
        // Calcul du taux d'occupation : (livres empruntés / total livres) * 100
        double tauxOccupation = statistiqueService.getTauxOccupation();
        mettreAJourLabel(lblTauxOccupation, String.format("%.1f%%", tauxOccupation));
        
        // -----------------------------
        // 2. Top livres les plus empruntés
        // -----------------------------
        modelTopLivres.setRowCount(0); // Vide le tableau
        List<Livre> topLivres = statistiqueService.getTopLivresEmpruntes(20);
        for (int i = 0; i < topLivres.size(); i++) {
            Livre livre = topLivres.get(i);
            Object[] row = {
                (i + 1),               // numéro
                livre.getTitre(),       // titre du livre
                livre.getAuteur(),      // auteur
                livre.getType(),        // type (Roman, Science, etc.)
                livre.getNombreEmprunts() // nombre d'emprunts
            };
            modelTopLivres.addRow(row);
        }
        
        // -----------------------------
        // 3. Emprunts en retard
        // -----------------------------
        modelRetards.setRowCount(0);
        List<Emprunt> empruntsEnRetard = bibliothequeService.getEmpruntsEnRetard();
        for (Emprunt emprunt : empruntsEnRetard) {
            Object[] row = {
                emprunt.getAdherent().getNom() + " " + emprunt.getAdherent().getPrenom(), // nom complet de l'adhérent
                emprunt.getLivre().getTitre(), // titre du livre
                emprunt.getJoursRetard()      // nombre de jours de retard
            };
            modelRetards.addRow(row);
        }
        
        // -----------------------------
        // 4. Graphiques
        // -----------------------------
        actualiserGraphiques();
    }
    
    /**
     * Met à jour la valeur d'un label dans un panneau de statistique
     */
    private void mettreAJourLabel(JPanel panel, String valeur) {
        Component[] components = panel.getComponents();
        if (components.length >= 2 && components[1] instanceof JLabel) {
            ((JLabel) components[1]).setText(valeur);
        }
    }
    
    /**
     * Met à jour les graphiques de répartition
     * - Graphique par type de livre
     * - Graphique par genre (uniquement romans)
     */
    private void actualiserGraphiques() {
        panelGraphiques.removeAll();
        
        // Répartition par type de livre
        Map<String, Integer> statsType = statistiqueService.getStatistiquesParType();
        panelGraphiques.add(creerGraphiqueBarres("Répartition par type", statsType));
        
        // Répartition par genre (exemple : romans seulement)
        Map<String, Integer> statsGenre = statistiqueService.getStatistiquesParGenre();
        if (!statsGenre.isEmpty()) {
            panelGraphiques.add(creerGraphiqueBarres("Répartition par genre (Romans)", statsGenre));
        }
        
        panelGraphiques.revalidate();
        panelGraphiques.repaint();
    }
    
    /**
     * Crée un graphique en barres simple à partir des données
     * @param titre Titre du graphique
     * @param donnees Map contenant le nom et la valeur associée
     * Exemple : {"Roman": 20, "Science": 15, "Histoire": 10}
     */
    private JPanel creerGraphiqueBarres(String titre, Map<String, Integer> donnees) {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                
                if (donnees.isEmpty()) return; // Rien à afficher
                
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                int width = getWidth();
                int height = getHeight();
                int margin = 50; // marge pour les axes
                
                // Valeur maximale pour normaliser la hauteur des barres
                int max = donnees.values().stream().max(Integer::compare).orElse(1);
                
                int barWidth = (width - 2 * margin) / donnees.size();
                int x = margin;
                
                // Couleurs cycliques pour chaque barre
                Color[] couleurs = {
                    new Color(66, 133, 244),
                    new Color(52, 168, 83),
                    new Color(251, 188, 5),
                    new Color(234, 67, 53),
                    new Color(156, 39, 176)
                };
                
                int i = 0;
                for (Map.Entry<String, Integer> entry : donnees.entrySet()) {
                    // Calcul de la hauteur de la barre en proportion du maximum
                    int barHeight = (int) ((entry.getValue() / (double) max) * (height - 2 * margin));
                    
                    // Dessin de la barre
                    g2.setColor(couleurs[i % couleurs.length]);
                    g2.fillRect(x + 10, height - margin - barHeight, barWidth - 20, barHeight);
                    
                    // Dessin des labels (nom et valeur)
                    g2.setColor(Color.BLACK);
                    g2.setFont(new Font("Arial", Font.PLAIN, 10));
                    
                    String label = entry.getKey();
                    if (label.length() > 10) label = label.substring(0, 10) + "..."; // tronquer si trop long
                    
                    g2.drawString(label, x + 10, height - margin + 15); // nom
                    g2.drawString(entry.getValue().toString(), x + barWidth / 2 - 10, height - margin - barHeight - 5); // valeur
                    
                    x += barWidth;
                    i++;
                }
            }
        };
        
        panel.setBorder(BorderFactory.createTitledBorder(titre));
        panel.setPreferredSize(new Dimension(400, 200));
        
        return panel;
    }
}

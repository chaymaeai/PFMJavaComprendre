package bibliotheque.gui;

import bibliotheque.model.*;
import bibliotheque.service.*;
import bibliotheque.persistence.*;

import javax.swing.*;
import java.awt.*;
import java.io.File;

/**
 * Fenêtre principale de l'application de gestion de bibliothèque
 * - Contient les onglets pour gérer Livres, Adhérents, Emprunts et Statistiques
 * - Menu Fichier pour sauvegarde, chargement et export
 * - Menu Aide avec guide et informations
 */
public class MainFrame extends JFrame {
    // ========================= Services =========================
    private BibliothequeService bibliothequeService;   // Gestion des livres et adhérents
    private RechercheService rechercheService;         // Recherche multi-critères
    private StatistiqueService statistiqueService;     // Statistiques de la bibliothèque

    // ========================= Panneaux =========================
    private JTabbedPane tabbedPane;          // Onglets principaux
    private CRUDLivresPanel livresPanel;     // Gestion des livres
    private CRUDAdherentsPanel adherentsPanel; // Gestion des adhérents
    private CRUDEmpruntsPanel empruntsPanel;   // Gestion des emprunts
    private StatPanel statPanel;             // Statistiques

    // ========================= Constructeur =========================
    public MainFrame() {
        initServices();   // Initialiser les services
        initUI();         // Construire l'interface graphique
        chargerDonneesCSV(); // Charger les données CSV existantes
    }

    // ========================= Initialisation des services =========================
    private void initServices() {
        bibliothequeService = new BibliothequeService();
        rechercheService = new RechercheService(bibliothequeService);
        statistiqueService = new StatistiqueService(bibliothequeService);
    }

    // ========================= Initialisation de l'interface =========================
    private void initUI() {
        setTitle("📚 Système de Gestion de Bibliothèque - Version CRUD");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1400, 800);          // Taille fenêtre
        setLocationRelativeTo(null); // Centrer la fenêtre

        // ---------------------- Barre de menu ----------------------
        JMenuBar menuBar = new JMenuBar();

        // Menu Fichier
        JMenu menuFichier = new JMenu("Fichier");
        JMenuItem itemSauvegarder = new JMenuItem("💾 Sauvegarder");
        JMenuItem itemCharger = new JMenuItem("📂 Recharger");
        JMenuItem itemExporter = new JMenuItem("📤 Exporter JSON");
        JMenuItem itemQuitter = new JMenuItem("🚪 Quitter");

        // Actions des menus
        itemSauvegarder.addActionListener(e -> sauvegarderDonnees());
        itemCharger.addActionListener(e -> chargerDonneesCSV());
        // itemExporter.addActionListener(e -> exporterJSON());
        itemQuitter.addActionListener(e -> quitterApplication());

        menuFichier.add(itemSauvegarder);
        menuFichier.add(itemCharger);
        menuFichier.add(itemExporter);
        menuFichier.addSeparator();
        menuFichier.add(itemQuitter);

        // Menu Aide
        JMenu menuAide = new JMenu("Aide");
        JMenuItem itemAPropos = new JMenuItem("ℹ️ À propos");
        JMenuItem itemGuide = new JMenuItem("📖 Guide d'utilisation");

        itemAPropos.addActionListener(e -> afficherAPropos());
        itemGuide.addActionListener(e -> afficherGuide());

        menuAide.add(itemGuide);
        menuAide.add(itemAPropos);

        // Ajout des menus à la barre
        menuBar.add(menuFichier);
        menuBar.add(menuAide);
        setJMenuBar(menuBar);

        // ---------------------- Onglets principaux ----------------------
        tabbedPane = new JTabbedPane();

        // Initialisation des panneaux CRUD
        livresPanel = new CRUDLivresPanel(bibliothequeService, rechercheService);
        adherentsPanel = new CRUDAdherentsPanel(bibliothequeService, rechercheService);
        empruntsPanel = new CRUDEmpruntsPanel(bibliothequeService);
        statPanel = new StatPanel(statistiqueService, bibliothequeService);

        // Ajout des onglets
        tabbedPane.addTab("📚 Gestion des Livres", livresPanel);
        tabbedPane.addTab("👥 Gestion des Adhérents", adherentsPanel);
        tabbedPane.addTab("📋 Gestion des Emprunts", empruntsPanel);
        tabbedPane.addTab("📊 Statistiques", statPanel);

        // Écouteur pour actualiser automatiquement les panneaux quand l'onglet change
        tabbedPane.addChangeListener(e -> {
            Component selected = tabbedPane.getSelectedComponent();
            if (selected == statPanel) {
                statPanel.actualiser();
            } else if (selected == empruntsPanel) {
                empruntsPanel.actualiser();
            } else if (selected == livresPanel) {
                livresPanel.actualiser();
            } else if (selected == adherentsPanel) {
                adherentsPanel.actualiser();
            }
        });

        add(tabbedPane); // Ajout des onglets à la fenêtre

        // ---------------------- Barre de statut ----------------------
        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusBar.setBorder(BorderFactory.createEtchedBorder());
        JLabel lblStatus = new JLabel(" Prêt");
        statusBar.add(lblStatus);
        add(statusBar, BorderLayout.SOUTH);
    }

    // ========================= Gestion des fichiers CSV =========================

    /** Charge les livres et adhérents depuis CSV si existant */
    private void chargerDonneesCSV() {
        try {
            File fichierLivres = new File("livres.csv");
            File fichierAdherents = new File("adherents.csv");

            if (fichierLivres.exists() && fichierAdherents.exists()) {
                bibliothequeService.viderCatalogue();
                bibliothequeService.viderAdherents();

                // Charger depuis CSV
                bibliothequeService.ajouterLivres(CSVManager.chargerLivres("livres.csv"));
                bibliothequeService.ajouterAdherents(CSVManager.chargerAdherents("adherents.csv"));

                // Actualiser les panneaux
                livresPanel.actualiser();
                adherentsPanel.actualiser();
                empruntsPanel.actualiser();

                JOptionPane.showMessageDialog(this,
                        String.format("Données chargées !\n%d livres\n%d adhérents",
                                bibliothequeService.getCatalogue().size(),
                                bibliothequeService.getAdherents().size()),
                        "Chargement réussi", JOptionPane.INFORMATION_MESSAGE);
            } else {
                // Création des fichiers CSV vides si inexistants
                int choix = JOptionPane.showConfirmDialog(this,
                        "Aucune donnée trouvée.\nVoulez-vous créer des fichiers CSV vides ?",
                        "Premiers pas", JOptionPane.YES_NO_OPTION);

                if (choix == JOptionPane.YES_OPTION) {
                    sauvegarderDonnees();
                    JOptionPane.showMessageDialog(this,
                            "Fichiers CSV créés.\nVous pouvez maintenant ajouter des livres et adhérents.",
                            "Information", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Erreur lors du chargement: " + ex.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    /** Sauvegarde des livres et adhérents dans des fichiers CSV */
    private void sauvegarderDonnees() {
        try {
            CSVManager.sauvegarderLivres(bibliothequeService.getCatalogue(), "livres.csv");
            CSVManager.sauvegarderAdherents(bibliothequeService.getAdherents(), "adherents.csv");

            JOptionPane.showMessageDialog(this,
                    "Données sauvegardées en CSV !",
                    "Sauvegarde", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Erreur: " + ex.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ========================= Quitter l'application =========================
    private void quitterApplication() {
        int choix = JOptionPane.showConfirmDialog(this,
                "Voulez-vous sauvegarder avant de quitter ?",
                "Confirmation", JOptionPane.YES_NO_CANCEL_OPTION);

        if (choix == JOptionPane.YES_OPTION) {
            sauvegarderDonnees();
            System.exit(0);
        } else if (choix == JOptionPane.NO_OPTION) {
            System.exit(0);
        }
    }

    // ========================= Fenêtres Aide et À propos =========================
    private void afficherGuide() {
        String guide = "═══ GUIDE D'UTILISATION ═══\n\n" +
                "📚 GESTION DES LIVRES\n" +
                "• Ajouter : Créer un nouveau livre (Roman ou Thèse)\n" +
                "• Modifier : Éditer les informations d'un livre\n" +
                "• Supprimer : Retirer un livre (si disponible)\n" +
                "• Noter : Donner une note de 0 à 5 étoiles\n" +
                "• Rechercher : Filtrer par titre, auteur, type...\n\n" +
                "👥 GESTION DES ADHÉRENTS\n" +
                "• Ajouter : Créer un nouvel adhérent\n" +
                "• Modifier : Changer type d'abonnement, coordonnées...\n" +
                "• Supprimer : Retirer un adhérent (sans emprunts actifs)\n" +
                "• Payer amende : Régler les amendes de retard\n" +
                "• Types : Standard (5 emprunts), Premium (10), VIP (20)\n\n" +
                "📋 GESTION DES EMPRUNTS\n" +
                "• Nouvel emprunt : Associer livre et adhérent\n" +
                "• Retourner : Marquer un livre comme retourné\n" +
                "• Prolonger : Ajouter 7 jours (si pas en retard)\n" +
                "• Amendes : 0,50€ par jour de retard\n" +
                "• Durées : Standard 14j, Premium 21j, VIP 30j\n\n" +
                "📊 STATISTIQUES\n" +
                "• Top livres les plus empruntés\n" +
                "• Emprunts en retard\n" +
                "• Graphiques de répartition\n\n" +
                "💾 SAUVEGARDE\n" +
                "• Automatique en CSV (livres.csv, adherents.csv)\n" +
                "• Menu Fichier → Sauvegarder\n" +
                "• Export JSON disponible\n\n" +
                "⚡ RACCOURCIS\n" +
                "• Cliquez 2x sur une ligne pour voir les détails\n" +
                "• Utilisez les filtres pour affiner les recherches\n" +
                "• La sauvegarde se fait dans le dossier du programme";

        JTextArea textArea = new JTextArea(guide);
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(600, 500));

        JOptionPane.showMessageDialog(this, scrollPane,
                "Guide d'utilisation", JOptionPane.INFORMATION_MESSAGE);
    }

    private void afficherAPropos() {
        String info = "═══ SYSTÈME DE GESTION DE BIBLIOTHÈQUE ═══\n\n" +
                "Version : 2.0 CRUD Edition\n" +
                "Auteur : Développé avec Java Swing\n\n" +
                "✅ CRUD complet pour livres, adhérents et emprunts\n" +
                "✅ Gestion des amendes et prolongations\n" +
                "✅ Notation des livres (0-5 étoiles)\n" +
                "✅ Statistiques détaillées\n" +
                "✅ Interface intuitive et moderne\n\n" +
                "🔧 TECHNOLOGIES : Java 8+, Swing, POO, CSV/JSON";

        JTextArea textArea = new JTextArea(info);
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 11));
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(550, 550));

        JOptionPane.showMessageDialog(this, scrollPane,
                "À propos", JOptionPane.INFORMATION_MESSAGE);
    }
}

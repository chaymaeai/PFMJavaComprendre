package bibliotheque.gui;

import bibliotheque.exception.*;
import bibliotheque.model.*;
import bibliotheque.service.*;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class CRUDAdherentsPanel extends JPanel {
    private BibliothequeService bibliothequeService; // Service principal pour gérer adhérents, livres, emprunts
    private RechercheService rechercheService; // Service pour effectuer des recherches sur les adhérents

    private JTable tableAdherents; // Table pour afficher les adhérents
    private DefaultTableModel modelAdherents; // Modèle de la table

    private JTextField txtRecherche; // Champ texte pour recherche
    private JComboBox<String> cmbFiltre; // ComboBox pour filtrer par statut ou amende
    private JLabel lblTotal; // Label pour afficher le total d’adhérents affichés

    // Constructeur : initialise le panneau avec références aux services
    public CRUDAdherentsPanel(BibliothequeService bibliothequeService,
                              RechercheService rechercheService) {
        this.bibliothequeService = bibliothequeService;
        this.rechercheService = rechercheService;

        initUI(); // Crée l’interface graphique
    }

    // ========================
    // Initialisation de l’UI
    // ========================
    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // --- Panneau supérieur ---
        JPanel panelTop = new JPanel(new BorderLayout(5, 5));

        // Recherche et filtres
        JPanel panelRecherche = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelRecherche.add(new JLabel("Rechercher:"));
        txtRecherche = new JTextField(30);
        panelRecherche.add(txtRecherche);

        panelRecherche.add(new JLabel("Filtrer:"));
        cmbFiltre = new JComboBox<>(new String[]{"Tous", "Actifs", "Inactifs", "Avec amendes"});
        panelRecherche.add(cmbFiltre);

        JButton btnRechercher = new JButton("🔍");
        btnRechercher.addActionListener(e -> rechercher()); // Recherche selon texte et filtre
        panelRecherche.add(btnRechercher);

        JButton btnReset = new JButton("↻");
        btnReset.addActionListener(e -> { txtRecherche.setText(""); actualiser(); }); // Réinitialise la table
        panelRecherche.add(btnReset);

        panelTop.add(panelRecherche, BorderLayout.WEST);

        // Boutons d’action
        JPanel panelActions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnAjouter = new JButton("➕ Ajouter");
        JButton btnModifier = new JButton("✏️ Modifier");
        JButton btnSupprimer = new JButton("🗑️ Supprimer");
        JButton btnDetails = new JButton("👁️ Détails");
        JButton btnPayerAmende = new JButton("💰 Payer amende");

        // Définir actions pour chaque bouton
        btnAjouter.addActionListener(e -> ajouterAdherent());
        btnModifier.addActionListener(e -> modifierAdherent());
        btnSupprimer.addActionListener(e -> supprimerAdherent());
        btnDetails.addActionListener(e -> afficherDetails());
        btnPayerAmende.addActionListener(e -> payerAmende());

        panelActions.add(btnAjouter);
        panelActions.add(btnModifier);
        panelActions.add(btnSupprimer);
        panelActions.add(btnDetails);
        panelActions.add(btnPayerAmende);

        panelTop.add(panelActions, BorderLayout.EAST);
        add(panelTop, BorderLayout.NORTH);

        // --- Table pour afficher les adhérents ---
        String[] colonnes = {"ID", "Nom", "Prénom", "Email", "Téléphone", 
                             "Type", "Emprunts actifs", "Amendes", "Statut"};
        modelAdherents = new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Table non éditable directement
            }
        };

        tableAdherents = new JTable(modelAdherents);
        tableAdherents.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tableAdherents.setRowHeight(28);

        // Centrer certains colonnes
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        tableAdherents.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        tableAdherents.getColumnModel().getColumn(5).setCellRenderer(centerRenderer);
        tableAdherents.getColumnModel().getColumn(6).setCellRenderer(centerRenderer);
        tableAdherents.getColumnModel().getColumn(7).setCellRenderer(centerRenderer);
        tableAdherents.getColumnModel().getColumn(8).setCellRenderer(centerRenderer);

        // Largeur préférée pour certaines colonnes
        tableAdherents.getColumnModel().getColumn(0).setPreferredWidth(50);
        tableAdherents.getColumnModel().getColumn(6).setPreferredWidth(100);
        tableAdherents.getColumnModel().getColumn(7).setPreferredWidth(80);
        tableAdherents.getColumnModel().getColumn(8).setPreferredWidth(70);

        JScrollPane scrollPane = new JScrollPane(tableAdherents);
        add(scrollPane, BorderLayout.CENTER);

        // --- Panneau inférieur pour total ---
        JPanel panelInferieur = new JPanel(new BorderLayout());
        lblTotal = new JLabel("Total: 0 adhérent(s)");
        lblTotal.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        panelInferieur.add(lblTotal, BorderLayout.WEST);
        add(panelInferieur, BorderLayout.SOUTH);
    }

    // ========================
    // Méthodes de mise à jour
    // ========================

    // Actualise la table avec tous les adhérents
    public void actualiser() {
        afficherAdherents(bibliothequeService.getAdherents());
    }

    // Recherche avec filtre
    private void rechercher() {
        String recherche = txtRecherche.getText().trim();
        List<Adherent> resultats = rechercheService.rechercherAdherent(recherche);

        String filtre = cmbFiltre.getSelectedItem().toString();
        if (filtre.equals("Actifs")) {
            resultats.removeIf(a -> !a.isActif());
        } else if (filtre.equals("Inactifs")) {
            resultats.removeIf(Adherent::isActif);
        } else if (filtre.equals("Avec amendes")) {
            resultats.removeIf(a -> a.getSoldeAmendes() == 0);
        }

        afficherAdherents(resultats);
    }

    // Affiche une liste d’adhérents dans la table
    private void afficherAdherents(List<Adherent> adherents) {
        modelAdherents.setRowCount(0); // Vide la table

        for (Adherent adherent : adherents) {
            Object[] row = {
                adherent.getId(),
                adherent.getNom(),
                adherent.getPrenom(),
                adherent.getEmail(),
                adherent.getTelephone(),
                adherent.getTypeAbonnement(),
                adherent.getNombreEmpruntsActifs() + "/" + adherent.getLimiteEmprunts(),
                String.format("%.2f€", adherent.getSoldeAmendes()),
                adherent.isActif() ? "✓ Actif" : "✗ Inactif"
            };
            modelAdherents.addRow(row);
        }

        lblTotal.setText("Total: " + adherents.size() + " adhérent(s)");
    }

    // ========================
    // Méthodes CRUD Adhérents
    // ========================

    // Ajouter un nouvel adhérent
    private void ajouterAdherent() {
        // Création des champs de saisie
        JTextField txtNom = new JTextField(20);
        JTextField txtPrenom = new JTextField(20);
        JTextField txtEmail = new JTextField(30);
        JTextField txtTelephone = new JTextField(15);
        JTextField txtAdresse = new JTextField(40);
        JComboBox<String> cmbType = new JComboBox<>(new String[]{"Standard", "Premium", "VIP"});

        JPanel panel = new JPanel(new GridLayout(6, 2, 5, 5));
        panel.add(new JLabel("Nom:*")); panel.add(txtNom);
        panel.add(new JLabel("Prénom:*")); panel.add(txtPrenom);
        panel.add(new JLabel("Email:*")); panel.add(txtEmail);
        panel.add(new JLabel("Téléphone:")); panel.add(txtTelephone);
        panel.add(new JLabel("Adresse:")); panel.add(txtAdresse);
        panel.add(new JLabel("Type d'abonnement:")); panel.add(cmbType);

        int result = JOptionPane.showConfirmDialog(this, panel,
                "Nouvel adhérent", JOptionPane.OK_CANCEL_OPTION);

        if (result == JOptionPane.OK_OPTION) {
            String nom = txtNom.getText().trim();
            String prenom = txtPrenom.getText().trim();
            String email = txtEmail.getText().trim();

            if (nom.isEmpty() || prenom.isEmpty() || email.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Les champs Nom, Prénom et Email sont obligatoires",
                        "Erreur", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Adherent adherent = new Adherent(nom, prenom, email);
            adherent.setTelephone(txtTelephone.getText().trim());
            adherent.setAdresse(txtAdresse.getText().trim());
            adherent.setTypeAbonnement(cmbType.getSelectedItem().toString());

            bibliothequeService.ajouterAdherent(adherent);
            actualiser();

            JOptionPane.showMessageDialog(this, "Adhérent ajouté avec succès !\nID: " + adherent.getId());
        }
    }

    // Modifier un adhérent sélectionné
    private void modifierAdherent() {
        int selectedRow = tableAdherents.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un adhérent");
            return;
        }

        int id = (int) tableAdherents.getValueAt(selectedRow, 0);
        Adherent adherent = bibliothequeService.getAdherentParId(id);
        if (adherent == null) return;

        // Champs pré-remplis avec les valeurs existantes
        JTextField txtNom = new JTextField(adherent.getNom(), 20);
        JTextField txtPrenom = new JTextField(adherent.getPrenom(), 20);
        JTextField txtEmail = new JTextField(adherent.getEmail(), 30);
        JTextField txtTelephone = new JTextField(adherent.getTelephone(), 15);
        JTextField txtAdresse = new JTextField(adherent.getAdresse(), 40);
        JComboBox<String> cmbType = new JComboBox<>(new String[]{"Standard", "Premium", "VIP"});
        cmbType.setSelectedItem(adherent.getTypeAbonnement());
        JCheckBox chkActif = new JCheckBox("Compte actif", adherent.isActif());

        JPanel panel = new JPanel(new GridLayout(7, 2, 5, 5));
        panel.add(new JLabel("Nom:")); panel.add(txtNom);
        panel.add(new JLabel("Prénom:")); panel.add(txtPrenom);
        panel.add(new JLabel("Email:")); panel.add(txtEmail);
        panel.add(new JLabel("Téléphone:")); panel.add(txtTelephone);
        panel.add(new JLabel("Adresse:")); panel.add(txtAdresse);
        panel.add(new JLabel("Type d'abonnement:")); panel.add(cmbType);
        panel.add(new JLabel("Statut:")); panel.add(chkActif);

        int result = JOptionPane.showConfirmDialog(this, panel,
                "Modifier l'adhérent", JOptionPane.OK_CANCEL_OPTION);

        if (result == JOptionPane.OK_OPTION) {
            // Mise à jour de l'objet adherent
            adherent.setNom(txtNom.getText().trim());
            adherent.setPrenom(txtPrenom.getText().trim());
            adherent.setEmail(txtEmail.getText().trim());
            adherent.setTelephone(txtTelephone.getText().trim());
            adherent.setAdresse(txtAdresse.getText().trim());
            adherent.setTypeAbonnement(cmbType.getSelectedItem().toString());
            adherent.setActif(chkActif.isSelected());

            actualiser();
            JOptionPane.showMessageDialog(this, "Adhérent modifié avec succès !");
        }
    }

    // Supprimer un adhérent sélectionné
    private void supprimerAdherent() {
        int selectedRow = tableAdherents.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un adhérent");
            return;
        }

        int id = (int) tableAdherents.getValueAt(selectedRow, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Êtes-vous sûr de vouloir supprimer cet adhérent ?",
                "Confirmation", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                bibliothequeService.supprimerAdherent(id);
                actualiser();
                JOptionPane.showMessageDialog(this, "Adhérent supprimé !");
            } catch (AdherentInexistantException | IllegalStateException e) {
                JOptionPane.showMessageDialog(this, e.getMessage(),
                        "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // Affiche les détails complets d’un adhérent sélectionné
    private void afficherDetails() {
        int selectedRow = tableAdherents.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un adhérent");
            return;
        }

        int id = (int) tableAdherents.getValueAt(selectedRow, 0);
        Adherent adherent = bibliothequeService.getAdherentParId(id);

        if (adherent != null) {
            StringBuilder details = new StringBuilder();
            // Infos personnelles
            details.append("═══ INFORMATIONS PERSONNELLES ═══\n\n");
            details.append("ID: ").append(adherent.getId()).append("\n");
            details.append("Nom complet: ").append(adherent.getNom()).append(" ")
                   .append(adherent.getPrenom()).append("\n");
            details.append("Email: ").append(adherent.getEmail()).append("\n");
            details.append("Téléphone: ").append(adherent.getTelephone()).append("\n");
            details.append("Adresse: ").append(adherent.getAdresse()).append("\n\n");

            // Abonnement
            details.append("═══ ABONNEMENT ═══\n\n");
            details.append("Type: ").append(adherent.getTypeAbonnement()).append("\n");
            details.append("Date d'inscription: ").append(adherent.getDateInscription()).append("\n");
            details.append("Statut: ").append(adherent.isActif() ? "Actif" : "Inactif").append("\n");
            details.append("Limite d'emprunts: ").append(adherent.getLimiteEmprunts()).append("\n\n");

            // Activité
            details.append("═══ ACTIVITÉ ═══\n\n");
            details.append("Emprunts actifs: ").append(adherent.getNombreEmpruntsActifs()).append("\n");
            details.append("Total emprunts: ").append(adherent.getEmprunts().size()).append("\n");
            details.append("Solde amendes: ").append(String.format("%.2f€", adherent.getSoldeAmendes())).append("\n");

            JTextArea textArea = new JTextArea(details.toString());
            textArea.setEditable(false);
            textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));

            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.setPreferredSize(new Dimension(500, 400));

            JOptionPane.showMessageDialog(this, scrollPane,
                    "Détails de l'adhérent", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // Permet de payer les amendes d’un adhérent sélectionné
    private void payerAmende() {
        int selectedRow = tableAdherents.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un adhérent");
            return;
        }

        int id = (int) tableAdherents.getValueAt(selectedRow, 0);
        Adherent adherent = bibliothequeService.getAdherentParId(id);

        if (adherent != null) {
            if (adherent.getSoldeAmendes() == 0) {
                JOptionPane.showMessageDialog(this, "Cet adhérent n'a pas d'amendes");
                return;
            }

            String input = JOptionPane.showInputDialog(this,
                    String.format("Solde actuel: %.2f€\nMontant à payer:", adherent.getSoldeAmendes()));

            if (input != null && !input.trim().isEmpty()) {
                try {
                    double montant = Double.parseDouble(input.trim());
                    if (montant <= 0) {
                        JOptionPane.showMessageDialog(this, "Montant invalide");
                        return;
                    }

                    adherent.payerAmende(montant);
                    actualiser();
                    JOptionPane.showMessageDialog(this,
                            String.format("Paiement enregistré !\nNouveau solde: %.2f€",
                                    adherent.getSoldeAmendes()));
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(this, "Montant invalide",
                            "Erreur", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }
}

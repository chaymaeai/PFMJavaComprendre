package bibliotheque.gui;

import bibliotheque.exception.*;
import bibliotheque.model.*;
import bibliotheque.service.*;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class CRUDEmpruntsPanel extends JPanel {
    private BibliothequeService bibliothequeService; // Service pour gérer les emprunts, adhérents, livres

    private JTable table; // Table pour afficher les emprunts
    private DefaultTableModel tableModel; // Modèle de la table

    private JComboBox<String> cmbFiltre; // ComboBox pour filtrer les emprunts
    private JLabel lblTotal, lblRetards; // Labels pour total et retards

    // Constructeur
    public CRUDEmpruntsPanel(BibliothequeService bibliothequeService) {
        this.bibliothequeService = bibliothequeService;
        initUI(); // Crée l'interface graphique
    }

    // =========================
    // Initialisation de l'UI
    // =========================
    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // --- Panneau supérieur ---
        JPanel panelTop = new JPanel(new BorderLayout(5, 5));

        // Filtres
        JPanel panelFiltres = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelFiltres.add(new JLabel("Afficher:"));
        cmbFiltre = new JComboBox<>(new String[]{
            "Tous", "En cours", "Terminés", "En retard", "Avec amendes"
        });
        cmbFiltre.addActionListener(e -> filtrer()); // Appliquer filtre à la sélection
        panelFiltres.add(cmbFiltre);

        JButton btnActualiser = new JButton("↻ Actualiser");
        btnActualiser.addActionListener(e -> actualiser());
        panelFiltres.add(btnActualiser);

        panelTop.add(panelFiltres, BorderLayout.WEST);

        // Boutons d'action
        JPanel panelActions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnNouvel = new JButton("➕ Nouvel emprunt");
        JButton btnRetourner = new JButton("↩️ Retourner");
        JButton btnProlonger = new JButton("⏱️ Prolonger");
        JButton btnDetails = new JButton("👁️ Détails");

        // Actions
        btnNouvel.addActionListener(e -> nouvelEmprunt());
        btnRetourner.addActionListener(e -> retournerLivre());
        btnProlonger.addActionListener(e -> prolongerEmprunt());
        btnDetails.addActionListener(e -> afficherDetails());

        panelActions.add(btnNouvel);
        panelActions.add(btnRetourner);
        panelActions.add(btnProlonger);
        panelActions.add(btnDetails);

        panelTop.add(panelActions, BorderLayout.EAST);

        add(panelTop, BorderLayout.NORTH);

        // --- Table pour afficher les emprunts ---
        String[] colonnes = {"ID", "Adhérent", "Livre", "Date emprunt",
                             "Date retour prévue", "Statut", "Retard", "Amende", "Prolongé"};
        tableModel = new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Table non éditable directement
            }
        };

        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(28);

        // Centrer certaines colonnes
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i : new int[]{0, 3, 4, 5, 6, 7, 8}) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        // Largeurs préférées
        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(150);
        table.getColumnModel().getColumn(2).setPreferredWidth(200);
        table.getColumnModel().getColumn(3).setPreferredWidth(100);
        table.getColumnModel().getColumn(4).setPreferredWidth(120);
        table.getColumnModel().getColumn(5).setPreferredWidth(90);
        table.getColumnModel().getColumn(6).setPreferredWidth(80);
        table.getColumnModel().getColumn(7).setPreferredWidth(70);
        table.getColumnModel().getColumn(8).setPreferredWidth(70);

        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        // --- Panneau inférieur pour total et retards ---
        JPanel panelInferieur = new JPanel(new FlowLayout(FlowLayout.LEFT));
        lblTotal = new JLabel("Total: 0 emprunt(s)");
        lblTotal.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        panelInferieur.add(lblTotal);

        panelInferieur.add(new JSeparator(SwingConstants.VERTICAL));

        lblRetards = new JLabel("Retards: 0");
        lblRetards.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        lblRetards.setForeground(Color.RED);
        panelInferieur.add(lblRetards);

        add(panelInferieur, BorderLayout.SOUTH);
    }

    // =========================
    // Méthodes de mise à jour
    // =========================

    public void actualiser() {
        afficherEmprunts(bibliothequeService.getEmprunts());
        filtrer(); // Appliquer le filtre sélectionné
    }

    // Appliquer filtre sélectionné
    private void filtrer() {
        List<Emprunt> emprunts = bibliothequeService.getEmprunts();
        String filtre = cmbFiltre.getSelectedItem().toString();

        switch (filtre) {
            case "En cours":
                emprunts.removeIf(Emprunt::isRetourne);
                break;
            case "Terminés":
                emprunts.removeIf(e -> !e.isRetourne());
                break;
            case "En retard":
                emprunts.removeIf(e -> !e.estEnRetard());
                break;
            case "Avec amendes":
                emprunts.removeIf(e -> e.getAmendeCalculee() == 0);
                break;
        }

        afficherEmprunts(emprunts);
    }

    // Affiche la liste des emprunts
    private void afficherEmprunts(List<Emprunt> emprunts) {
        tableModel.setRowCount(0);
        int nbRetards = 0;

        for (Emprunt emprunt : emprunts) {
            String adherent = emprunt.getAdherent().getNom() + " " + emprunt.getAdherent().getPrenom();
            String livre = emprunt.getLivre().getTitre();
            String statut = emprunt.isRetourne() ? "✓ Retourné" : "⏳ En cours";
            String retard = "";

            if (emprunt.estEnRetard()) {
                long jours = emprunt.getJoursRetard();
                retard = jours + " jour(s)";
                if (!emprunt.isRetourne()) nbRetards++;
            }

            String amende = emprunt.getAmendeCalculee() > 0 ?
                    String.format("%.2f€", emprunt.getAmendeCalculee()) : "-";

            String prolonge = emprunt.isProlonge() ? "✓" : "-";

            Object[] row = {
                    emprunt.getId(),
                    adherent,
                    livre,
                    emprunt.getDateEmprunt(),
                    emprunt.getDateRetourPrevue(),
                    statut,
                    retard,
                    amende,
                    prolonge
            };
            tableModel.addRow(row);
        }

        lblTotal.setText("Total: " + emprunts.size() + " emprunt(s)");
        lblRetards.setText("Retards: " + nbRetards);
    }

    // =========================
    // Actions CRUD
    // =========================

    // Créer un nouvel emprunt
    private void nouvelEmprunt() {
        JTextField txtIdAdherent = new JTextField(10);
        JTextField txtIdLivre = new JTextField(10);

        JPanel panel = new JPanel(new GridLayout(2, 2, 5, 5));
        panel.add(new JLabel("ID Adhérent:"));
        panel.add(txtIdAdherent);
        panel.add(new JLabel("ID Livre:"));
        panel.add(txtIdLivre);

        int result = JOptionPane.showConfirmDialog(this, panel,
                "Nouvel emprunt", JOptionPane.OK_CANCEL_OPTION);

        if (result == JOptionPane.OK_OPTION) {
            try {
                int idAdherent = Integer.parseInt(txtIdAdherent.getText().trim());
                int idLivre = Integer.parseInt(txtIdLivre.getText().trim());

                Adherent adherent = bibliothequeService.getAdherentParId(idAdherent);
                Livre livre = bibliothequeService.getLivreParId(idLivre);

                if (adherent == null) {
                    JOptionPane.showMessageDialog(this, "Adhérent introuvable");
                    return;
                }

                if (livre == null) {
                    JOptionPane.showMessageDialog(this, "Livre introuvable");
                    return;
                }

                // Confirmation avec détails
                String message = String.format(
                        "Confirmer l'emprunt ?\n\n" +
                                "Adhérent: %s %s (%s)\n" +
                                "Livre: %s\n" +
                                "Auteur: %s\n" +
                                "Durée: %d jours\n" +
                                "Emprunts actifs: %d/%d",
                        adherent.getNom(), adherent.getPrenom(), adherent.getTypeAbonnement(),
                        livre.getTitre(),
                        livre.getAuteur(),
                        (adherent.getTypeAbonnement().equals("VIP") ? 30 :
                                adherent.getTypeAbonnement().equals("Premium") ? 21 : 14),
                        adherent.getNombreEmpruntsActifs(),
                        adherent.getLimiteEmprunts()
                );

                int confirm = JOptionPane.showConfirmDialog(this, message,
                        "Confirmation", JOptionPane.YES_NO_OPTION);

                if (confirm == JOptionPane.YES_OPTION) {
                    Emprunt emprunt = bibliothequeService.emprunterLivre(idAdherent, idLivre);
                    actualiser();

                    JOptionPane.showMessageDialog(this,
                            "Emprunt effectué avec succès !\n" +
                                    "ID Emprunt: " + emprunt.getId() + "\n" +
                                    "Date de retour prévue: " + emprunt.getDateRetourPrevue());
                }

            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "IDs invalides",
                        "Erreur", JOptionPane.ERROR_MESSAGE);
            } catch (AdherentInexistantException | LivreIndisponibleException e) {
                JOptionPane.showMessageDialog(this, e.getMessage(),
                        "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // Retourner un livre
    private void retournerLivre() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un emprunt");
            return;
        }

        int idEmprunt = (int) table.getValueAt(selectedRow, 0);
        Emprunt emprunt = bibliothequeService.getEmprunts().stream()
                .filter(e -> e.getId() == idEmprunt)
                .findFirst()
                .orElse(null);

        if (emprunt == null) return;

        if (emprunt.isRetourne()) {
            JOptionPane.showMessageDialog(this, "Ce livre a déjà été retourné");
            return;
        }

        // Confirmation et info retard/amende
        StringBuilder message = new StringBuilder();
        message.append("Confirmer le retour ?\n\n");
        message.append("Livre: ").append(emprunt.getLivre().getTitre()).append("\n");
        message.append("Adhérent: ").append(emprunt.getAdherent().getNom())
                .append(" ").append(emprunt.getAdherent().getPrenom()).append("\n");

        if (emprunt.estEnRetard()) {
            long joursRetard = emprunt.getJoursRetard();
            double amende = joursRetard * 0.5;
            message.append("\n⚠️ RETARD: ").append(joursRetard).append(" jour(s)\n");
            message.append("Amende: ").append(String.format("%.2f€", amende)).append("\n");
        }

        int confirm = JOptionPane.showConfirmDialog(this, message.toString(),
                "Confirmation", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            bibliothequeService.retournerLivre(idEmprunt);
            actualiser();

            if (emprunt.getAmendeCalculee() > 0) {
                JOptionPane.showMessageDialog(this,
                        String.format("Livre retourné !\nAmende de %.2f€ ajoutée au compte de l'adhérent.",
                                emprunt.getAmendeCalculee()));
            } else {
                JOptionPane.showMessageDialog(this, "Livre retourné avec succès !");
            }
        }
    }

    // Prolonger un emprunt
    private void prolongerEmprunt() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un emprunt");
            return;
        }

        int idEmprunt = (int) table.getValueAt(selectedRow, 0);
        Emprunt emprunt = bibliothequeService.getEmprunts().stream()
                .filter(e -> e.getId() == idEmprunt)
                .findFirst()
                .orElse(null);

        if (emprunt == null) return;

        if (emprunt.isRetourne()) {
            JOptionPane.showMessageDialog(this, "Impossible de prolonger un emprunt terminé");
            return;
        }

        if (emprunt.isProlonge()) {
            JOptionPane.showMessageDialog(this, "Cet emprunt a déjà été prolongé");
            return;
        }

        if (emprunt.estEnRetard()) {
            JOptionPane.showMessageDialog(this,
                    "Impossible de prolonger un emprunt en retard",
                    "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Prolonger l'emprunt de 7 jours ?\n" +
                        "Nouvelle date de retour: " + emprunt.getDateRetourPrevue().plusWeeks(1),
                "Confirmation", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            if (emprunt.prolonger()) {
                actualiser();
                JOptionPane.showMessageDialog(this,
                        "Emprunt prolongé jusqu'au " + emprunt.getDateRetourPrevue());
            } else {
                JOptionPane.showMessageDialog(this, "Échec de la prolongation");
            }
        }
    }

    // Afficher détails d’un emprunt
    private void afficherDetails() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un emprunt");
            return;
        }

        int idEmprunt = (int) table.getValueAt(selectedRow, 0);
        Emprunt emprunt = bibliothequeService.getEmprunts().stream()
                .filter(e -> e.getId() == idEmprunt)
                .findFirst()
                .orElse(null);

        if (emprunt != null) {
            StringBuilder details = new StringBuilder();
            details.append("═══ INFORMATIONS EMPRUNT ═══\n\n");
            details.append("ID Emprunt: ").append(emprunt.getId()).append("\n");
            details.append("Date d'emprunt: ").append(emprunt.getDateEmprunt()).append("\n");
            details.append("Date retour prévue: ").append(emprunt.getDateRetourPrevue()).append("\n");

            if (emprunt.isRetourne()) {
                details.append("Date retour effective: ").append(emprunt.getDateRetourEffective()).append("\n");
            }

            details.append("Statut: ").append(emprunt.isRetourne() ? "Retourné" : "En cours").append("\n");
            details.append("Prolongé: ").append(emprunt.isProlonge() ? "Oui" : "Non").append("\n\n");

            details.append("═══ ADHÉRENT ═══\n\n");
            Adherent adherent = emprunt.getAdherent();
            details.append("Nom: ").append(adherent.getNom()).append(" ")
                    .append(adherent.getPrenom()).append("\n");
            details.append("Email: ").append(adherent.getEmail()).append("\n");
            details.append("Type: ").append(adherent.getTypeAbonnement()).append("\n\n");

            details.append("═══ LIVRE ═══\n\n");
            Livre livre = emprunt.getLivre();
            details.append("Titre: ").append(livre.getTitre()).append("\n");
            details.append("Auteur: ").append(livre.getAuteur()).append("\n");
            details.append("Type: ").append(livre.getType()).append("\n");
            details.append("Emplacement: ").append(livre.getEmplacement()).append("\n\n");

            if (emprunt.estEnRetard()) {
                details.append("═══ ⚠️ RETARD ⚠️ ═══\n\n");
                details.append("Jours de retard: ").append(emprunt.getJoursRetard()).append("\n");
                details.append("Amende: ").append(String.format("%.2f€", emprunt.getAmendeCalculee())).append("\n");
            }

            if (!emprunt.getRemarques().isEmpty()) {
                details.append("\n═══ REMARQUES ═══\n\n");
                details.append(emprunt.getRemarques()).append("\n");
            }

            JTextArea textArea = new JTextArea(details.toString());
            textArea.setEditable(false);
            textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));

            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.setPreferredSize(new Dimension(500, 500));

            JOptionPane.showMessageDialog(this, scrollPane,
                    "Détails de l'emprunt", JOptionPane.INFORMATION_MESSAGE);
        }
    }
}

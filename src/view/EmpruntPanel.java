package view;

import dao.EmpruntDAO;
import dao.LivreDAO;
import dao.MembreDAO;
import model.Emprunt;
import model.Livre;
import model.Membre;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class EmpruntPanel extends JPanel {
    private EmpruntDAO empruntDAO = new EmpruntDAO();
    private LivreDAO livreDAO = new LivreDAO();
    private MembreDAO membreDAO = new MembreDAO();

    private JComboBox<Livre> comboLivres;
    private JComboBox<Membre> comboMembres;
    private JTextField txtDateRetourPrev;
    private JTable historiqueTable;
    private DefaultTableModel tableModel;

    public EmpruntPanel() {
        setLayout(new BorderLayout());

        // Form Panel
        JPanel formPanel = new JPanel(new GridLayout(3, 2, 5, 5));
        formPanel.setBorder(BorderFactory.createTitledBorder("Nouvel Emprunt"));
        
        comboLivres = new JComboBox<>();
        comboMembres = new JComboBox<>();
        txtDateRetourPrev = new JTextField(LocalDate.now().plusDays(14).toString()); // Default: 2 weeks
        
        formPanel.add(new JLabel("Livre Disponible:")); formPanel.add(comboLivres);
        formPanel.add(new JLabel("Membre:")); formPanel.add(comboMembres);
        formPanel.add(new JLabel("Date Retour Prevue (YYYY-MM-DD):")); formPanel.add(txtDateRetourPrev);

        JPanel buttonsPanel = new JPanel();
        JButton btnEmprunter = new JButton("Emprunter");
        JButton btnRetourner = new JButton("Retourner le livre selectionne");
        JButton btnRefresh = new JButton("Actualiser les listes");
        buttonsPanel.add(btnEmprunter);
        buttonsPanel.add(btnRetourner);
        buttonsPanel.add(btnRefresh);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(buttonsPanel, BorderLayout.SOUTH);

        // Table Panel
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createTitledBorder("Historique des Emprunts"));
        String[] cols = {"ID Emprunt", "Livre", "Membre", "Date Emprunt", "Retour Prevu", "Retour Reel", "Statut"};
        tableModel = new DefaultTableModel(cols, 0);
        historiqueTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(historiqueTable);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);
        add(tablePanel, BorderLayout.CENTER);

        // Events
        btnEmprunter.addActionListener(e -> {
            Livre livre = (Livre) comboLivres.getSelectedItem();
            Membre membre = (Membre) comboMembres.getSelectedItem();
            if (livre != null && membre != null) {
                try {
                    LocalDate dateRetour = LocalDate.parse(txtDateRetourPrev.getText());
                    Emprunt emp = new Emprunt(0, livre, membre, LocalDate.now(), dateRetour, null, "EN_COURS");
                    empruntDAO.emprunter(emp);
                    loadData();
                } catch (DateTimeParseException ex) {
                    JOptionPane.showMessageDialog(this, "Format de date invalide.", "Erreur", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnRetourner.addActionListener(e -> {
            int row = historiqueTable.getSelectedRow();
            if (row >= 0) {
                int idEmprunt = (int) tableModel.getValueAt(row, 0);
                String statut = (String) tableModel.getValueAt(row, 6);
                if ("EN_COURS".equals(statut)) {
                    empruntDAO.retourner(idEmprunt);
                    loadData();
                } else {
                    JOptionPane.showMessageDialog(this, "Ce livre est deja retourne.", "Info", JOptionPane.INFORMATION_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Veuillez selectionner un emprunt a retourner.", "Info", JOptionPane.WARNING_MESSAGE);
            }
        });

        btnRefresh.addActionListener(e -> loadData());

        loadData();
    }

    private void loadData() {
        // Load Livres
        comboLivres.removeAllItems();
        List<Livre> livres = livreDAO.getAllLivres();
        for (Livre l : livres) {
            if (l.isDisponible()) {
                comboLivres.addItem(l);
            }
        }

        // Load Membres
        comboMembres.removeAllItems();
        List<Membre> membres = membreDAO.getAllMembres();
        for (Membre m : membres) {
            comboMembres.addItem(m);
        }

        // Load Historique
        tableModel.setRowCount(0);
        List<Emprunt> historique = empruntDAO.getHistorique();
        for (Emprunt emp : historique) {
            tableModel.addRow(new Object[]{
                emp.getId(),
                emp.getLivre().getTitre(),
                emp.getMembre().getNom() + " " + emp.getMembre().getPrenom(),
                emp.getDateEmprunt(),
                emp.getDateRetourPrev(),
                emp.getDateRetourReel() != null ? emp.getDateRetourReel() : "-",
                emp.getStatut()
            });
        }
    }
}

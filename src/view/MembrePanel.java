package view;

import dao.MembreDAO;
import model.Membre;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.util.List;

public class MembrePanel extends JPanel {
    private MembreDAO membreDAO = new MembreDAO();

    private JTextField txtId, txtNom, txtPrenom, txtEmail, txtTelephone;
    private JTable localTable;
    private DefaultTableModel localTableModel;

    public MembrePanel() {
        setLayout(new BorderLayout());

        // Form Panel (Top)
        JPanel formPanel = new JPanel(new GridLayout(5, 2, 5, 5));
        formPanel.setBorder(BorderFactory.createTitledBorder("Details du Membre"));
        txtId = new JTextField(); txtId.setEditable(false);
        txtNom = new JTextField();
        txtPrenom = new JTextField();
        txtEmail = new JTextField();
        txtTelephone = new JTextField();
        
        formPanel.add(new JLabel("ID:")); formPanel.add(txtId);
        formPanel.add(new JLabel("Nom:")); formPanel.add(txtNom);
        formPanel.add(new JLabel("Prenom:")); formPanel.add(txtPrenom);
        formPanel.add(new JLabel("Email:")); formPanel.add(txtEmail);
        formPanel.add(new JLabel("Telephone:")); formPanel.add(txtTelephone);

        JPanel buttonsPanel = new JPanel();
        JButton btnAdd = new JButton("Ajouter");
        JButton btnUpdate = new JButton("Modifier");
        JButton btnDelete = new JButton("Supprimer");
        JButton btnClear = new JButton("Effacer");
        buttonsPanel.add(btnAdd); buttonsPanel.add(btnUpdate);
        buttonsPanel.add(btnDelete); buttonsPanel.add(btnClear);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(buttonsPanel, BorderLayout.SOUTH);

        // Local Table Panel (Bottom)
        JPanel localPanel = new JPanel(new BorderLayout());
        localPanel.setBorder(BorderFactory.createTitledBorder("Liste des Membres"));
        String[] localCols = {"ID", "Nom", "Prenom", "Email", "Telephone", "Date Inscription"};
        localTableModel = new DefaultTableModel(localCols, 0);
        localTable = new JTable(localTableModel);
        JScrollPane localScroll = new JScrollPane(localTable);
        localPanel.add(localScroll, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);
        add(localPanel, BorderLayout.CENTER);

        // Events
        localTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = localTable.getSelectedRow();
                if (row >= 0) {
                    txtId.setText(localTableModel.getValueAt(row, 0).toString());
                    txtNom.setText(localTableModel.getValueAt(row, 1).toString());
                    txtPrenom.setText(localTableModel.getValueAt(row, 2).toString());
                    txtEmail.setText(localTableModel.getValueAt(row, 3).toString());
                    txtTelephone.setText(localTableModel.getValueAt(row, 4).toString());
                }
            }
        });

        btnAdd.addActionListener(e -> {
            Membre m = new Membre(0, txtNom.getText(), txtPrenom.getText(), txtEmail.getText(), txtTelephone.getText(), LocalDate.now());
            membreDAO.ajouterMembre(m);
            refreshTable();
            clearForm();
        });

        btnUpdate.addActionListener(e -> {
            if (!txtId.getText().isEmpty()) {
                Membre m = new Membre(Integer.parseInt(txtId.getText()), txtNom.getText(), txtPrenom.getText(), txtEmail.getText(), txtTelephone.getText(), LocalDate.now());
                membreDAO.modifierMembre(m);
                refreshTable();
                clearForm();
            }
        });

        btnDelete.addActionListener(e -> {
            if (!txtId.getText().isEmpty()) {
                int confirm = JOptionPane.showConfirmDialog(this, "Voulez-vous vraiment supprimer ce membre ?", "Confirmation", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    membreDAO.supprimerMembre(Integer.parseInt(txtId.getText()));
                    refreshTable();
                    clearForm();
                }
            }
        });

        btnClear.addActionListener(e -> clearForm());

        refreshTable();
    }

    private void refreshTable() {
        localTableModel.setRowCount(0);
        List<Membre> membres = membreDAO.getAllMembres();
        for (Membre m : membres) {
            localTableModel.addRow(new Object[]{
                m.getId(), m.getNom(), m.getPrenom(), m.getEmail(), m.getTelephone(), m.getDateInscription()
            });
        }
    }

    private void clearForm() {
        txtId.setText("");
        txtNom.setText("");
        txtPrenom.setText("");
        txtEmail.setText("");
        txtTelephone.setText("");
    }
}

package view;

import api.LivreAPIResult;
import api.OpenLibraryService;
import dao.LivreDAO;
import model.Livre;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.net.URL;
import java.util.List;

public class LivrePanel extends JPanel {
    private LivreDAO livreDAO = new LivreDAO();
    private OpenLibraryService apiService = new OpenLibraryService();

    private JTextField searchField, txtId, txtTitre, txtAuteur, txtAnnee, txtIsbn, txtCoverUrl;
    private JLabel lblCoverImage;
    private JTable apiTable, localTable;
    private DefaultTableModel apiTableModel, localTableModel;
    private List<LivreAPIResult> currentApiResults;

    public LivrePanel() {
        setLayout(new BorderLayout());

        // API Search Panel (Top)
        JPanel apiPanel = new JPanel(new BorderLayout());
        apiPanel.setBorder(BorderFactory.createTitledBorder("Recherche Open Library API"));

        JPanel searchBar = new JPanel();
        searchField = new JTextField(20);
        JButton btnSearch = new JButton("Rechercher");
        searchBar.add(new JLabel("Titre / Auteur:"));
        searchBar.add(searchField);
        searchBar.add(btnSearch);

        String[] apiCols = {"Titre", "Auteur", "Annee", "ISBN"};
        apiTableModel = new DefaultTableModel(apiCols, 0);
        apiTable = new JTable(apiTableModel);
        JScrollPane apiScroll = new JScrollPane(apiTable);
        apiScroll.setPreferredSize(new Dimension(800, 100));

        apiPanel.add(searchBar, BorderLayout.NORTH);
        apiPanel.add(apiScroll, BorderLayout.CENTER);

        // Form Panel (Left)
        JPanel formPanel = new JPanel(new GridLayout(7, 2, 5, 5));
        formPanel.setBorder(BorderFactory.createTitledBorder("Details du Livre"));
        txtId = new JTextField(); txtId.setEditable(false);
        txtTitre = new JTextField();
        txtAuteur = new JTextField();
        txtAnnee = new JTextField();
        txtIsbn = new JTextField();
        txtCoverUrl = new JTextField(); txtCoverUrl.setEditable(false);
        
        formPanel.add(new JLabel("ID:")); formPanel.add(txtId);
        formPanel.add(new JLabel("Titre:")); formPanel.add(txtTitre);
        formPanel.add(new JLabel("Auteur:")); formPanel.add(txtAuteur);
        formPanel.add(new JLabel("Annee:")); formPanel.add(txtAnnee);
        formPanel.add(new JLabel("ISBN:")); formPanel.add(txtIsbn);
        formPanel.add(new JLabel("Cover URL:")); formPanel.add(txtCoverUrl);

        JPanel buttonsPanel = new JPanel();
        JButton btnAdd = new JButton("Ajouter");
        JButton btnUpdate = new JButton("Modifier");
        JButton btnDelete = new JButton("Supprimer");
        JButton btnClear = new JButton("Effacer");
        buttonsPanel.add(btnAdd); buttonsPanel.add(btnUpdate);
        buttonsPanel.add(btnDelete); buttonsPanel.add(btnClear);

        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.add(formPanel, BorderLayout.CENTER);
        leftPanel.add(buttonsPanel, BorderLayout.SOUTH);

        // Cover Image Panel (Center)
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBorder(BorderFactory.createTitledBorder("Couverture"));
        lblCoverImage = new JLabel("Pas d'image", SwingConstants.CENTER);
        lblCoverImage.setPreferredSize(new Dimension(150, 200));
        centerPanel.add(lblCoverImage, BorderLayout.CENTER);

        // Local Table Panel (Bottom)
        JPanel localPanel = new JPanel(new BorderLayout());
        localPanel.setBorder(BorderFactory.createTitledBorder("Livres en Base de Donnees"));
        String[] localCols = {"ID", "Titre", "Auteur", "Annee", "ISBN", "Disponible"};
        localTableModel = new DefaultTableModel(localCols, 0);
        localTable = new JTable(localTableModel);
        JScrollPane localScroll = new JScrollPane(localTable);
        localScroll.setPreferredSize(new Dimension(800, 150));
        localPanel.add(localScroll, BorderLayout.CENTER);

        // Main layout assembly
        JPanel midPanel = new JPanel(new BorderLayout());
        midPanel.add(leftPanel, BorderLayout.CENTER);
        midPanel.add(centerPanel, BorderLayout.EAST);

        add(apiPanel, BorderLayout.NORTH);
        add(midPanel, BorderLayout.CENTER);
        add(localPanel, BorderLayout.SOUTH);

        // Events
        btnSearch.addActionListener(e -> searchApi());
        
        apiTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = apiTable.getSelectedRow();
                if (row >= 0 && currentApiResults != null) {
                    LivreAPIResult result = currentApiResults.get(row);
                    txtId.setText("");
                    txtTitre.setText(result.getTitle() != null ? result.getTitle() : "");
                    txtAuteur.setText(result.getFirstAuthor());
                    txtAnnee.setText(result.getFirst_publish_year() != null ? String.valueOf(result.getFirst_publish_year()) : "");
                    txtIsbn.setText(result.getFirstIsbn());
                    txtCoverUrl.setText(result.getCoverUrl());
                    loadCoverImage(result.getCoverUrl());
                }
            }
        });

        localTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = localTable.getSelectedRow();
                if (row >= 0) {
                    txtId.setText(localTableModel.getValueAt(row, 0).toString());
                    txtTitre.setText(localTableModel.getValueAt(row, 1).toString());
                    txtAuteur.setText(localTableModel.getValueAt(row, 2).toString());
                    txtAnnee.setText(localTableModel.getValueAt(row, 3).toString());
                    txtIsbn.setText(localTableModel.getValueAt(row, 4).toString());
                    
                    // fetch coverUrl from DB
                    List<Livre> livres = livreDAO.getAllLivres();
                    for (Livre l : livres) {
                        if (String.valueOf(l.getId()).equals(txtId.getText())) {
                            txtCoverUrl.setText(l.getCoverUrl());
                            loadCoverImage(l.getCoverUrl());
                            break;
                        }
                    }
                }
            }
        });

        btnAdd.addActionListener(e -> {
            Livre l = new Livre(0, txtTitre.getText(), txtAuteur.getText(), 
                parseIntSafe(txtAnnee.getText()), txtIsbn.getText(), txtCoverUrl.getText(), true);
            livreDAO.ajouterLivre(l);
            refreshLocalTable();
            clearForm();
        });

        btnUpdate.addActionListener(e -> {
            if (!txtId.getText().isEmpty()) {
                Livre l = new Livre(Integer.parseInt(txtId.getText()), txtTitre.getText(), txtAuteur.getText(), 
                    parseIntSafe(txtAnnee.getText()), txtIsbn.getText(), txtCoverUrl.getText(), true);
                livreDAO.modifierLivre(l);
                refreshLocalTable();
                clearForm();
            }
        });

        btnDelete.addActionListener(e -> {
            if (!txtId.getText().isEmpty()) {
                int confirm = JOptionPane.showConfirmDialog(this, "Voulez-vous vraiment supprimer ce livre ?", "Confirmation", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    livreDAO.supprimerLivre(Integer.parseInt(txtId.getText()));
                    refreshLocalTable();
                    clearForm();
                }
            }
        });

        btnClear.addActionListener(e -> clearForm());

        refreshLocalTable();
    }

    private void searchApi() {
        String query = searchField.getText().trim();
        if (!query.isEmpty()) {
            apiTableModel.setRowCount(0);
            SwingWorker<List<LivreAPIResult>, Void> worker = new SwingWorker<List<LivreAPIResult>, Void>() {
                @Override
                protected List<LivreAPIResult> doInBackground() {
                    return apiService.rechercher(query);
                }

                @Override
                protected void done() {
                    try {
                        currentApiResults = get();
                        for (LivreAPIResult res : currentApiResults) {
                            apiTableModel.addRow(new Object[]{
                                res.getTitle(), res.getFirstAuthor(), res.getFirst_publish_year(), res.getFirstIsbn()
                            });
                        }
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                }
            };
            worker.execute();
        }
    }

    private void refreshLocalTable() {
        localTableModel.setRowCount(0);
        List<Livre> livres = livreDAO.getAllLivres();
        for (Livre l : livres) {
            localTableModel.addRow(new Object[]{
                l.getId(), l.getTitre(), l.getAuteur(), l.getAnnee(), l.getIsbn(), l.isDisponible() ? "Oui" : "Non"
            });
        }
    }

    private void loadCoverImage(String urlString) {
        if (urlString == null || urlString.isEmpty()) {
            lblCoverImage.setIcon(null);
            lblCoverImage.setText("Pas d'image");
            return;
        }
        SwingWorker<ImageIcon, Void> worker = new SwingWorker<ImageIcon, Void>() {
            @Override
            protected ImageIcon doInBackground() throws Exception {
                URL url = new URL(urlString);
                BufferedImage img = ImageIO.read(url);
                if (img != null) {
                    Image scaled = img.getScaledInstance(150, 200, Image.SCALE_SMOOTH);
                    return new ImageIcon(scaled);
                }
                return null;
            }

            @Override
            protected void done() {
                try {
                    ImageIcon icon = get();
                    if (icon != null) {
                        lblCoverImage.setIcon(icon);
                        lblCoverImage.setText("");
                    } else {
                        lblCoverImage.setIcon(null);
                        lblCoverImage.setText("Image non trouvee");
                    }
                } catch (Exception ex) {
                    lblCoverImage.setIcon(null);
                    lblCoverImage.setText("Erreur");
                }
            }
        };
        worker.execute();
    }

    private void clearForm() {
        txtId.setText("");
        txtTitre.setText("");
        txtAuteur.setText("");
        txtAnnee.setText("");
        txtIsbn.setText("");
        txtCoverUrl.setText("");
        lblCoverImage.setIcon(null);
        lblCoverImage.setText("Pas d'image");
    }

    private int parseIntSafe(String val) {
        try { return Integer.parseInt(val); } catch (NumberFormatException e) { return 0; }
    }
}

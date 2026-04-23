package view;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    public MainFrame() {
        setTitle("Systeme de Gestion de Bibliotheque");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabbedPane = new JTabbedPane();

        tabbedPane.addTab("Livres", new LivrePanel());
        tabbedPane.addTab("Membres", new MembrePanel());
        tabbedPane.addTab("Emprunts", new EmpruntPanel());

        add(tabbedPane, BorderLayout.CENTER);
    }
}

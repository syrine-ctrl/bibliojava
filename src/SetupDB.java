import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class SetupDB {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3307/";
        String user = "root";
        String password = "";

        try (Connection conn = DriverManager.getConnection(url, user, password);
             Statement stmt = conn.createStatement()) {
             
            System.out.println("Connexion au serveur MySQL reussie.");
            
            // Creer la base de donnees
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS bibliotheque CHARACTER SET utf8mb4;");
            System.out.println("Base de donnees 'bibliotheque' creee ou deja existante.");
            
            // Utiliser la base de donnees
            stmt.executeUpdate("USE bibliotheque;");
            
            // Creer la table livre
            String createLivre = "CREATE TABLE IF NOT EXISTS livre (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "titre VARCHAR(200) NOT NULL, " +
                "auteur VARCHAR(150) NOT NULL, " +
                "annee INT, " +
                "isbn VARCHAR(20), " +
                "cover_url VARCHAR(500), " +
                "disponible BOOLEAN DEFAULT TRUE" +
                ");";
            stmt.executeUpdate(createLivre);
            System.out.println("Table 'livre' creee.");
            
            // Creer la table membre
            String createMembre = "CREATE TABLE IF NOT EXISTS membre (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "nom VARCHAR(100) NOT NULL, " +
                "prenom VARCHAR(100) NOT NULL, " +
                "email VARCHAR(150) UNIQUE, " +
                "telephone VARCHAR(20), " +
                "date_inscr DATE DEFAULT (CURRENT_DATE)" +
                ");";
            stmt.executeUpdate(createMembre);
            System.out.println("Table 'membre' creee.");
            
            // Creer la table emprunt
            String createEmprunt = "CREATE TABLE IF NOT EXISTS emprunt (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "id_livre INT NOT NULL, " +
                "id_membre INT NOT NULL, " +
                "date_emprunt DATE NOT NULL, " +
                "date_retour_prev DATE NOT NULL, " +
                "date_retour_reel DATE, " +
                "statut ENUM('EN_COURS','RETOURNE') DEFAULT 'EN_COURS', " +
                "FOREIGN KEY (id_livre) REFERENCES livre(id) ON DELETE RESTRICT, " +
                "FOREIGN KEY (id_membre) REFERENCES membre(id) ON DELETE RESTRICT" +
                ");";
            stmt.executeUpdate(createEmprunt);
            System.out.println("Table 'emprunt' creee.");
            
            System.out.println("Initialisation de la base de donnees terminee avec succes.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

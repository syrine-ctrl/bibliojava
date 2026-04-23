package dao;

import model.Livre;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LivreDAO {

    public void ajouterLivre(Livre l) {
        String query = "INSERT INTO livre (titre, auteur, annee, isbn, cover_url, disponible) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
             
            stmt.setString(1, l.getTitre());
            stmt.setString(2, l.getAuteur());
            stmt.setInt(3, l.getAnnee());
            stmt.setString(4, l.getIsbn());
            stmt.setString(5, l.getCoverUrl());
            stmt.setBoolean(6, l.isDisponible());
            
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void modifierLivre(Livre l) {
        String query = "UPDATE livre SET titre=?, auteur=?, annee=?, isbn=?, cover_url=?, disponible=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
             
            stmt.setString(1, l.getTitre());
            stmt.setString(2, l.getAuteur());
            stmt.setInt(3, l.getAnnee());
            stmt.setString(4, l.getIsbn());
            stmt.setString(5, l.getCoverUrl());
            stmt.setBoolean(6, l.isDisponible());
            stmt.setInt(7, l.getId());
            
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void supprimerLivre(int id) {
        String query = "DELETE FROM livre WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
             
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Livre> getAllLivres() {
        List<Livre> livres = new ArrayList<>();
        String query = "SELECT * FROM livre";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
             
            while (rs.next()) {
                livres.add(extractLivreFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return livres;
    }

    public List<Livre> rechercherParTitre(String titre) {
        List<Livre> livres = new ArrayList<>();
        String query = "SELECT * FROM livre WHERE titre LIKE ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
             
            stmt.setString(1, "%" + titre + "%");
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    livres.add(extractLivreFromResultSet(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return livres;
    }

    private Livre extractLivreFromResultSet(ResultSet rs) throws SQLException {
        return new Livre(
            rs.getInt("id"),
            rs.getString("titre"),
            rs.getString("auteur"),
            rs.getInt("annee"),
            rs.getString("isbn"),
            rs.getString("cover_url"),
            rs.getBoolean("disponible")
        );
    }
}

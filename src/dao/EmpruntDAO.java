package dao;

import model.Emprunt;
import model.Livre;
import model.Membre;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;

public class EmpruntDAO {

    public void emprunter(Emprunt e) {
        String queryEmprunt = "INSERT INTO emprunt (id_livre, id_membre, date_emprunt, date_retour_prev, statut) VALUES (?, ?, ?, ?, 'EN_COURS')";
        String queryUpdateLivre = "UPDATE livre SET disponible = FALSE WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            
            try (PreparedStatement stmtEmprunt = conn.prepareStatement(queryEmprunt);
                 PreparedStatement stmtLivre = conn.prepareStatement(queryUpdateLivre)) {
                 
                stmtEmprunt.setInt(1, e.getLivre().getId());
                stmtEmprunt.setInt(2, e.getMembre().getId());
                stmtEmprunt.setDate(3, Date.valueOf(e.getDateEmprunt()));
                stmtEmprunt.setDate(4, Date.valueOf(e.getDateRetourPrev()));
                stmtEmprunt.executeUpdate();
                
                stmtLivre.setInt(1, e.getLivre().getId());
                stmtLivre.executeUpdate();
                
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                ex.printStackTrace();
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    public void retourner(int idEmprunt) {
        String queryGetLivreId = "SELECT id_livre FROM emprunt WHERE id = ?";
        String queryUpdateEmprunt = "UPDATE emprunt SET date_retour_reel = ?, statut = 'RETOURNE' WHERE id = ?";
        String queryUpdateLivre = "UPDATE livre SET disponible = TRUE WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            
            try (PreparedStatement stmtGet = conn.prepareStatement(queryGetLivreId);
                 PreparedStatement stmtEmprunt = conn.prepareStatement(queryUpdateEmprunt);
                 PreparedStatement stmtLivre = conn.prepareStatement(queryUpdateLivre)) {
                 
                stmtGet.setInt(1, idEmprunt);
                ResultSet rs = stmtGet.executeQuery();
                if (rs.next()) {
                    int idLivre = rs.getInt("id_livre");
                    
                    stmtEmprunt.setDate(1, Date.valueOf(LocalDate.now()));
                    stmtEmprunt.setInt(2, idEmprunt);
                    stmtEmprunt.executeUpdate();
                    
                    stmtLivre.setInt(1, idLivre);
                    stmtLivre.executeUpdate();
                    
                    conn.commit();
                }
            } catch (SQLException ex) {
                conn.rollback();
                ex.printStackTrace();
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    public List<Emprunt> getHistorique() {
        List<Emprunt> historique = new ArrayList<>();
        String query = "SELECT e.*, l.titre, l.auteur, m.nom, m.prenom FROM emprunt e " +
                       "JOIN livre l ON e.id_livre = l.id " +
                       "JOIN membre m ON e.id_membre = m.id " +
                       "ORDER BY e.date_emprunt DESC";
                       
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
             
            while (rs.next()) {
                Livre l = new Livre();
                l.setId(rs.getInt("id_livre"));
                l.setTitre(rs.getString("titre"));
                l.setAuteur(rs.getString("auteur"));
                
                Membre m = new Membre();
                m.setId(rs.getInt("id_membre"));
                m.setNom(rs.getString("nom"));
                m.setPrenom(rs.getString("prenom"));
                
                Emprunt e = new Emprunt(
                    rs.getInt("id"),
                    l,
                    m,
                    rs.getDate("date_emprunt").toLocalDate(),
                    rs.getDate("date_retour_prev").toLocalDate(),
                    rs.getDate("date_retour_reel") != null ? rs.getDate("date_retour_reel").toLocalDate() : null,
                    rs.getString("statut")
                );
                historique.add(e);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return historique;
    }
}

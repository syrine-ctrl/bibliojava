package model;

import java.time.LocalDate;

public class Emprunt {
    private int id;
    private Livre livre;
    private Membre membre;
    private LocalDate dateEmprunt;
    private LocalDate dateRetourPrev;
    private LocalDate dateRetourReel;
    private String statut;

    public Emprunt() {}

    public Emprunt(int id, Livre livre, Membre membre, LocalDate dateEmprunt, LocalDate dateRetourPrev, LocalDate dateRetourReel, String statut) {
        this.id = id;
        this.livre = livre;
        this.membre = membre;
        this.dateEmprunt = dateEmprunt;
        this.dateRetourPrev = dateRetourPrev;
        this.dateRetourReel = dateRetourReel;
        this.statut = statut;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Livre getLivre() { return livre; }
    public void setLivre(Livre livre) { this.livre = livre; }

    public Membre getMembre() { return membre; }
    public void setMembre(Membre membre) { this.membre = membre; }

    public LocalDate getDateEmprunt() { return dateEmprunt; }
    public void setDateEmprunt(LocalDate dateEmprunt) { this.dateEmprunt = dateEmprunt; }

    public LocalDate getDateRetourPrev() { return dateRetourPrev; }
    public void setDateRetourPrev(LocalDate dateRetourPrev) { this.dateRetourPrev = dateRetourPrev; }

    public LocalDate getDateRetourReel() { return dateRetourReel; }
    public void setDateRetourReel(LocalDate dateRetourReel) { this.dateRetourReel = dateRetourReel; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
}

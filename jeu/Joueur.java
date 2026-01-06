package jeu;

import composition.Piece;
import java.util.Vector;

public class Joueur {
    int id;
    String nom;
    Vector<Piece> pieces;
    int ordre;

    public Joueur(int id, String nom) {
        this.id = id;
        this.nom = nom;
    }
    
    public Joueur(int id, String nom, Vector<Piece> pieces, int ordre) {
        this.id = id;
        this.nom = nom;
        this.pieces = pieces;
        this.ordre = ordre;
    }

    @Override
    public boolean equals(Object obj) {
        Joueur j2 = (Joueur) obj;
        if (this.getId() == j2.getId()) {   
            return true;
        } 
        return false;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public Vector<Piece> getPieces() {
        return pieces;
    }

    public void setPieces(Vector<Piece> pieces) {
        this.pieces = pieces;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getOrdre() {
        return ordre;
    }

    public void setOrdre(int ordre) {
        this.ordre = ordre;
    }
}

package composition;

import java.awt.Point;

public class Piece {
    String nom;
    Point position;
    String couleur;
    String image;
    double pv;
    public Piece(String nom, Point position, String couleur, double pv) {
        this.nom = nom;
        this.position = position;
        this.couleur = couleur;
        this.pv = pv;
    }
    public void diminuerPv(double degats){
        this.setPv(this.getPv()-degats);
    }

    public String getNom() {
        return nom;
    }
    public void setNom(String nom) {
        this.nom = nom;
    }
    public Point getPosition() {
        return position;
    }
    public void setPosition(Point position) {
        this.position = position;
        
    }
    public String getCouleur() {
        return couleur;
    }
    public void setCouleur(String couleur) {
        this.couleur = couleur;
    }
    public String getImage() {
        return image;
    }
    public void setImage(String image) {
        this.image = image;
    }
    public double getPv() {
        return pv;
    }
    public void setPv(double pv) {
        this.pv = pv;
    }
}

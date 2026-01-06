package jeu;

import composition.Piece;
import javafx.geometry.Point2D;

public class Ballon {

    private Point2D pos;
    private Joueur j_act;
    private String image;
    private Point2D direction;
    private double degats;
    private double vitesse;

    public Ballon(Point2D pos, Joueur j_act, String image, Point2D direction, double degats, double vitesse) {
        this.pos = pos;
        this.j_act = j_act;
        this.image = image;
        this.direction = direction;
        this.degats = degats;
        this.vitesse = vitesse;
    }

    public void verifierPlacementInitial(int tailleX, int tailleY, int cell_size) throws Exception {
        if (this.j_act.getOrdre() == 0) {
            if (this.pos.getX() < 0 * cell_size || this.pos.getX() > (tailleX) * cell_size ||
                    this.pos.getY() < (tailleY / 4) * cell_size || this.pos.getY() > (tailleY / 2) * cell_size) {
                throw new Exception("Position initiale du ballon invalide pour le joueur 1 !");
            }
        } else {
            if (this.pos.getX() < 0 * cell_size || this.pos.getX() > (tailleX) * cell_size ||
                    this.pos.getY() < (tailleY / 2) * cell_size || this.pos.getY() > ((tailleY * 3) / 4) * cell_size) {
                throw new Exception("Position initiale du ballon invalide pour le joueur 2 !");
            }
        }
    }

    public void deplacerBallon(int tailleX, int tailleY, int cell_size, Joueur j_autre) throws Exception {
        try {
            deplaceSimple();

            // Calcul de la case actuelle du ballon directement depuis sa position
            int caseX = (int) (this.pos.getX() / cell_size);
            int caseY = (int) (this.pos.getY() / cell_size);
            verifContactPiece(caseX, caseY, j_autre, cell_size);
            verifierContactBV(tailleX, cell_size);
            verifContactBH(tailleY, cell_size, j_autre);
        } catch (Exception e) {
            throw e;
        }
    }

    private void deplaceSimple() {
        this.pos = this.pos.add(this.direction.multiply(vitesse));
    }

    private void verifierContactBV(int tailleX, int cell_size) {
        if (this.pos.getX() <= 0 * cell_size) {
            this.pos = new Point2D(0 * cell_size, this.pos.getY());
            this.direction = new Point2D(-direction.getX(), direction.getY());
        } else if (this.pos.getX() >= tailleX * cell_size) {
            this.pos = new Point2D(tailleX * cell_size, this.pos.getY());
            this.direction = new Point2D(-direction.getX(), direction.getY());
        }
    }

    private void verifContactBH(int tailleY, int cell_size, Joueur j_autre) throws Exception {
        if (this.pos.getY() <= 0 * cell_size) {
            this.pos = new Point2D(this.pos.getX(), 0 * cell_size);
            this.j_act = j_autre;
            throw new Exception("Ballon touche la bordure haute ! Changement de tour.");
        } else if (this.pos.getY() >= tailleY * cell_size) {
            this.pos = new Point2D(this.pos.getX(), tailleY * cell_size);
            this.j_act = j_autre;
            throw new Exception("Ballon touche la bordure basse ! Changement de tour.");
        }
    }

    private void verifContactPiece(int x, int y, Joueur j_autre, int cell_size) throws Exception {

        for (Piece p : j_act.getPieces()) {
            if (p.getPosition().x == x && p.getPosition().y == y) {
                
                this.pos = new Point2D(
                        x * cell_size + cell_size / 2,
                        y * cell_size + cell_size / 2);
                p.diminuerPv(this.degats);

                this.setJ_act(j_autre);

                throw new Exception("Piece " + p.getNom() + " du joueur actuel touchée !");
            }
        }
        for (Piece p : j_autre.getPieces()) {
            if (p.getPosition().x == x && p.getPosition().y == y) {

                this.pos = new Point2D(
                        x * cell_size + cell_size / 2,
                        y * cell_size + cell_size / 2);

                p.diminuerPv(this.degats);

                this.setJ_act(j_autre);

                throw new Exception("Piece " + p.getNom() + " de l'adversaire touchée !");
            }
        }
    }

    public Point2D getPos() {
        return pos;
    }

    public void setPos(Point2D pos) {
        this.pos = pos;
    }

    public Joueur getJ_act() {
        return j_act;
    }

    public void setJ_act(Joueur j_act) {
        this.j_act = j_act;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public Point2D getDirection() {
        return direction;
    }

    public void setDirection(Point2D direction) {
        this.direction = direction;
    }

    public double getDegats() {
        return degats;
    }

    public void setDegats(double degats) {
        this.degats = degats;
    }

    public double getVitesse() {
        return vitesse;
    }

    public void setVitesse(double vitesse) {
        this.vitesse = vitesse;
    }
}
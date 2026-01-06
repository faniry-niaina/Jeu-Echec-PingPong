package jeu;

import composition.Piece;
import composition.Roi;
import inc.*;
import java.awt.Point;
import java.sql.*;
import java.util.Vector;
import javafx.geometry.Point2D;

public class Partie {
    Vector<Joueur> joueurs;
    Ballon b;
    int tailleX;
    int tailleY;
    int cell_size;

    public Partie(Vector<Joueur> joueurs, Ballon b, int tailleX, int tailleY, int cell_size) {
        this.joueurs = joueurs;
        this.b = b;
        this.tailleX = tailleX;
        this.tailleY = tailleY;
        this.cell_size = cell_size;
    }

    public Vector<Joueur> getJoueurs() {
        return joueurs;
    }

    public void setJoueurs(Vector<Joueur> joueurs) {
        this.joueurs = joueurs;
    }

    public Ballon getB() {
        return b;
    }

    public void setB(Ballon b) {
        this.b = b;
    }

    public int getTailleX() {
        return tailleX;
    }

    public void setTailleX(int tailleX) {
        this.tailleX = tailleX;
    }

    public int getTailleY() {
        return tailleY;
    }

    public void setTailleY(int tailleY) {
        this.tailleY = tailleY;
    }

    public int getCell_size() {
        return cell_size;
    }

    public void setCell_size(int cell_size) {
        this.cell_size = cell_size;
    }

    public void chargerPartie() {
        Connection conn = null;
        Joueur j = null;
        Joueur j2 = null;

        try {
            conn = ConnDb.connectDb();
            if (conn != null) {
                String query = "SELECT * FROM joueur";
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(query);
                while (rs.next()) {
                    int id = rs.getInt("id_joueur");
                    String nom = rs.getString("joueur");
                    int ordre = rs.getInt("tour");

                    if (j == null) {
                        j = new Joueur(id, nom);
                        j.setOrdre(ordre);
                    } else {
                        j2 = new Joueur(id, nom);
                        j2.setOrdre(ordre);
                    }
                }

                rs.close();
                stmt.close();

                Vector<Piece> piecesJ1 = chargerPiecesPourJoueur(j.getId(), conn);
                Vector<Piece> piecesJ2 = chargerPiecesPourJoueur(j2.getId(), conn);
                j.setPieces(piecesJ1);
                j2.setPieces(piecesJ2);

                // Mettre à jour l'instance courante
                this.joueurs = new Vector<>();
                this.joueurs.add(j);
                this.joueurs.add(j2);

                // Le joueur actuel est celui avec tour = 0
                Joueur joueurActuel = this.getJoueurs().getFirst();

                this.setB( new Ballon(new Point2D(0, 0), joueurActuel, "assets/img/ball.png",
                        new Point2D(0, 0), 20.0, 1.0)); 
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                if (conn != null && !conn.isClosed()) {
                    conn.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    private Vector<Piece> chargerPiecesPourJoueur(int idJoueur, Connection conn) throws SQLException {
        Vector<Piece> pieces = new Vector<>();
        String query = "SELECT * FROM piece WHERE id_joueur = ?";
        PreparedStatement pstmt = conn.prepareStatement(query);
        pstmt.setInt(1, idJoueur);
        ResultSet rs = pstmt.executeQuery();
        while (rs.next()) {
            String nom = rs.getString("nom");
            String type = rs.getString("type_piece");
            String couleur = rs.getString("couleur");
            String image = rs.getString("image");
            double pv = rs.getDouble("pv");
            Point position = new Point(rs.getInt("position_x"), rs.getInt("position_y"));

            Piece p = null;
            switch (type) {
                case "Pion":
                    p = new composition.Pion(couleur, position);
                    break;
                case "Tour":
                    p = new composition.Tour(couleur, position);
                    break;
                case "Roi":
                    p = new composition.Roi(couleur, position);
                    break;
                case "Reine":
                    p = new composition.Reine(couleur, position);
                    break;
                default:
                    p = new Piece(nom, position, couleur, pv);
            }

            p.setPv(pv);
            p.setImage(image);
            pieces.add(p);
        }
        rs.close();
        pstmt.close();
        return pieces;
    }

    public void sauvegarderPartie() {
        Connection conn = null;
        try {
            conn = ConnDb.connectDb();
            if (conn != null) {
                conn.setAutoCommit(false);

                Statement deleteStmt = conn.createStatement();
                deleteStmt.executeUpdate("DELETE FROM piece");
                deleteStmt.executeUpdate("DELETE FROM joueur");
                deleteStmt.close();

                String joueurQuery = "INSERT INTO joueur (id_joueur, joueur, tour) VALUES (?, ?, ?)";
                PreparedStatement joueurStmt = conn.prepareStatement(joueurQuery);
                for (Joueur j : joueurs) {
                    joueurStmt.setInt(1, j.getId());
                    joueurStmt.setString(2, j.getNom());
                    joueurStmt.setInt(3, j.getOrdre());
                    joueurStmt.executeUpdate();
                }
                joueurStmt.close();

                // Sauvegarder les pièces
                String pieceQuery = "INSERT INTO piece (id_piece, nom, type_piece, couleur, position_x, position_y, pv, image, id_joueur) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
                PreparedStatement pieceStmt = conn.prepareStatement(pieceQuery);
                int pieceId = 1;
                for (Joueur j : joueurs) {
                    for (Piece p : j.getPieces()) {
                        pieceStmt.setInt(1, pieceId++);
                        pieceStmt.setString(2, p.getNom());
                        // Déterminer le type de pièce
                        String typePiece;
                        if (p instanceof composition.Pion) {
                            typePiece = "Pion";
                        } else if (p instanceof composition.Tour) {
                            typePiece = "Tour";
                        } else if (p instanceof composition.Roi) {
                            typePiece = "Roi";
                        } else if (p instanceof composition.Reine) {
                            typePiece = "Reine";
                        } else {
                            typePiece = "Piece";
                        }
                        pieceStmt.setString(3, typePiece);
                        pieceStmt.setString(4, p.getCouleur());
                        pieceStmt.setInt(5, p.getPosition().x);
                        pieceStmt.setInt(6, p.getPosition().y);
                        pieceStmt.setDouble(7, p.getPv());
                        pieceStmt.setString(8, p.getImage());
                        pieceStmt.setInt(9, j.getId());
                        pieceStmt.executeUpdate();
                    }
                }
                pieceStmt.close();

                conn.commit();
                conn.setAutoCommit(true);
            }
        } catch (Exception e) { 
            e.printStackTrace();
            try {
                if (conn != null) {
                    conn.rollback();
                    conn.setAutoCommit(true);
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        } finally {
            try {
                if (conn != null && !conn.isClosed()) {
                    conn.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public Joueur verifierVictoire() {
        Roi r1 = null;
        Roi r2 = null;
        for (Piece p : joueurs.get(0).getPieces()) {
            if (p instanceof Roi) {
                r1 = (Roi) p;
                break;
            }
        }

        for (Piece p : joueurs.get(1).getPieces()) {
            if (p instanceof Roi) {
                r2 = (Roi) p;
                break;
            }
        }

        if (r1 == null) {
            return joueurs.get(1); // Le joueur 2 a gagné
        } else if (r2 == null) {
            return joueurs.get(0); // Le joueur 1 a gagné
        } else {
            return null; // Pas de victoire encore
        }
    }
}

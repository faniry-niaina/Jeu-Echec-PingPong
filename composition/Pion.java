package composition;
import java.awt.Point;
public class Pion extends Piece {
    public Pion(String couleur, Point position) {
        super("Pion"+couleur,position,couleur,0);
        if (couleur.equals("blanc") || couleur.equals("b")) {
            this.setImage("assets/img/blanc/p.png");
        } else if (couleur.equals("noir") || couleur.equals("n")) {
            this.setImage("assets/img/noir/p.png");
        }
    }
}

package composition;
import java.awt.Point;
public class Roi extends Piece {
    public Roi(String couleur, Point position) {
        super("Roi"+couleur,position,couleur,0);
        if (couleur.equals("blanc") || couleur.equals("b")) {
            this.setImage("assets/img/blanc/k.png");
        } else if (couleur.equals("noir") || couleur.equals("n")) {
            this.setImage("assets/img/noir/k.png");
        }
    }
}

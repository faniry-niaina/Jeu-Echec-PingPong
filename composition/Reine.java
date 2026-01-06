package composition;
import java.awt.Point;
public class Reine extends Piece {
    public Reine(String couleur, Point position) {
        super("Reine"+couleur,position,couleur,0);
        if (couleur.equals("blanc") || couleur.equals("b")) {
            this.setImage("assets/img/blanc/r.png");
        } else if (couleur.equals("noir") || couleur.equals("n")) {
            this.setImage("assets/img/noir/r.png");
        }
    }
}

package composition;
import java.awt.Point;
public class Tour extends Piece {
    public Tour(String couleur, Point position) {
        super("Tour"+couleur,position,couleur,0);
        if (couleur.equals("blanc") || couleur.equals("b")) {
            this.setImage("assets/img/blanc/t.png");
        } else if (couleur.equals("noir") || couleur.equals("n")) {
            this.setImage("assets/img/noir/t.png");
        }
    }
}

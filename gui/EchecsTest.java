package gui;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class EchecsTest extends Application {

    // Taille d'une case
    private final static int CELL_SIZE = 120;

    // Classe simple pour le pion
    public static class Pion {
        public int x;
        public int y;

        public Pion(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }

    @Override
    public void start(Stage primaryStage) {
        // Créer le plateau

        // Scene et stage
        Scene scene = new Scene(dessinerTable());
        primaryStage.setTitle("Test Échecs JavaFX");
        primaryStage.setScene(scene);
        primaryStage.sizeToScene();
        primaryStage.centerOnScreen();
        primaryStage.setOnCloseRequest(event -> {
            System.exit(0);
        });

        primaryStage.show();
    }

    public static GridPane dessinerTable() {
        GridPane board = new GridPane();

        // Créer un pion à (1,0)
        Pion pion = new Pion(1, 0);

        // Ajouter toutes les cases
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 4; col++) {
                StackPane cell = new StackPane();
                cell.setPrefSize(CELL_SIZE, CELL_SIZE);

                // Couleur damier
                if (row > 1 && row < 6) {
                    cell.setStyle("-fx-background-color: lightgrey;");
                } else if ((row + col) % 2 == 0)
                    cell.setStyle("-fx-background-color: beige;");
                else
                    cell.setStyle("-fx-background-color: brown;");

                int r = row;
                int c = col;

                // Clic sur la case
                cell.setOnMouseClicked(event -> {
                    double localX = event.getSceneX() - board.localToScene(board.getBoundsInLocal()).getMinX();
                    double localY = event.getSceneY() - board.localToScene(board.getBoundsInLocal()).getMinY();
                    System.out.println("Local : " + localX + "," + localY);
                    int col_new = (int) (localX / CELL_SIZE);
                    int row_new = (int) (localY / CELL_SIZE);

                    System.out.println("Clic = row:" + row_new + " col:" + col_new);
                    double x = event.getScreenX();
                    double y = event.getScreenY();
                    System.out.println("Case cliquée : (" + r + "," + c + ")");
                    System.out.println("Coordonnées du clic dans la case : (" + x + "," + y + ")");
                    if (pion.x == c && pion.y == r) {
                        System.out.println(" -> Tu as cliqué sur le pion !");
                    } else {
                        System.out.println(" -> Case vide.");
                    }
                });
                board.add(cell, col, row);
            }
        }

        // Afficher le pion avec une image
        ImageView img = new ImageView(new Image("assets/img/blanc/p.png"));
        img.setFitWidth(CELL_SIZE);
        img.setFitHeight(CELL_SIZE);
        board.add(img, pion.x, pion.y);
        return board;
    }

}
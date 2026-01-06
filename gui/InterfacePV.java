package gui;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

public class InterfacePV extends Application {

    @Override
    public void start(Stage primaryStage) {
        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setVgap(10);
        grid.setHgap(10);

        String[] pieces = {"Pion", "Tour", "Reine", "Roi"};

        for (int i = 0; i < pieces.length; i++) {
            Label lbl = new Label(pieces[i] + " PV :");
            TextField tf = new TextField();
            tf.setId(pieces[i]); // Identifiant pour lookup
            tf.setText("10"); // valeur par défaut pour Pion
            if (pieces[i].equals("Tour")) tf.setText("20");
            if (pieces[i].equals("Reine")) tf.setText("30");
            if (pieces[i].equals("Roi")) tf.setText("40");
            grid.add(lbl, 0, i);
            grid.add(tf, 1, i);
        }

        Button startBtn = new Button("Commencer la partie");
        grid.add(startBtn, 0, pieces.length, 2, 1);

        startBtn.setOnAction(e -> {
            try {
                int pvPion = Integer.parseInt(((TextField) grid.lookup("#Pion")).getText());
                int pvTour = Integer.parseInt(((TextField) grid.lookup("#Tour")).getText());
                int pvReine = Integer.parseInt(((TextField) grid.lookup("#Reine")).getText());
                int pvRoi = Integer.parseInt(((TextField) grid.lookup("#Roi")).getText());

                // Lancer le plateau corrigé avec les PV
                PlateauJeu pj = new PlateauJeu(pvPion, pvTour, pvReine, pvRoi);
                pj.start(new Stage());
                primaryStage.close();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        Scene scene = new Scene(grid);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Définir PV des pièces");
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
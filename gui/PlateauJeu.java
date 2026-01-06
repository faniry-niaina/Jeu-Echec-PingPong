package gui;

import composition.*;
import java.awt.Point;
import java.util.Vector;
import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.stage.Stage;
import jeu.*;

public class PlateauJeu extends Application {

    private final int CELL_SIZE;
    private final int COLS = 4;
    private final int ROWS = 8;

    private Partie partie;
    private Ballon ballon;

    private GridPane board;
    private ImageView ballonView;
    private Line fleche;
    private Slider vitesseSlider;
    private Joueur joueurActuel;
    private Joueur joueurAutre;

    private boolean ballonPlace = false;
    boolean partieTerminee = false;
    Button lancerBtn = new Button("Lancer");
    Button arreterBtn = new Button("Arrêter et passer le tour");
    AnimationTimer timer;
    Button validerBtn = new Button("Valider ou modifier position");

    private int pvPion, pvTour, pvReine, pvRoi;

    // Pour l'affichage stylé des vies
    private VBox viesJoueur1;
    private VBox viesJoueur2;
    private VBox viesBox;

    public PlateauJeu(int pvPion, int pvTour, int pvReine, int pvRoi) {
        this.pvPion = pvPion;
        this.pvTour = pvTour;
        this.pvReine = pvReine;
        this.pvRoi = pvRoi;
        CELL_SIZE = 110;
    }

    @Override
    public void start(Stage primaryStage) {
        board = new GridPane();

        // Création des joueurs et pièces
        Vector<Piece> pieces1 = new Vector<>();
        Vector<Piece> pieces2 = new Vector<>();
        for (int i = 0; i < 4; i++) {
            Pion p1 = new Pion("blanc", new Point(i, 1));
            p1.setPv(pvPion);
            pieces1.add(p1);
            Pion p2 = new Pion("noir", new Point(i, 6));
            p2.setPv(pvPion);
            pieces2.add(p2);
        }

        Tour t1 = new Tour("blanc", new Point(0, 0));
        t1.setPv(pvTour);
        Tour t2 = new Tour("blanc", new Point(3, 0));
        t2.setPv(pvTour);
        Roi r1 = new Roi("blanc", new Point(1, 0));
        r1.setPv(pvRoi);
        Reine q1 = new Reine("blanc", new Point(2, 0));
        q1.setPv(pvReine);
        pieces1.add(t1);
        pieces1.add(t2);
        pieces1.add(r1);
        pieces1.add(q1);

        Tour t3 = new Tour("noir", new Point(0, 7));
        t3.setPv(pvTour);
        Tour t4 = new Tour("noir", new Point(3, 7));
        t4.setPv(pvTour);
        Roi r2 = new Roi("noir", new Point(1, 7));
        r2.setPv(pvRoi);
        Reine q2 = new Reine("noir", new Point(2, 7));
        q2.setPv(pvReine);
        pieces2.add(t3);
        pieces2.add(t4);
        pieces2.add(r2);
        pieces2.add(q2);

        joueurActuel = new Joueur(1, "Joueur1", pieces1, 0);
        joueurAutre = new Joueur(2, "Joueur2", pieces2, 1);

        ballon = new Ballon(new Point2D(0, 0), joueurActuel, "assets/img/ball.png", new Point2D(0, 0), 20.0, 1.0);

        partie = new Partie(new Vector<>() {
            {
                add(joueurActuel);
                add(joueurAutre);
            }
        }, ballon, COLS, ROWS, CELL_SIZE);

        ballonView = new ImageView(new Image("assets/img/ball.png"));
        ballonView.setFitWidth(CELL_SIZE / 2.0);
        ballonView.setFitHeight(CELL_SIZE / 2.0);

        fleche = new Line();
        fleche.setStroke(Color.RED);
        fleche.setStrokeWidth(2);

        // Affichage stylé des vies
        viesJoueur1 = new VBox(8);
        viesJoueur2 = new VBox(8);

        Label titre1 = new Label("Joueur 1");
        titre1.setStyle("-fx-font-weight: bold; -fx-font-size: 15px; -fx-text-fill: #2a2a2a;");
        Label titre2 = new Label("Joueur 2");
        titre2.setStyle("-fx-font-weight: bold; -fx-font-size: 15px; -fx-text-fill: #2a2a2a;");

        VBox box1 = new VBox(5, titre1, viesJoueur1);
        box1.setPadding(new Insets(10));
        box1.setStyle("-fx-border-color: #bdbdbd; -fx-border-radius: 8px; -fx-background-radius: 8px; -fx-background-color: #f7f7fa;");
        VBox box2 = new VBox(5, titre2, viesJoueur2);
        box2.setPadding(new Insets(10));
        box2.setStyle("-fx-border-color: #bdbdbd; -fx-border-radius: 8px; -fx-background-radius: 8px; -fx-background-color: #f7f7fa;");

        viesBox = new VBox(20, box1, box2);
        viesBox.setPadding(new Insets(15));
        viesBox.setStyle("-fx-background-color: #e9e9f7;");

        dessinerPlateau();

        vitesseSlider = new Slider(5, 20, 10);

        Pane overlay = new Pane();
        overlay.getChildren().addAll(ballonView, fleche);

        Button chargerBtn = new Button("Charger");
        Button sauvegarderBtn = new Button("Sauvegarder");
        HBox buttonsBox = new HBox(10, chargerBtn, sauvegarderBtn, arreterBtn);

        StackPane mainPane = new StackPane(board, overlay);

        BorderPane borderPane = new BorderPane();
        borderPane.setCenter(mainPane);
        borderPane.setRight(viesBox);

        VBox root = new VBox(10, borderPane, vitesseSlider, lancerBtn, validerBtn, buttonsBox);
        Scene scene = new Scene(root);

        updateVies();

        validerBtn.setOnAction(e -> {
            ballonPlace = false;
        });

        overlay.setOnMouseClicked(event -> {
            if (!ballonPlace) {
                double x = event.getX();
                double y = event.getY();
                ballon.setPos(new Point2D(x, y));

                try {
                    ballon.verifierPlacementInitial(COLS, ROWS, CELL_SIZE);
                    ballonView.setX(x - ballonView.getFitWidth() / 2);
                    ballonView.setY(y - ballonView.getFitHeight() / 2);

                    fleche.setStartX(x);
                    fleche.setStartY(y);
                    fleche.setEndX(x + 50);
                    fleche.setEndY(y);

                    ballonPlace = true;

                } catch (Exception ex) {
                    showError(ex.getMessage());
                }
            }
        });

        overlay.setOnMouseDragged(event -> {
            if (ballonPlace) {
                double dx = event.getX() - fleche.getStartX();
                double dy = event.getY() - fleche.getStartY();

                double maxLength = 100.0;
                double currentLength = Math.sqrt(dx * dx + dy * dy);

                if (currentLength > maxLength) {
                    dx = (dx / currentLength) * maxLength;
                    dy = (dy / currentLength) * maxLength;
                }

                fleche.setEndX(fleche.getStartX() + dx);
                fleche.setEndY(fleche.getStartY() + dy);
            }
        });

        lancerBtn.setOnAction(e -> {
            if (ballonPlace) {
                Point2D dir = new Point2D(
                        fleche.getEndX() - fleche.getStartX(),
                        fleche.getEndY() - fleche.getStartY()).normalize();

                ballon.setDirection(dir);
                ballon.setVitesse(vitesseSlider.getValue());

                lancerBallon();
                ballonPlace = false;
            }
        });
        arreterBtn.setOnAction(e -> {

            try {
                if (timer != null) {
                    timer.stop();
                }
                switchJoueur();
                dessinerPlateau();
                ballonPlace = false;
            } catch (Exception e1) {
                showError(e1.getMessage());
            }

        });

        chargerBtn.setOnAction(e -> {
            try {
                partie.chargerPartie();

                this.ballon = partie.getB();
                this.joueurActuel = ballon.getJ_act();
                this.joueurAutre = partie.getJoueurs().get(1);

                ballonPlace = false;

                dessinerPlateau();
                showError("Partie chargée avec succès !");
            } catch (Exception ex) {
                showError("Erreur lors du chargement de la partie : " + ex.getMessage());
            }
        });

        sauvegarderBtn.setOnAction(e -> {
            try {
                if (ballon.getJ_act().getId() != partie.getJoueurs().get(0).getId()) {
                    Vector<Joueur> j_temp = new Vector<>();
                    j_temp.add(partie.getJoueurs().get(1));
                    j_temp.add(partie.getJoueurs().get(0));
                    partie.setJoueurs(j_temp);
                }
                partie.sauvegarderPartie();
                showError("Partie sauvegardée avec succès !");
            } catch (Exception ex) {
                showError("Erreur lors de la sauvegarde de la partie : " + ex.getMessage());
            }
        });

        primaryStage.setTitle("Plateau Jeu Échec-Ping-Pong");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // Met à jour l'affichage des vies de toutes les pièces pour chaque joueur
    private void updateVies() {
        viesJoueur1.getChildren().clear();
        viesJoueur2.getChildren().clear();

        // Joueur 1 (id=1)
        Vector<Piece> piecesJ1 = (joueurActuel.getId() == 1 ? joueurActuel.getPieces() : joueurAutre.getPieces());
        for (Piece p : piecesJ1) {
            viesJoueur1.getChildren().add(pieceView(p));
        }
        // Joueur 2 (id=2)
        Vector<Piece> piecesJ2 = (joueurActuel.getId() == 2 ? joueurActuel.getPieces() : joueurAutre.getPieces());
        for (Piece p : piecesJ2) {
            viesJoueur2.getChildren().add(pieceView(p));
        }
    }

    // Affiche une ligne stylée pour chaque pièce
    private HBox pieceView(Piece p) {
        String type = p.getClass().getSimpleName();
        String color = p.getCouleur().equals("blanc") ? "#e0e0ff" : "#ffe0e0";
        String emoji = "";
        switch (type) {
            case "Pion": emoji = "♙"; break;
            case "Tour": emoji = "♖"; break;
            case "Reine": emoji = "♕"; break;
            case "Roi": emoji = "♔"; break;
            default: emoji = "●";
        }
        Label icon = new Label(emoji);
        icon.setStyle("-fx-font-size: 18px;");
        Label desc = new Label(type + " (" + p.getPosition().x + "," + p.getPosition().y + ") : ");
        desc.setStyle("-fx-font-size: 13px;");
        Label pv = new Label("PV: " + p.getPv());
        pv.setStyle("-fx-font-weight: bold; -fx-text-fill: #2a2a2a; -fx-font-size: 13px;");
        HBox box = new HBox(8, icon, desc, pv);
        box.setPadding(new Insets(3, 8, 3, 8));
        box.setStyle("-fx-background-color: " + color + "; -fx-background-radius: 6px;");
        return box;
    }

    private void dessinerPlateau() {
        board.getChildren().clear();

        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {

                StackPane cell = new StackPane();
                cell.setPrefSize(CELL_SIZE, CELL_SIZE);

                if (row == ROWS / 2 - 1 || row == ROWS / 2 - 2) {

                    cell.setStyle("-fx-background-color: #c7c7c7ff;");
                } else if (row == ROWS / 2 || row == ROWS / 2 + 1) {

                    cell.setStyle("-fx-background-color: #d9e6ffff;");
                } else if ((row + col) % 2 == 0) {

                    cell.setStyle("-fx-background-color: #f6f2e9;");
                } else {

                    cell.setStyle("-fx-background-color: #c9b79c;");
                }

                board.add(cell, col, row);
            }
        }

        dessinerPieces(joueurActuel);
        dessinerPieces(joueurAutre);
        updateVies();
        if (!partieTerminee) {
            Joueur gagnant = partie.verifierVictoire();
            if (gagnant != null) {
                partieTerminee = true;
                lancerBtn.setDisable(true);
                showWin("Le " + gagnant.getNom() + " a gagné la partie !");
            }
        }
    }

    private void dessinerPieces(Joueur j) {
        Vector<Piece> toRemove = new Vector<>();

        for (Piece p : j.getPieces()) {
            if (p.getPv() <= 0) {
                toRemove.add(p);
            } else {
                ImageView img = new ImageView(new Image(p.getImage()));
                img.setFitWidth(CELL_SIZE);
                img.setFitHeight(CELL_SIZE);
                board.add(img, p.getPosition().x, p.getPosition().y);
            }
        }

        j.getPieces().removeAll(toRemove);
    }

    private void lancerBallon() {
        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                try {
                    ballon.deplacerBallon(COLS, ROWS, CELL_SIZE, joueurAutre);

                    ballonView.setX(ballon.getPos().getX() - ballonView.getFitWidth() / 2);
                    ballonView.setY(ballon.getPos().getY() - ballonView.getFitHeight() / 2);

                } catch (Exception ex) {
                    this.stop();
                    Platform.runLater(() -> {
                        showError(ex.getMessage());
                        switchJoueur();
                        dessinerPlateau();
                    });
                }
            }
        };

        timer.start();
    }

    private void switchJoueur() {
        if (partie.verifierVictoire() != null) {
            showWin("Le " + partie.verifierVictoire().getNom() + " a gagné la partie !");
            return;
        }

        Joueur tmp = joueurActuel;
        joueurActuel = joueurAutre;
        joueurAutre = tmp;
        ballon.setJ_act(joueurActuel);
        updateVies();
    }

    private void showError(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle("Message");
        a.setHeaderText("Message du jeu");
        a.setContentText(msg);
        a.showAndWait();
    }

    private void showWin(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle("Fin de partie");
        a.setHeaderText("Partie terminée");
        a.setContentText(msg);
        a.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
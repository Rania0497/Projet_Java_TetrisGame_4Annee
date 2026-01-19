package tetris;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class TetrisGame extends Application {
    private Board board;
    private Label statusLabel;
    private Label highScoreLabel;

    @Override
    public void start(Stage primaryStage) {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #2c3e50;");

        board = new Board();
        root.setCenter(board);

        VBox controlPanel = new VBox(15);
        controlPanel.setPadding(new Insets(20));
        controlPanel.setAlignment(Pos.TOP_CENTER);
        controlPanel.setStyle("-fx-background-color: #34495e;");

        Label titleLabel = new Label("TETRIS");
        titleLabel.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: white;");

        Button startButton = new Button("Nouvelle Partie");
        startButton.setStyle("-fx-font-size: 14px; -fx-min-width: 150px;");
        startButton.setOnAction(e -> {
            board.start();
            root.requestFocus();
        });

        statusLabel = new Label("Appuyez sur 'Nouvelle Partie'");
        statusLabel.setStyle("-fx-text-fill: white; -fx-font-size: 12px;");
        statusLabel.setWrapText(true);
        statusLabel.setMaxWidth(180);

        Label instructionsLabel = new Label(
            "CONTRÔLES:\n\n" +
            "← → : Déplacer\n" +
            "↑ : Rotation droite\n" +
            "Z : Rotation gauche\n" +
            "↓ : Descente rapide\n" +
            "ESPACE : Chute\n" +
            "P : Pause"
        );
        instructionsLabel.setStyle("-fx-text-fill: #ecf0f1; -fx-font-size: 11px;");
        instructionsLabel.setWrapText(true);
        instructionsLabel.setMaxWidth(180);

        highScoreLabel = new Label("🏆 MEILLEUR SCORE: " + board.getHighScore());
        highScoreLabel.setStyle(
            "-fx-text-fill: #f39c12; " +
            "-fx-font-size: 14px; " +
            "-fx-font-weight: bold; " +
            "-fx-padding: 10px; " +
            "-fx-background-color: #2c3e50; " +
            "-fx-background-radius: 5px; " +
            "-fx-border-color: #f39c12; " +
            "-fx-border-width: 2px; " +
            "-fx-border-radius: 5px;"
        );
        highScoreLabel.setWrapText(true);
        highScoreLabel.setMaxWidth(180);
        highScoreLabel.setAlignment(Pos.CENTER);

        AnimationTimer scoreUpdater = new AnimationTimer() {
            @Override
            public void handle(long now) {
                highScoreLabel.setText("🏆 MEILLEUR SCORE: " + board.getHighScore());
            }
        };
        scoreUpdater.start();

        controlPanel.getChildren().addAll(
            titleLabel,
            startButton,
            statusLabel,
            instructionsLabel,
            highScoreLabel
        );

        root.setRight(controlPanel);

        Scene scene = new Scene(root, 520, 660);

        scene.setOnKeyPressed(e -> {
            KeyCode key = e.getCode();

            // Si le jeu est en pause, seul P fonctionne
            if (board.isPaused() && key != KeyCode.P) {
                return;
            }

            switch (key) {
                case LEFT:
                    board.moveLeft();
                    break;
                case RIGHT:
                    board.moveRight();
                    break;
                case UP:
                    board.rotateRight();
                    break;
                case Z:
                    board.rotateLeft();
                    break;
                case DOWN:
                    board.oneLineDown();
                    break;
                case SPACE:
                    board.dropDown();
                    break;
                case P:
                    board.pause();
                    break;
                default:
                    break;
            }
            e.consume();
        });

        root.setOnMouseClicked(e -> root.requestFocus());

        primaryStage.setTitle("Tetris - Game Boy");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();

        root.setFocusTraversable(true);
        root.requestFocus();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
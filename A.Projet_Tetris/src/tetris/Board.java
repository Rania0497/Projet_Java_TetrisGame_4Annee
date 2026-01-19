package tetris;

import javafx.animation.AnimationTimer;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

public class Board extends Canvas {
    private static final int BOARD_WIDTH = 10;
    private static final int BOARD_HEIGHT = 22;
    private static final int BLOCK_SIZE = 30;

    private Shape[] board;
    private Piece currentPiece;
    private int currentX;
    private int currentY;
    private boolean isFallingFinished;
    private boolean isStarted;
    private boolean isPaused;
    private int numLinesRemoved;
    private long lastFallTime;
    private static final long FALL_DELAY = 500_000_000;
    private boolean isGameOver;
    
    private Score score;

    public Board() {
        super(BOARD_WIDTH * BLOCK_SIZE, BOARD_HEIGHT * BLOCK_SIZE);
        board = new Shape[BOARD_WIDTH * BOARD_HEIGHT];
        currentPiece = new Piece();
        score = new Score();
        isStarted = false;
        isPaused = false;
        isGameOver = false;
        clearBoard();
        
        AnimationTimer timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (isStarted && !isPaused) {
                    if (now - lastFallTime > FALL_DELAY) {
                        oneLineDown();
                        lastFallTime = now;
                    }
                }
                draw();
            }
        };
        timer.start();
    }

    public void start() {
        isStarted = true;
        isPaused = false;
        isFallingFinished = false;
        numLinesRemoved = 0;
        isGameOver = false;
        clearBoard();
        newPiece();
        lastFallTime = System.nanoTime();
    }

    public void pause() {
        isPaused = !isPaused;
    }

    public boolean isPaused() {
        return isPaused;
    }

    private void clearBoard() {
        for (int i = 0; i < BOARD_HEIGHT * BOARD_WIDTH; i++) {
            board[i] = Shape.NoShape;
        }
    }

    private void pieceDropped() {
        for (int i = 0; i < 4; i++) {
            int x = currentX + currentPiece.x(i);
            int y = currentY - currentPiece.y(i);
            board[(y * BOARD_WIDTH) + x] = currentPiece.getShape();
        }

        removeFullLines();

        if (!isFallingFinished) {
            newPiece();
        }
    }

    private void newPiece() {
        currentPiece.setRandomShape();
        currentX = BOARD_WIDTH / 2;
        currentY = BOARD_HEIGHT - 1 + currentPiece.y(0);

        if (!tryMove(currentPiece, currentX, currentY)) {
            currentPiece.setShape(Shape.NoShape);
            isStarted = false;
            isGameOver = true;
            score.updateHighScore(numLinesRemoved);
        }
    }

    private boolean tryMove(Piece newPiece, int newX, int newY) {
        for (int i = 0; i < 4; i++) {
            int x = newX + newPiece.x(i);
            int y = newY - newPiece.y(i);

            if (x < 0 || x >= BOARD_WIDTH || y < 0 || y >= BOARD_HEIGHT) {
                return false;
            }

            if (shapeAt(x, y) != Shape.NoShape) {
                return false;
            }
        }

        currentPiece = newPiece;
        currentX = newX;
        currentY = newY;
        return true;
    }

    private void removeFullLines() {
        int numFullLines = 0;

        for (int i = BOARD_HEIGHT - 1; i >= 0; i--) {
            boolean lineIsFull = true;

            for (int j = 0; j < BOARD_WIDTH; j++) {
                if (shapeAt(j, i) == Shape.NoShape) {
                    lineIsFull = false;
                    break;
                }
            }

            if (lineIsFull) {
                numFullLines++;
                for (int k = i; k < BOARD_HEIGHT - 1; k++) {
                    for (int j = 0; j < BOARD_WIDTH; j++) {
                        board[(k * BOARD_WIDTH) + j] = shapeAt(j, k + 1);
                    }
                }
            }
        }

        if (numFullLines > 0) {
            numLinesRemoved += numFullLines;
            // Mettre à jour le meilleur score en temps réel
            score.updateHighScore(numLinesRemoved);
        }
    }

    public void oneLineDown() {
        if (!tryMove(currentPiece, currentX, currentY - 1)) {
            pieceDropped();
        }
    }

    public void dropDown() {
        int newY = currentY;
        while (newY > 0) {
            if (!tryMove(currentPiece, currentX, newY - 1)) {
                break;
            }
            newY--;
        }
        pieceDropped();
    }

    public void moveLeft() {
        tryMove(currentPiece, currentX - 1, currentY);
    }

    public void moveRight() {
        tryMove(currentPiece, currentX + 1, currentY);
    }

    public void rotateLeft() {
        tryMove(currentPiece.rotateLeft(), currentX, currentY);
    }

    public void rotateRight() {
        tryMove(currentPiece.rotateRight(), currentX, currentY);
    }

    private Shape shapeAt(int x, int y) {
        return board[(y * BOARD_WIDTH) + x];
    }

    private void draw() {
        GraphicsContext gc = getGraphicsContext2D();
        
        gc.setFill(Color.BLACK);
        gc.fillRect(0, 0, getWidth(), getHeight());

        gc.setStroke(Color.DARKGRAY);
        for (int i = 0; i <= BOARD_HEIGHT; i++) {
            gc.strokeLine(0, i * BLOCK_SIZE, BOARD_WIDTH * BLOCK_SIZE, i * BLOCK_SIZE);
        }
        for (int i = 0; i <= BOARD_WIDTH; i++) {
            gc.strokeLine(i * BLOCK_SIZE, 0, i * BLOCK_SIZE, BOARD_HEIGHT * BLOCK_SIZE);
        }

        for (int i = 0; i < BOARD_HEIGHT; i++) {
            for (int j = 0; j < BOARD_WIDTH; j++) {
                Shape shape = shapeAt(j, BOARD_HEIGHT - i - 1);
                if (shape != Shape.NoShape) {
                    drawSquare(gc, j * BLOCK_SIZE, i * BLOCK_SIZE, shape);
                }
            }
        }

        if (currentPiece.getShape() != Shape.NoShape) {
            for (int i = 0; i < 4; i++) {
                int x = currentX + currentPiece.x(i);
                int y = currentY - currentPiece.y(i);
                drawSquare(gc, x * BLOCK_SIZE, (BOARD_HEIGHT - y - 1) * BLOCK_SIZE, 
                          currentPiece.getShape());
            }
        }

        gc.setFill(Color.WHITE);
        gc.setFont(new Font(16));
        
        if (isPaused) {
            gc.fillText("PAUSE", 10, 20);
        } else if (isGameOver) {
            gc.fillText("GAME OVER", 10, 20);
            gc.fillText("Score: " + numLinesRemoved, 10, 40);
        } else if (isStarted) {
            gc.fillText("Lignes: " + numLinesRemoved, 10, 20);
        }
    }

    private void drawSquare(GraphicsContext gc, double x, double y, Shape shape) {
        Color[] colors = {
            Color.TRANSPARENT, Color.RED, Color.GREEN, Color.BLUE,
            Color.YELLOW, Color.MAGENTA, Color.CYAN, Color.ORANGE
        };
        
        Color color = colors[shape.ordinal()];
        
        gc.setFill(color);
        gc.fillRect(x + 1, y + 1, BLOCK_SIZE - 2, BLOCK_SIZE - 2);
        
        gc.setFill(color.brighter());
        gc.fillRect(x + 1, y + 1, BLOCK_SIZE - 2, 3);
        gc.fillRect(x + 1, y + 1, 3, BLOCK_SIZE - 2);
        
        gc.setFill(color.darker());
        gc.fillRect(x + 1, y + BLOCK_SIZE - 4, BLOCK_SIZE - 2, 3);
        gc.fillRect(x + BLOCK_SIZE - 4, y + 1, 3, BLOCK_SIZE - 2);
    }

    public int getScore() {
        return numLinesRemoved;
    }
    
    public int getHighScore() {
        return score.getHighScore();
    }
    
    public void resetHighScore() {
        score.resetHighScore();
    }
}
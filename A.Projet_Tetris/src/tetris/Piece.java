package tetris;

import java.util.Random;

public class Piece {
    private Shape shape;
    private int[][] coords;

    public Piece() {
        coords = new int[4][2];
        setShape(Shape.NoShape);
    }

    public void setShape(Shape shape) {
        this.shape = shape;
        int[][] shapeCoords = shape.getCoords();
        for (int i = 0; i < 4; i++) {
            coords[i][0] = shapeCoords[i][0];
            coords[i][1] = shapeCoords[i][1];
        }
    }

    public void setRandomShape() {
        Random r = new Random();
        Shape[] values = Shape.values();
        setShape(values[r.nextInt(values.length - 1) + 1]);
    }

    public Shape getShape() {
        return shape;
    }

    public int x(int index) {
        return coords[index][0];
    }

    public int y(int index) {
        return coords[index][1];
    }

    public Piece rotateLeft() {
        if (shape == Shape.SquareShape) {
            return this;
        }

        Piece result = new Piece();
        result.shape = shape;

        for (int i = 0; i < 4; i++) {
            result.coords[i][0] = y(i);
            result.coords[i][1] = -x(i);
        }

        return result;
    }

    public Piece rotateRight() {
        if (shape == Shape.SquareShape) {
            return this;
        }

        Piece result = new Piece();
        result.shape = shape;

        for (int i = 0; i < 4; i++) {
            result.coords[i][0] = -y(i);
            result.coords[i][1] = x(i);
        }

        return result;
    }
}
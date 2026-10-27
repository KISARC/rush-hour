package hu.nye.rushhour.model;

import java.util.Objects;

public final class Position {
    private final int row;
    private final int col;

    public Position() {
        this(0, 0);
    }

    public Position(int row, int col) {
        this.row = row;
        this.col = col;
    }

    public Position(Position pos, Direction dir, int steps) {
        this.row = pos.row + dir.getRowStep() * steps;
        this.col = pos.col + dir.getColStep() * steps;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Position position = (Position) o;
        return row == position.row && col == position.col;
    }

    @Override
    public int hashCode() {
        return Objects.hash(row, col);
    }

    @Override
    public String toString() {
        char colChar = (char) ('a' + col);
        return "" + colChar + (row + 1);
    }
}
package hu.nye.rushhour.model;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class Board {
    private final int rows;
    private final int cols;
    private final Position exitA;
    private final Position exitB;
    private final List<Vehicle> vehicles;
    private final boolean humanOnMove;

    public Board(int rows, int cols, Position exitA, Position exitB,
                 List<Vehicle> vehicles, boolean humanOnMove) {
        this.rows = rows;
        this.cols = cols;
        this.exitA = exitA;
        this.exitB = exitB;
        this.vehicles = List.copyOf(vehicles);
        this.humanOnMove = humanOnMove;
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public Position getExitA() {
        return exitA;
    }

    public Position getExitB() {
        return exitB;
    }

    public List<Vehicle> getVehicles() {
        return Collections.unmodifiableList(vehicles);
    }

    public boolean isHumanOnMove() {
        return humanOnMove;
    }

    public Optional<Vehicle> getVehicleById(char id) {
        char upper = Character.toUpperCase(id);
        return vehicles.stream().filter(v -> v.getId() == upper).findFirst();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Board board = (Board) o;
        return rows == board.rows
                && cols == board.cols
                && humanOnMove == board.humanOnMove
                && Objects.equals(exitA, board.exitA)
                && Objects.equals(exitB, board.exitB)
                && Objects.equals(vehicles, board.vehicles);
    }

    @Override
    public int hashCode() {
        return Objects.hash(rows, cols, exitA, exitB, vehicles, humanOnMove);
    }

    @Override
    public String toString() {
        return "Board{rows=" + rows
                + ", cols=" + cols
                + ", exitA=" + exitA
                + ", exitB=" + exitB
                + ", humanOnMove=" + humanOnMove
                + ", vehicles=" + vehicles + "}";
    }
}
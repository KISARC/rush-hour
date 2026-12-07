package hu.nye.rushhour.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public abstract class Vehicle {
    private final char id;
    private final Position position;
    private final int length;
    private final Orientation orientation;

    protected Vehicle(char id, Position position, int length, Orientation orientation) {
        if (length < 2) {
            throw new IllegalArgumentException("A jarmu hossza legalabb 2 kell legyen (nem lehet 1x1-es): " + length);
        }
        this.id = id;
        this.position = position;
        this.length = length;
        this.orientation = orientation;
    }

    public char getId() {
        return id;
    }

    public Position getPosition() {
        return position;
    }

    public int getLength() {
        return length;
    }

    public Orientation getOrientation() {
        return orientation;
    }

    public abstract boolean isHero();

    public abstract Vehicle moveTo(Position newPosition);

    public List<Position> getOccupiedPositions() {
        List<Position> occupied = new ArrayList<>();
        for (int i = 0; i < length; i++) {
            int r = position.getRow() + (orientation == Orientation.VERTICAL ? i : 0);
            int c = position.getCol() + (orientation == Orientation.HORIZONTAL ? i : 0);
            occupied.add(new Position(r, c));
        }
        return occupied;
    }

    public boolean canMoveIn(Direction dir) {
        if (orientation == Orientation.HORIZONTAL) {
            return dir == Direction.LEFT || dir == Direction.RIGHT;
        } else {
            return dir == Direction.UP || dir == Direction.DOWN;
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Vehicle vehicle = (Vehicle) o;
        return id == vehicle.id
                && length == vehicle.length
                && Objects.equals(position, vehicle.position)
                && orientation == vehicle.orientation;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, position, length, orientation);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{id=" + id
                + ", position=" + position
                + ", length=" + length
                + ", orientation=" + orientation + "}";
    }
}
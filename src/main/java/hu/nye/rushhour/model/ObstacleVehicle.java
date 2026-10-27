package hu.nye.rushhour.model;

public final class ObstacleVehicle extends Vehicle {
    public ObstacleVehicle(char id, Position position, int length, Orientation orientation) {
        super(id, position, length, orientation);
    }

    @Override
    public boolean isHero() {
        return false;
    }

    @Override
    public Vehicle moveTo(Position newPosition) {
        return new ObstacleVehicle(getId(), newPosition, getLength(), getOrientation());
    }
}
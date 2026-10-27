package hu.nye.rushhour.model;

public final class HeroCar extends Vehicle {
    public HeroCar(char id, Position position, int length, Orientation orientation) {
        super(id, position, length, orientation);
    }

    @Override
    public boolean isHero() {
        return true;
    }

    @Override
    public Vehicle moveTo(Position newPosition) {
        return new HeroCar(getId(), newPosition, getLength(), getOrientation());
    }
}
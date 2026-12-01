package domain.vehicle;

import java.util.Objects;

import domain.Orientation;
import domain.Position;
import domain.command.Command;
import domain.surface.Surface;

/**
 * Anything that can turn and move on a surface.
 * The surface decides whether a move is allowed; the vehicle only knows how to turn and move.
 */
public abstract class Vehicle {

    private final String name;
    private final Surface surface;
    private Position position;
    private Orientation orientation;

    protected Vehicle(String name, Surface surface, Position initialPosition, Orientation initialOrientation) {
        this.name = Objects.requireNonNull(name, "A vehicle needs a name.");
        this.surface = Objects.requireNonNull(surface, "A vehicle needs a surface.");
        this.position = Objects.requireNonNull(initialPosition, "A vehicle needs an initial position.");
        this.orientation = Objects.requireNonNull(initialOrientation, "A vehicle needs an initial orientation.");
    }

    public void execute(Command command) {
        Objects.requireNonNull(command, "The command cannot be null.").execute(this);
    }

    public void turnLeft() {
        orientation = orientation.left();
    }

    public void turnRight() {
        orientation = orientation.right();
    }

    /** Moves one cell forward, only if every rule of the surface allows it. */
    public void moveForward() {
        Position target = position.next(orientation);
        surface.checkMove(this, target);
        position = target;
    }

    public String getName() {
        return name;
    }

    public Position getPosition() {
        return position;
    }

    public Orientation getOrientation() {
        return orientation;
    }

    @Override
    public String toString() {
        return name + " at " + position + " facing " + orientation;
    }
}

package domain.command;

import domain.vehicle.Vehicle;

/**
 * An order given to a vehicle (Command pattern): each implementation knows what it does.
 */
public interface Command {

    void execute(Vehicle vehicle);

    /** A short, readable description, e.g. "turn left". */
    String description();
}

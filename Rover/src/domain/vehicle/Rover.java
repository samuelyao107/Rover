package domain.vehicle;

import java.util.List;

import domain.Orientation;
import domain.Position;
import domain.command.Command;
import domain.surface.Surface;

/**
 * A rover: a vehicle that receives its list of commands when it lands.
 */
public class Rover extends Vehicle {

    private final List<Command> commands;

    public Rover(String name, Surface surface, Position initialPosition, Orientation initialOrientation,
                 List<Command> commands) {
        super(name, surface, initialPosition, initialOrientation);
        this.commands = List.copyOf(commands);
    }

    public List<Command> getCommands() {
        return commands;
    }
}
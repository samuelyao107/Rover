package factory;

import java.util.List;
import java.util.Objects;

import domain.command.Command;
import domain.surface.Surface;
import domain.vehicle.Rover;
import exception.UnknownCommandException;
import parser.RoverData;

public class RoverFactory {

    private final CommandFactory commandFactory;

    public RoverFactory(CommandFactory commandFactory) {
        this.commandFactory = Objects.requireNonNull(commandFactory);
    }

    public Rover create(String name, RoverData data, Surface surface) {
        List<Command> commands;
        try {
            commands = commandFactory.createAll(data.instructions());
        } catch (UnknownCommandException e) {
            throw new UnknownCommandException(e.getLetter(), name);
        }
        Rover rover = new Rover(name, surface, data.initialPosition(), data.initialOrientation(), commands);
        surface.place(rover);
        return rover;
    }
}

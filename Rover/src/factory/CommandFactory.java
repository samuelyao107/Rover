package factory;

import java.util.ArrayList;
import java.util.List;

import domain.command.Command;
import domain.command.MoveForwardCommand;
import domain.command.TurnLeftCommand;
import domain.command.TurnRightCommand;
import exception.UnknownCommandException;


public class CommandFactory {

    public Command create(char letter) {
        return switch (letter) {
            case 'L' -> new TurnLeftCommand();
            case 'R' -> new TurnRightCommand();
            case 'M' -> new MoveForwardCommand();
            default -> throw new UnknownCommandException(letter);
        };
    }

    public List<Command> createAll(String instructions) {
        List<Command> commands = new ArrayList<>();
        for (char letter : instructions.toCharArray()) {
            commands.add(create(letter));
        }
        return commands;
    }
}

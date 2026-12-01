package factory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import domain.command.Command;
import domain.command.MoveForwardCommand;
import domain.command.TurnLeftCommand;
import domain.command.TurnRightCommand;
import exception.UnknownCommandException;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
@DisplayName("CommandFactory")
class CommandFactoryTest {

    private final CommandFactory factory = new CommandFactory();

    @Test
    @DisplayName("L, R and M become the matching commands")
    void createsKnownCommands() {
        assertTrue(factory.create('L') instanceof TurnLeftCommand);
        assertTrue(factory.create('R') instanceof TurnRightCommand);
        assertTrue(factory.create('M') instanceof MoveForwardCommand);
    }

    @Test
    @DisplayName("an unknown letter is refused, and the exception keeps the letter")
    void refusesUnknownLetter() {
        UnknownCommandException e = assertThrows(UnknownCommandException.class, () -> factory.create('X'));
        assertEquals('X', e.getLetter());
        assertEquals("Unknown command 'X' (expected: L, R, M).", e.getMessage());
    }

    @Test
    @DisplayName("lowercase letters and spaces are refused")
    void refusesLowercaseAndSpace() {
        assertThrows(UnknownCommandException.class, () -> factory.create('l'));
        assertThrows(UnknownCommandException.class, () -> factory.create(' '));
    }

    @Test
    @DisplayName("createAll keeps the order of the letters")
    void createAllKeepsOrder() {
        List<Command> commands = factory.createAll("MRL");
        assertEquals(3, commands.size());
        assertTrue(commands.get(0) instanceof MoveForwardCommand);
        assertTrue(commands.get(1) instanceof TurnRightCommand);
        assertTrue(commands.get(2) instanceof TurnLeftCommand);
    }

    @Test
    @DisplayName("createAll stops at the first unknown letter")
    void createAllRefusesUnknownLetter() {
        UnknownCommandException e = assertThrows(UnknownCommandException.class, () -> factory.createAll("LMZM"));
        assertEquals('Z', e.getLetter());
    }
}

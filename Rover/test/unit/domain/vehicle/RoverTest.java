package domain.vehicle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import domain.Orientation;
import domain.Position;
import domain.command.Command;
import domain.command.MoveForwardCommand;
import domain.command.TurnLeftCommand;
import domain.command.TurnRightCommand;
import domain.surface.Surface;
import exception.OutOfSurfaceException;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * The rover is tested alone: its surface is a test double (no plateau, no factory).
 */
@Tag("unit")
@DisplayName("Rover")
class RoverTest {

    /** A surface with no limit and no rule. */
    private final Surface openSurface = new Surface() {
        @Override
        public boolean contains(Position position) {
            return true;
        }
    };

    private Rover rover(int x, int y, Orientation orientation, Command... commands) {
        return new Rover("Rover 1", openSurface, new Position(x, y), orientation, List.of(commands));
    }

    @Test
    @DisplayName("is created with its name, position, orientation and commands")
    void isCreatedWithItsState() {
        Command move = new MoveForwardCommand();
        Rover rover = rover(1, 2, Orientation.S, move);
        assertEquals("Rover 1", rover.getName());
        assertEquals(new Position(1, 2), rover.getPosition());
        assertEquals(Orientation.S, rover.getOrientation());
        assertEquals(List.of(move), rover.getCommands());
    }

    @Test
    @DisplayName("refuses a missing name, surface, position or orientation")
    void refusesMissingParts() {
        Position origin = new Position(0, 0);
        assertThrows(NullPointerException.class, () -> new Rover(null, openSurface, origin, Orientation.N, List.of()));
        assertThrows(NullPointerException.class, () -> new Rover("R", null, origin, Orientation.N, List.of()));
        assertThrows(NullPointerException.class, () -> new Rover("R", openSurface, null, Orientation.N, List.of()));
        assertThrows(NullPointerException.class, () -> new Rover("R", openSurface, origin, null, List.of()));
    }

    @Test
    @DisplayName("keeps its own copy of the commands, which cannot be modified")
    void commandsAreCopied() {
        List<Command> commands = new ArrayList<>(List.of(new TurnLeftCommand()));
        Rover rover = new Rover("Rover 1", openSurface, new Position(0, 0), Orientation.N, commands);
        commands.add(new TurnRightCommand());
        assertEquals(1, rover.getCommands().size());
        assertThrows(UnsupportedOperationException.class, () -> rover.getCommands().add(new TurnRightCommand()));
    }

    @Test
    @DisplayName("turns left without moving")
    void turnLeftKeepsPosition() {
        Rover rover = rover(3, 4, Orientation.N);
        rover.turnLeft();
        assertEquals(new Position(3, 4), rover.getPosition());
        assertEquals(Orientation.W, rover.getOrientation());
    }

    @Test
    @DisplayName("turns right without moving")
    void turnRightKeepsPosition() {
        Rover rover = rover(3, 4, Orientation.N);
        rover.turnRight();
        assertEquals(new Position(3, 4), rover.getPosition());
        assertEquals(Orientation.E, rover.getOrientation());
    }

    @ParameterizedTest(name = "from (2,2) facing {0}, moves to ({1},{2})")
    @CsvSource({ "N, 2, 3", "E, 3, 2", "S, 2, 1", "W, 1, 2" })
    void movesForward(Orientation orientation, int expectedX, int expectedY) {
        Rover rover = rover(2, 2, orientation);
        rover.moveForward();
        assertEquals(new Position(expectedX, expectedY), rover.getPosition());
        assertEquals(orientation, rover.getOrientation());
    }

    @Test
    @DisplayName("asks the surface rules about the target cell before moving")
    void asksSurfaceRulesBeforeMoving() {
        List<Position> checkedCells = new ArrayList<>();
        openSurface.addRule((surface, vehicle, target) -> checkedCells.add(target));
        Rover rover = rover(2, 2, Orientation.E);

        rover.moveForward();

        assertEquals(List.of(new Position(3, 2)), checkedCells);
    }

    @Test
    @DisplayName("does not ask the surface anything to turn")
    void turningDoesNotAskSurface() {
        List<Position> checkedCells = new ArrayList<>();
        openSurface.addRule((surface, vehicle, target) -> checkedCells.add(target));
        Rover rover = rover(2, 2, Orientation.E);

        rover.turnLeft();
        rover.turnRight();

        assertTrue(checkedCells.isEmpty());
    }

    @Test
    @DisplayName("stays in place when a rule forbids the move")
    void staysInPlaceWhenMoveIsRefused() {
        openSurface.addRule((surface, vehicle, target) -> {
            throw new OutOfSurfaceException(vehicle.getName(), target.x(), target.y());
        });
        Rover rover = rover(0, 0, Orientation.N);

        assertThrows(OutOfSurfaceException.class, rover::moveForward);

        assertEquals(new Position(0, 0), rover.getPosition());
        assertEquals(Orientation.N, rover.getOrientation());
    }

    @Test
    @DisplayName("execute() lets the command act on the rover")
    void executeDelegatesToCommand() {
        Rover rover = rover(0, 0, Orientation.N);
        rover.execute(new MoveForwardCommand());
        rover.execute(new TurnRightCommand());
        rover.execute(new MoveForwardCommand());
        assertEquals(new Position(1, 1), rover.getPosition());
        assertEquals(Orientation.E, rover.getOrientation());
    }

    @Test
    @DisplayName("execute() refuses a null command")
    void executeRefusesNull() {
        assertThrows(NullPointerException.class, () -> rover(0, 0, Orientation.N).execute(null));
    }

    @Test
    @DisplayName("describes itself in plain words")
    void readableDescription() {
        assertEquals("Rover 1 at (4,0) facing W", rover(4, 0, Orientation.W).toString());
    }
}

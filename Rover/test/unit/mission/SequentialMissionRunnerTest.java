package mission;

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
import domain.movement.BoundaryVerifier;
import domain.surface.Plateau;
import domain.vehicle.Rover;
import domain.vehicle.Vehicle;
import exception.MissionException;
import exception.OutOfSurfaceException;
import report.MissionReporter;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * The runner is tested with a mission built by hand and a fake reporter: no file, no factory.
 */
@Tag("unit")
@DisplayName("SequentialMissionRunner")
class SequentialMissionRunnerTest {

    /** Fake reporter: it only records what it receives. */
    private static class RecordingReporter implements MissionReporter {
        final List<String> information = new ArrayList<>();
        final List<String> finalPositions = new ArrayList<>();

        @Override
        public void addInformation(String line) {
            information.add(line);
        }

        @Override
        public void addFinalPosition(Vehicle vehicle) {
            finalPositions.add(vehicle.toString());
        }

        @Override
        public void addError(MissionException error) {
        }

        @Override
        public boolean hasErrors() {
            return false;
        }

        @Override
        public void report() {
        }
    }

    private final Plateau plateau = new Plateau(5, 5);
    private final RecordingReporter reporter = new RecordingReporter();

    SequentialMissionRunnerTest() {
        plateau.addRule(new BoundaryVerifier());
    }

    private Rover rover(String name, int x, int y, Orientation orientation, Command... commands) {
        return new Rover(name, plateau, new Position(x, y), orientation, List.of(commands));
    }

    @Test
    @DisplayName("executes the commands of a rover in order")
    void executesCommandsInOrder() {
        Rover rover = rover("Rover 1", 0, 0, Orientation.N,
                new MoveForwardCommand(), new TurnRightCommand(), new MoveForwardCommand(), new MoveForwardCommand());
        new SequentialMissionRunner(new Mission(List.of(rover)), reporter).run();
        assertEquals("Rover 1 at (2,1) facing E", rover.toString());
    }

    @Test
    @DisplayName("moves every rover, one after the other")
    void movesEveryRover() {
        Rover first = rover("Rover 1", 0, 0, Orientation.N, new MoveForwardCommand());
        Rover second = rover("Rover 2", 5, 5, Orientation.S, new MoveForwardCommand(), new MoveForwardCommand());
        new SequentialMissionRunner(new Mission(List.of(first, second)), reporter).run();
        assertEquals(new Position(0, 1), first.getPosition());
        assertEquals(new Position(5, 3), second.getPosition());
    }

    @Test
    @DisplayName("logs the result of every command")
    void logsEveryCommand() {
        Rover rover = rover("Rover 1", 1, 2, Orientation.N, new TurnLeftCommand(), new MoveForwardCommand());
        new SequentialMissionRunner(new Mission(List.of(rover)), reporter).run();
        assertEquals(List.of("Rover 1: turn left -> (1,2) W", "Rover 1: move forward -> (0,2) W"), reporter.information);
    }

    @Test
    @DisplayName("reports the final positions once every rover has finished")
    void reportsFinalPositions() {
        Rover first = rover("Rover 1", 0, 0, Orientation.N, new MoveForwardCommand());
        Rover second = rover("Rover 2", 3, 3, Orientation.E, new TurnLeftCommand());
        new SequentialMissionRunner(new Mission(List.of(first, second)), reporter).run();
        assertEquals(List.of("Rover 1 at (0,1) facing N", "Rover 2 at (3,3) facing N"), reporter.finalPositions);
    }

    @Test
    @DisplayName("stops at the first error: nothing else is executed and no final position is reported")
    void stopsAtFirstError() {
        Rover first = rover("Rover 1", 0, 0, Orientation.S,
                new TurnRightCommand(), new MoveForwardCommand(), new TurnLeftCommand());
        Rover second = rover("Rover 2", 2, 2, Orientation.N, new MoveForwardCommand());
        MissionRunner runner = new SequentialMissionRunner(new Mission(List.of(first, second)), reporter);

        assertThrows(OutOfSurfaceException.class, runner::run);

        assertEquals("Rover 1 at (0,0) facing W", first.toString());
        assertEquals("Rover 2 at (2,2) facing N", second.toString());
        assertTrue(reporter.finalPositions.isEmpty());
    }

    @Test
    @DisplayName("a mission without rovers does nothing")
    void emptyMission() {
        new SequentialMissionRunner(new Mission(List.of()), reporter).run();
        assertTrue(reporter.information.isEmpty());
        assertTrue(reporter.finalPositions.isEmpty());
    }
}

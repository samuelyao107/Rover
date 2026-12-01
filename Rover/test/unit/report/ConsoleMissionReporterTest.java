package report;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import domain.Orientation;
import domain.Position;
import domain.surface.Plateau;
import domain.vehicle.Rover;
import exception.OutOfSurfaceException;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
@DisplayName("ConsoleMissionReporter")
class ConsoleMissionReporterTest {

    private final ByteArrayOutputStream out = new ByteArrayOutputStream();
    private final ByteArrayOutputStream err = new ByteArrayOutputStream();
    private final ConsoleMissionReporter reporter = new ConsoleMissionReporter(
            new PrintStream(out, true, StandardCharsets.UTF_8), new PrintStream(err, true, StandardCharsets.UTF_8));

    private final Plateau plateau = new Plateau(5, 5);

    private List<String> lines(ByteArrayOutputStream stream) {
        return stream.toString(StandardCharsets.UTF_8).lines().toList();
    }

    @Test
    @DisplayName("on success, prints one line 'X Y O' per rover and nothing on the error output")
    void reportsFinalPositions() {
        reporter.addFinalPosition(new Rover("Rover 1", plateau, new Position(1, 3), Orientation.N, List.of()));
        reporter.addFinalPosition(new Rover("Rover 2", plateau, new Position(5, 1), Orientation.E, List.of()));
        reporter.report();
        assertEquals(List.of("1 3 N", "5 1 E"), lines(out));
        assertEquals(List.of(), lines(err));
        assertFalse(reporter.hasErrors());
    }

    @Test
    @DisplayName("on failure, prints the error and no position at all")
    void reportsErrorsOnly() {
        reporter.addFinalPosition(new Rover("Rover 1", plateau, new Position(1, 3), Orientation.N, List.of()));
        reporter.addError(new OutOfSurfaceException("Rover 2", 6, 5));
        reporter.report();
        assertEquals(List.of(), lines(out));
        assertEquals(List.of("Mission failed: Rover 2 cannot go to (6,5): it is outside the plateau."), lines(err));
        assertTrue(reporter.hasErrors());
    }

    @Test
    @DisplayName("keeps the log of every command, without printing it")
    void keepsInformationLog() {
        reporter.addInformation("Rover 1: turn left -> (1,2) W");
        reporter.addInformation("Rover 1: move forward -> (0,2) W");
        reporter.report();
        assertEquals(List.of("Rover 1: turn left -> (1,2) W", "Rover 1: move forward -> (0,2) W"),
                reporter.getInformation());
        assertEquals(List.of(), lines(out));
    }

    @Test
    @DisplayName("the log cannot be modified from outside")
    void informationLogIsProtected() {
        reporter.addInformation("something");
        assertThrows(UnsupportedOperationException.class, () -> reporter.getInformation().clear());
    }
}

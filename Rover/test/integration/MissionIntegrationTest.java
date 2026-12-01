
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import exception.MissionException;
import factory.MissionRunnerFactory;
import report.ConsoleMissionReporter;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Integration: real files, the real factories, the real domain and the real reporter, working together.
 * Same steps as Main, without System.exit.
 */
@Tag("integration")
@DisplayName("Integration: file -> factories -> mission -> report")
class MissionIntegrationTest {

    private static final char BOM = (char) 0xFEFF;

    @TempDir
    Path tempDir;

    private record Result(List<String> out, List<String> err, List<String> log) { }

    private Result run(String fileName, String content) throws IOException {
        Path file = tempDir.resolve(fileName);
        Files.writeString(file, content, StandardCharsets.UTF_8);
        return run(file);
    }

    private Result run(Path file) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteArrayOutputStream err = new ByteArrayOutputStream();
        ConsoleMissionReporter reporter = new ConsoleMissionReporter(
                new PrintStream(out, true, StandardCharsets.UTF_8), new PrintStream(err, true, StandardCharsets.UTF_8));
        try {
            MissionRunnerFactory.withDefaults().create(file, reporter).run();
        } catch (MissionException e) {
            reporter.addError(e);
        }
        reporter.report();
        return new Result(out.toString(StandardCharsets.UTF_8).lines().toList(),
                err.toString(StandardCharsets.UTF_8).lines().toList(), reporter.getInformation());
    }

    // ===================== Successful missions =====================

    @Test
    @DisplayName("official example of the kata")
    void officialExample() throws IOException {
        Result result = run("input.txt", "5 5\n1 2 N\nLMLMLMLMM\n3 3 E\nMMRMMRMRRM\n");
        assertEquals(List.of("1 3 N", "5 1 E"), result.out());
        assertEquals(List.of(), result.err());
    }

    @Test
    @DisplayName("four rovers that never meet")
    void fourRovers() throws IOException {
        Result result = run("input.txt",
                "5 5\n1 2 N\nLMLMLMLMM\n3 3 E\nMMRMMRMRRM\n0 0 N\nMMRMMLM\n4 4 S\nMMMRM\n");
        assertEquals(List.of("1 3 N", "5 1 E", "2 3 N", "3 1 W"), result.out());
    }

    @Test
    @DisplayName("a rover can follow the whole border of the plateau")
    void followsTheBorder() throws IOException {
        Result result = run("input.txt", "5 5\n0 0 N\nMMMMMRMMMMMRMMMMMRMMMMMR\n");
        assertEquals(List.of("0 0 N"), result.out());
    }

    @Test
    @DisplayName("a rectangular plateau keeps width and height apart")
    void rectangularPlateau() throws IOException {
        assertEquals(List.of("7 2 N"), run("input.txt", "7 2\n0 0 E\nMMMMMMMLMM\n").out());
    }

    @Test
    @DisplayName("reads a Windows file with a byte order mark")
    void windowsFileWithBom() throws IOException {
        Result result = run("input.txt", BOM + "5 5\r\n1 2 N\r\nLMLMLMLMM\r\n\r\n");
        assertEquals(List.of("1 3 N"), result.out());
    }

    @Test
    @DisplayName("a rover may go through a cell that another rover has left")
    void cellsCanBeReusedOnceFree() throws IOException {
        Result result = run("input.txt", "5 5\n1 2 N\nMM\n1 1 N\nMM\n");
        assertEquals(List.of("1 4 N", "1 3 N"), result.out());
    }

    @Test
    @DisplayName("every executed command is logged")
    void logsEveryCommand() throws IOException {
        Result result = run("input.txt", "5 5\n1 2 N\nLMLMLMLMM\n3 3 E\nMMRMMRMRRM\n");
        assertEquals(19, result.log().size());
        assertEquals("Rover 1: turn left -> (1,2) W", result.log().get(0));
        assertEquals("Rover 2: move forward -> (5,1) E", result.log().get(18));
    }

    // ===================== Collisions =====================

    @Test
    @DisplayName("two rovers cannot land on the same cell")
    void collisionWhenLanding() throws IOException {
        Result result = run("input.txt", "5 5\n1 2 N\nM\n1 2 E\nM\n");
        assertEquals(List.of(), result.out());
        assertEquals(List.of("Mission failed: Rover 2 cannot go to (1,2): Rover 1 is already there."), result.err());
    }

    @Test
    @DisplayName("a rover is blocked by a rover that has landed but not moved yet")
    void blockedByAWaitingRover() throws IOException {
        Result result = run("input.txt", "5 5\n1 2 N\nM\n1 3 E\nM\n");
        assertEquals(List.of("Mission failed: Rover 1 cannot go to (1,3): Rover 2 is already there."), result.err());
    }

    @Test
    @DisplayName("a rover is blocked by a rover that has finished its moves")
    void blockedByAFinishedRover() throws IOException {
        Result result = run("input.txt", "5 5\n1 2 N\nM\n1 4 S\nM\n");
        assertEquals(List.of("Mission failed: Rover 2 cannot go to (1,3): Rover 1 is already there."), result.err());
    }

    // ===================== Other failures =====================

    @Test
    @DisplayName("a rover that would leave the plateau stops the mission, with no partial result")
    void roverLeavesPlateau() throws IOException {
        Result result = run("input.txt", "5 5\n1 2 N\nM\n0 0 S\nM\n");
        assertEquals(List.of(), result.out());
        assertEquals(List.of("Mission failed: Rover 2 cannot go to (0,-1): it is outside the plateau."), result.err());
    }

    @Test
    @DisplayName("an unknown command names the rover")
    void unknownCommand() throws IOException {
        Result result = run("input.txt", "5 5\n1 2 N\nM\n3 3 E\nMXM\n");
        assertEquals(List.of("Mission failed: Rover 2: unknown command 'X' (expected: L, R, M)."), result.err());
    }

    @Test
    @DisplayName("a plateau with negative dimensions is refused")
    void negativePlateau() throws IOException {
        Result result = run("input.txt", "-1 5\n");
        assertEquals(List.of("Mission failed: The plateau dimensions cannot be negative: -1 5."), result.err());
    }

    @Test
    @DisplayName("a missing file is reported clearly")
    void missingFile() {
        Path missing = tempDir.resolve("absent.txt");
        Result result = run(missing);
        assertEquals(List.of("Mission failed: The file '" + missing + "' was not found."), result.err());
    }

    @Test
    @DisplayName("an unsupported file format is refused before reading")
    void unsupportedFormat() throws IOException {
        Result result = run("input.json", "{}");
        assertEquals(List.of("Mission failed: Unsupported file format: '.json' (expected: .txt)."), result.err());
        assertTrue(result.out().isEmpty());
    }
}

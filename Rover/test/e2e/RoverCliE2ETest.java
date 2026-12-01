
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * End-to-end tests: the real program, launched exactly like the reviewer will,
 *     java -jar rover.jar input.txt
 * in a separate process. We check the standard output, the error output and the exit code.
 *
 * rover.jar must be built first (./run-tests.sh does it). Its path can be changed with -Drover.jar=...
 */
@Tag("e2e")
@DisplayName("E2E: java -jar rover.jar input.txt")
class RoverCliE2ETest {

    private static final Path JAR = Path.of(System.getProperty("rover.jar", "rover.jar")).toAbsolutePath();
    private static final long TIMEOUT_SECONDS = 20;

    @TempDir
    Path workDir;

    private record Result(int exitCode, List<String> stdout, List<String> stderr) { }

    private void writeInput(String content) throws IOException {
        Files.writeString(workDir.resolve("input.txt"), content, StandardCharsets.UTF_8);
    }

    private Result runRover(String... args) throws IOException, InterruptedException {
        if (!Files.exists(JAR)) {
            fail("rover.jar not found (" + JAR + "). Build it first with ./run-tests.sh");
        }
        String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        List<String> command = new ArrayList<>(List.of(java, "-jar", JAR.toString()));
        command.addAll(List.of(args));

        Path out = workDir.resolve("stdout.txt");
        Path err = workDir.resolve("stderr.txt");
        ProcessBuilder builder = new ProcessBuilder(command)
                .directory(workDir.toFile())
                .redirectOutput(out.toFile())
                .redirectError(err.toFile());
        // Isolates the test from the Java settings of the machine (the JVM would print extra messages).
        builder.environment().remove("JAVA_TOOL_OPTIONS");
        builder.environment().remove("_JAVA_OPTIONS");
        builder.environment().remove("JDK_JAVA_OPTIONS");

        Process process = builder.start();
        if (!process.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
            process.destroyForcibly();
            fail("The program did not finish within " + TIMEOUT_SECONDS + " seconds.");
        }
        return new Result(process.exitValue(),
                Files.readString(out).lines().toList(),
                Files.readString(err).lines().toList());
    }

    // ===================== Successful runs =====================

    @Test
    @DisplayName("official example: prints the final positions and exits with 0")
    void officialExample() throws Exception {
        writeInput("5 5\n1 2 N\nLMLMLMLMM\n3 3 E\nMMRMMRMRRM\n");
        Result result = runRover("input.txt");
        assertEquals(0, result.exitCode());
        assertEquals(List.of("1 3 N", "5 1 E"), result.stdout());
        assertEquals(List.of(), result.stderr());
    }

    @Test
    @DisplayName("four rovers")
    void fourRovers() throws Exception {
        writeInput("5 5\n1 2 N\nLMLMLMLMM\n3 3 E\nMMRMMRMRRM\n0 0 N\nMMRMMLM\n4 4 S\nMMMRM\n");
        Result result = runRover("input.txt");
        assertEquals(0, result.exitCode());
        assertEquals(List.of("1 3 N", "5 1 E", "2 3 N", "3 1 W"), result.stdout());
    }

    @Test
    @DisplayName("Windows file with blank lines at the end")
    void windowsFile() throws Exception {
        writeInput("5 5\r\n1 2 N\r\nLMLMLMLMM\r\n\r\n");
        Result result = runRover("input.txt");
        assertEquals(0, result.exitCode());
        assertEquals(List.of("1 3 N"), result.stdout());
    }

    @Test
    @DisplayName("accepts an absolute path")
    void absolutePath() throws Exception {
        writeInput("5 5\n1 2 N\nM\n");
        Result result = runRover(workDir.resolve("input.txt").toString());
        assertEquals(0, result.exitCode());
        assertEquals(List.of("1 3 N"), result.stdout());
    }

    @Test
    @DisplayName("plateau without rovers: nothing to print")
    void plateauWithoutRovers() throws Exception {
        writeInput("5 5\n");
        Result result = runRover("input.txt");
        assertEquals(0, result.exitCode());
        assertEquals(List.of(), result.stdout());
        assertEquals(List.of(), result.stderr());
    }

    // ===================== Wrong usage =====================

    @Test
    @DisplayName("no argument: prints the usage and exits with 1")
    void noArgument() throws Exception {
        Result result = runRover();
        assertEquals(1, result.exitCode());
        assertEquals(List.of(), result.stdout());
        assertEquals(List.of("Usage: java -jar rover.jar <input.txt>"), result.stderr());
    }

    @Test
    @DisplayName("two arguments: prints the usage and exits with 1")
    void tooManyArguments() throws Exception {
        writeInput("5 5\n");
        Result result = runRover("input.txt", "other.txt");
        assertEquals(1, result.exitCode());
        assertEquals(List.of("Usage: java -jar rover.jar <input.txt>"), result.stderr());
    }

    @Test
    @DisplayName("missing file: clear message and exit code 1")
    void missingFile() throws Exception {
        Result result = runRover("absent.txt");
        assertEquals(1, result.exitCode());
        assertEquals(List.of(), result.stdout());
        assertEquals(List.of("Mission failed: The file 'absent.txt' was not found."), result.stderr());
    }

    @Test
    @DisplayName("a folder instead of a file: read error and exit code 1")
    void folderInsteadOfFile() throws Exception {
        Files.createDirectory(workDir.resolve("folder"));
        Result result = runRover("folder");
        assertEquals(1, result.exitCode());
        assertEquals(List.of(), result.stdout());
        assertTrue(result.stderr().get(0).startsWith("Mission failed: The file 'folder' cannot be read:"),
                result.stderr().toString());
    }

    @Test
    @DisplayName("unsupported file format: refused with exit code 1")
    void unsupportedFormat() throws Exception {
        Files.writeString(workDir.resolve("input.json"), "{}");
        Result result = runRover("input.json");
        assertEquals(1, result.exitCode());
        assertEquals(List.of("Mission failed: Unsupported file format: '.json' (expected: .txt)."), result.stderr());
    }

    // ===================== Invalid missions =====================

    @Test
    @DisplayName("empty file: message and exit code 1")
    void emptyFile() throws Exception {
        writeInput("");
        Result result = runRover("input.txt");
        assertEquals(1, result.exitCode());
        assertEquals(List.of("Mission failed: The file is empty."), result.stderr());
    }

    @Test
    @DisplayName("unknown orientation: message with the line number and exit code 1")
    void unknownOrientation() throws Exception {
        writeInput("5 5\n1 2 X\nM\n");
        Result result = runRover("input.txt");
        assertEquals(1, result.exitCode());
        assertEquals(List.of(), result.stdout());
        assertEquals(List.of("Mission failed: Line 2: unknown orientation 'X' (expected: N, E, S, W)."), result.stderr());
    }

    @Test
    @DisplayName("rover leaving the plateau: no position printed, exit code 1")
    void roverLeavesPlateau() throws Exception {
        writeInput("5 5\n1 2 N\nM\n0 0 S\nM\n");
        Result result = runRover("input.txt");
        assertEquals(1, result.exitCode());
        assertEquals(List.of(), result.stdout());
        assertEquals(List.of("Mission failed: Rover 2 cannot go to (0,-1): it is outside the plateau."), result.stderr());
    }

    @Test
    @DisplayName("collision between two rovers: no position printed, exit code 1")
    void collision() throws Exception {
        writeInput("5 5\n1 2 N\nM\n1 4 S\nM\n");
        Result result = runRover("input.txt");
        assertEquals(1, result.exitCode());
        assertEquals(List.of(), result.stdout());
        assertEquals(List.of("Mission failed: Rover 2 cannot go to (1,3): Rover 1 is already there."), result.stderr());
    }
}

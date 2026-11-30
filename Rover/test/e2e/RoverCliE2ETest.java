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
 * Tests de bout en bout : on lance le vrai programme, exactement comme le correcteur,
 *     java -jar rover.jar input.txt
 * dans un processus séparé, puis on vérifie la sortie standard, la sortie d'erreur et le code de retour.
 *
 * Prérequis : rover.jar doit avoir été construit (./run-tests.sh le fait automatiquement).
 * Son chemin peut être changé avec -Drover.jar=chemin/vers/rover.jar.
 */
@Tag("e2e")
@DisplayName("E2E : java -jar rover.jar input.txt")
class RoverCliE2ETest {

    private static final Path JAR = Path.of(System.getProperty("rover.jar", "rover.jar")).toAbsolutePath();
    private static final long TIMEOUT_SECONDS = 20;

    @TempDir
    Path workDir;

    /** Résultat d'une exécution du programme. */
    private record Result(int exitCode, List<String> stdout, List<String> stderr) { }

    private void writeInput(String content) throws IOException {
        Files.writeString(workDir.resolve("input.txt"), content, StandardCharsets.UTF_8);
    }

    private Result runRover(String... args) throws IOException, InterruptedException {
        if (!Files.exists(JAR)) {
            fail("rover.jar introuvable (" + JAR + "). Construis-le d'abord avec ./run-tests.sh");
        }
        String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        List<String> command = new ArrayList<>(List.of(java, "-jar", JAR.toString()));
        command.addAll(List.of(args));

        Path out = workDir.resolve("stdout.txt");
        Path err = workDir.resolve("stderr.txt");
        ProcessBuilder builder = new ProcessBuilder(command)
                .directory(workDir.toFile())            // on se place dans le dossier, comme l'utilisateur
                .redirectOutput(out.toFile())
                .redirectError(err.toFile());
        // Isole le test des réglages Java de la machine (sinon la JVM peut écrire des messages parasites).
        builder.environment().remove("JAVA_TOOL_OPTIONS");
        builder.environment().remove("_JAVA_OPTIONS");
        builder.environment().remove("JDK_JAVA_OPTIONS");

        Process process = builder.start();
        if (!process.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
            process.destroyForcibly();
            fail("Le programme ne s'est pas terminé en " + TIMEOUT_SECONDS + " secondes.");
        }
        return new Result(process.exitValue(),
                Files.readString(out).lines().toList(),
                Files.readString(err).lines().toList());
    }

    // ===================== Cas nominaux =====================

    @Test
    @DisplayName("exemple officiel : affiche les positions finales et renvoie 0")
    void officialExample() throws Exception {
        writeInput("5 5\n1 2 N\nLMLMLMLMM\n3 3 E\nMMRMMRMRRM\n");
        Result result = runRover("input.txt");
        assertEquals(0, result.exitCode());
        assertEquals(List.of("1 3 N", "5 1 E"), result.stdout());
        assertEquals(List.of(), result.stderr());
    }

    @Test
    @DisplayName("quatre rovers")
    void fourRovers() throws Exception {
        writeInput("5 5\n1 2 N\nLMLMLMLMM\n3 3 E\nMMRMMRMRRM\n0 0 N\nMMRMMLM\n4 4 S\nRMMLMMM\n");
        Result result = runRover("input.txt");
        assertEquals(0, result.exitCode());
        assertEquals(List.of("1 3 N", "5 1 E", "2 3 N", "2 1 S"), result.stdout());
    }

    @Test
    @DisplayName("fichier Windows (\\r\\n) avec lignes vides en fin")
    void windowsFileWithTrailingBlankLines() throws Exception {
        writeInput("5 5\r\n1 2 N\r\nLMLMLMLMM\r\n\r\n");
        Result result = runRover("input.txt");
        assertEquals(0, result.exitCode());
        assertEquals(List.of("1 3 N"), result.stdout());
    }

    @Test
    @DisplayName("accepte un chemin absolu")
    void acceptsAbsolutePath() throws Exception {
        writeInput("5 5\n1 2 N\nM\n");
        Result result = runRover(workDir.resolve("input.txt").toString());
        assertEquals(0, result.exitCode());
        assertEquals(List.of("1 3 N"), result.stdout());
    }

    @Test
    @DisplayName("plateau sans rover : rien à afficher")
    void plateauWithoutRover() throws Exception {
        writeInput("5 5\n");
        Result result = runRover("input.txt");
        assertEquals(0, result.exitCode());
        assertEquals(List.of(), result.stdout());
        assertEquals(List.of(), result.stderr());
    }

    // ===================== Mauvaise utilisation =====================

    @Test
    @DisplayName("sans argument : affiche l'usage et renvoie 1")
    void noArgument() throws Exception {
        Result result = runRover();
        assertEquals(1, result.exitCode());
        assertEquals(List.of(), result.stdout());
        assertEquals(List.of("Usage: java -jar rover.jar <input.txt>"), result.stderr());
    }

    @Test
    @DisplayName("deux arguments : affiche l'usage et renvoie 1")
    void tooManyArguments() throws Exception {
        writeInput("5 5\n");
        Result result = runRover("input.txt", "other.txt");
        assertEquals(1, result.exitCode());
        assertEquals(List.of("Usage: java -jar rover.jar <input.txt>"), result.stderr());
    }

    @Test
    @DisplayName("fichier absent : message clair et code 1")
    void missingFile() throws Exception {
        Result result = runRover("absent.txt");
        assertEquals(1, result.exitCode());
        assertEquals(List.of(), result.stdout());
        assertEquals(List.of("Error: the file 'absent.txt' was not found."), result.stderr());
    }

    @Test
    @DisplayName("un dossier au lieu d'un fichier : erreur de lecture et code 1")
    void directoryInsteadOfFile() throws Exception {
        Files.createDirectory(workDir.resolve("folder"));
        Result result = runRover("folder");
        assertEquals(1, result.exitCode());
        assertEquals(List.of(), result.stdout());
        assertTrue(result.stderr().get(0).startsWith("Error while reading the file:"), result.stderr().toString());
    }

    // ===================== Fichiers invalides =====================

    @Test
    @DisplayName("fichier vide : message et code 1")
    void emptyFile() throws Exception {
        writeInput("");
        Result result = runRover("input.txt");
        assertEquals(1, result.exitCode());
        assertEquals(List.of("Invalid file 'input.txt' -> The file is empty."), result.stderr());
    }

    @Test
    @DisplayName("orientation inconnue : message avec le numéro de ligne et code 1")
    void unknownOrientation() throws Exception {
        writeInput("5 5\n1 2 X\nM\n");
        Result result = runRover("input.txt");
        assertEquals(1, result.exitCode());
        assertEquals(List.of(), result.stdout());
        assertEquals(List.of("Invalid file 'input.txt' -> Line 2: unknown orientation 'X' (expected: N, E, S, W)."),
                result.stderr());
    }

    @Test
    @DisplayName("rover qui sort du plateau : aucune position affichée, code 1")
    void roverLeavesPlateau() throws Exception {
        // Le premier rover est valide, mais le second sort : on n'affiche rien plutôt qu'un résultat partiel.
        writeInput("5 5\n1 2 N\nM\n0 0 S\nM\n");
        Result result = runRover("input.txt");
        assertEquals(1, result.exitCode());
        assertEquals(List.of(), result.stdout());
        assertEquals(List.of("Invalid file 'input.txt' -> Line 5: the rover would leave the plateau "
                + "(move to (0,-1) is outside the terrain)."), result.stderr());
    }
}
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;


@Tag("integration")
@DisplayName("Intégration : lecture depuis un vrai fichier")
class FileInputIntegrationTest {

    @TempDir
    Path tempDir;

    private Path writeFile(String content) throws IOException {
        Path file = tempDir.resolve("input.txt");
        Files.writeString(file, content, StandardCharsets.UTF_8);
        return file;
    }

    /** Même enchaînement que dans App.main, sans l'affichage. */
    private List<String> runFile(Path file) throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(file)) {
            Mission mission = new InputParser().parse(reader);
            new MissionRunner().run(mission);
            return mission.plateau().getRovers().stream().map(Rover::toString).toList();
        }
    }

    @Test
    @DisplayName("lit et exécute un fichier valide")
    void readsAndRunsValidFile() throws IOException {
        Path file = writeFile("5 5\n1 2 N\nLMLMLMLMM\n3 3 E\nMMRMMRMRRM\n");
        assertEquals(List.of("1 3 N", "5 1 E"), runFile(file));
    }

    @Test
    @DisplayName("lit un fichier enregistré sous Windows (\\r\\n)")
    void readsWindowsFile() throws IOException {
        Path file = writeFile("5 5\r\n1 2 N\r\nLMLMLMLMM\r\n3 3 E\r\nMMRMMRMRRM\r\n");
        assertEquals(List.of("1 3 N", "5 1 E"), runFile(file));
    }

    @Test
    @DisplayName("lit un fichier UTF-8 avec BOM")
    void readsFileWithBom() throws IOException {
        Path file = writeFile("﻿5 5\n1 2 N\nLMLMLMLMM\n");
        assertEquals(List.of("1 3 N"), runFile(file));
    }

    @Test
    @DisplayName("lit un fichier sans retour à la ligne final")
    void readsFileWithoutFinalNewline() throws IOException {
        Path file = writeFile("5 5\n1 2 N\nLMLMLMLMM");
        assertEquals(List.of("1 3 N"), runFile(file));
    }

    @Test
    @DisplayName("lit un fichier avec des lignes vides en fin")
    void readsFileWithTrailingBlankLines() throws IOException {
        Path file = writeFile("5 5\n1 2 N\nLMLMLMLMM\n\n\n");
        assertEquals(List.of("1 3 N"), runFile(file));
    }

    @Test
    @DisplayName("signale un fichier invalide avec le numéro de ligne")
    void reportsInvalidFile() throws IOException {
        Path file = writeFile("5 5\n1 2 N\nLMZ\n");
        InvalidInputException e = assertThrows(InvalidInputException.class, () -> runFile(file));
        assertEquals("Line 3: invalid instruction 'Z' (expected: L, R, M).", e.getMessage());
    }

    @Test
    @DisplayName("un fichier absent lève NoSuchFileException (gérée par App)")
    void missingFileThrowsNoSuchFileException() {
        assertThrows(NoSuchFileException.class, () -> runFile(tempDir.resolve("absent.txt")));
    }
}
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.StringReader;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * InputParser est testé avec un StringReader : aucun fichier sur le disque.
 * Ces tests vérifient uniquement la lecture et la validation, jamais l'exécution.
 */
@Tag("unit")
@DisplayName("InputParser")
class InputParserTest {

    private final InputParser parser = new InputParser();

    private Mission parse(String text) throws IOException {
        return parser.parse(new StringReader(text));
    }

    private void assertError(String input, String expectedMessage) {
        InvalidInputException e = assertThrows(InvalidInputException.class, () -> parse(input));
        assertEquals(expectedMessage, e.getMessage());
    }

    // ===================== Entrées valides =====================

    @Test
    @DisplayName("lit les dimensions du plateau")
    void readsPlateauDimensions() throws IOException {
        Plateau plateau = parse("5 3\n").plateau();
        assertTrue(plateau.contains(5, 3));
        assertFalse(plateau.contains(6, 3));
        assertFalse(plateau.contains(5, 4));
    }

    @Test
    @DisplayName("lit la position, l'orientation et les commandes d'un rover")
    void readsOneRover() throws IOException {
        Mission mission = parse("5 5\n1 2 N\nLMR\n");
        Mission.RoverProgram program = mission.programs().get(0);
        assertEquals("1 2 N", program.rover().toString());
        assertEquals(List.of(Command.L, Command.M, Command.R), program.commands());
    }

    @Test
    @DisplayName("lit plusieurs rovers dans l'ordre, avec le numéro de leur ligne d'instructions")
    void readsSeveralRoversInOrder() throws IOException {
        Mission mission = parse("5 5\n1 2 N\nM\n3 3 E\nRM\n");
        assertEquals(2, mission.programs().size());
        assertEquals("1 2 N", mission.programs().get(0).rover().toString());
        assertEquals(3, mission.programs().get(0).lineNumber());
        assertEquals("3 3 E", mission.programs().get(1).rover().toString());
        assertEquals(5, mission.programs().get(1).lineNumber());
    }

    @Test
    @DisplayName("enregistre chaque rover sur le plateau")
    void registersRoversOnPlateau() throws IOException {
        Mission mission = parse("5 5\n1 2 N\nM\n3 3 E\nM\n");
        assertEquals(2, mission.plateau().getRovers().size());
    }

    @Test
    @DisplayName("n'exécute aucune commande (la position reste celle du fichier)")
    void doesNotExecuteCommands() throws IOException {
        Mission mission = parse("5 5\n1 2 N\nMMM\n");
        assertEquals("1 2 N", mission.programs().get(0).rover().toString());
    }

    @Test
    @DisplayName("accepte un plateau sans rover")
    void acceptsPlateauWithoutRovers() throws IOException {
        assertTrue(parse("5 5\n").programs().isEmpty());
    }

    @Test
    @DisplayName("tolère les espaces en trop")
    void toleratesExtraSpaces() throws IOException {
        Mission mission = parse("  5   5  \n 1  2   N \n  LM  \n");
        assertEquals("1 2 N", mission.programs().get(0).rover().toString());
        assertEquals(List.of(Command.L, Command.M), mission.programs().get(0).commands());
    }

    @Test
    @DisplayName("ignore les lignes vides en fin de fichier")
    void ignoresTrailingBlankLines() throws IOException {
        assertEquals(1, parse("5 5\n1 2 N\nM\n\n   \n\n").programs().size());
    }

    @Test
    @DisplayName("accepte les fins de ligne Windows (\\r\\n)")
    void acceptsWindowsLineEndings() throws IOException {
        Mission mission = parse("5 5\r\n1 2 N\r\nLM\r\n");
        assertEquals("1 2 N", mission.programs().get(0).rover().toString());
        assertEquals(List.of(Command.L, Command.M), mission.programs().get(0).commands());
    }

    @Test
    @DisplayName("ignore le BOM UTF-8 ajouté par certains éditeurs")
    void ignoresUtf8Bom() throws IOException {
        assertTrue(parse("﻿5 5\n1 2 N\nM\n").plateau().contains(5, 5));
    }

    // ===================== Ligne 1 : plateau =====================

    @Test
    @DisplayName("refuse un fichier vide")
    void rejectsEmptyFile() {
        assertError("", "The file is empty.");
    }

    @Test
    @DisplayName("refuse un fichier qui ne contient que des lignes vides")
    void rejectsBlankFile() {
        assertError("\n  \n\n", "The file is empty.");
    }

    @Test
    @DisplayName("refuse un plateau avec un seul nombre")
    void rejectsPlateauWithOneNumber() {
        assertError("5\n", "Line 1: 2 numbers expected (e.g. '5 5'), found: '5'.");
    }

    @Test
    @DisplayName("refuse un plateau avec trois nombres")
    void rejectsPlateauWithThreeNumbers() {
        assertError("5 5 5\n", "Line 1: 2 numbers expected (e.g. '5 5'), found: '5 5 5'.");
    }

    @Test
    @DisplayName("refuse des dimensions non entières")
    void rejectsNonIntegerDimensions() {
        assertError("5 a\n", "Line 1: dimensions should be integers.");
        assertError("5.5 5\n", "Line 1: dimensions should be integers.");
    }

    @Test
    @DisplayName("refuse des dimensions négatives")
    void rejectsNegativeDimensions() {
        assertError("-1 5\n", "Line 1: dimensions should not be negative.");
    }

    // ===================== Ligne de position =====================

    @Test
    @DisplayName("refuse une position avec le mauvais nombre d'éléments")
    void rejectsWrongPositionFormat() {
        assertError("5 5\n1 2\nM\n", "Line 2: invalid position format (expected: 'X Y O').");
        assertError("5 5\n1 2 N E\nM\n", "Line 2: invalid position format (expected: 'X Y O').");
    }

    @Test
    @DisplayName("refuse des coordonnées non entières")
    void rejectsNonIntegerCoordinates() {
        assertError("5 5\n1 b N\nM\n", "Line 2: coordinates should be integers.");
    }

    @Test
    @DisplayName("refuse une position initiale hors du plateau")
    void rejectsPositionOutsidePlateau() {
        assertError("5 5\n6 1 N\nM\n", "Line 2: initial position (6,1) is outside the plateau.");
        assertError("5 5\n-1 0 N\nM\n", "Line 2: initial position (-1,0) is outside the plateau.");
    }

    @Test
    @DisplayName("refuse une orientation inconnue ou en minuscule")
    void rejectsUnknownOrientation() {
        assertError("5 5\n1 2 X\nM\n", "Line 2: unknown orientation 'X' (expected: N, E, S, W).");
        assertError("5 5\n1 2 n\nM\n", "Line 2: unknown orientation 'n' (expected: N, E, S, W).");
    }

    @Test
    @DisplayName("refuse une ligne vide à la place d'une position")
    void rejectsBlankPositionLine() {
        assertError("5 5\n1 2 N\nM\n\n3 3 E\nM\n", "Line 4: unexpected empty line (rover position expected).");
    }

    // ===================== Ligne d'instructions =====================

    @Test
    @DisplayName("refuse un rover sans instructions en fin de fichier")
    void rejectsMissingInstructionsAtEndOfFile() {
        assertError("5 5\n1 2 N\n", "Line 3: missing instructions for this rover.");
    }

    @Test
    @DisplayName("refuse une ligne d'instructions vide")
    void rejectsBlankInstructionsLine() {
        assertError("5 5\n1 2 N\n\n3 3 E\nM\n", "Line 3: missing instructions for this rover.");
    }

    @Test
    @DisplayName("refuse une lettre inconnue")
    void rejectsUnknownInstruction() {
        assertError("5 5\n1 2 N\nLXM\n", "Line 3: invalid instruction 'X' (expected: L, R, M).");
    }

    @Test
    @DisplayName("refuse les instructions en minuscule")
    void rejectsLowercaseInstruction() {
        assertError("5 5\n1 2 N\nlm\n", "Line 3: invalid instruction 'l' (expected: L, R, M).");
    }

    @Test
    @DisplayName("refuse un espace au milieu des instructions")
    void rejectsSpaceInsideInstructions() {
        assertError("5 5\n1 2 N\nL M\n", "Line 3: invalid instruction ' ' (expected: L, R, M).");
    }

    // ===================== Détails techniques =====================

    @Test
    @DisplayName("conserve l'exception d'origine comme cause")
    void keepsOriginalCause() {
        InvalidInputException e = assertThrows(InvalidInputException.class, () -> parse("5 a\n"));
        assertTrue(e.getCause() instanceof NumberFormatException);
    }
}
package parser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.StringReader;
import java.util.List;

import domain.Orientation;
import domain.Position;
import exception.InvalidInputException;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * The parser only reads and checks the format. It creates no plateau, no rover, no command.
 */
@Tag("unit")
@DisplayName("TextInstructionParser")
class TextInstructionParserTest {

    private static final char BOM = (char) 0xFEFF;

    private final TextInstructionParser parser = new TextInstructionParser();

    private MissionData parse(String text) {
        return parser.parse(new StringReader(text));
    }

    private void assertError(String input, String expectedMessage) {
        InvalidInputException e = assertThrows(InvalidInputException.class, () -> parse(input));
        assertEquals(expectedMessage, e.getMessage());
    }

    // ===================== Valid inputs =====================

    @Test
    @DisplayName("reads the plateau size, in the right order")
    void readsPlateauSize() {
        MissionData data = parse("7 3\n");
        assertEquals(7, data.maxX());
        assertEquals(3, data.maxY());
    }

    @Test
    @DisplayName("reads the position, orientation and instructions of a rover")
    void readsOneRover() {
        RoverData rover = parse("5 5\n1 2 N\nLMR\n").rovers().get(0);
        assertEquals(new RoverData(new Position(1, 2), Orientation.N, "LMR"), rover);
    }

    @Test
    @DisplayName("reads several rovers, in the order of the file")
    void readsSeveralRoversInOrder() {
        List<RoverData> rovers = parse("5 5\n1 2 N\nM\n3 3 E\nRM\n").rovers();
        assertEquals(2, rovers.size());
        assertEquals(new Position(1, 2), rovers.get(0).initialPosition());
        assertEquals(new Position(3, 3), rovers.get(1).initialPosition());
        assertEquals("RM", rovers.get(1).instructions());
    }

    @Test
    @DisplayName("accepts a plateau without any rover")
    void acceptsPlateauWithoutRovers() {
        assertTrue(parse("5 5\n").rovers().isEmpty());
    }

    @Test
    @DisplayName("tolerates extra spaces")
    void toleratesExtraSpaces() {
        RoverData rover = parse("  5   5  \n 1  2   N \n  LM  \n").rovers().get(0);
        assertEquals(new RoverData(new Position(1, 2), Orientation.N, "LM"), rover);
    }

    @Test
    @DisplayName("ignores blank lines at the end of the file")
    void ignoresTrailingBlankLines() {
        assertEquals(1, parse("5 5\n1 2 N\nM\n\n   \n\n").rovers().size());
    }

    @Test
    @DisplayName("accepts Windows line endings")
    void acceptsWindowsLineEndings() {
        assertEquals("LM", parse("5 5\r\n1 2 N\r\nLM\r\n").rovers().get(0).instructions());
    }

    @Test
    @DisplayName("ignores the UTF-8 byte order mark added by some editors")
    void ignoresBom() {
        assertEquals(5, parse(BOM + "5 5\n1 2 N\nM\n").maxX());
    }

    @Test
    @DisplayName("does not apply business rules: negative size, position outside, unknown letters are only data")
    void doesNotApplyBusinessRules() {
        MissionData data = parse("-1 5\n9 9 N\nXYZ\n");
        assertEquals(-1, data.maxX());
        assertEquals(new Position(9, 9), data.rovers().get(0).initialPosition());
        assertEquals("XYZ", data.rovers().get(0).instructions());
    }

    @Test
    @DisplayName("the returned list of rovers cannot be modified")
    void roversListIsProtected() {
        MissionData data = parse("5 5\n1 2 N\nM\n");
        assertThrows(UnsupportedOperationException.class, () -> data.rovers().clear());
    }

    // ===================== Line 1: plateau =====================

    @Test
    @DisplayName("refuses an empty file")
    void refusesEmptyFile() {
        assertError("", "The file is empty.");
        assertError("\n  \n\n", "The file is empty.");
    }

    @Test
    @DisplayName("refuses a plateau line without exactly 2 numbers")
    void refusesWrongPlateauLine() {
        assertError("5\n", "Line 1: 2 numbers expected (e.g. '5 5'), found: '5'.");
        assertError("5 5 5\n", "Line 1: 2 numbers expected (e.g. '5 5'), found: '5 5 5'.");
    }

    @Test
    @DisplayName("refuses non-integer dimensions")
    void refusesNonIntegerDimensions() {
        assertError("5 a\n", "Line 1: dimensions should be integers.");
        assertError("5.5 5\n", "Line 1: dimensions should be integers.");
    }

    // ===================== Rover position line =====================

    @Test
    @DisplayName("refuses a position without exactly 3 parts")
    void refusesWrongPositionFormat() {
        assertError("5 5\n1 2\nM\n", "Line 2: invalid position format (expected: 'X Y O').");
        assertError("5 5\n1 2 N E\nM\n", "Line 2: invalid position format (expected: 'X Y O').");
    }

    @Test
    @DisplayName("refuses non-integer coordinates")
    void refusesNonIntegerCoordinates() {
        assertError("5 5\n1 b N\nM\n", "Line 2: coordinates should be integers.");
    }

    @Test
    @DisplayName("refuses an unknown or lowercase orientation")
    void refusesUnknownOrientation() {
        assertError("5 5\n1 2 X\nM\n", "Line 2: unknown orientation 'X' (expected: N, E, S, W).");
        assertError("5 5\n1 2 n\nM\n", "Line 2: unknown orientation 'n' (expected: N, E, S, W).");
    }

    @Test
    @DisplayName("refuses an empty line where a position is expected")
    void refusesBlankPositionLine() {
        assertError("5 5\n1 2 N\nM\n\n3 3 E\nM\n", "Line 4: unexpected empty line (rover position expected).");
    }

    // ===================== Instructions line =====================

    @Test
    @DisplayName("refuses a rover without instructions at the end of the file")
    void refusesMissingInstructions() {
        assertError("5 5\n1 2 N\n", "Line 3: missing instructions for this rover.");
    }

    @Test
    @DisplayName("refuses an empty instructions line")
    void refusesBlankInstructions() {
        assertError("5 5\n1 2 N\n\n3 3 E\nM\n", "Line 3: missing instructions for this rover.");
    }

    // ===================== Technical details =====================

    @Test
    @DisplayName("keeps the original exception as the cause")
    void keepsCause() {
        InvalidInputException e = assertThrows(InvalidInputException.class, () -> parse("5 a\n"));
        assertTrue(e.getCause() instanceof NumberFormatException);
    }
}

package factory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;

import exception.InvalidInputException;
import parser.TextInstructionParser;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
@DisplayName("ParserFactory")
class ParserFactoryTest {

    private final ParserFactory factory = new ParserFactory();

    @Test
    @DisplayName("a .txt file is read by the text parser")
    void txtUsesTextParser() {
        assertTrue(factory.create(Path.of("input.txt")) instanceof TextInstructionParser);
        assertTrue(factory.create(Path.of("data/INPUT.TXT")) instanceof TextInstructionParser);
    }

    @Test
    @DisplayName("a file without extension is read by the text parser")
    void noExtensionUsesTextParser() {
        assertTrue(factory.create(Path.of("input")) instanceof TextInstructionParser);
    }

    @Test
    @DisplayName("an unsupported format is refused with a clear message")
    void refusesUnsupportedFormat() {
        InvalidInputException e = assertThrows(InvalidInputException.class, () -> factory.create(Path.of("input.json")));
        assertEquals("Unsupported file format: '.json' (expected: .txt).", e.getMessage());
    }
}

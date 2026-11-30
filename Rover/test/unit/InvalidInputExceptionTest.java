import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
@DisplayName("InvalidInputException")
class InvalidInputExceptionTest {

    @Test
    @DisplayName("préfixe le message avec le numéro de ligne")
    void prefixesMessageWithLineNumber() {
        assertEquals("Line 3: bad thing.", new InvalidInputException(3, "bad thing.").getMessage());
    }

    @Test
    @DisplayName("garde le message tel quel sans numéro de ligne")
    void keepsMessageWithoutLineNumber() {
        InvalidInputException e = new InvalidInputException("The file is empty.");
        assertEquals("The file is empty.", e.getMessage());
        assertNull(e.getCause());
    }

    @Test
    @DisplayName("conserve la cause")
    void keepsCause() {
        RuntimeException cause = new RuntimeException("origin");
        assertSame(cause, new InvalidInputException(2, "bad thing.", cause).getCause());
    }

    @Test
    @DisplayName("est une exception non vérifiée (unchecked)")
    void isUnchecked() {
        assertTrue(RuntimeException.class.isAssignableFrom(InvalidInputException.class));
    }
}
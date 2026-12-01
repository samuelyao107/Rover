package exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
@DisplayName("Business exceptions")
class ExceptionsTest {

    @Test
    @DisplayName("every business exception is a MissionException, and therefore unchecked")
    void allAreMissionExceptions() {
        assertTrue(MissionException.class.isAssignableFrom(InvalidInputException.class));
        assertTrue(MissionException.class.isAssignableFrom(InvalidSurfaceException.class));
        assertTrue(MissionException.class.isAssignableFrom(UnknownCommandException.class));
        assertTrue(MissionException.class.isAssignableFrom(OutOfSurfaceException.class));
        assertTrue(MissionException.class.isAssignableFrom(CollisionException.class));
        assertTrue(RuntimeException.class.isAssignableFrom(MissionException.class));
    }

    @Test
    @DisplayName("InvalidInputException adds the line number and keeps the cause")
    void invalidInput() {
        RuntimeException cause = new RuntimeException("origin");
        assertEquals("Line 3: bad thing.", new InvalidInputException(3, "bad thing.").getMessage());
        assertSame(cause, new InvalidInputException(3, "bad thing.", cause).getCause());
        assertEquals("The file is empty.", new InvalidInputException("The file is empty.").getMessage());
    }

    @Test
    @DisplayName("OutOfSurfaceException names the vehicle and the cell")
    void outOfSurface() {
        assertEquals("Rover 1 cannot go to (1,6): it is outside the plateau.",
                new OutOfSurfaceException("Rover 1", 1, 6).getMessage());
    }

    @Test
    @DisplayName("CollisionException names both vehicles and the cell")
    void collision() {
        assertEquals("Rover 2 cannot go to (1,3): Rover 1 is already there.",
                new CollisionException("Rover 2", "Rover 1", 1, 3).getMessage());
    }

    @Test
    @DisplayName("UnknownCommandException keeps the letter, with or without the vehicle name")
    void unknownCommand() {
        assertEquals("Unknown command 'X' (expected: L, R, M).", new UnknownCommandException('X').getMessage());
        assertEquals("Rover 2: unknown command 'X' (expected: L, R, M).",
                new UnknownCommandException('X', "Rover 2").getMessage());
        assertEquals('X', new UnknownCommandException('X', "Rover 2").getLetter());
    }

    @Test
    @DisplayName("InvalidSurfaceException shows the refused dimensions")
    void invalidSurface() {
        assertEquals("The plateau dimensions cannot be negative: -1 5.", new InvalidSurfaceException(-1, 5).getMessage());
    }
}

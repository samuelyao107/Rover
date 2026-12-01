package domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@Tag("unit")
@DisplayName("Orientation")
class OrientationTest {

    @ParameterizedTest(name = "{0} turns left to {1}")
    @CsvSource({ "N, W", "W, S", "S, E", "E, N" })
    void turnsLeft(Orientation start, Orientation expected) {
        assertEquals(expected, start.left());
    }

    @ParameterizedTest(name = "{0} turns right to {1}")
    @CsvSource({ "N, E", "E, S", "S, W", "W, N" })
    void turnsRight(Orientation start, Orientation expected) {
        assertEquals(expected, start.right());
    }

    @Test
    @DisplayName("left then right comes back to the start, and the other way round")
    void leftAndRightCancelEachOther() {
        for (Orientation orientation : Orientation.values()) {
            assertEquals(orientation, orientation.left().right());
            assertEquals(orientation, orientation.right().left());
        }
    }

    @Test
    @DisplayName("four turns in the same direction come back to the start")
    void fourTurnsComeBackToStart() {
        for (Orientation orientation : Orientation.values()) {
            assertEquals(orientation, orientation.left().left().left().left());
            assertEquals(orientation, orientation.right().right().right().right());
        }
    }
}

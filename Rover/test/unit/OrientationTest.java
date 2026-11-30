import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@Tag("unit")
@DisplayName("Orientation")
class OrientationTest {

    @ParameterizedTest(name = "{0} tourne à gauche vers {1}")
    @CsvSource({ "N, W", "W, S", "S, E", "E, N" })
    void turnsLeft(Orientation start, Orientation expected) {
        assertEquals(expected, start.left());
    }

    @ParameterizedTest(name = "{0} tourne à droite vers {1}")
    @CsvSource({ "N, E", "E, S", "S, W", "W, N" })
    void turnsRight(Orientation start, Orientation expected) {
        assertEquals(expected, start.right());
    }

    @ParameterizedTest(name = "{0} avance de ({1}, {2})")
    @CsvSource({ "N, 0, 1", "E, 1, 0", "S, 0, -1", "W, -1, 0" })
    void hasMovementVector(Orientation orientation, int dx, int dy) {
        assertEquals(dx, orientation.dx());
        assertEquals(dy, orientation.dy());
    }

    @Test
    @DisplayName("gauche puis droite ramène à l'orientation de départ")
    void leftThenRightIsIdentity() {
        for (Orientation orientation : Orientation.values()) {
            assertEquals(orientation, orientation.left().right());
            assertEquals(orientation, orientation.right().left());
        }
    }

    @Test
    @DisplayName("quatre rotations dans le même sens ramènent au départ")
    void fourTurnsIsIdentity() {
        for (Orientation orientation : Orientation.values()) {
            assertEquals(orientation, orientation.left().left().left().left());
            assertEquals(orientation, orientation.right().right().right().right());
        }
    }
}
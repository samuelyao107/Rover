package domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@Tag("unit")
@DisplayName("Position")
class PositionTest {

    @ParameterizedTest(name = "from (2,2) facing {0}, the next cell is ({1},{2})")
    @CsvSource({ "N, 2, 3", "E, 3, 2", "S, 2, 1", "W, 1, 2" })
    void nextCellFollowsOrientation(Orientation orientation, int expectedX, int expectedY) {
        assertEquals(new Position(expectedX, expectedY), new Position(2, 2).next(orientation));
    }

    @Test
    @DisplayName("next() returns a new position and leaves the original unchanged")
    void nextDoesNotChangeOriginal() {
        Position start = new Position(2, 2);
        start.next(Orientation.N);
        assertEquals(new Position(2, 2), start);
    }

    @Test
    @DisplayName("two positions with the same coordinates are equal")
    void equalityByValue() {
        assertEquals(new Position(1, 3), new Position(1, 3));
        assertNotEquals(new Position(1, 3), new Position(3, 1));
    }

    @Test
    @DisplayName("is displayed as (x,y)")
    void displayFormat() {
        assertEquals("(1,3)", new Position(1, 3).toString());
    }
}

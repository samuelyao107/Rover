package domain.surface;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import domain.Position;
import exception.InvalidSurfaceException;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@Tag("unit")
@DisplayName("Plateau")
class PlateauTest {

    private final Plateau plateau = new Plateau(5, 5);

    @ParameterizedTest(name = "({0},{1}) is on the plateau")
    @CsvSource({ "0, 0", "5, 5", "0, 5", "5, 0", "2, 3" })
    void containsCellsInsideAndOnEdges(int x, int y) {
        assertTrue(plateau.contains(new Position(x, y)));
    }

    @ParameterizedTest(name = "({0},{1}) is outside the plateau")
    @CsvSource({ "-1, 0", "0, -1", "6, 0", "0, 6", "6, 6", "-1, -1" })
    void doesNotContainCellsOutside(int x, int y) {
        assertFalse(plateau.contains(new Position(x, y)));
    }

    @Test
    @DisplayName("a 0x0 plateau has exactly one cell: the origin")
    void zeroSizedPlateau() {
        Plateau tiny = new Plateau(0, 0);
        assertTrue(tiny.contains(new Position(0, 0)));
        assertFalse(tiny.contains(new Position(1, 0)));
        assertFalse(tiny.contains(new Position(0, 1)));
    }

    @Test
    @DisplayName("width and height are not swapped")
    void dimensionsAreNotSwapped() {
        Plateau wide = new Plateau(7, 2);
        assertEquals(7, wide.getMaxX());
        assertEquals(2, wide.getMaxY());
        assertTrue(wide.contains(new Position(7, 0)));
        assertFalse(wide.contains(new Position(0, 7)));
    }

    @ParameterizedTest(name = "dimensions ({0},{1}) are refused")
    @CsvSource({ "-1, 5", "5, -1", "-1, -1" })
    void refusesNegativeDimensions(int maxX, int maxY) {
        assertThrows(InvalidSurfaceException.class, () -> new Plateau(maxX, maxY));
    }

    @Test
    @DisplayName("explains why negative dimensions are refused")
    void negativeDimensionsMessage() {
        InvalidSurfaceException e = assertThrows(InvalidSurfaceException.class, () -> new Plateau(-1, 5));
        assertEquals("The plateau dimensions cannot be negative: -1 5.", e.getMessage());
    }
}

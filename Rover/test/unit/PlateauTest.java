import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@Tag("unit")
@DisplayName("Plateau")
class PlateauTest {

    private final Plateau plateau = new Plateau(5, 5);

    @ParameterizedTest(name = "({0},{1}) est sur le plateau")
    @CsvSource({ "0, 0", "5, 5", "0, 5", "5, 0", "2, 3" })
    void containsCellsInsideAndOnEdges(int x, int y) {
        assertTrue(plateau.contains(x, y));
    }

    @ParameterizedTest(name = "({0},{1}) est hors du plateau")
    @CsvSource({ "-1, 0", "0, -1", "6, 0", "0, 6", "6, 6", "-1, -1" })
    void doesNotContainCellsOutside(int x, int y) {
        assertFalse(plateau.contains(x, y));
    }

    @Test
    @DisplayName("un plateau 0x0 ne contient que l'origine")
    void zeroSizedPlateauContainsOnlyOrigin() {
        Plateau tiny = new Plateau(0, 0);
        assertTrue(tiny.contains(0, 0));
        assertFalse(tiny.contains(1, 0));
        assertFalse(tiny.contains(0, 1));
    }

    @ParameterizedTest(name = "dimensions ({0},{1}) refusées")
    @CsvSource({ "-1, 5", "5, -1", "-1, -1" })
    void rejectsNegativeDimensions(int maxX, int maxY) {
        assertThrows(IllegalArgumentException.class, () -> new Plateau(maxX, maxY));
    }

    @Test
    @DisplayName("refuse d'ajouter un rover null")
    void rejectsNullRover() {
        assertThrows(NullPointerException.class, () -> plateau.add(null));
    }

    @Test
    @DisplayName("garde les rovers dans l'ordre d'ajout")
    void keepsRoversInInsertionOrder() {
        Rover first = new Rover(0, 0, Orientation.N, plateau);
        Rover second = new Rover(1, 1, Orientation.E, plateau);
        plateau.add(first);
        plateau.add(second);
        assertEquals(List.of(first, second), plateau.getRovers());
    }

    @Test
    @DisplayName("la liste renvoyée ne peut pas être modifiée de l'extérieur")
    void returnedListIsUnmodifiable() {
        plateau.add(new Rover(0, 0, Orientation.N, plateau));
        List<Rover> rovers = plateau.getRovers();
        assertThrows(UnsupportedOperationException.class, () -> rovers.add(new Rover(1, 1, Orientation.N, plateau)));
        assertThrows(UnsupportedOperationException.class, rovers::clear);
    }

    @Test
    @DisplayName("la liste renvoyée est une copie : elle ne change pas après un nouvel ajout")
    void returnedListIsASnapshot() {
        plateau.add(new Rover(0, 0, Orientation.N, plateau));
        List<Rover> snapshot = plateau.getRovers();
        plateau.add(new Rover(1, 1, Orientation.N, plateau));
        assertEquals(1, snapshot.size());
        assertEquals(2, plateau.getRovers().size());
    }
}
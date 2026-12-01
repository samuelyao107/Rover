package domain.movement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import domain.Orientation;
import domain.Position;
import domain.surface.Plateau;
import domain.vehicle.Rover;
import exception.OutOfSurfaceException;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@Tag("unit")
@DisplayName("BoundaryVerifier")
class BoundaryVerifierTest {

    private final Plateau plateau = new Plateau(5, 5);
    private final Rover rover = new Rover("Rover 1", plateau, new Position(0, 0), Orientation.N, List.of());
    private final BoundaryVerifier verifier = new BoundaryVerifier();

    @ParameterizedTest(name = "({0},{1}) is allowed")
    @CsvSource({ "0, 0", "5, 5", "3, 2" })
    void allowsCellsOnThePlateau(int x, int y) {
        verifier.verify(plateau, rover, new Position(x, y));
    }

    @ParameterizedTest(name = "({0},{1}) is refused")
    @CsvSource({ "-1, 0", "6, 0", "0, 6", "0, -1" })
    void refusesCellsOutside(int x, int y) {
        assertThrows(OutOfSurfaceException.class, () -> verifier.verify(plateau, rover, new Position(x, y)));
    }

    @Test
    @DisplayName("says which vehicle and which cell")
    void explainsRefusal() {
        OutOfSurfaceException e = assertThrows(OutOfSurfaceException.class,
                () -> verifier.verify(plateau, rover, new Position(1, 6)));
        assertEquals("Rover 1 cannot go to (1,6): it is outside the plateau.", e.getMessage());
    }
}

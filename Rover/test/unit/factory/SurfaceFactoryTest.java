package factory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import domain.movement.BoundaryVerifier;
import domain.movement.CollisionVerifier;
import domain.movement.MovementVerifier;
import domain.surface.Plateau;
import domain.surface.Surface;
import exception.InvalidSurfaceException;
import parser.MissionData;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
@DisplayName("SurfaceFactory")
class SurfaceFactoryTest {

    private final SurfaceFactory factory = new SurfaceFactory();

    @Test
    @DisplayName("creates a plateau of the requested size")
    void createsPlateau() {
        Surface surface = factory.create(new MissionData(7, 2, List.of()));
        assertTrue(surface instanceof Plateau);
        assertEquals(7, ((Plateau) surface).getMaxX());
        assertEquals(2, ((Plateau) surface).getMaxY());
    }

    @Test
    @DisplayName("attaches the boundary rule, then the collision rule")
    void attachesRulesInOrder() {
        List<MovementVerifier> rules = factory.create(new MissionData(5, 5, List.of())).getRules();
        assertEquals(2, rules.size());
        assertTrue(rules.get(0) instanceof BoundaryVerifier);
        assertTrue(rules.get(1) instanceof CollisionVerifier);
    }

    @Test
    @DisplayName("refuses negative dimensions")
    void refusesNegativeDimensions() {
        assertThrows(InvalidSurfaceException.class, () -> factory.create(new MissionData(-1, 5, List.of())));
    }
}

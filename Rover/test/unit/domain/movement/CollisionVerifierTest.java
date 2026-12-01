package domain.movement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import domain.Orientation;
import domain.Position;
import domain.surface.Plateau;
import domain.vehicle.Rover;
import exception.CollisionException;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
@DisplayName("CollisionVerifier")
class CollisionVerifierTest {

    private final Plateau plateau = new Plateau(5, 5);
    private final Rover first = new Rover("Rover 1", plateau, new Position(1, 1), Orientation.N, List.of());
    private final Rover second = new Rover("Rover 2", plateau, new Position(1, 0), Orientation.N, List.of());
    private final CollisionVerifier verifier = new CollisionVerifier();

    @Test
    @DisplayName("allows a free cell")
    void allowsFreeCell() {
        plateau.place(first);
        verifier.verify(plateau, second, new Position(2, 0));
    }

    @Test
    @DisplayName("refuses a cell occupied by another vehicle, and says which one")
    void refusesOccupiedCell() {
        plateau.place(first);
        CollisionException e = assertThrows(CollisionException.class,
                () -> verifier.verify(plateau, second, new Position(1, 1)));
        assertEquals("Rover 2 cannot go to (1,1): Rover 1 is already there.", e.getMessage());
    }

    @Test
    @DisplayName("a vehicle never collides with itself")
    void ignoresTheMovingVehicle() {
        plateau.place(first);
        verifier.verify(plateau, first, new Position(1, 1));
    }
}

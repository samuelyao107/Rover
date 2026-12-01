package mission;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;

import domain.Orientation;
import domain.Position;
import domain.surface.Plateau;
import domain.vehicle.Rover;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
@DisplayName("Mission")
class MissionTest {

    private final Rover rover = new Rover("Rover 1", new Plateau(5, 5), new Position(0, 0), Orientation.N, List.of());

    @Test
    @DisplayName("keeps its own copy of the rovers")
    void copiesRovers() {
        List<Rover> rovers = new ArrayList<>(List.of(rover));
        Mission mission = new Mission(rovers);
        rovers.clear();
        assertEquals(List.of(rover), mission.rovers());
    }

    @Test
    @DisplayName("its list of rovers cannot be modified, and cannot be null")
    void roversAreProtected() {
        Mission mission = new Mission(List.of(rover));
        assertThrows(UnsupportedOperationException.class, () -> mission.rovers().clear());
        assertThrows(NullPointerException.class, () -> new Mission(null));
    }
}

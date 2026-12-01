package factory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import domain.Orientation;
import domain.Position;
import domain.surface.Surface;
import domain.vehicle.Rover;
import exception.CollisionException;
import exception.OutOfSurfaceException;
import exception.UnknownCommandException;
import parser.MissionData;
import parser.RoverData;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
@DisplayName("RoverFactory")
class RoverFactoryTest {

    private final RoverFactory factory = new RoverFactory(new CommandFactory());
    private final Surface plateau = new SurfaceFactory().create(new MissionData(5, 5, List.of()));

    private RoverData data(int x, int y, Orientation orientation, String instructions) {
        return new RoverData(new Position(x, y), orientation, instructions);
    }

    @Test
    @DisplayName("creates a rover with its name, position, orientation and commands")
    void createsRover() {
        Rover rover = factory.create("Rover 1", data(1, 2, Orientation.N, "LMR"), plateau);
        assertEquals("Rover 1", rover.getName());
        assertEquals(new Position(1, 2), rover.getPosition());
        assertEquals(Orientation.N, rover.getOrientation());
        assertEquals(3, rover.getCommands().size());
    }

    @Test
    @DisplayName("lands the rover on the surface")
    void landsRoverOnSurface() {
        Rover rover = factory.create("Rover 1", data(1, 2, Orientation.N, "M"), plateau);
        assertEquals(List.of(rover), plateau.getVehicles());
    }

    @Test
    @DisplayName("an unknown command is reported with the name of the rover")
    void unknownCommandNamesTheRover() {
        UnknownCommandException e = assertThrows(UnknownCommandException.class,
                () -> factory.create("Rover 2", data(1, 2, Orientation.N, "LXM"), plateau));
        assertEquals("Rover 2: unknown command 'X' (expected: L, R, M).", e.getMessage());
        assertTrue(plateau.getVehicles().isEmpty());
    }

    @Test
    @DisplayName("refuses to land a rover outside the plateau")
    void refusesLandingOutside() {
        OutOfSurfaceException e = assertThrows(OutOfSurfaceException.class,
                () -> factory.create("Rover 1", data(6, 1, Orientation.N, "M"), plateau));
        assertEquals("Rover 1 cannot go to (6,1): it is outside the plateau.", e.getMessage());
    }

    @Test
    @DisplayName("refuses to land a rover on a cell already occupied")
    void refusesLandingOnAnotherRover() {
        factory.create("Rover 1", data(1, 2, Orientation.N, "M"), plateau);
        CollisionException e = assertThrows(CollisionException.class,
                () -> factory.create("Rover 2", data(1, 2, Orientation.E, "M"), plateau));
        assertEquals("Rover 2 cannot go to (1,2): Rover 1 is already there.", e.getMessage());
    }
}

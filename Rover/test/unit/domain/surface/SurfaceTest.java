package domain.surface;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import domain.Orientation;
import domain.Position;
import domain.movement.MovementVerifier;
import domain.vehicle.Rover;
import domain.vehicle.Vehicle;
import exception.OutOfSurfaceException;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Behaviour shared by every surface: rules and vehicles. Tested with a minimal surface.
 */
@Tag("unit")
@DisplayName("Surface")
class SurfaceTest {

    private final Surface surface = new Surface() {
        @Override
        public boolean contains(Position position) {
            return true;
        }
    };

    private Rover rover(String name, int x, int y) {
        return new Rover(name, surface, new Position(x, y), Orientation.N, List.of());
    }

    @Test
    @DisplayName("a surface without rules accepts any vehicle")
    void placesVehicleWithoutRules() {
        Rover rover = rover("Rover 1", 1, 1);
        surface.place(rover);
        assertEquals(List.of(rover), surface.getVehicles());
    }

    @Test
    @DisplayName("placing a vehicle checks the rules on its initial position")
    void placementChecksRules() {
        List<Position> checkedCells = new ArrayList<>();
        surface.addRule((s, vehicle, target) -> checkedCells.add(target));
        surface.place(rover("Rover 1", 1, 2));
        assertEquals(List.of(new Position(1, 2)), checkedCells);
    }

    @Test
    @DisplayName("a vehicle refused by a rule is not placed")
    void refusedVehicleIsNotPlaced() {
        surface.addRule((s, vehicle, target) -> {
            throw new OutOfSurfaceException(vehicle.getName(), target.x(), target.y());
        });
        assertThrows(OutOfSurfaceException.class, () -> surface.place(rover("Rover 1", 9, 9)));
        assertTrue(surface.getVehicles().isEmpty());
    }

    @Test
    @DisplayName("the same vehicle cannot be placed twice")
    void cannotPlaceTwice() {
        Rover rover = rover("Rover 1", 1, 1);
        surface.place(rover);
        assertThrows(IllegalStateException.class, () -> surface.place(rover));
    }

    @Test
    @DisplayName("checkMove applies every rule, in the order they were added")
    void appliesAllRulesInOrder() {
        List<String> calls = new ArrayList<>();
        surface.addRule((s, vehicle, target) -> calls.add("first"));
        surface.addRule((s, vehicle, target) -> calls.add("second"));
        surface.checkMove(rover("Rover 1", 0, 0), new Position(0, 1));
        assertEquals(List.of("first", "second"), calls);
    }

    @Test
    @DisplayName("checkMove stops at the first rule that refuses")
    void stopsAtFirstRefusingRule() {
        List<String> calls = new ArrayList<>();
        surface.addRule((s, vehicle, target) -> {
            throw new OutOfSurfaceException(vehicle.getName(), target.x(), target.y());
        });
        surface.addRule((s, vehicle, target) -> calls.add("second"));
        assertThrows(OutOfSurfaceException.class, () -> surface.checkMove(rover("Rover 1", 0, 0), new Position(0, 1)));
        assertTrue(calls.isEmpty());
    }

    @Test
    @DisplayName("finds another vehicle on a cell, but never the one that asks")
    void findsOtherVehicleButNotItself() {
        Rover first = rover("Rover 1", 1, 1);
        Rover second = rover("Rover 2", 2, 2);
        surface.place(first);
        surface.place(second);

        Vehicle found = surface.findOtherVehicleAt(new Position(1, 1), second).orElseThrow();
        assertSame(first, found);
        assertTrue(surface.findOtherVehicleAt(new Position(1, 1), first).isEmpty());
        assertTrue(surface.findOtherVehicleAt(new Position(4, 4), first).isEmpty());
    }

    @Test
    @DisplayName("the lists of vehicles and rules cannot be modified from outside")
    void listsAreProtected() {
        MovementVerifier rule = (s, vehicle, target) -> { };
        surface.addRule(rule);
        surface.place(rover("Rover 1", 1, 1));
        assertThrows(UnsupportedOperationException.class, () -> surface.getVehicles().clear());
        assertThrows(UnsupportedOperationException.class, () -> surface.getRules().clear());
        assertEquals(List.of(rule), surface.getRules());
    }

    @Test
    @DisplayName("refuses a null rule or a null vehicle")
    void refusesNulls() {
        assertThrows(NullPointerException.class, () -> surface.addRule(null));
        assertThrows(NullPointerException.class, () -> surface.place(null));
    }
}

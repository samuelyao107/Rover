package domain.command;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import domain.Orientation;
import domain.Position;
import domain.surface.Surface;
import domain.vehicle.Rover;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
@DisplayName("Commands")
class CommandsTest {

    private final Surface openSurface = new Surface() {
        @Override
        public boolean contains(Position position) {
            return true;
        }
    };

    private final Rover rover = new Rover("Rover 1", openSurface, new Position(2, 2), Orientation.N, List.of());

    @Test
    @DisplayName("TurnLeftCommand turns the vehicle left, without moving it")
    void turnLeft() {
        new TurnLeftCommand().execute(rover);
        assertEquals("Rover 1 at (2,2) facing W", rover.toString());
    }

    @Test
    @DisplayName("TurnRightCommand turns the vehicle right, without moving it")
    void turnRight() {
        new TurnRightCommand().execute(rover);
        assertEquals("Rover 1 at (2,2) facing E", rover.toString());
    }

    @Test
    @DisplayName("MoveForwardCommand moves the vehicle one cell, without turning it")
    void moveForward() {
        new MoveForwardCommand().execute(rover);
        assertEquals("Rover 1 at (2,3) facing N", rover.toString());
    }

    @Test
    @DisplayName("each command describes itself in plain words")
    void descriptions() {
        assertEquals("turn left", new TurnLeftCommand().description());
        assertEquals("turn right", new TurnRightCommand().description());
        assertEquals("move forward", new MoveForwardCommand().description());
    }
}

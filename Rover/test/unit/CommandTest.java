import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
@DisplayName("Command")
class CommandTest {

    /** Terrain factice sans limite : on teste la commande, pas les bords. */
    private static final Terrain UNBOUNDED = (x, y) -> true;

    @Test
    @DisplayName("L fait tourner le rover à gauche sans le déplacer")
    void leftTurnsRoverLeft() {
        Rover rover = new Rover(2, 2, Orientation.N, UNBOUNDED);
        Command.L.applyTo(rover);
        assertEquals("2 2 W", rover.toString());
    }

    @Test
    @DisplayName("R fait tourner le rover à droite sans le déplacer")
    void rightTurnsRoverRight() {
        Rover rover = new Rover(2, 2, Orientation.N, UNBOUNDED);
        Command.R.applyTo(rover);
        assertEquals("2 2 E", rover.toString());
    }

    @Test
    @DisplayName("M fait avancer le rover d'une case sans le faire tourner")
    void moveMovesRoverForward() {
        Rover rover = new Rover(2, 2, Orientation.N, UNBOUNDED);
        Command.M.applyTo(rover);
        assertEquals("2 3 N", rover.toString());
    }

    @Test
    @DisplayName("chaque commande correspond à une lettre du fichier d'entrée")
    void commandsMatchInputLetters() {
        assertEquals(Command.L, Command.valueOf("L"));
        assertEquals(Command.R, Command.valueOf("R"));
        assertEquals(Command.M, Command.valueOf("M"));
        assertEquals(3, Command.values().length);
    }
}
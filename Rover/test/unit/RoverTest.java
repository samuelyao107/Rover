import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Rover est testé seul : on n'utilise jamais Plateau ici, seulement des terrains factices.
 * C'est possible grâce à l'interface Terrain (Dependency Inversion).
 */
@Tag("unit")
@DisplayName("Rover")
class RoverTest {

    private static final Terrain UNBOUNDED = (x, y) -> true;

    /** Terrain espion : il accepte tout et enregistre les cases qu'on lui demande. */
    private static class RecordingTerrain implements Terrain {
        final List<String> requests = new ArrayList<>();

        @Override
        public boolean contains(int x, int y) {
            requests.add(x + "," + y);
            return true;
        }
    }

    // ---- Création ----

    @Test
    @DisplayName("est créé avec la position et l'orientation données")
    void isCreatedWithGivenState() {
        Rover rover = new Rover(1, 2, Orientation.S, UNBOUNDED);
        assertEquals(1, rover.getX());
        assertEquals(2, rover.getY());
        assertEquals(Orientation.S, rover.getOrientation());
    }

    @Test
    @DisplayName("refuse une position initiale hors du terrain")
    void rejectsInitialPositionOutsideTerrain() {
        Terrain nothingAllowed = (x, y) -> false;
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> new Rover(1, 1, Orientation.N, nothingAllowed));
        assertEquals("Initial position (1,1) is outside the terrain.", e.getMessage());
    }

    @Test
    @DisplayName("refuse un terrain null")
    void rejectsNullTerrain() {
        assertThrows(NullPointerException.class, () -> new Rover(0, 0, Orientation.N, null));
    }

    @Test
    @DisplayName("refuse une orientation null")
    void rejectsNullOrientation() {
        assertThrows(NullPointerException.class, () -> new Rover(0, 0, null, UNBOUNDED));
    }

    // ---- Rotations ----

    @Test
    @DisplayName("tourne à gauche sans changer de position")
    void turnLeftKeepsPosition() {
        Rover rover = new Rover(3, 4, Orientation.N, UNBOUNDED);
        rover.turnLeft();
        assertEquals("3 4 W", rover.toString());
    }

    @Test
    @DisplayName("tourne à droite sans changer de position")
    void turnRightKeepsPosition() {
        Rover rover = new Rover(3, 4, Orientation.N, UNBOUNDED);
        rover.turnRight();
        assertEquals("3 4 E", rover.toString());
    }

    @Test
    @DisplayName("ne consulte pas le terrain pour tourner")
    void turningDoesNotQueryTerrain() {
        RecordingTerrain terrain = new RecordingTerrain();
        Rover rover = new Rover(0, 0, Orientation.N, terrain);
        terrain.requests.clear(); // on ignore la vérification faite par le constructeur
        rover.turnLeft();
        rover.turnRight();
        assertTrue(terrain.requests.isEmpty());
    }

    // ---- Déplacements ----

    @ParameterizedTest(name = "depuis (2,2) vers {0} : arrive en ({1},{2})")
    @CsvSource({ "N, 2, 3", "E, 3, 2", "S, 2, 1", "W, 1, 2" })
    void movesForwardInEachDirection(Orientation orientation, int expectedX, int expectedY) {
        Rover rover = new Rover(2, 2, orientation, UNBOUNDED);
        rover.moveForward();
        assertEquals(expectedX, rover.getX());
        assertEquals(expectedY, rover.getY());
        assertEquals(orientation, rover.getOrientation());
    }

    @Test
    @DisplayName("demande au terrain si la case visée est accessible")
    void asksTerrainForTargetCell() {
        RecordingTerrain terrain = new RecordingTerrain();
        Rover rover = new Rover(2, 2, Orientation.E, terrain);
        terrain.requests.clear();
        rover.moveForward();
        assertEquals(List.of("3,2"), terrain.requests);
    }

    @Test
    @DisplayName("refuse d'avancer hors du terrain et ne bouge pas")
    void refusesMoveOutsideTerrainAndStaysInPlace() {
        Terrain onlyOrigin = (x, y) -> x == 0 && y == 0;
        Rover rover = new Rover(0, 0, Orientation.N, onlyOrigin);
        IllegalStateException e = assertThrows(IllegalStateException.class, rover::moveForward);
        assertEquals("move to (0,1) is outside the terrain", e.getMessage());
        assertEquals("0 0 N", rover.toString());
    }

    @Test
    @DisplayName("s'arrête devant un obstacle du terrain")
    void stopsInFrontOfObstacle() {
        Terrain withObstacle = (x, y) -> !(x == 1 && y == 2);
        Rover rover = new Rover(1, 1, Orientation.N, withObstacle);
        assertThrows(IllegalStateException.class, rover::moveForward);
        assertEquals("1 1 N", rover.toString());
    }

    // ---- execute et affichage ----

    @Test
    @DisplayName("execute délègue à la commande")
    void executeDelegatesToCommand() {
        Rover rover = new Rover(0, 0, Orientation.N, UNBOUNDED);
        rover.execute(Command.M);
        rover.execute(Command.R);
        rover.execute(Command.M);
        assertEquals("1 1 E", rover.toString());
    }

    @Test
    @DisplayName("execute refuse une commande null")
    void executeRejectsNullCommand() {
        Rover rover = new Rover(0, 0, Orientation.N, UNBOUNDED);
        assertThrows(NullPointerException.class, () -> rover.execute(null));
    }

    @Test
    @DisplayName("s'affiche au format 'X Y O'")
    void toStringFormat() {
        assertEquals("4 0 W", new Rover(4, 0, Orientation.W, UNBOUNDED).toString());
    }
}
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.io.StringReader;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;


@Tag("integration")
@DisplayName("Intégration : lecture + exécution")
class ParserAndRunnerIntegrationTest {

    private List<String> finalPositions(String input) throws IOException {
        Mission mission = new InputParser().parse(new StringReader(input));
        new MissionRunner().run(mission);
        return mission.plateau().getRovers().stream().map(Rover::toString).toList();
    }

    @Test
    @DisplayName("exemple officiel du kata")
    void officialKataExample() throws IOException {
        assertEquals(List.of("1 3 N", "5 1 E"),
                finalPositions("5 5\n1 2 N\nLMLMLMLMM\n3 3 E\nMMRMMRMRRM\n"));
    }

    @Test
    @DisplayName("quatre rovers")
    void fourRovers() throws IOException {
        assertEquals(List.of("1 3 N", "5 1 E", "2 3 N", "2 1 S"),
                finalPositions("5 5\n1 2 N\nLMLMLMLMM\n3 3 E\nMMRMMRMRRM\n0 0 N\nMMRMMLM\n4 4 S\nRMMLMMM\n"));
    }

    @Test
    @DisplayName("un rover peut longer tout le bord du plateau sans en sortir")
    void roverCanFollowTheWholeBorder() throws IOException {
        assertEquals(List.of("0 0 N"),
                finalPositions("5 5\n0 0 N\nMMMMMRMMMMMRMMMMMRMMMMMR\n"));
    }

    @Test
    @DisplayName("un plateau 0x0 permet seulement de tourner")
    void zeroSizedPlateauAllowsOnlyTurns() throws IOException {
        assertEquals(List.of("0 0 E"), finalPositions("0 0\n0 0 N\nLLL\n"));
    }

    @Test
    @DisplayName("un plateau non carré respecte ses deux dimensions")
    void rectangularPlateau() throws IOException {
        assertEquals(List.of("7 2 N"), finalPositions("7 2\n0 0 E\nMMMMMMMLMM\n"));
        InvalidInputException e = assertThrows(InvalidInputException.class,
                () -> finalPositions("7 2\n0 0 N\nMMM\n"));
        assertEquals("Line 3: the rover would leave the plateau (move to (0,3) is outside the terrain).", e.getMessage());
    }

    @Test
    @DisplayName("l'erreur de déplacement indique la ligne du bon rover")
    void movementErrorPointsToTheRightRover() {
        InvalidInputException e = assertThrows(InvalidInputException.class,
                () -> finalPositions("5 5\n1 2 N\nM\n5 5 E\nM\n"));
        assertEquals("Line 5: the rover would leave the plateau (move to (6,5) is outside the terrain).", e.getMessage());
    }

    @Test
    @DisplayName("les rovers ne se gênent pas : deux rovers peuvent finir sur la même case")
    void roversDoNotBlockEachOther() throws IOException {
        // Comportement actuel documenté : pas de détection de collision.
        assertEquals(List.of("1 1 N", "1 1 E"), finalPositions("5 5\n1 0 N\nM\n0 1 E\nM\n"));
    }
}
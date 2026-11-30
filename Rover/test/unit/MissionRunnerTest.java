import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * MissionRunner est testé avec une Mission construite à la main : pas de parsing, pas de fichier.
 */
@Tag("unit")
@DisplayName("MissionRunner")
class MissionRunnerTest {

    private final Plateau plateau = new Plateau(5, 5);
    private final MissionRunner runner = new MissionRunner();

    private Mission.RoverProgram program(Rover rover, int lineNumber, Command... commands) {
        return new Mission.RoverProgram(rover, List.of(commands), lineNumber);
    }

    @Test
    @DisplayName("exécute les commandes d'un rover dans l'ordre")
    void executesCommandsInOrder() {
        Rover rover = new Rover(0, 0, Orientation.N, plateau);
        runner.run(new Mission(plateau, List.of(program(rover, 3, Command.M, Command.R, Command.M, Command.M))));
        assertEquals("2 1 E", rover.toString());
    }

    @Test
    @DisplayName("exécute tous les rovers")
    void executesEveryRover() {
        Rover first = new Rover(0, 0, Orientation.N, plateau);
        Rover second = new Rover(5, 5, Orientation.S, plateau);
        runner.run(new Mission(plateau, List.of(
                program(first, 3, Command.M),
                program(second, 5, Command.M, Command.M))));
        assertEquals("0 1 N", first.toString());
        assertEquals("5 3 S", second.toString());
    }

    @Test
    @DisplayName("ne fait rien pour une mission sans rover")
    void doesNothingForEmptyMission() {
        runner.run(new Mission(plateau, List.of()));
        assertTrue(plateau.getRovers().isEmpty());
    }

    @Test
    @DisplayName("signale la ligne d'instructions quand un rover sortirait du plateau")
    void reportsLineNumberWhenRoverWouldLeave() {
        Rover rover = new Rover(0, 5, Orientation.N, plateau);
        InvalidInputException e = assertThrows(InvalidInputException.class,
                () -> runner.run(new Mission(plateau, List.of(program(rover, 7, Command.M)))));
        assertEquals("Line 7: the rover would leave the plateau (move to (0,6) is outside the terrain).", e.getMessage());
        assertTrue(e.getCause() instanceof IllegalStateException);
    }

    @Test
    @DisplayName("s'arrête à la première erreur : les commandes et rovers suivants ne sont pas exécutés")
    void stopsAtFirstError() {
        Rover first = new Rover(0, 0, Orientation.S, plateau);  // après R il regarde l'ouest : M le ferait sortir
        Rover second = new Rover(2, 2, Orientation.N, plateau);
        Mission mission = new Mission(plateau, List.of(
                program(first, 3, Command.R, Command.M, Command.L),
                program(second, 5, Command.M)));

        assertThrows(InvalidInputException.class, () -> runner.run(mission));

        assertEquals("0 0 W", first.toString());   // R exécuté, M refusé, L jamais exécuté
        assertEquals("2 2 N", second.toString());  // jamais exécuté
    }
}
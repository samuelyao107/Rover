import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
@DisplayName("Mission")
class MissionTest {

    private final Plateau plateau = new Plateau(5, 5);
    private final Rover rover = new Rover(0, 0, Orientation.N, plateau);

    @Test
    @DisplayName("copie la liste des programmes : modifier l'originale ne change pas la mission")
    void copiesProgramList() {
        List<Mission.RoverProgram> programs = new ArrayList<>();
        programs.add(new Mission.RoverProgram(rover, List.of(Command.M), 3));
        Mission mission = new Mission(plateau, programs);

        programs.clear();

        assertEquals(1, mission.programs().size());
    }

    @Test
    @DisplayName("la liste des programmes ne peut pas être modifiée")
    void programListIsUnmodifiable() {
        Mission mission = new Mission(plateau, List.of());
        assertThrows(UnsupportedOperationException.class,
                () -> mission.programs().add(new Mission.RoverProgram(rover, List.of(), 3)));
    }

    @Test
    @DisplayName("copie la liste des commandes d'un programme")
    void copiesCommandList() {
        List<Command> commands = new ArrayList<>(List.of(Command.L, Command.M));
        Mission.RoverProgram program = new Mission.RoverProgram(rover, commands, 3);

        commands.add(Command.R);

        assertEquals(List.of(Command.L, Command.M), program.commands());
        assertThrows(UnsupportedOperationException.class, () -> program.commands().add(Command.R));
    }

    @Test
    @DisplayName("refuse des listes null")
    void rejectsNullLists() {
        assertThrows(NullPointerException.class, () -> new Mission(plateau, null));
        assertThrows(NullPointerException.class, () -> new Mission.RoverProgram(rover, null, 3));
    }
}
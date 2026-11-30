import java.util.List;

public record Mission(Plateau plateau, List<RoverProgram> programs) {

    public Mission {
        programs = List.copyOf(programs);
    }

    public record RoverProgram(Rover rover, List<Command> commands, int lineNumber) {

        public RoverProgram {
            commands = List.copyOf(commands);
        }
    }
}

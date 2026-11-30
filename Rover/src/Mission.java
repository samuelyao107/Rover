import java.util.List;

public record Mission(Plateau plateau, List<RoverProgram> programs) {

    public Mission {
        //avoid modifications
        //records don't allow reassignment but allow the list elements to be deleted or other element to be added
        programs = List.copyOf(programs);

    }

    public record RoverProgram(Rover rover, List<Command> commands, int lineNumber) {

        public RoverProgram {
            commands = List.copyOf(commands);
        }
    }
}

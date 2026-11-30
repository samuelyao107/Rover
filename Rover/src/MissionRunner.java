public class MissionRunner {

    public void run(Mission mission) {
        for (Mission.RoverProgram program : mission.programs()) {
            for (Command command : program.commands()) {
                try {
                    program.rover().execute(command);
                } catch (IllegalStateException e) {
                    throw new InvalidInputException(program.lineNumber(),
                            "the rover would leave the plateau (" + e.getMessage() + ").", e);
                }
            }
        }
    }
}

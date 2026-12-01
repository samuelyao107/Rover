package mission;

import java.util.Objects;

import domain.command.Command;
import domain.vehicle.Rover;
import report.MissionReporter;


public class SequentialMissionRunner implements MissionRunner {

    private final Mission mission;
    private final MissionReporter reporter;

    public SequentialMissionRunner(Mission mission, MissionReporter reporter) {
        this.mission = Objects.requireNonNull(mission);
        this.reporter = Objects.requireNonNull(reporter);
    }

    @Override
    public void run() {
        for (Rover rover : mission.rovers()) {
            for (Command command : rover.getCommands()) {
                rover.execute(command);
                reporter.addInformation(rover.getName() + ": " + command.description()
                        + " -> " + rover.getPosition() + " " + rover.getOrientation());
            }
        }
        mission.rovers().forEach(reporter::addFinalPosition);
    }
}

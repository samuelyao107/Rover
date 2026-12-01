package report;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import domain.vehicle.Vehicle;
import exception.MissionException;

/**
 * Reports to the console.
 * Success: one line "X Y O" per rover on the standard output.
 * Failure: the error on the error output, and nothing on the standard output (no partial result).
 */
public class ConsoleMissionReporter implements MissionReporter {

    private final PrintStream out;
    private final PrintStream err;
    private final List<String> information = new ArrayList<>();
    private final List<String> finalPositions = new ArrayList<>();
    private final List<String> errors = new ArrayList<>();

    public ConsoleMissionReporter() {
        this(System.out, System.err);
    }

    public ConsoleMissionReporter(PrintStream out, PrintStream err) {
        this.out = Objects.requireNonNull(out);
        this.err = Objects.requireNonNull(err);
    }

    @Override
    public void addInformation(String line) {
        information.add(line);
    }

    @Override
    public void addFinalPosition(Vehicle vehicle) {
        finalPositions.add(vehicle.getPosition().x() + " " + vehicle.getPosition().y() + " " + vehicle.getOrientation());
    }

    @Override
    public void addError(MissionException error) {
        errors.add(error.getMessage());
    }

    @Override
    public boolean hasErrors() {
        return !errors.isEmpty();
    }

    @Override
    public void report() {
        if (hasErrors()) {
            errors.forEach(error -> err.println("Mission failed: " + error));
        } else {
            finalPositions.forEach(out::println);
        }
    }

    /** The log of every executed command, in order. */
    public List<String> getInformation() {
        return List.copyOf(information);
    }
}

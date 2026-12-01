package report;

import domain.vehicle.Vehicle;
import exception.MissionException;

public interface MissionReporter {

    void addInformation(String information);

    void addFinalPosition(Vehicle vehicle);

    void addError(MissionException error);

    boolean hasErrors();

    void report();
}

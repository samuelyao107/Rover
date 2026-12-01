package domain.command;

import domain.vehicle.Vehicle;

public class TurnLeftCommand implements Command {

    @Override
    public void execute(Vehicle vehicle) {
        vehicle.turnLeft();
    }

    @Override
    public String description() {
        return "turn left";
    }
}

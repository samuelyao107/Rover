package domain.command;

import domain.vehicle.Vehicle;

public class MoveForwardCommand implements Command {

    @Override
    public void execute(Vehicle vehicle) {
        vehicle.moveForward();
    }

    @Override
    public String description() {
        return "move forward";
    }
}

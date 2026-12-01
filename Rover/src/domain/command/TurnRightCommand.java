package domain.command;

import domain.vehicle.Vehicle;

public class TurnRightCommand implements Command {

    @Override
    public void execute(Vehicle vehicle) {
        vehicle.turnRight();
    }

    @Override
    public String description() {
        return "turn right";
    }
}

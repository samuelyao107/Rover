package mission;

import java.util.List;

import domain.vehicle.Rover;

public record Mission(List<Rover> rovers) {

    public Mission {
        rovers = List.copyOf(rovers);
    }
}

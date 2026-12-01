package domain.surface;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import domain.Position;
import domain.movement.MovementVerifier;
import domain.vehicle.Vehicle;

public abstract class Surface {

    private final List<MovementVerifier> rules = new ArrayList<>();
    private final List<Vehicle> vehicles = new ArrayList<>();

    public abstract boolean contains(Position position);

    public void addRule(MovementVerifier rule) {
        rules.add(Objects.requireNonNull(rule, "The rule cannot be null."));
    }

    public void place(Vehicle vehicle) {
        Objects.requireNonNull(vehicle, "The vehicle cannot be null.");
        if (vehicles.contains(vehicle)) {
            throw new IllegalStateException(vehicle.getName() + " is already on the surface.");
        }
        checkMove(vehicle, vehicle.getPosition());
        vehicles.add(vehicle);
    }

    public void checkMove(Vehicle vehicle, Position target) {
        for (MovementVerifier rule : rules) {
            rule.verify(this, vehicle, target);
        }
    }

    public Optional<Vehicle> findOtherVehicleAt(Position position, Vehicle ignored) {
        return vehicles.stream()
                .filter(vehicle -> vehicle != ignored)
                .filter(vehicle -> vehicle.getPosition().equals(position))
                .findFirst();
    }

    public List<Vehicle> getVehicles() {
        return List.copyOf(vehicles);
    }

    public List<MovementVerifier> getRules() {
        return List.copyOf(rules);
    }
}

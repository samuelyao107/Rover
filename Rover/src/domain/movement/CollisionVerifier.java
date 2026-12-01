package domain.movement;

import domain.Position;
import domain.surface.Surface;
import domain.vehicle.Vehicle;
import exception.CollisionException;

public class CollisionVerifier implements MovementVerifier {

    @Override
    public void verify(Surface surface, Vehicle vehicle, Position target) {
        surface.findOtherVehicleAt(target, vehicle).ifPresent(other -> {
            throw new CollisionException(vehicle.getName(), other.getName(), target.x(), target.y());
        });
    }
}

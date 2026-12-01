package domain.movement;

import domain.Position;
import domain.surface.Surface;
import domain.vehicle.Vehicle;
import exception.OutOfSurfaceException;

/**
 * Rule: a vehicle cannot leave the surface.
 */
public class BoundaryVerifier implements MovementVerifier {

    @Override
    public void verify(Surface surface, Vehicle vehicle, Position target) {
        if (!surface.contains(target)) {
            throw new OutOfSurfaceException(vehicle.getName(), target.x(), target.y());
        }
    }
}

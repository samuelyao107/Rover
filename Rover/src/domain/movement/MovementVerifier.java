package domain.movement;

import domain.Position;
import domain.surface.Surface;
import domain.vehicle.Vehicle;

/**
 * A movement rule attached to a surface.
 * It does nothing if the move is allowed, and throws a business exception otherwise.
 */
public interface MovementVerifier {

    void verify(Surface surface, Vehicle vehicle, Position target);
}

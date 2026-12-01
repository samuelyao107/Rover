package factory;

import domain.movement.BoundaryVerifier;
import domain.movement.CollisionVerifier;
import domain.surface.Plateau;
import domain.surface.Surface;
import parser.MissionData;


public class SurfaceFactory {

    public Surface create(MissionData data) {
        Plateau plateau = new Plateau(data.maxX(), data.maxY());
        plateau.addRule(new BoundaryVerifier());
        plateau.addRule(new CollisionVerifier());
        return plateau;
    }
}

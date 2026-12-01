package exception;


public class CollisionException extends MissionException {

    private static final long serialVersionUID = 1L;

    public CollisionException(String vehicleName, String otherVehicleName, int x, int y) {
        super(vehicleName + " cannot go to (" + x + "," + y + "): " + otherVehicleName + " is already there.");
    }
}

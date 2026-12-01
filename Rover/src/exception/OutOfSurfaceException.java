package exception;

public class OutOfSurfaceException extends MissionException {

    private static final long serialVersionUID = 1L;

    public OutOfSurfaceException(String vehicleName, int x, int y) {
        super(vehicleName + " cannot go to (" + x + "," + y + "): it is outside the plateau.");
    }
}

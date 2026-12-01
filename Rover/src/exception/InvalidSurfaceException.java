package exception;

public class InvalidSurfaceException extends MissionException {

    private static final long serialVersionUID = 1L;

    public InvalidSurfaceException(int maxX, int maxY) {
        super("The plateau dimensions cannot be negative: " + maxX + " " + maxY + ".");
    }
}

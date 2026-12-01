package exception;

public abstract class MissionException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    protected MissionException(String message) {
        super(message);
    }

    protected MissionException(String message, Throwable cause) {
        super(message, cause);
    }
}

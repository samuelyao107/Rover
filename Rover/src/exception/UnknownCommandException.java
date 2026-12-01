package exception;


public class UnknownCommandException extends MissionException {

    private static final long serialVersionUID = 1L;

    private final char letter;

    public UnknownCommandException(char letter) {
        super("Unknown command '" + letter + "' (expected: L, R, M).");
        this.letter = letter;
    }

    public UnknownCommandException(char letter, String vehicleName) {
        super(vehicleName + ": unknown command '" + letter + "' (expected: L, R, M).");
        this.letter = letter;
    }

    public char getLetter() {
        return letter;
    }
}

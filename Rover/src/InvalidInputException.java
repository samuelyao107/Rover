/**
 * Erreur dans le fichier d'entrée (format, valeur, ou instruction impossible à exécuter).
 * Une exception dédiée évite d'attraper IllegalArgumentException dans main,
 * ce qui masquerait aussi de vrais bugs du programme.
 */
public class InvalidInputException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public InvalidInputException(String message) {
        super(message);
    }

    public InvalidInputException(int lineNumber, String message) {
        super("Line " + lineNumber + ": " + message);
    }

    public InvalidInputException(int lineNumber, String message, Throwable cause) {
        super("Line " + lineNumber + ": " + message, cause);
    }
}

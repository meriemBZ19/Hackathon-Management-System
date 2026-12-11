package hackathon.io;

/**
 * Thrown when one line of the team file cannot be turned into a team.
 * It is a checked exception on purpose: whoever reads the file has to decide
 * what to do with a bad line (I skip it and report it).
 */
public class InvalidTeamDataException extends Exception {

    private final int lineNumber;

    public InvalidTeamDataException(int lineNumber, String message) {
        super("Line " + lineNumber + ": " + message);
        this.lineNumber = lineNumber;
    }

    public int getLineNumber() {
        return lineNumber;
    }
}

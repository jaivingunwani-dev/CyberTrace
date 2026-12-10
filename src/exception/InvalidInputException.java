package exception;

// Thrown when the user enters invalid data
public class InvalidInputException extends CyberTraceException {

    public InvalidInputException(String message) {
        super(message);
    }
}

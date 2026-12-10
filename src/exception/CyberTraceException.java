package exception;

// Base class for all CyberTrace specific exceptions
public class CyberTraceException extends Exception {

    public CyberTraceException(String message) {
        super(message);
    }

    public CyberTraceException(String message, Throwable cause) {
        super(message, cause);
    }
}

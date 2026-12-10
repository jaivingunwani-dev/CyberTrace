package exception;

// Thrown when a file cannot be exported
public class ExportException extends CyberTraceException {

    public ExportException(String message, Throwable cause) {
        super(message, cause);
    }
}

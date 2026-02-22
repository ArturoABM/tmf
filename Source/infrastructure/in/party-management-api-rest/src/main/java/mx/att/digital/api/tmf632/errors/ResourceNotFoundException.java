package mx.att.digital.api.tmf632.errors;

/**
 * Exception thrown when a requested resource is not found.
 * Results in a 404 Not Found HTTP response when caught by the global exception handler.
 */
public class ResourceNotFoundException extends RuntimeException {

    /**
     * Constructs a new ResourceNotFoundException with the specified message.
     *
     * @param msg the detail message
     */
    public ResourceNotFoundException(String msg) {
    super(msg);
  }
}

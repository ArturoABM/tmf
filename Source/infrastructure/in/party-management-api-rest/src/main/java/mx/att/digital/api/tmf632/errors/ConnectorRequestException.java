package mx.att.digital.api.tmf632.errors;

/**
 * Exception thrown when a connector request fails.
 * This exception captures the error message, request information, and underlying cause
 * to provide detailed context about connector communication failures.
 */
public class ConnectorRequestException extends RuntimeException {

  private final String requestInfo;

    /**
     * Constructs a new ConnectorRequestException with detailed error information.
     *
     * @param message     the error message describing what went wrong
     * @param requestInfo additional information about the failed request (e.g., URL, method)
     * @param cause       the underlying exception that caused this failure
     */
    public ConnectorRequestException(String message, String requestInfo, Throwable cause) {
    super(message, cause);
    this.requestInfo = requestInfo;
  }

    /**
     * Gets request info.
     *
     * @return the request info
     */
    public String getRequestInfo() {
    return requestInfo;
  }
}

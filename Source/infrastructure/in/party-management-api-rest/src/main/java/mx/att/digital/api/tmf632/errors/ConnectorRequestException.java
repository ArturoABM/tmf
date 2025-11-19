package mx.att.digital.api.tmf632.errors;

public class ConnectorRequestException extends RuntimeException {

  private final String requestInfo;

  public ConnectorRequestException(String message, String requestInfo, Throwable cause) {
    super(message, cause);
    this.requestInfo = requestInfo;
  }

  public String getRequestInfo() {
    return requestInfo;
  }
}

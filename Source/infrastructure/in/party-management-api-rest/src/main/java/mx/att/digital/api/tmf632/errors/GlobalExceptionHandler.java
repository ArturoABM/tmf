package mx.att.digital.api.tmf632.errors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(ResourceNotFoundException.class)
  public ResponseEntity<TmfError> handleNotFound(ResourceNotFoundException ex){
    TmfError err = new TmfError("notFound", "Party not found", ex.getMessage(), 404);
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(err);
  }

  @ExceptionHandler(ConnectorRequestException.class)
  public ResponseEntity<TmfError> handleConnectorError(ConnectorRequestException ex){
    String msg = ex.getMessage();
    if (ex.getRequestInfo() != null) {
      msg = msg + " | request=" + ex.getRequestInfo();
    }
    TmfError err = new TmfError("connectorError", "Error en conector externo", msg, 500);
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(err);
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<TmfError> handleGeneric(Exception ex){
    TmfError err = new TmfError("internalError", "Unexpected error", ex.getMessage(), 500);
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(err);
  }
}

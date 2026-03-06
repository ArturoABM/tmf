package mx.att.digital.api.tmf632.errors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import mx.att.digital.api.tmf632.error.exception.NotFoundException;

/**
 * Global exception handler for the TMF632 Party Management API.
 * Provides centralized exception handling and converts exceptions to appropriate HTTP responses
 * following TMF error format standards.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles ResourceNotFoundException and returns a 404 Not Found response.
     *
     * @param ex the resource not found exception
     * @return response entity with TMF error format and 404 status
     */
    @ExceptionHandler(ResourceNotFoundException.class)
  public ResponseEntity<TmfError> handleNotFound(ResourceNotFoundException ex){
    TmfError err = new TmfError("notFound", "Party not found", ex.getMessage(), 404);
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(err);
  }

    /**
     * Handles ConnectorRequestException and returns a 500 Internal Server Error response.
     *
     * @param ex the connector request exception
     * @return response entity with TMF error format and 500 status
     */
    @ExceptionHandler(ConnectorRequestException.class)
  public ResponseEntity<TmfError> handleConnectorError(ConnectorRequestException ex){
    String msg = ex.getMessage();
    if (ex.getRequestInfo() != null) {
      msg = msg + " | request=" + ex.getRequestInfo();
    }
    TmfError err = new TmfError("connectorError", "Error en conector externo", msg, 500);
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(err);
  }

    /**
     * Handles all unhandled exceptions and returns a 500 Internal Server Error response.
     *
     * @param ex the generic exception
     * @return response entity with TMF error format and 500 status
     */
    @ExceptionHandler(NotFoundException.class)
   public ResponseEntity<TmfError> handleNotFound(Exception ex){
    TmfError err = new TmfError("notFound", "Party not found", ex.getMessage(), 404);
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(err);
  }

    /**
     * Handles all unhandled exceptions and returns a 500 Internal Server Error response.
     *
     * @param ex the generic exception
     * @return response entity with TMF error format and 500 status
     */
    @ExceptionHandler(Exception.class)
  public ResponseEntity<TmfError> handleGeneric(Exception ex){
    TmfError err = new TmfError("internalError", "Unexpected error", ex.getMessage(), 500);
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(err);
  }
  
}

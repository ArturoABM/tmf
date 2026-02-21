package mx.att.digital.api.tmf632.errors;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The type Global exception handler test.
 */
class GlobalExceptionHandlerTest {

  private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    /**
     * Handle not found returns 404 and body.
     */
    @Test
  void handleNotFound_returns404AndBody() {
    ResourceNotFoundException ex = new ResourceNotFoundException("ORG-001");

    ResponseEntity<TmfError> response = handler.handleNotFound(ex);

    assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    assertNotNull(response.getBody());
    TmfError body = response.getBody();
    assertEquals("notFound", body.getCode());
    assertEquals(404, body.getStatus());
    assertTrue(body.getMessage().contains("ORG-001"));
  }

    /**
     * Handle connector error includes request info.
     */
    @Test
  void handleConnectorError_includesRequestInfo() {
    ConnectorRequestException ex =
        new ConnectorRequestException("Error calling connector", "GET http://example.com/test", null);

    ResponseEntity<TmfError> response = handler.handleConnectorError(ex);

    assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    TmfError body = response.getBody();
    assertNotNull(body);
    assertEquals("connectorError", body.getCode());
    assertEquals(500, body.getStatus());
    assertEquals("Error en conector externo", body.getReason());
    assertTrue(body.getMessage().contains("GET http://example.com/test"));
    assertTrue(body.getMessage().contains("Error calling connector"));
  }

    /**
     * Handle generic builds internal error.
     */
    @Test
  void handleGeneric_buildsInternalError() {
    Exception ex = new RuntimeException("boom");

    ResponseEntity<TmfError> response = handler.handleGeneric(ex);

    assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    TmfError body = response.getBody();
    assertNotNull(body);
    assertEquals("internalError", body.getCode());
    assertEquals(500, body.getStatus());
    assertEquals("Unexpected error", body.getReason());
    assertTrue(body.getMessage().contains("boom"));
  }
}

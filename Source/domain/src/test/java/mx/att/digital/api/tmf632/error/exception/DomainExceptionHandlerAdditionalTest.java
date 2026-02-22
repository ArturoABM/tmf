package mx.att.digital.api.tmf632.error.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * The type Domain exception handler additional test.
 */
class DomainExceptionHandlerAdditionalTest {

    /**
     * Handle all exceptions returns 500 and payload.
     */
    @Test
  void handleAllExceptions_returns_500_and_payload() {
    DomainExceptionHandler handler = new DomainExceptionHandler();
    ResponseEntity<Map<String, Object>> resp = handler.handleAllExceptions(new RuntimeException("oops"));
    assertEquals(500, resp.getStatusCode().value());
    assertEquals("500", resp.getBody().get("code"));
    assertEquals("Error interno del servidor", resp.getBody().get("reason"));
    assertEquals("oops", resp.getBody().get("details"));
  }
}

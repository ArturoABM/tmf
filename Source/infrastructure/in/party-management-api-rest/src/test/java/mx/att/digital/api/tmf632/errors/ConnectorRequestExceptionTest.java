package mx.att.digital.api.tmf632.errors;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class ConnectorRequestExceptionTest {

  @Test
  void constructorAndGetter_workAsExpected() {
    Throwable cause = new RuntimeException("root");
    ConnectorRequestException ex =
        new ConnectorRequestException("msg", "GET http://example.com/x", cause);

    assertEquals("msg", ex.getMessage());
    assertEquals("GET http://example.com/x", ex.getRequestInfo());
    assertSame(cause, ex.getCause());
  }
}

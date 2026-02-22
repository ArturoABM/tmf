package mx.att.digital.api.tmf632.error;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * The type Error response test.
 */
class ErrorResponseTest {

  /**
   * Builder and getters.
   */
  @Test
  void builder_and_getters() {
    ErrorResponse er = ErrorResponse.builder()
        .code("400")
        .reason("Bad Request")
        .message("Oops")
        .build();

    assertEquals("400", er.getCode());
    assertEquals("Bad Request", er.getReason());
    assertEquals("Oops", er.getMessage());
  }
}
